package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.inventory.InventoryDemoFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryEngine;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;

import org.junit.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CombatScenarioFactoryTest {
    @Test
    public void playerCombatStatsComeFromCharacter() {
        CharacterProfile character = character();
        CombatEngine engine = CombatScenarioFactory.createTraining(character, sides -> Math.min(10, sides));
        CombatUnit player = engine.getPlayer();

        assertEquals(character.getMaxHealth(), player.getMaxHealth());
        assertEquals(character.getMaxEnergy(), player.getMaxEnergy());
        assertEquals(4, player.getMeleeAttackBonus());
        assertEquals(3, player.getRangedAttackBonus());
        assertEquals(11, player.getDefense());
    }

    @Test
    public void trainingArenaHasTwoDistinctEnemies() {
        CombatEngine engine = CombatScenarioFactory.createTraining(character(), sides -> Math.min(10, sides));
        Set<GridPosition> positions = new HashSet<>();

        for (CombatUnit unit : engine.getUnits()) {
            assertTrue(positions.add(unit.getPosition()));
        }
        assertEquals(2, engine.getEnemies().size());
        assertEquals(CombatStatusType.BLEEDING,
                engine.findUnit(CombatScenarioFactory.RAIDER_ID).orElseThrow().getMeleeOnHitStatus());
        assertEquals(CombatStatusType.POISONED,
                engine.findUnit(CombatScenarioFactory.MIREFANG_ID).orElseThrow().getMeleeOnHitStatus());
    }

    @Test
    public void equippedItemsModifyTrainingCombatStats() {
        CharacterProfile character = character();
        InventoryEngine inventory = InventoryDemoFactory.createEngine(
                InventoryProgress.empty(), character
        );
        InventoryDemoFactory.addDemoKit(inventory);
        inventory.equip(InventoryDemoFactory.IRON_SWORD_ID, "test");
        inventory.equip(InventoryDemoFactory.LANTERN_SHIELD_ID, "test");
        inventory.equip(InventoryDemoFactory.WARDEN_MAIL_ID, "test");

        CombatUnit player = CombatScenarioFactory.createTraining(
                character,
                inventory.getBonuses(),
                sides -> Math.min(10, sides)
        ).getPlayer();

        assertEquals(5, player.getMeleeAttackBonus());
        assertEquals(3, player.getRangedAttackBonus());
        assertEquals(16, player.getDefense());
    }

    @Test
    public void advancedAbilitiesAreLockedForStartingCharacter() {
        CombatEngine engine = CombatScenarioFactory.createTraining(
                character(),
                sides -> Math.min(10, sides)
        );

        assertTrue(engine.isPlayerAbilityUnlocked(CombatAbility.MELEE_STRIKE));
        assertTrue(engine.isPlayerAbilityUnlocked(CombatAbility.RANGED_SHOT));
        assertFalse(engine.isPlayerAbilityUnlocked(CombatAbility.RENDING_BLOW));
        assertFalse(engine.performPlayerAbility(
                CombatAbility.RENDING_BLOW,
                CombatScenarioFactory.RAIDER_ID
        ).isAccepted());
        assertEquals(CombatEngine.PLAYER_ACTIONS_PER_TURN, engine.getPlayerActions());
    }

    @Test
    public void wayfinderBonusAndAbilityReachTrainingArena() {
        ProgressionEngine progression = new ProgressionEngine(character());
        progression.awardExperience(700);
        progression.increaseAttribute(Attribute.PERCEPTION);
        progression.increaseAttribute(Attribute.PERCEPTION);
        progression.unlockSpecialization(Specialization.WAYFINDER);

        CombatEngine engine = CombatScenarioFactory.createTraining(
                progression.getCharacter(),
                sides -> Math.min(10, sides)
        );

        assertEquals(4, engine.getPlayer().getRangedAttackBonus());
        assertTrue(engine.isPlayerAbilityUnlocked(CombatAbility.CONCUSSIVE_SHOT));
        assertFalse(engine.isPlayerAbilityUnlocked(CombatAbility.RENDING_BLOW));
    }

    private CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Ari")
                .setOrigin(Origin.WARDEN)
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }
}
