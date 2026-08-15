package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class InventoryProgress {
    private final LinkedHashMap<String, Integer> quantities;
    private final EnumMap<EquipmentSlot, String> equippedItems;
    private final LinkedHashSet<String> discoveredItemIds;
    private final ArrayList<InventoryEvent> history;

    private InventoryProgress(
            Map<String, Integer> quantities,
            Map<EquipmentSlot, String> equippedItems,
            Set<String> discoveredItemIds,
            List<InventoryEvent> history
    ) {
        this.quantities = copyQuantities(quantities);
        this.equippedItems = copyEquipment(equippedItems, this.quantities);
        this.discoveredItemIds = copyDiscoveries(discoveredItemIds, this.quantities);
        this.history = copyHistory(history);
    }

    public static InventoryProgress empty() {
        return new InventoryProgress(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    public static InventoryProgress restore(
            Map<String, Integer> quantities,
            Map<EquipmentSlot, String> equippedItems,
            Set<String> discoveredItemIds,
            List<InventoryEvent> history
    ) {
        return new InventoryProgress(quantities, equippedItems, discoveredItemIds, history);
    }

    public boolean isInitialized() { return !discoveredItemIds.isEmpty(); }
    public int getQuantity(String itemId) { return quantities.getOrDefault(normalize(itemId), 0); }
    public boolean hasItem(String itemId) { return getQuantity(itemId) > 0; }
    public Optional<String> findEquippedItem(EquipmentSlot slot) {
        return Optional.ofNullable(equippedItems.get(Objects.requireNonNull(slot)));
    }
    public boolean isEquipped(String itemId) {
        return equippedItems.containsValue(normalize(itemId));
    }
    public boolean hasDiscovered(String itemId) {
        return discoveredItemIds.contains(normalize(itemId));
    }
    public int getDistinctItemCount() { return quantities.size(); }
    public int getTotalUnitCount() {
        int total = 0;
        for (Integer quantity : quantities.values()) total += quantity;
        return total;
    }
    public int getEquippedSlotCount() { return equippedItems.size(); }
    public int getEquippedItemCount() { return new LinkedHashSet<>(equippedItems.values()).size(); }
    public int getNextSequence() { return history.size() + 1; }
    public Map<String, Integer> getQuantities() { return Collections.unmodifiableMap(quantities); }
    public Map<EquipmentSlot, String> getEquippedItems() {
        return Collections.unmodifiableMap(equippedItems);
    }
    public Set<String> getDiscoveredItemIds() {
        return Collections.unmodifiableSet(discoveredItemIds);
    }
    public List<InventoryEvent> getHistory() { return Collections.unmodifiableList(history); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof InventoryProgress)) return false;
        InventoryProgress that = (InventoryProgress) other;
        return quantities.equals(that.quantities)
                && equippedItems.equals(that.equippedItems)
                && discoveredItemIds.equals(that.discoveredItemIds)
                && history.equals(that.history);
    }

    @Override
    public int hashCode() {
        return Objects.hash(quantities, equippedItems, discoveredItemIds, history);
    }

    private static LinkedHashMap<String, Integer> copyQuantities(Map<String, Integer> source) {
        Objects.requireNonNull(source, "As quantidades do inventário são obrigatórias.");
        LinkedHashMap<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : source.entrySet()) {
            String itemId = requireIdentifier(entry.getKey());
            Integer quantity = Objects.requireNonNull(entry.getValue());
            if (quantity < 1) {
                throw new IllegalArgumentException("Itens armazenados precisam ter quantidade positiva.");
            }
            copy.put(itemId, quantity);
        }
        return copy;
    }

    private static EnumMap<EquipmentSlot, String> copyEquipment(
            Map<EquipmentSlot, String> source,
            Map<String, Integer> quantities
    ) {
        Objects.requireNonNull(source, "Os equipamentos são obrigatórios.");
        EnumMap<EquipmentSlot, String> copy = new EnumMap<>(EquipmentSlot.class);
        for (Map.Entry<EquipmentSlot, String> entry : source.entrySet()) {
            EquipmentSlot slot = Objects.requireNonNull(entry.getKey());
            String itemId = requireIdentifier(entry.getValue());
            if (!quantities.containsKey(itemId)) {
                throw new IllegalArgumentException("Um item equipado precisa existir no inventário.");
            }
            copy.put(slot, itemId);
        }
        return copy;
    }

    private static LinkedHashSet<String> copyDiscoveries(
            Set<String> source,
            Map<String, Integer> quantities
    ) {
        Objects.requireNonNull(source, "As descobertas de itens são obrigatórias.");
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String itemId : source) copy.add(requireIdentifier(itemId));
        if (!copy.containsAll(quantities.keySet())) {
            throw new IllegalArgumentException("Todo item possuído precisa estar registrado como descoberto.");
        }
        return copy;
    }

    private static ArrayList<InventoryEvent> copyHistory(List<InventoryEvent> source) {
        Objects.requireNonNull(source, "O histórico do inventário é obrigatório.");
        ArrayList<InventoryEvent> copy = new ArrayList<>();
        for (int index = 0; index < source.size(); index++) {
            InventoryEvent event = Objects.requireNonNull(source.get(index));
            if (event.getSequence() != index + 1) {
                throw new IllegalArgumentException("O histórico do inventário precisa ter sequência contínua.");
            }
            copy.add(event);
        }
        return copy;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireIdentifier(String value) {
        String result = normalize(value);
        if (result.isEmpty()) throw new IllegalArgumentException("O identificador do item não pode estar vazio.");
        return result;
    }
}
