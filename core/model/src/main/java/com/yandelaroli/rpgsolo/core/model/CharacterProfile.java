package com.yandelaroli.rpgsolo.core.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class CharacterProfile {
    public static final int MAX_LEVEL = 20;
    public static final int MAX_ATTRIBUTE_VALUE = 10;

    private final String id;
    private final String name;
    private final Appearance appearance;
    private final Origin origin;
    private final EnumMap<Attribute, Integer> baseAttributes;
    private final EnumSet<Skill> trainedSkills;
    private final Talent primaryTalent;
    private final EnumSet<Talent> talents;
    private final EnumSet<Specialization> specializations;
    private final Flaw flaw;
    private final int level;
    private final int experience;
    private final int unspentAttributePoints;
    private final int unspentTalentPoints;
    private final int unspentSkillPoints;
    private final int unspentSpecializationPoints;
    private final int currentHealth;
    private final int currentEnergy;

    private CharacterProfile(
            String id,
            String name,
            Appearance appearance,
            Origin origin,
            Map<Attribute, Integer> baseAttributes,
            Set<Skill> trainedSkills,
            Talent primaryTalent,
            Set<Talent> talents,
            Set<Specialization> specializations,
            Flaw flaw,
            int level,
            int experience,
            int unspentAttributePoints,
            int unspentTalentPoints,
            int unspentSkillPoints,
            int unspentSpecializationPoints,
            int currentHealth,
            int currentEnergy
    ) {
        this.id = requireText(id, "O personagem precisa ter um identificador.");
        this.name = requireText(name, "O personagem precisa ter um nome.");
        this.appearance = Objects.requireNonNull(appearance, "A aparência é obrigatória.");
        this.origin = Objects.requireNonNull(origin, "A origem é obrigatória.");
        this.baseAttributes = copyAttributes(baseAttributes);
        this.trainedSkills = copyEnumSet(trainedSkills, Skill.class, "As habilidades são obrigatórias.");
        this.primaryTalent = Objects.requireNonNull(primaryTalent, "O talento inicial é obrigatório.");
        this.talents = copyEnumSet(talents, Talent.class, "Os talentos são obrigatórios.");
        this.talents.add(primaryTalent);
        this.specializations = copyEnumSet(
                specializations,
                Specialization.class,
                "As especializações são obrigatórias."
        );
        this.flaw = Objects.requireNonNull(flaw, "O defeito é obrigatório.");
        this.level = clamp(level, 1, MAX_LEVEL);
        this.experience = Math.max(0, experience);
        this.unspentAttributePoints = Math.max(0, unspentAttributePoints);
        this.unspentTalentPoints = Math.max(0, unspentTalentPoints);
        this.unspentSkillPoints = Math.max(0, unspentSkillPoints);
        this.unspentSpecializationPoints = Math.max(0, unspentSpecializationPoints);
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
                id, name, appearance, origin, baseAttributes, trainedSkills,
                talent, EnumSet.of(talent), EnumSet.noneOf(Specialization.class), flaw,
                1, 0, 0, 0, 0, 0, 0, 0
        );
        return seed.withResources(seed.getMaxHealth(), seed.getMaxEnergy());
    }

    /** Compatibilidade de domínio para os schemas 1 a 7 e os módulos anteriores. */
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
        return restore(
                id, name, appearance, origin, baseAttributes, trainedSkills,
                talent, EnumSet.of(talent), EnumSet.noneOf(Specialization.class), flaw,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                0, 0, currentHealth, currentEnergy
        );
    }

    public static CharacterProfile restore(
            String id,
            String name,
            Appearance appearance,
            Origin origin,
            Map<Attribute, Integer> baseAttributes,
            Set<Skill> trainedSkills,
            Talent primaryTalent,
            Set<Talent> talents,
            Set<Specialization> specializations,
            Flaw flaw,
            int level,
            int experience,
            int unspentAttributePoints,
            int unspentTalentPoints,
            int unspentSkillPoints,
            int unspentSpecializationPoints,
            int currentHealth,
            int currentEnergy
    ) {
        return new CharacterProfile(
                id, name, appearance, origin, baseAttributes, trainedSkills,
                primaryTalent, talents, specializations, flaw,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                unspentSkillPoints, unspentSpecializationPoints, currentHealth, currentEnergy
        );
    }

    public CharacterProfile gainExperience(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("A experiência recebida não pode ser negativa.");
        }
        if (amount == 0 || level == MAX_LEVEL) return this;

        int adjustedAmount = talents.contains(Talent.QUICK_LEARNER)
                ? (int) Math.min(Integer.MAX_VALUE, ((long) amount * 110L + 99L) / 100L)
                : amount;
        long accumulated = (long) experience + adjustedAmount;
        int nextExperience = accumulated > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) accumulated;
        int nextLevel = level;
        int nextAttributePoints = unspentAttributePoints;
        int nextTalentPoints = unspentTalentPoints;
        int nextSkillPoints = unspentSkillPoints;
        int nextSpecializationPoints = unspentSpecializationPoints;

        while (nextLevel < MAX_LEVEL && nextExperience >= experienceRequiredFor(nextLevel)) {
            nextExperience -= experienceRequiredFor(nextLevel);
            nextLevel++;
            nextAttributePoints++;
            if (nextLevel % 2 == 0) nextSkillPoints++;
            if (nextLevel % 3 == 0) nextTalentPoints++;
            if (nextLevel % 5 == 0) nextSpecializationPoints++;
        }
        if (nextLevel == MAX_LEVEL) nextExperience = 0;

        CharacterProfile advanced = copy(
                baseAttributes, trainedSkills, talents, specializations,
                nextLevel, nextExperience, nextAttributePoints, nextTalentPoints,
                nextSkillPoints, nextSpecializationPoints, currentHealth, currentEnergy
        );
        return nextLevel > level
                ? advanced.withResources(advanced.getMaxHealth(), advanced.getMaxEnergy())
                : advanced;
    }

    public CharacterProfile spendAttributePoint(Attribute attribute) {
        Objects.requireNonNull(attribute, "O atributo é obrigatório.");
        if (unspentAttributePoints < 1) {
            throw new IllegalStateException("Não há pontos de atributo disponíveis.");
        }
        if (getBaseAttribute(attribute) >= MAX_ATTRIBUTE_VALUE) {
            throw new IllegalStateException("O atributo já alcançou o limite " + MAX_ATTRIBUTE_VALUE + ".");
        }
        EnumMap<Attribute, Integer> nextAttributes = new EnumMap<>(baseAttributes);
        nextAttributes.put(attribute, getBaseAttribute(attribute) + 1);
        return copyWithResourceGrowth(
                nextAttributes, trainedSkills, talents, specializations,
                unspentAttributePoints - 1, unspentTalentPoints,
                unspentSkillPoints, unspentSpecializationPoints
        );
    }

    public CharacterProfile spendTalentPoint(Talent talent) {
        Objects.requireNonNull(talent, "O talento é obrigatório.");
        if (talents.contains(talent)) throw new IllegalStateException("Esse talento já foi aprendido.");
        if (unspentTalentPoints < 1) throw new IllegalStateException("Não há pontos de talento disponíveis.");
        EnumSet<Talent> nextTalents = EnumSet.copyOf(talents);
        nextTalents.add(talent);
        return copyWithResourceGrowth(
                baseAttributes, trainedSkills, nextTalents, specializations,
                unspentAttributePoints, unspentTalentPoints - 1,
                unspentSkillPoints, unspentSpecializationPoints
        );
    }

    public CharacterProfile spendSkillPoint(Skill skill) {
        Objects.requireNonNull(skill, "A habilidade é obrigatória.");
        if (trainedSkills.contains(skill)) throw new IllegalStateException("Essa habilidade já é treinada.");
        if (unspentSkillPoints < 1) throw new IllegalStateException("Não há pontos de habilidade disponíveis.");
        EnumSet<Skill> nextSkills = EnumSet.copyOf(trainedSkills);
        nextSkills.add(skill);
        return copy(
                baseAttributes, nextSkills, talents, specializations,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                unspentSkillPoints - 1, unspentSpecializationPoints,
                currentHealth, currentEnergy
        );
    }

    public CharacterProfile spendSpecializationPoint(Specialization specialization) {
        Objects.requireNonNull(specialization, "A especialização é obrigatória.");
        if (specializations.contains(specialization)) {
            throw new IllegalStateException("Essa especialização já foi aprendida.");
        }
        if (unspentSpecializationPoints < 1) {
            throw new IllegalStateException("Não há pontos de especialização disponíveis.");
        }
        EnumSet<Specialization> nextSpecializations = specializations.isEmpty()
                ? EnumSet.noneOf(Specialization.class)
                : EnumSet.copyOf(specializations);
        nextSpecializations.add(specialization);
        return copy(
                baseAttributes, trainedSkills, talents, nextSpecializations,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                unspentSkillPoints, unspentSpecializationPoints - 1,
                currentHealth, currentEnergy
        );
    }

    public CharacterProfile withResources(int health, int energy) {
        return copy(
                baseAttributes, trainedSkills, talents, specializations,
                level, experience, unspentAttributePoints, unspentTalentPoints,
                unspentSkillPoints, unspentSpecializationPoints, health, energy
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

    public int getMaxHealth() { return calculateMaxHealth(); }
    public int getMaxEnergy() { return calculateMaxEnergy(); }
    public int getExperienceForNextLevel() { return level == MAX_LEVEL ? 0 : experienceRequiredFor(level); }

    public String getId() { return id; }
    public String getName() { return name; }
    public Appearance getAppearance() { return appearance; }
    public Origin getOrigin() { return origin; }
    public Map<Attribute, Integer> getBaseAttributes() { return Collections.unmodifiableMap(baseAttributes); }
    public Set<Skill> getTrainedSkills() { return Collections.unmodifiableSet(trainedSkills); }
    public Talent getTalent() { return primaryTalent; }
    public Set<Talent> getTalents() { return Collections.unmodifiableSet(talents); }
    public Set<Specialization> getSpecializations() { return Collections.unmodifiableSet(specializations); }
    public Flaw getFlaw() { return flaw; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getUnspentAttributePoints() { return unspentAttributePoints; }
    public int getUnspentTalentPoints() { return unspentTalentPoints; }
    public int getUnspentSkillPoints() { return unspentSkillPoints; }
    public int getUnspentSpecializationPoints() { return unspentSpecializationPoints; }
    public int getCurrentHealth() { return currentHealth; }
    public int getCurrentEnergy() { return currentEnergy; }

    public static int experienceRequiredFor(int currentLevel) {
        return 100 + Math.max(0, currentLevel - 1) * 50;
    }

    public static int skillPointsEarnedThroughLevel(int level) {
        return clamp(level, 1, MAX_LEVEL) / 2;
    }

    public static int specializationPointsEarnedThroughLevel(int level) {
        return clamp(level, 1, MAX_LEVEL) / 5;
    }

    private CharacterProfile copyWithResourceGrowth(
            Map<Attribute, Integer> nextAttributes,
            Set<Skill> nextSkills,
            Set<Talent> nextTalents,
            Set<Specialization> nextSpecializations,
            int nextAttributePoints,
            int nextTalentPoints,
            int nextSkillPoints,
            int nextSpecializationPoints
    ) {
        int previousMaxHealth = getMaxHealth();
        int previousMaxEnergy = getMaxEnergy();
        CharacterProfile next = copy(
                nextAttributes, nextSkills, nextTalents, nextSpecializations,
                level, experience, nextAttributePoints, nextTalentPoints,
                nextSkillPoints, nextSpecializationPoints, currentHealth, currentEnergy
        );
        return next.withResources(
                currentHealth + Math.max(0, next.getMaxHealth() - previousMaxHealth),
                currentEnergy + Math.max(0, next.getMaxEnergy() - previousMaxEnergy)
        );
    }

    private CharacterProfile copy(
            Map<Attribute, Integer> nextAttributes,
            Set<Skill> nextSkills,
            Set<Talent> nextTalents,
            Set<Specialization> nextSpecializations,
            int nextLevel,
            int nextExperience,
            int nextAttributePoints,
            int nextTalentPoints,
            int nextSkillPoints,
            int nextSpecializationPoints,
            int nextHealth,
            int nextEnergy
    ) {
        return new CharacterProfile(
                id, name, appearance, origin, nextAttributes, nextSkills,
                primaryTalent, nextTalents, nextSpecializations, flaw,
                nextLevel, nextExperience, nextAttributePoints, nextTalentPoints,
                nextSkillPoints, nextSpecializationPoints, nextHealth, nextEnergy
        );
    }

    private int calculateMaxHealth() {
        int talentBonus = 0;
        for (Talent talent : talents) talentBonus += talent.getHealthBonus();
        return Math.max(1, 20 + getEffectiveAttribute(Attribute.VIGOR) * 5
                + talentBonus + flaw.getHealthModifier());
    }

    private int calculateMaxEnergy() {
        int talentBonus = 0;
        for (Talent talent : talents) talentBonus += talent.getEnergyBonus();
        return Math.max(1, 10 + getEffectiveAttribute(Attribute.INTELLECT)
                + getEffectiveAttribute(Attribute.PRESENCE)
                + talentBonus + flaw.getEnergyModifier());
    }

    private static EnumMap<Attribute, Integer> copyAttributes(Map<Attribute, Integer> source) {
        Objects.requireNonNull(source, "Os atributos são obrigatórios.");
        EnumMap<Attribute, Integer> copy = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) {
            int value = source.getOrDefault(attribute, 1);
            if (value < 1 || value > MAX_ATTRIBUTE_VALUE) {
                throw new CharacterValidationException(
                        "Atributo fora do intervalo permitido: " + attribute.getDisplayName()
                );
            }
            copy.put(attribute, value);
        }
        return copy;
    }

    private static <E extends Enum<E>> EnumSet<E> copyEnumSet(
            Set<E> source,
            Class<E> type,
            String message
    ) {
        Objects.requireNonNull(source, message);
        return source.isEmpty() ? EnumSet.noneOf(type) : EnumSet.copyOf(source);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new CharacterValidationException(message);
        return value.trim();
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
