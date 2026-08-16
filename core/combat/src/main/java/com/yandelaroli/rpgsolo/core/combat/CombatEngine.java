package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.rules.ActionOutcome;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.DieType;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class CombatEngine {
    public static final int PLAYER_ACTIONS_PER_TURN = 2;
    private static final int MAX_LOG_ENTRIES = 18;

    private final int gridWidth;
    private final int gridHeight;
    private final List<CombatUnit> units;
    private final String playerId;
    private final RuleEngine ruleEngine;
    private final EnumSet<CombatAbility> unlockedPlayerAbilities;
    private final List<String> log = new ArrayList<>();

    private CombatPhase phase = CombatPhase.PLAYER_TURN;
    private int round = 1;
    private int playerActions = PLAYER_ACTIONS_PER_TURN;

    CombatEngine(int gridWidth, int gridHeight, List<CombatUnit> units, String playerId, DiceRoller diceRoller) {
        this(gridWidth, gridHeight, units, playerId, diceRoller, EnumSet.allOf(CombatAbility.class));
    }

    CombatEngine(
            int gridWidth,
            int gridHeight,
            List<CombatUnit> units,
            String playerId,
            DiceRoller diceRoller,
            Set<CombatAbility> unlockedPlayerAbilities
    ) {
        if (gridWidth < 2 || gridHeight < 2) {
            throw new IllegalArgumentException("A arena precisa ter ao menos 2 por 2 espaços.");
        }
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.units = new ArrayList<>(Objects.requireNonNull(units, "As unidades são obrigatórias."));
        this.playerId = Objects.requireNonNull(playerId, "O jogador é obrigatório.");
        this.ruleEngine = new RuleEngine(Objects.requireNonNull(diceRoller, "A fonte de dados é obrigatória."));
        Objects.requireNonNull(unlockedPlayerAbilities, "As habilidades liberadas são obrigatórias.");
        this.unlockedPlayerAbilities = unlockedPlayerAbilities.isEmpty()
                ? EnumSet.noneOf(CombatAbility.class)
                : EnumSet.copyOf(unlockedPlayerAbilities);
        validateInitialState();
        addLog("Rodada 1: " + getPlayer().getName() + " começa com duas ações.");
    }

    public int getGridWidth() { return gridWidth; }
    public int getGridHeight() { return gridHeight; }
    public CombatPhase getPhase() { return phase; }
    public int getRound() { return round; }
    public int getPlayerActions() { return playerActions; }
    public CombatUnit getPlayer() { return findRequired(playerId); }

    public boolean isPlayerAbilityUnlocked(CombatAbility ability) {
        return unlockedPlayerAbilities.contains(Objects.requireNonNull(ability));
    }

    public Set<CombatAbility> getUnlockedPlayerAbilities() {
        return Collections.unmodifiableSet(unlockedPlayerAbilities);
    }

    public List<CombatUnit> getUnits() {
        return Collections.unmodifiableList(units);
    }

    public List<CombatUnit> getEnemies() {
        List<CombatUnit> enemies = new ArrayList<>();
        for (CombatUnit unit : units) {
            if (unit.getTeam() == CombatTeam.ENEMY) enemies.add(unit);
        }
        return Collections.unmodifiableList(enemies);
    }

    public List<CombatUnit> getLivingEnemies() {
        List<CombatUnit> enemies = new ArrayList<>();
        for (CombatUnit unit : units) {
            if (unit.getTeam() == CombatTeam.ENEMY && unit.isAlive()) enemies.add(unit);
        }
        return Collections.unmodifiableList(enemies);
    }

    public Optional<CombatUnit> findUnit(String id) {
        if (id == null) return Optional.empty();
        for (CombatUnit unit : units) {
            if (unit.getId().equals(id)) return Optional.of(unit);
        }
        return Optional.empty();
    }

    public Optional<CombatUnit> findLivingUnitAt(GridPosition position) {
        for (CombatUnit unit : units) {
            if (unit.isAlive() && unit.getPosition().equals(position)) return Optional.of(unit);
        }
        return Optional.empty();
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(new ArrayList<>(log));
    }

    public CombatCommandResult movePlayer(int deltaX, int deltaY) {
        CombatCommandResult readiness = playerReadiness();
        if (readiness != null) return readiness;
        if (Math.abs(deltaX) + Math.abs(deltaY) != 1) {
            return CombatCommandResult.rejected("O movimento precisa avançar exatamente um espaço.");
        }

        CombatUnit player = getPlayer();
        GridPosition destination = player.getPosition().translate(deltaX, deltaY);
        if (!isInside(destination)) {
            return CombatCommandResult.rejected("Esse espaço fica fora da arena.");
        }
        if (isOccupied(destination, player.getId())) {
            return CombatCommandResult.rejected("Outro combatente ocupa esse espaço.");
        }

        player.setPosition(destination);
        playerActions--;
        String message = player.getName() + " moveu para " + destination + ".";
        addLog(message);
        return CombatCommandResult.accepted(message);
    }

    public CombatCommandResult performPlayerAbility(CombatAbility ability, String targetId) {
        Objects.requireNonNull(ability, "A habilidade é obrigatória.");
        if (!unlockedPlayerAbilities.contains(ability)) {
            return CombatCommandResult.rejected(
                    ability.getDisplayName() + " ainda não foi liberada pela progressão."
            );
        }
        CombatCommandResult readiness = playerReadiness();
        if (readiness != null) return readiness;
        CombatUnit player = getPlayer();

        if (player.getEnergy() < ability.getEnergyCost()) {
            return CombatCommandResult.rejected("Energia insuficiente para " + ability.getDisplayName() + ".");
        }
        if (ability.isHealing()) {
            return useFirstAid(player, ability);
        }

        CombatUnit target = findUnit(targetId).orElse(null);
        if (target == null || target.getTeam() != CombatTeam.ENEMY || !target.isAlive()) {
            return CombatCommandResult.rejected("Selecione um inimigo vivo.");
        }
        int distance = player.getPosition().distanceTo(target.getPosition());
        if (distance > ability.getRange()) {
            return CombatCommandResult.rejected(
                    target.getName() + " está fora do alcance de " + ability.getDisplayName() + "."
            );
        }

        player.spendEnergy(ability.getEnergyCost());
        playerActions--;
        String message = resolveAttack(
                player,
                target,
                ability.getStyle(),
                ability.getBaseAmount(),
                ability.getEffectDie(),
                ability.getAppliedStatus(),
                ability.getStatusDuration(),
                ability.getDisplayName()
        );
        updateTerminalPhase();
        return CombatCommandResult.accepted(message);
    }

    public CombatCommandResult endPlayerTurn() {
        if (phase.isFinished()) {
            return CombatCommandResult.rejected("O combate já terminou.");
        }
        if (phase != CombatPhase.PLAYER_TURN) {
            return CombatCommandResult.rejected("Aguarde o turno dos inimigos.");
        }

        playerActions = 0;
        phase = CombatPhase.ENEMY_TURN;
        addLog("Os inimigos iniciam o turno.");
        for (CombatUnit enemy : new ArrayList<>(getLivingEnemies())) {
            if (phase.isFinished()) break;
            boolean skipsTurn = processStartOfTurn(enemy);
            updateTerminalPhase();
            if (!enemy.isAlive() || phase.isFinished()) continue;
            if (skipsTurn) {
                addLog(enemy.getName() + " está atordoado e perde a ação.");
            } else {
                performEnemyAction(enemy);
                updateTerminalPhase();
            }
        }

        if (!phase.isFinished()) {
            round++;
            phase = CombatPhase.PLAYER_TURN;
            playerActions = PLAYER_ACTIONS_PER_TURN;
            boolean playerStunned = processStartOfTurn(getPlayer());
            updateTerminalPhase();
            if (playerStunned && !phase.isFinished()) {
                playerActions = 0;
                addLog(getPlayer().getName() + " está atordoado e perde as ações desta rodada.");
            }
            if (!phase.isFinished()) {
                addLog("Rodada " + round + ": turno do jogador.");
            }
        }

        String message = phase.isFinished()
                ? phase.getDisplayName() + "."
                : "Turno inimigo concluído. Rodada " + round + ".";
        return CombatCommandResult.accepted(message);
    }

    private CombatCommandResult useFirstAid(CombatUnit player, CombatAbility ability) {
        boolean hasCurableStatus = player.hasStatus(CombatStatusType.BLEEDING)
                || player.hasStatus(CombatStatusType.POISONED);
        if (player.getHealth() == player.getMaxHealth() && !hasCurableStatus) {
            return CombatCommandResult.rejected("Primeiros socorros não são necessários agora.");
        }

        player.spendEnergy(ability.getEnergyCost());
        playerActions--;
        int healing = ability.getBaseAmount() + ruleEngine.rollDie(ability.getEffectDie());
        int restored = player.heal(healing);
        boolean removedBleeding = player.removeStatus(CombatStatusType.BLEEDING);
        boolean removedPoison = player.removeStatus(CombatStatusType.POISONED);
        String message = player.getName() + " recuperou " + restored + " de vida";
        if (removedBleeding || removedPoison) message += " e tratou estados nocivos";
        message += ".";
        addLog(message);
        return CombatCommandResult.accepted(message);
    }

    private void performEnemyAction(CombatUnit enemy) {
        CombatUnit player = getPlayer();
        int distance = enemy.getPosition().distanceTo(player.getPosition());
        if (distance <= 1) {
            resolveAttack(
                    enemy,
                    player,
                    AttackStyle.MELEE,
                    enemy.getMeleeBaseDamage(),
                    enemy.getMeleeDamageDie(),
                    enemy.getMeleeOnHitStatus(),
                    enemy.getMeleeStatusDuration(),
                    "ataque corpo a corpo"
            );
            return;
        }
        if (enemy.canAttackAtRange() && distance <= enemy.getRangedRange()) {
            resolveAttack(
                    enemy,
                    player,
                    AttackStyle.RANGED,
                    enemy.getRangedBaseDamage(),
                    enemy.getRangedDamageDie(),
                    null,
                    0,
                    "ataque à distância"
            );
            return;
        }
        moveEnemyTowardPlayer(enemy);
    }

    private String resolveAttack(
            CombatUnit attacker,
            CombatUnit target,
            AttackStyle style,
            int baseDamage,
            DieType damageDie,
            CombatStatusType appliedStatus,
            int statusDuration,
            String actionName
    ) {
        int naturalRoll = ruleEngine.rollDie(DieType.D20);
        int baseBonus = style == AttackStyle.RANGED
                ? attacker.getRangedAttackBonus()
                : attacker.getMeleeAttackBonus();
        int totalBonus = baseBonus + attacker.getStatusAttackModifier();
        int total = naturalRoll + totalBonus;
        ActionOutcome outcome = RuleEngine.determineOutcome(naturalRoll, total, target.getDefense());

        if (!outcome.isSuccess()) {
            String message = attacker.getName() + " usou " + actionName + ", rolou "
                    + naturalRoll + signed(totalBonus) + " contra Defesa " + target.getDefense()
                    + " e " + (outcome.isCritical() ? "sofreu uma falha crítica" : "errou") + ".";
            addLog(message);
            return message;
        }

        int damage = Math.max(1, baseDamage + ruleEngine.rollDie(damageDie));
        if (outcome.isCritical()) damage *= 2;
        int appliedDamage = target.applyDamage(damage);
        String message = attacker.getName() + " usou " + actionName + ", rolou "
                + naturalRoll + signed(totalBonus) + " e causou " + appliedDamage + " de dano";
        if (outcome.isCritical()) message += " crítico";
        message += ".";
        addLog(message);

        if (target.isAlive() && appliedStatus != null && statusDuration > 0) {
            target.addStatus(appliedStatus, statusDuration);
            addLog(target.getName() + " recebeu " + appliedStatus.getDisplayName().toLowerCase() + ".");
        }
        if (!target.isAlive()) {
            addLog(target.getName() + " foi derrotado.");
        }
        return message;
    }

    private boolean processStartOfTurn(CombatUnit unit) {
        boolean skipTurn = false;
        for (Map.Entry<CombatStatusType, Integer> entry : new ArrayList<>(unit.getStatuses().entrySet())) {
            CombatStatusType status = entry.getKey();
            if (status.getTurnDamage() > 0 && unit.isAlive()) {
                int damage = unit.applyDamage(status.getTurnDamage());
                addLog(unit.getName() + " sofreu " + damage + " por "
                        + status.getDisplayName().toLowerCase() + ".");
            }
            if (status == CombatStatusType.STUNNED) skipTurn = true;
            unit.decrementStatus(status);
        }
        return skipTurn;
    }

    private void moveEnemyTowardPlayer(CombatUnit enemy) {
        GridPosition start = enemy.getPosition();
        for (int step = 0; step < enemy.getMoveRange(); step++) {
            GridPosition next = bestStepToward(enemy, getPlayer().getPosition());
            if (next == null) break;
            enemy.setPosition(next);
        }
        if (enemy.getPosition().equals(start)) {
            addLog(enemy.getName() + " não encontrou caminho para avançar.");
        } else {
            addLog(enemy.getName() + " avançou para " + enemy.getPosition() + ".");
        }
    }

    private GridPosition bestStepToward(CombatUnit unit, GridPosition target) {
        GridPosition current = unit.getPosition();
        int deltaX = target.getX() - current.getX();
        int deltaY = target.getY() - current.getY();
        List<GridPosition> candidates = new ArrayList<>();
        GridPosition horizontal = deltaX == 0 ? null : current.translate(Integer.signum(deltaX), 0);
        GridPosition vertical = deltaY == 0 ? null : current.translate(0, Integer.signum(deltaY));
        if (Math.abs(deltaX) >= Math.abs(deltaY)) {
            if (horizontal != null) candidates.add(horizontal);
            if (vertical != null) candidates.add(vertical);
        } else {
            if (vertical != null) candidates.add(vertical);
            if (horizontal != null) candidates.add(horizontal);
        }

        int currentDistance = current.distanceTo(target);
        for (GridPosition candidate : candidates) {
            if (isInside(candidate)
                    && !isOccupied(candidate, unit.getId())
                    && candidate.distanceTo(target) < currentDistance) {
                return candidate;
            }
        }
        return null;
    }

    private CombatCommandResult playerReadiness() {
        if (phase.isFinished()) return CombatCommandResult.rejected("O combate já terminou.");
        if (phase != CombatPhase.PLAYER_TURN) return CombatCommandResult.rejected("Não é o turno do jogador.");
        if (playerActions < 1) return CombatCommandResult.rejected("Nenhuma ação restante. Encerre o turno.");
        if (!getPlayer().isAlive()) return CombatCommandResult.rejected("O jogador foi derrotado.");
        return null;
    }

    private void updateTerminalPhase() {
        CombatPhase previous = phase;
        if (!getPlayer().isAlive()) {
            phase = CombatPhase.DEFEAT;
            playerActions = 0;
        } else if (getLivingEnemies().isEmpty()) {
            phase = CombatPhase.VICTORY;
            playerActions = 0;
        }
        if (phase != previous && phase.isFinished()) {
            addLog(phase == CombatPhase.VICTORY ? "Todos os inimigos foram derrotados." : "O jogador caiu em combate.");
        }
    }

    private boolean isInside(GridPosition position) {
        return position.getX() >= 0 && position.getX() < gridWidth
                && position.getY() >= 0 && position.getY() < gridHeight;
    }

    private boolean isOccupied(GridPosition position, String ignoredUnitId) {
        for (CombatUnit unit : units) {
            if (unit.isAlive()
                    && !unit.getId().equals(ignoredUnitId)
                    && unit.getPosition().equals(position)) {
                return true;
            }
        }
        return false;
    }

    private CombatUnit findRequired(String id) {
        return findUnit(id).orElseThrow(() -> new IllegalStateException("Unidade não encontrada: " + id));
    }

    private void validateInitialState() {
        if (units.isEmpty()) throw new IllegalArgumentException("O combate precisa de unidades.");
        Set<String> ids = new HashSet<>();
        Set<GridPosition> positions = new HashSet<>();
        int playerCount = 0;
        int enemyCount = 0;
        for (CombatUnit unit : units) {
            if (!ids.add(unit.getId())) throw new IllegalArgumentException("Identificador de unidade repetido.");
            if (!isInside(unit.getPosition())) throw new IllegalArgumentException("Unidade fora da arena.");
            if (unit.isAlive() && !positions.add(unit.getPosition())) {
                throw new IllegalArgumentException("Duas unidades ocupam o mesmo espaço.");
            }
            if (unit.getTeam() == CombatTeam.PLAYER) playerCount++; else enemyCount++;
        }
        if (playerCount != 1 || enemyCount < 1) {
            throw new IllegalArgumentException("O combate exige um jogador e ao menos um inimigo.");
        }
        CombatUnit player = findRequired(playerId);
        if (player.getTeam() != CombatTeam.PLAYER) {
            throw new IllegalArgumentException("A unidade indicada não pertence ao jogador.");
        }
    }

    private void addLog(String message) {
        log.add(message);
        if (log.size() > MAX_LOG_ENTRIES) log.remove(0);
    }

    private static String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}
