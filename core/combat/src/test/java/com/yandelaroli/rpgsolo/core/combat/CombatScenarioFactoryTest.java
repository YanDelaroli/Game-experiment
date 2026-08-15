package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.inventory.InventoryDemoFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryEngine;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.Skill;

import org.junit.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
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
