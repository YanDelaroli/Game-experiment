package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.DieType;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CombatEngineTest {
    @Test
    public void playerMovementConsumesOneActionPerSpace() {
        CombatEngine engine = engine(player(new GridPosition(1, 1)), enemy(new GridPosition(5, 4)), steadyDice());

        assertTrue(engine.movePlayer(1, 0).isAccepted());
        assertEquals(new GridPosition(2, 1), engine.getPlayer().getPosition());
        assertEquals(1, engine.getPlayerActions());
        assertTrue(engine.movePlayer(0, 1).isAccepted());
        assertEquals(0, engine.getPlayerActions());
        assertFalse(engine.movePlayer(1, 0).isAccepted());
    }

    @Test
    public void movementRejectsArenaEdgeAndOccupiedCellWithoutCost() {
        CombatEngine engine = engine(player(new GridPosition(0, 0)), enemy(new GridPosition(1, 0)), steadyDice());

        assertFalse(engine.movePlayer(-1, 0).isAccepted());
        assertFalse(engine.movePlayer(1, 0).isAccepted());
        assertEquals(CombatEngine.PLAYER_ACTIONS_PER_TURN, engine.getPlayerActions());
    }

    @Test
    public void meleeAttackRejectsDistantTargetWithoutCost() {
        CombatUnit target = enemy(new GridPosition(3, 1));
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, steadyDice());

        CombatCommandResult result = engine.performPlayerAbility(CombatAbility.MELEE_STRIKE, target.getId());

        assertFalse(result.isAccepted());
        assertEquals(CombatEngine.PLAYER_ACTIONS_PER_TURN, engine.getPlayerActions());
        assertEquals(target.getMaxHealth(), target.getHealth());
    }

    @Test
    public void rangedAttackHitsInsideFourSpaces() {
        CombatUnit target = enemy(new GridPosition(4, 1));
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, sequence(15, 4));

        CombatCommandResult result = engine.performPlayerAbility(CombatAbility.RANGED_SHOT, target.getId());

        assertTrue(result.isAccepted());
        assertEquals(target.getMaxHealth() - 4, target.getHealth());
        assertEquals(1, engine.getPlayerActions());
    }

    @Test
    public void naturalOneAlwaysMisses() {
        CombatUnit target = enemy(new GridPosition(2, 1));
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, sequence(1));

        engine.performPlayerAbility(CombatAbility.MELEE_STRIKE, target.getId());

        assertEquals(target.getMaxHealth(), target.getHealth());
        assertTrue(lastLog(engine).contains("falha crítica"));
    }

    @Test
    public void naturalTwentyDoublesWholeDamage() {
        CombatUnit target = enemy(new GridPosition(2, 1));
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, sequence(20, 3));

        engine.performPlayerAbility(CombatAbility.MELEE_STRIKE, target.getId());

        assertEquals(target.getMaxHealth() - 8, target.getHealth());
    }

    @Test
    public void rendingBlowAppliesBleedingAndItTicksAtEnemyTurnStart() {
        CombatUnit target = enemy(new GridPosition(2, 1));
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, sequence(15, 2, 1));

        engine.performPlayerAbility(CombatAbility.RENDING_BLOW, target.getId());
        assertTrue(target.hasStatus(CombatStatusType.BLEEDING));
        assertEquals(3, target.getStatusDuration(CombatStatusType.BLEEDING));
        engine.endPlayerTurn();

        assertEquals(target.getMaxHealth() - 5, target.getHealth());
        assertEquals(2, target.getStatusDuration(CombatStatusType.BLEEDING));
    }

    @Test
    public void concussiveShotMakesEnemySkipItsAction() {
        CombatUnit target = enemy(new GridPosition(4, 1));
        CombatUnit player = player(new GridPosition(1, 1));
        CombatEngine engine = engine(player, target, sequence(15, 2));

        engine.performPlayerAbility(CombatAbility.CONCUSSIVE_SHOT, target.getId());
        engine.endPlayerTurn();

        assertEquals(player.getMaxHealth(), player.getHealth());
        assertFalse(target.hasStatus(CombatStatusType.STUNNED));
        assertTrue(engine.getLog().stream().anyMatch(line -> line.contains("perde a ação")));
    }

    @Test
    public void firstAidHealsAndRemovesBleedingAndPoison() {
        CombatUnit player = player(new GridPosition(1, 1));
        player.applyDamage(10);
        player.addStatus(CombatStatusType.BLEEDING, 2);
        player.addStatus(CombatStatusType.POISONED, 3);
        CombatEngine engine = engine(player, enemy(new GridPosition(5, 4)), sequence(4));

        CombatCommandResult result = engine.performPlayerAbility(CombatAbility.FIRST_AID, null);

        assertTrue(result.isAccepted());
        assertEquals(16, player.getHealth());
        assertEquals(7, player.getEnergy());
        assertFalse(player.hasStatus(CombatStatusType.BLEEDING));
        assertFalse(player.hasStatus(CombatStatusType.POISONED));
    }

    @Test
    public void abilityIsRejectedWhenEnergyIsInsufficient() {
        CombatUnit player = player(new GridPosition(1, 1), 20, 1, 12);
        CombatUnit target = enemy(new GridPosition(2, 1));
        CombatEngine engine = engine(player, target, steadyDice());

        CombatCommandResult result = engine.performPlayerAbility(CombatAbility.RENDING_BLOW, target.getId());

        assertFalse(result.isAccepted());
        assertEquals(1, player.getEnergy());
        assertEquals(CombatEngine.PLAYER_ACTIONS_PER_TURN, engine.getPlayerActions());
    }

    @Test
    public void adjacentEnemyAttacksAndAppliesPoison() {
        CombatUnit player = player(new GridPosition(1, 1));
        CombatUnit enemy = enemy(new GridPosition(2, 1), 12, 0, CombatStatusType.POISONED, 3);
        CombatEngine engine = engine(player, enemy, sequence(15, 2));

        engine.endPlayerTurn();

        assertEquals(player.getMaxHealth() - 4, player.getHealth());
        assertTrue(player.hasStatus(CombatStatusType.POISONED));
        assertEquals(2, player.getStatusDuration(CombatStatusType.POISONED));
    }

    @Test
    public void rangedEnemyAttacksInsteadOfMovingWhenTargetIsInRange() {
        CombatUnit player = player(new GridPosition(1, 1));
        CombatUnit enemy = rangedEnemy(new GridPosition(4, 1));
        CombatEngine engine = engine(player, enemy, sequence(15, 4));

        engine.endPlayerTurn();

        assertEquals(new GridPosition(4, 1), enemy.getPosition());
        assertEquals(player.getMaxHealth() - 4, player.getHealth());
    }

    @Test
    public void distantEnemyUsesItsMovementTowardPlayer() {
        CombatUnit player = player(new GridPosition(0, 0));
        CombatUnit enemy = enemy(new GridPosition(5, 4));
        CombatEngine engine = engine(player, enemy, steadyDice());

        int before = enemy.getPosition().distanceTo(player.getPosition());
        engine.endPlayerTurn();

        assertEquals(before - enemy.getMoveRange(), enemy.getPosition().distanceTo(player.getPosition()));
    }

    @Test
    public void nextRoundRestoresPlayerActions() {
        CombatEngine engine = engine(player(new GridPosition(1, 1)), enemy(new GridPosition(5, 4)), steadyDice());
        engine.movePlayer(1, 0);

        engine.endPlayerTurn();

        assertEquals(2, engine.getRound());
        assertEquals(CombatPhase.PLAYER_TURN, engine.getPhase());
        assertEquals(CombatEngine.PLAYER_ACTIONS_PER_TURN, engine.getPlayerActions());
    }

    @Test
    public void defeatingLastEnemyEndsCombatWithVictory() {
        CombatUnit target = enemy(new GridPosition(2, 1), 2, 0, null, 0);
        CombatEngine engine = engine(player(new GridPosition(1, 1)), target, sequence(20, 1));

        engine.performPlayerAbility(CombatAbility.MELEE_STRIKE, target.getId());

        assertEquals(CombatPhase.VICTORY, engine.getPhase());
        assertEquals(0, engine.getLivingEnemies().size());
    }

    @Test
    public void enemyCanEndCombatWithPlayerDefeat() {
        CombatUnit player = player(new GridPosition(1, 1), 2, 10, 12);
        CombatUnit enemy = enemy(new GridPosition(2, 1));
        CombatEngine engine = engine(player, enemy, sequence(20, 1));

        engine.endPlayerTurn();

        assertEquals(CombatPhase.DEFEAT, engine.getPhase());
        assertFalse(player.isAlive());
    }

    @Test
    public void poisonedAttackerReceivesAttackPenalty() {
        CombatUnit player = player(new GridPosition(1, 1), 20, 10, 12);
        CombatUnit enemy = enemy(new GridPosition(2, 1));
        enemy.addStatus(CombatStatusType.POISONED, 2);
        CombatEngine engine = engine(player, enemy, sequence(10));

        engine.endPlayerTurn();

        assertEquals(player.getMaxHealth(), player.getHealth());
        assertEquals(enemy.getMaxHealth() - 1, enemy.getHealth());
        assertTrue(engine.getLog().stream().anyMatch(line -> line.contains("errou")));
    }

    private CombatEngine engine(CombatUnit player, CombatUnit enemy, DiceRoller diceRoller) {
        return new CombatEngine(6, 5, Arrays.asList(player, enemy), player.getId(), diceRoller);
    }

    private CombatUnit player(GridPosition position) {
        return player(position, 20, 10, 12);
    }

    private CombatUnit player(GridPosition position, int health, int energy, int defense) {
        return new CombatUnit(
                "player", "Jogador", CombatTeam.PLAYER, position,
                20, health, 10, energy, defense,
                5, 5, 2,
                1, DieType.D6, 0, DieType.D6, 4,
                null, 0
        );
    }

    private CombatUnit enemy(GridPosition position) {
        return enemy(position, 12, 0, null, 0);
    }

    private CombatUnit enemy(
            GridPosition position,
            int health,
            int rangedRange,
            CombatStatusType status,
            int statusDuration
    ) {
        return new CombatUnit(
                "enemy", "Inimigo", CombatTeam.ENEMY, position,
                Math.max(health, 12), health, 0, 0, 10,
                2, 2, 2,
                1, DieType.D4, 0, DieType.D6, rangedRange,
                status, statusDuration
        );
    }

    private CombatUnit rangedEnemy(GridPosition position) {
        return new CombatUnit(
                "enemy", "Atirador", CombatTeam.ENEMY, position,
                12, 12, 0, 0, 10,
                2, 2, 2,
                1, DieType.D4, 0, DieType.D6, 4,
                null, 0
        );
    }

    private DiceRoller steadyDice() {
        return sides -> Math.min(10, sides);
    }

    private DiceRoller sequence(int... results) {
        return new SequenceDiceRoller(results);
    }

    private String lastLog(CombatEngine engine) {
        return engine.getLog().get(engine.getLog().size() - 1);
    }

    private static final class SequenceDiceRoller implements DiceRoller {
        private final Deque<Integer> results = new ArrayDeque<>();

        private SequenceDiceRoller(int... values) {
            for (int value : values) results.addLast(value);
        }

        @Override
        public int roll(int sides) {
            if (results.isEmpty()) throw new AssertionError("A sequência de dados terminou antes do esperado.");
            int result = results.removeFirst();
            if (result < 1 || result > sides) {
                throw new AssertionError("Resultado " + result + " inválido para d" + sides + ".");
            }
            return result;
        }
    }
}
