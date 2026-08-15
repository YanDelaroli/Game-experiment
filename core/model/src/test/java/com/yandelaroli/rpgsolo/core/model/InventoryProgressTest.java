package com.yandelaroli.rpgsolo.core.model;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InventoryProgressTest {
    @Test
    public void emptyProgressHasSafeDefaults() {
        InventoryProgress progress = InventoryProgress.empty();

        assertFalse(progress.isInitialized());
        assertEquals(0, progress.getQuantity("unknown"));
        assertFalse(progress.findEquippedItem(EquipmentSlot.BODY).isPresent());
        assertEquals(1, progress.getNextSequence());
    }

    @Test
    public void restoredProgressExposesCountsAndEquipment() {
        InventoryProgress progress = progress();

        assertTrue(progress.isInitialized());
        assertEquals(2, progress.getDistinctItemCount());
        assertEquals(3, progress.getTotalUnitCount());
        assertEquals(2, progress.getEquippedSlotCount());
        assertEquals(1, progress.getEquippedItemCount());
        assertTrue(progress.isEquipped("bow"));
        assertTrue(progress.hasDiscovered("potion"));
    }

    @Test
    public void constructorDefensivelyCopiesEveryCollection() {
        LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();
        quantities.put("sword", 1);
        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        equipment.put(EquipmentSlot.MAIN_HAND, "sword");
        LinkedHashSet<String> discoveries = new LinkedHashSet<>();
        discoveries.add("sword");
        ArrayList<InventoryEvent> history = new ArrayList<>();
        history.add(event(1));

        InventoryProgress progress = InventoryProgress.restore(
                quantities, equipment, discoveries, history
        );
        quantities.clear();
        equipment.clear();
        discoveries.clear();
        history.clear();

        assertEquals(1, progress.getQuantity("sword"));
        assertTrue(progress.findEquippedItem(EquipmentSlot.MAIN_HAND).isPresent());
        assertTrue(progress.hasDiscovered("sword"));
        assertEquals(1, progress.getHistory().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedQuantitiesCannotBeChanged() {
        progress().getQuantities().put("other", 1);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedEquipmentCannotBeChanged() {
        progress().getEquippedItems().clear();
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedDiscoveriesCannotBeChanged() {
        progress().getDiscoveredItemIds().clear();
    }

    @Test(expected = IllegalArgumentException.class)
    public void zeroQuantityIsRejected() {
        InventoryProgress.restore(
                Collections.singletonMap("item", 0),
                Collections.emptyMap(),
                Collections.singleton("item"),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void equippedItemMustBeOwned() {
        InventoryProgress.restore(
                Collections.emptyMap(),
                Collections.singletonMap(EquipmentSlot.BODY, "mail"),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void ownedItemMustBeDiscovered() {
        InventoryProgress.restore(
                Collections.singletonMap("item", 1),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void historyMustHaveContinuousSequence() {
        InventoryProgress.restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.singletonList(event(2))
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void equipmentEventRequiresSlot() {
        new InventoryEvent(
                1, InventoryEventType.EQUIPPED, "sword", "test", null,
                1, 1, "Espada equipada."
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void itemAddedEventRejectsSlot() {
        new InventoryEvent(
                1, InventoryEventType.ITEM_ADDED, "sword", "test",
                EquipmentSlot.MAIN_HAND, 0, 1, "Espada recebida."
        );
    }

    @Test
    public void eventKeepsAuditMetadata() {
        InventoryEvent event = event(1);

        assertEquals(InventoryEventType.ITEM_ADDED, event.getType());
        assertEquals("demo", event.getSourceId());
        assertEquals(0, event.getQuantityBefore());
        assertEquals(1, event.getQuantityAfter());
        assertFalse(event.getSlot().isPresent());
    }

    private InventoryProgress progress() {
        LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();
        quantities.put("bow", 1);
        quantities.put("potion", 2);
        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        equipment.put(EquipmentSlot.MAIN_HAND, "bow");
        equipment.put(EquipmentSlot.OFF_HAND, "bow");
        return InventoryProgress.restore(
                quantities,
                equipment,
                new LinkedHashSet<>(quantities.keySet()),
                Collections.singletonList(event(1))
        );
    }

    private InventoryEvent event(int sequence) {
        return new InventoryEvent(
                sequence,
                InventoryEventType.ITEM_ADDED,
                "sword",
                "demo",
                null,
                0,
                1,
                "Espada recebida."
        );
    }
}
