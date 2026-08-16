package com.yandelaroli.rpgsolo.core.progression;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class SpecializationDefinition {
    private final Specialization specialization;
    private final int requiredLevel;
    private final Attribute requiredAttribute;
    private final int requiredAttributeValue;
    private final Skill requiredSkill;
    private final ProgressionBonuses bonuses;
    private final EnumSet<ProgressionAbility> abilities;

    public SpecializationDefinition(
            Specialization specialization,
            int requiredLevel,
            Attribute requiredAttribute,
            int requiredAttributeValue,
            Skill requiredSkill,
            ProgressionBonuses bonuses,
            Set<ProgressionAbility> abilities
    ) {
        this.specialization = Objects.requireNonNull(specialization, "A especialização é obrigatória.");
        if (requiredLevel < 1 || requiredLevel > 20) {
            throw new IllegalArgumentException("O nível exigido precisa ficar entre 1 e 20.");
        }
        if (requiredAttributeValue < 1 || requiredAttributeValue > 10) {
            throw new IllegalArgumentException("O atributo exigido precisa ficar entre 1 e 10.");
        }
        this.requiredLevel = requiredLevel;
        this.requiredAttribute = Objects.requireNonNull(requiredAttribute, "O atributo exigido é obrigatório.");
        this.requiredAttributeValue = requiredAttributeValue;
        this.requiredSkill = Objects.requireNonNull(requiredSkill, "A habilidade exigida é obrigatória.");
        this.bonuses = Objects.requireNonNull(bonuses, "Os bônus são obrigatórios.");
        Objects.requireNonNull(abilities, "As habilidades liberadas são obrigatórias.");
        this.abilities = abilities.isEmpty()
                ? EnumSet.noneOf(ProgressionAbility.class)
                : EnumSet.copyOf(abilities);
    }

    public Specialization getSpecialization() { return specialization; }
    public int getRequiredLevel() { return requiredLevel; }
    public Attribute getRequiredAttribute() { return requiredAttribute; }
    public int getRequiredAttributeValue() { return requiredAttributeValue; }
    public Skill getRequiredSkill() { return requiredSkill; }
    public ProgressionBonuses getBonuses() { return bonuses; }
    public Set<ProgressionAbility> getAbilities() { return Collections.unmodifiableSet(abilities); }

    public String requirementSummary() {
        return "Nível " + requiredLevel + " • " + requiredAttribute.getDisplayName()
                + " " + requiredAttributeValue + " • " + requiredSkill.getDisplayName() + " treinada";
    }
}
