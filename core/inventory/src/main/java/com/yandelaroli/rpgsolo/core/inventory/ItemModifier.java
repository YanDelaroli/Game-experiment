package com.yandelaroli.rpgsolo.core.inventory;

import java.util.Objects;

public final class ItemModifier {
    private final ItemModifierType type;
    private final int value;

    public ItemModifier(ItemModifierType type, int value) {
        this.type = Objects.requireNonNull(type, "O tipo do modificador é obrigatório.");
        if (value == 0) throw new IllegalArgumentException("Um modificador não pode ter valor zero.");
        this.value = value;
    }

    public ItemModifierType getType() { return type; }
    public int getValue() { return value; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ItemModifier)) return false;
        ItemModifier that = (ItemModifier) other;
        return value == that.value && type == that.type;
    }

    @Override
    public int hashCode() { return Objects.hash(type, value); }
}
