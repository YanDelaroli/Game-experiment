package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class ItemDefinition {
    private final String id;
    private final String name;
    private final String description;
    private final ItemCategory category;
    private final ItemRarity rarity;
    private final int maxStack;
    private final int weightGrams;
    private final EquipmentSlot equipmentSlot;
    private final boolean twoHanded;
    private final List<ItemModifier> modifiers;
    private final ConsumableEffect consumableEffect;

    private ItemDefinition(Builder builder) {
        this.id = requireText(builder.id, "O item precisa ter um identificador.");
        this.name = requireText(builder.name, "O item precisa ter um nome.");
        this.description = requireText(builder.description, "O item precisa ter uma descrição.");
        this.category = Objects.requireNonNull(builder.category, "A categoria do item é obrigatória.");
        this.rarity = Objects.requireNonNull(builder.rarity, "A raridade do item é obrigatória.");
        if (builder.maxStack < 1 || builder.maxStack > 99) {
            throw new IllegalArgumentException("A pilha máxima precisa ficar entre 1 e 99.");
        }
        if (builder.weightGrams < 0 || builder.weightGrams > 100_000) {
            throw new IllegalArgumentException("O peso do item precisa ficar entre 0 e 100 kg.");
        }
        this.maxStack = builder.maxStack;
        this.weightGrams = builder.weightGrams;
        this.equipmentSlot = builder.equipmentSlot;
        this.twoHanded = builder.twoHanded;
        this.modifiers = Collections.unmodifiableList(new ArrayList<>(builder.modifiers));
        this.consumableEffect = builder.consumableEffect;
        validateRules();
    }

    public static Builder builder(String id, String name, ItemCategory category) {
        return new Builder(id, name, category);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ItemCategory getCategory() { return category; }
    public ItemRarity getRarity() { return rarity; }
    public int getMaxStack() { return maxStack; }
    public int getWeightGrams() { return weightGrams; }
    public Optional<EquipmentSlot> getEquipmentSlot() { return Optional.ofNullable(equipmentSlot); }
    public boolean isTwoHanded() { return twoHanded; }
    public boolean isEquippable() { return equipmentSlot != null; }
    public boolean isConsumable() { return consumableEffect != null; }
    public boolean canDiscard() { return category != ItemCategory.QUEST_ITEM; }
    public List<ItemModifier> getModifiers() { return modifiers; }
    public Optional<ConsumableEffect> getConsumableEffect() {
        return Optional.ofNullable(consumableEffect);
    }

    private void validateRules() {
        boolean equipmentCategory = category == ItemCategory.WEAPON
                || category == ItemCategory.ARMOR
                || category == ItemCategory.ARTIFACT;
        if (equipmentSlot != null && !equipmentCategory) {
            throw new IllegalArgumentException("Consumíveis e itens de missão não podem ser equipados.");
        }
        if ((category == ItemCategory.WEAPON || category == ItemCategory.ARMOR)
                && equipmentSlot == null) {
            throw new IllegalArgumentException("Armas e armaduras precisam declarar um slot.");
        }
        if (category == ItemCategory.WEAPON
                && equipmentSlot != EquipmentSlot.MAIN_HAND
                && equipmentSlot != EquipmentSlot.OFF_HAND) {
            throw new IllegalArgumentException("Armas precisam ocupar uma das mãos.");
        }
        if (twoHanded && (category != ItemCategory.WEAPON
                || equipmentSlot != EquipmentSlot.MAIN_HAND)) {
            throw new IllegalArgumentException("Somente uma arma da mão principal pode usar as duas mãos.");
        }
        if (!modifiers.isEmpty() && equipmentSlot == null) {
            throw new IllegalArgumentException("Modificadores permanentes exigem que o item seja equipado.");
        }
        if (category == ItemCategory.CONSUMABLE && consumableEffect == null) {
            throw new IllegalArgumentException("Um consumível precisa declarar seu efeito.");
        }
        if (category != ItemCategory.CONSUMABLE && consumableEffect != null) {
            throw new IllegalArgumentException("Somente consumíveis podem restaurar recursos.");
        }
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }

    public static final class Builder {
        private final String id;
        private final String name;
        private final ItemCategory category;
        private String description = "Descrição ainda não definida.";
        private ItemRarity rarity = ItemRarity.COMMON;
        private int maxStack = 1;
        private int weightGrams;
        private EquipmentSlot equipmentSlot;
        private boolean twoHanded;
        private final ArrayList<ItemModifier> modifiers = new ArrayList<>();
        private ConsumableEffect consumableEffect;

        private Builder(String id, String name, ItemCategory category) {
            this.id = id;
            this.name = name;
            this.category = category;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder rarity(ItemRarity rarity) {
            this.rarity = rarity;
            return this;
        }

        public Builder maxStack(int maxStack) {
            this.maxStack = maxStack;
            return this;
        }

        public Builder weightGrams(int weightGrams) {
            this.weightGrams = weightGrams;
            return this;
        }

        public Builder equipment(EquipmentSlot slot) {
            this.equipmentSlot = slot;
            this.twoHanded = false;
            return this;
        }

        public Builder twoHandedWeapon() {
            this.equipmentSlot = EquipmentSlot.MAIN_HAND;
            this.twoHanded = true;
            return this;
        }

        public Builder modifier(ItemModifierType type, int value) {
            this.modifiers.add(new ItemModifier(type, value));
            return this;
        }

        public Builder restores(int health, int energy) {
            this.consumableEffect = new ConsumableEffect(health, energy);
            return this;
        }

        public ItemDefinition build() { return new ItemDefinition(this); }
    }
}
