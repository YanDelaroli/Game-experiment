package com.yandelaroli.rpgsolo.core.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CharacterProfile {
    public static final int MAX_LEVEL = 20;

    private final String id;
    private final String name;
    private final Appearance appearance;
    private final Origin origin;
    private final EnumMap<Attribute, Integer> baseAttributes;
    private final EnumSet<Skill> trainedSkills;
    private final Talent talent;
    private final Flaw flaw;
    private final int level;
    private final int experience;
    private final int unspentAttributePoints;
    private final int unspentTalentPoints;
    private final int currentHealth;
    private final int currentEnergy;

    private CharacterProfile(
            String id,
            String name,
            Appearance appearance,
            Origin origin,
            Map<Attribute, Integer> baseAttributes,
            Set<Skill> trainedSkills,
            Talent talent,
            Flaw flaw,
            int level,
            int experience,
            int unspentAttributePoints,
            int unspentTalentPoints,
            int currentHealth,
            int currentEnergy
    ) {
        this.id = requireText(id, "O personagem precisa ter um identificador.");
        this.name = requireText(name, "O personagem precisa ter um nome.");
        this.appearance = Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        this.origin = Objects.requireNonNull(origin, "A origem é obrigatória.");
        this.baseAttributes = copyAttributes(baseAttributes);
        this.trainedSkills = trainedSkills.isEmpty()
                ? EnumSet.noneOf(Skill.class)
                : EnumSet.copyOf(trainedSkills);
        this.talent = Objects.requireNonNull(talent, "O talento é obrigatório.");
        this.flaw = Objects.requireNonNull(flaw, "O defeito é obrigatório.");
        this.level = clamp(level, 1, MAX_LEVEL);
        this.experience = Math.max(0, experience);
        this.unspentAttributePoints = Math.max(0, unspentAttributePoints);
        this.unspentTalentPoints = Math.max(0, unspentTalentPoints);
        this.currentHealth = clamp(currentHealth, 0, calculateMaxHealth());
        this.currentEnergy = clamp(currentEnergy, 0, calculateMaxEnergy());
    }

    static CharacterProfile newCharacter(
            String id,
            String name,
            Appearance appearance,
            Origin origin,
            Map<Attribute, Integer> baseAttributes,
            Set<Skill> trainedSkills,
            Talent talent,
            Flaw flaw
    ) {
        CharacterProfile seed = new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills, talent, flaw,
                1, 0, 0, 0, 0, 0
        );
        return new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills, talent, flaw,
                1, 0, 0, 0, seed.getMaxHealth(), seed.getMaxEnergy()
        );
    }

    public static CharacterProfile restore(
            String id,
            String name,
            Appearance appearance,
            Origin origin,
            Map<Attribute, Integer> baseAttributes,
            Set<Skill> trainedSkills,
            Talent talent,
            Flaw flaw,
            int level,
            int experience,
            int unspentAttributePoints,
            int unspentTalentPoints,
            int currentHealth,
            int currentEnergy
    ) {
        return new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills, talent, flaw,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                currentHealth, currentEnergy
        );
    }

    public CharacterProfile gainExperience(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("A experiência recebida não pode ser negativa.");
        }
        if (amount == 0 || level == MAX_LEVEL) {
            return this;
        }

        int adjustedAmount = talent == Talent.QUICK_LEARNER
                ? (int) Math.min(Integer.MAX_VALUE, ((long) amount * 110L + 99L) / 100L)
                : amount;
        int nextExperience = experience + adjustedAmount;
        int nextLevel = level;
        int nextAttributePoints = unspentAttributePoints;
        int nextTalentPoints = unspentTalentPoints;

        while (nextLevel < MAX_LEVEL && nextExperience >= experienceRequiredFor(nextLevel)) {
            nextExperience -= experienceRequiredFor(nextLevel);
            nextLevel++;
            nextAttributePoints++;
            if (nextLevel % 3 == 0) {
                nextTalentPoints++;
            }
        }

        CharacterProfile advanced = new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills, talent, flaw,
                nextLevel, nextExperience, nextAttributePoints, nextTalentPoints,
                currentHealth, currentEnergy
        );

        if (nextLevel > level) {
            return advanced.withResources(advanced.getMaxHealth(), advanced.getMaxEnergy());
        }
        return advanced;
    }

    public CharacterProfile withResources(int health, int energy) {
        return new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills, talent, flaw,
                level, experience, unspentAttributePoints, unspentTalentPoints, health, energy
        );
    }

    public int getEffectiveAttribute(Attribute attribute) {
        int originBonus = origin.getBonusAttribute() == attribute ? 1 : 0;
        return getBaseAttribute(attribute) + originBonus;
    }

    public int getBaseAttribute(Attribute attribute) {
        Integer value = baseAttributes.get(attribute);
        return value == null ? 1 : value;
    }

    public int getMaxHealth() {
        return calculateMaxHealth();
    }

    public int getMaxEnergy() {
        return calculateMaxEnergy();
    }

    public int getExperienceForNextLevel() {
        return level == MAX_LEVEL ? 0 : experienceRequiredFor(level);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Appearance getAppearance() { return appearance; }
    public Origin getOrigin() { return origin; }
    public Map<Attribute, Integer> getBaseAttributes() { return Collections.unmodifiableMap(baseAttributes); }
    public Set<Skill> getTrainedSkills() { return Collections.unmodifiableSet(trainedSkills); }
    public Talent getTalent() { return talent; }
    public Flaw getFlaw() { return flaw; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getUnspentAttributePoints() { return unspentAttributePoints; }
    public int getUnspentTalentPoints() { return unspentTalentPoints; }
    public int getCurrentHealth() { return currentHealth; }
    public int getCurrentEnergy() { return currentEnergy; }

    public static int experienceRequiredFor(int currentLevel) {
        return 100 + Math.max(0, currentLevel - 1) * 50;
    }

    private int calculateMaxHealth() {
        return Math.max(1, 20 + getEffectiveAttribute(Attribute.VIGOR) * 5
                + talent.getHealthBonus() + flaw.getHealthModifier());
    }

    private int calculateMaxEnergy() {
        return Math.max(1, 10 + getEffectiveAttribute(Attribute.INTELLECT)
                + getEffectiveAttribute(Attribute.PRESENCE)
                + talent.getEnergyBonus() + flaw.getEnergyModifier());
    }

    private static EnumMap<Attribute, Integer> copyAttributes(Map<Attribute, Integer> source) {
        Objects.requireNonNull(source, "Os atributos são obrigatórios.");
        EnumMap<Attribute, Integer> copy = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) {
            int value = source.getOrDefault(attribute, 1);
            if (value < 1 || value > 10) {
                throw new CharacterValidationException("Atributo fora do intervalo permitido: " + attribute.getDisplayName());
            }
            copy.put(attribute, value);
        }
        return copy;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new CharacterValidationException(message);
        }
        return value.trim();
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
