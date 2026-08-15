package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.InventoryEventType;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.Skill;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

public class InventoryEngineTest {
    private static final String SOURCE = "test";

    @Test
    public void demoKitIsCompleteAndIdempotent() {
        InventoryEngine engine = engine(InventoryProgress.empty(), character());

        List<InventoryResult> first = InventoryDemoFactory.addDemoKit(engine);
        List<InventoryResult> replay = InventoryDemoFactory.addDemoKit(engine);

        assertEquals(9, first.size());
        assertTrue(first.stream().allMatch(result -> result.isAccepted() && result.isChanged()));
        assertTrue(replay.isEmpty());
        assertEquals(9, engine.getProgress().getDistinctItemCount());
        assertEquals(10, engine.getProgress().getTotalUnitCount());
        assertEquals(9, engine.getProgress().getHistory().size());
        assertEquals(13_900, engine.getTotalWeightGrams());
    }

    @Test
    public void itemAdditionRecordsDiscoveryAndAuditEvent() {
        InventoryEngine engine = engine(InventoryProgress.empty(), character());

        InventoryResult result = engine.addItem(
                InventoryDemoFactory.HEALING_DRAUGHT_ID, 2, SOURCE
        );

        assertTrue(result.isAccepted());
        assertTrue(result.isChanged());
        assertEquals(2, engine.getProgress().getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID));
        assertTrue(engine.getProgress().hasDiscovered(InventoryDemoFactory.HEALING_DRAUGHT_ID));
        assertEquals(InventoryEventType.ITEM_ADDED, result.getEvents().get(0).getType());
        assertEquals(0, result.getEvents().get(0).getQuantityBefore());
        assertEquals(2, result.getEvents().get(0).getQuantityAfter());
    }

    @Test
    public void maximumStackRejectsEntireAddition() {
        InventoryEngine engine = engine(InventoryProgress.empty(), character());
        engine.addItem(InventoryDemoFactory.HEALING_DRAUGHT_ID, 5, SOURCE);

        InventoryResult result = engine.addItem(
                InventoryDemoFactory.HEALING_DRAUGHT_ID, 1, SOURCE
        );

        assertFalse(result.isAccepted());
        assertEquals(5, engine.getProgress().getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID));
        assertEquals(1, engine.getProgress().getHistory().size());
    }

    @Test
    public void weightLimitRejectsItemWithoutPartialMutation() {
        ItemDefinition heavy = quest("heavy", 1_200);
        InventoryEngine engine = customEngine(
                Collections.singletonList(heavy),
                InventoryProgress.empty(),
                character(),
                new InventoryLimits(2, 1_000)
        );

        InventoryResult result = engine.addItem("heavy", 1, SOURCE);

        assertFalse(result.isAccepted());
        assertEquals(0, engine.getProgress().getTotalUnitCount());
        assertTrue(engine.getProgress().getHistory().isEmpty());
    }

    @Test
    public void distinctItemLimitIsIndependentFromStackSize() {
        InventoryEngine engine = customEngine(
                Arrays.asList(quest("first", 0), quest("second", 0)),
                InventoryProgress.empty(),
                character(),
                new InventoryLimits(1, 10_000)
        );

        assertTrue(engine.addItem("first", 1, SOURCE).isChanged());
        assertFalse(engine.addItem("second", 1, SOURCE).isAccepted());
        assertEquals(1, engine.getProgress().getDistinctItemCount());
    }

    @Test
    public void equippedWeaponArmorAndShieldAggregateBonuses() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);
        engine.equip(InventoryDemoFactory.LANTERN_SHIELD_ID, SOURCE);
        engine.equip(InventoryDemoFactory.WARDEN_MAIL_ID, SOURCE);

        InventoryBonuses bonuses = engine.getBonuses();

        assertEquals(1, bonuses.getMeleeAttackBonus());
        assertEquals(0, bonuses.getRangedAttackBonus());
        assertEquals(5, bonuses.getDefenseBonus());
        assertEquals(3, engine.getProgress().getEquippedItemCount());
    }

    @Test
    public void replacingAccessoryUnequipsPreviousItem() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.EMBER_COMPASS_ID, SOURCE);

        InventoryResult result = engine.equip(InventoryDemoFactory.PILGRIM_PACK_ID, SOURCE);

        assertTrue(result.isChanged());
        assertEquals(2, result.getEvents().size());
        assertEquals(InventoryEventType.UNEQUIPPED, result.getEvents().get(0).getType());
        assertEquals(InventoryEventType.EQUIPPED, result.getEvents().get(1).getType());
        assertEquals(
                InventoryDemoFactory.PILGRIM_PACK_ID,
                engine.getProgress().findEquippedItem(EquipmentSlot.ACCESSORY).orElseThrow()
        );
        assertEquals(8_000, engine.getBonuses().getCarryCapacityBonusGrams());
        assertEquals(0, engine.getBonuses().getActionCheckBonus());
    }

    @Test
    public void twoHandedBowClearsSwordAndShieldAtomically() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);
        engine.equip(InventoryDemoFactory.LANTERN_SHIELD_ID, SOURCE);

        InventoryResult result = engine.equip(InventoryDemoFactory.ASH_BOW_ID, SOURCE);

        assertTrue(result.isAccepted());
        assertTrue(result.isChanged());
        assertEquals(3, result.getEvents().size());
        assertEquals(
                InventoryDemoFactory.ASH_BOW_ID,
                engine.getProgress().findEquippedItem(EquipmentSlot.MAIN_HAND).orElseThrow()
        );
        assertEquals(
                InventoryDemoFactory.ASH_BOW_ID,
                engine.getProgress().findEquippedItem(EquipmentSlot.OFF_HAND).orElseThrow()
        );
        assertEquals(1, engine.getProgress().getEquippedItemCount());
        assertEquals(2, engine.getBonuses().getRangedAttackBonus());
    }

    @Test
    public void equippingShieldClearsBothSlotsOfTwoHandedBow() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.ASH_BOW_ID, SOURCE);

        InventoryResult result = engine.equip(InventoryDemoFactory.LANTERN_SHIELD_ID, SOURCE);

        assertEquals(2, result.getEvents().size());
        assertFalse(engine.getProgress().findEquippedItem(EquipmentSlot.MAIN_HAND).isPresent());
        assertEquals(
                InventoryDemoFactory.LANTERN_SHIELD_ID,
                engine.getProgress().findEquippedItem(EquipmentSlot.OFF_HAND).orElseThrow()
        );
    }

    @Test
    public void equippingItemNotOwnedIsRejected() {
        InventoryResult result = engine(InventoryProgress.empty(), character())
                .equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);

        assertFalse(result.isAccepted());
        assertFalse(result.isChanged());
    }

    @Test
    public void equippingSameItemTwiceIsIdempotent() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);
        int events = engine.getProgress().getHistory().size();

        InventoryResult replay = engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(events, engine.getProgress().getHistory().size());
    }

    @Test
    public void consumableRestoresResourcesAndConsumesOneUnit() {
        CharacterProfile wounded = character().withResources(
                character().getMaxHealth() - 5,
                character().getMaxEnergy()
        );
        InventoryEngine engine = loadedEngine(wounded);

        InventoryResult result = engine.consume(InventoryDemoFactory.HEALING_DRAUGHT_ID, SOURCE);

        assertTrue(result.isChanged());
        assertEquals(wounded.getMaxHealth(), engine.getCharacter().getCurrentHealth());
        assertEquals(1, engine.getProgress().getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID));
        assertEquals(InventoryEventType.CONSUMED, result.getEvents().get(0).getType());
    }

    @Test
    public void fullResourcesDoNotWasteConsumable() {
        InventoryEngine engine = loadedEngine(character());
        int before = engine.getProgress().getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID);

        InventoryResult result = engine.consume(InventoryDemoFactory.HEALING_DRAUGHT_ID, SOURCE);

        assertTrue(result.isAccepted());
        assertFalse(result.isChanged());
        assertEquals(before, engine.getProgress().getQuantity(InventoryDemoFactory.HEALING_DRAUGHT_ID));
    }

    @Test
    public void nonConsumableCannotBeConsumed() {
        InventoryResult result = loadedEngine(character())
                .consume(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);

        assertFalse(result.isAccepted());
    }

    @Test
    public void questItemCannotBeDiscarded() {
        InventoryEngine engine = loadedEngine(character());

        InventoryResult result = engine.discardItem(
                InventoryDemoFactory.SEALED_CHARTER_ID, 1, SOURCE
        );

        assertFalse(result.isAccepted());
        assertEquals(1, engine.getProgress().getQuantity(InventoryDemoFactory.SEALED_CHARTER_ID));
    }

    @Test
    public void lastEquippedCopyCannotBeDiscarded() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);

        InventoryResult result = engine.discardItem(
                InventoryDemoFactory.IRON_SWORD_ID, 1, SOURCE
        );

        assertFalse(result.isAccepted());
        assertEquals(1, engine.getProgress().getQuantity(InventoryDemoFactory.IRON_SWORD_ID));
    }

    @Test
    public void extraEquippedCopyCanBeDiscarded() {
        ItemDefinition blades = ItemDefinition.builder("blade", "Lâmina", ItemCategory.WEAPON)
                .maxStack(2)
                .equipment(EquipmentSlot.MAIN_HAND)
                .build();
        InventoryEngine engine = customEngine(
                Collections.singletonList(blades),
                InventoryProgress.empty(),
                character(),
                new InventoryLimits(2, 10_000)
        );
        engine.addItem("blade", 2, SOURCE);
        engine.equip("blade", SOURCE);

        InventoryResult result = engine.discardItem("blade", 1, SOURCE);

        assertTrue(result.isChanged());
        assertEquals(1, engine.getProgress().getQuantity("blade"));
        assertTrue(engine.getProgress().isEquipped("blade"));
    }

    @Test
    public void capacityEquipmentCannotBeRemovedWhileNeeded() {
        ItemDefinition pack = ItemDefinition.builder("pack", "Mochila", ItemCategory.ARMOR)
                .equipment(EquipmentSlot.ACCESSORY)
                .modifier(ItemModifierType.CARRY_CAPACITY, 1_000)
                .build();
        ItemDefinition heavy = quest("heavy", 1_500);
        InventoryEngine engine = customEngine(
                Arrays.asList(pack, heavy),
                InventoryProgress.empty(),
                character(),
                new InventoryLimits(2, 1_000)
        );
        engine.addItem("pack", 1, SOURCE);
        engine.equip("pack", SOURCE);
        engine.addItem("heavy", 1, SOURCE);

        InventoryResult result = engine.unequip(EquipmentSlot.ACCESSORY, SOURCE);

        assertFalse(result.isAccepted());
        assertEquals("pack", engine.getProgress().findEquippedItem(EquipmentSlot.ACCESSORY).orElseThrow());
        assertEquals(2_000, engine.getMaximumCarryWeightGrams());
    }

    @Test
    public void unknownSavedItemsArePreservedForForwardCompatibility() {
        InventoryProgress saved = InventoryProgress.restore(
                Collections.singletonMap("future-item", 2),
                Collections.emptyMap(),
                Collections.singleton("future-item"),
                Collections.emptyList()
        );

        InventoryEngine engine = engine(saved, character());

        assertEquals(2, engine.getProgress().getQuantity("future-item"));
        assertTrue(engine.getUnknownItemIds().contains("future-item"));
        assertEquals(0, engine.getTotalWeightGrams());
    }

    @Test
    public void halfEquippedTwoHandedWeaponIsReconciled() {
        InventoryProgress saved = InventoryProgress.restore(
                Collections.singletonMap(InventoryDemoFactory.ASH_BOW_ID, 1),
                Collections.singletonMap(
                        EquipmentSlot.MAIN_HAND,
                        InventoryDemoFactory.ASH_BOW_ID
                ),
                Collections.singleton(InventoryDemoFactory.ASH_BOW_ID),
                Collections.emptyList()
        );

        InventoryEngine engine = engine(saved, character());

        assertTrue(engine.wasProgressReconciled());
        assertEquals(
                InventoryDemoFactory.ASH_BOW_ID,
                engine.getProgress().findEquippedItem(EquipmentSlot.OFF_HAND).orElseThrow()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void knownItemInWrongSavedSlotIsRejected() {
        InventoryProgress saved = InventoryProgress.restore(
                Collections.singletonMap(InventoryDemoFactory.IRON_SWORD_ID, 1),
                Collections.singletonMap(
                        EquipmentSlot.BODY,
                        InventoryDemoFactory.IRON_SWORD_ID
                ),
                Collections.singleton(InventoryDemoFactory.IRON_SWORD_ID),
                Collections.emptyList()
        );
        engine(saved, character());
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateCatalogDefinitionsAreRejected() {
        ItemDefinition item = quest("duplicate", 0);
        customEngine(
                Arrays.asList(item, item),
                InventoryProgress.empty(),
                character(),
                new InventoryLimits(2, 10_000)
        );
    }

    @Test
    public void previousSnapshotsRemainUnchanged() {
        InventoryEngine engine = engine(InventoryProgress.empty(), character());
        InventoryProgress before = engine.getProgress();

        InventoryResult result = engine.addItem(InventoryDemoFactory.IRON_SWORD_ID, 1, SOURCE);

        assertNotSame(before, result.getProgress());
        assertFalse(before.hasItem(InventoryDemoFactory.IRON_SWORD_ID));
        assertTrue(result.getProgress().hasItem(InventoryDemoFactory.IRON_SWORD_ID));
    }

    @Test
    public void twoHandedModifiersAreCountedOnlyOnce() {
        InventoryEngine engine = loadedEngine(character());
        engine.equip(InventoryDemoFactory.ASH_BOW_ID, SOURCE);

        assertEquals(2, engine.getBonuses().getRangedAttackBonus());
        assertEquals(2, engine.getProgress().getEquippedSlotCount());
        assertEquals(1, engine.getProgress().getEquippedItemCount());
    }

    @Test
    public void fullDemoScenarioProducesStableSeventeenEventHistory() {
        CharacterProfile wounded = character().withResources(character().getMaxHealth() - 10, character().getMaxEnergy());
        InventoryEngine engine = loadedEngine(wounded);
        engine.equip(InventoryDemoFactory.IRON_SWORD_ID, SOURCE);
        engine.equip(InventoryDemoFactory.LANTERN_SHIELD_ID, SOURCE);
        engine.equip(InventoryDemoFactory.WARDEN_MAIL_ID, SOURCE);
        engine.equip(InventoryDemoFactory.EMBER_COMPASS_ID, SOURCE);
        engine.equip(InventoryDemoFactory.ASH_BOW_ID, SOURCE);
        engine.consume(InventoryDemoFactory.HEALING_DRAUGHT_ID, SOURCE);

        assertEquals(17, engine.getProgress().getHistory().size());
        for (int index = 0; index < 17; index++) {
            assertEquals(index + 1, engine.getProgress().getHistory().get(index).getSequence());
        }
    }

    private InventoryEngine loadedEngine(CharacterProfile character) {
        InventoryEngine engine = engine(InventoryProgress.empty(), character);
        InventoryDemoFactory.addDemoKit(engine);
        return engine;
    }

    private InventoryEngine engine(InventoryProgress progress, CharacterProfile character) {
        return InventoryDemoFactory.createEngine(progress, character);
    }

    private InventoryEngine customEngine(
            List<ItemDefinition> definitions,
            InventoryProgress progress,
            CharacterProfile character,
            InventoryLimits limits
    ) {
        return new InventoryEngine(definitions, progress, character, limits);
    }

    private ItemDefinition quest(String id, int weight) {
        return ItemDefinition.builder(id, id, ItemCategory.QUEST_ITEM)
                .weightGrams(weight)
                .build();
    }

    private CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Ari")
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
