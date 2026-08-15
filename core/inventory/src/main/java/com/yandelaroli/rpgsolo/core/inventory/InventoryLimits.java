package com.yandelaroli.rpgsolo.core.inventory;

public final class InventoryLimits {
    private final int maxDistinctItems;
    private final int baseCarryWeightGrams;

    public InventoryLimits(int maxDistinctItems, int baseCarryWeightGrams) {
        if (maxDistinctItems < 1) {
            throw new IllegalArgumentException("O inventário precisa aceitar pelo menos um tipo de item.");
        }
        if (baseCarryWeightGrams < 0) {
            throw new IllegalArgumentException("A capacidade de carga não pode ser negativa.");
        }
        this.maxDistinctItems = maxDistinctItems;
        this.baseCarryWeightGrams = baseCarryWeightGrams;
    }

    public int getMaxDistinctItems() { return maxDistinctItems; }
    public int getBaseCarryWeightGrams() { return baseCarryWeightGrams; }
}
