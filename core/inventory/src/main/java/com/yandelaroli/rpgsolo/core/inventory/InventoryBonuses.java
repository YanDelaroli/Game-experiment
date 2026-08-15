package com.yandelaroli.rpgsolo.core.inventory;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class InventoryBonuses {
    private final EnumMap<ItemModifierType, Integer> values;

    InventoryBonuses(Map<ItemModifierType, Integer> values) {
        this.values = new EnumMap<>(ItemModifierType.class);
        Objects.requireNonNull(values, "Os bônus de equipamento são obrigatórios.");
        for (Map.Entry<ItemModifierType, Integer> entry : values.entrySet()) {
            ItemModifierType type = Objects.requireNonNull(entry.getKey());
            Integer value = Objects.requireNonNull(entry.getValue());
            if (value != 0) this.values.put(type, value);
        }
    }

    public static InventoryBonuses none() {
        return new InventoryBonuses(Collections.emptyMap());
    }

    public int get(ItemModifierType type) {
        return values.getOrDefault(Objects.requireNonNull(type), 0);
    }

    public int getMeleeAttackBonus() { return get(ItemModifierType.MELEE_ATTACK); }
    public int getRangedAttackBonus() { return get(ItemModifierType.RANGED_ATTACK); }
    public int getDefenseBonus() { return get(ItemModifierType.DEFENSE); }
    public int getActionCheckBonus() { return get(ItemModifierType.ACTION_CHECK); }
    public int getCarryCapacityBonusGrams() { return get(ItemModifierType.CARRY_CAPACITY); }
    public Map<ItemModifierType, Integer> asMap() { return Collections.unmodifiableMap(values); }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof InventoryBonuses
                && values.equals(((InventoryBonuses) other).values);
    }

    @Override
    public int hashCode() { return values.hashCode(); }
}
