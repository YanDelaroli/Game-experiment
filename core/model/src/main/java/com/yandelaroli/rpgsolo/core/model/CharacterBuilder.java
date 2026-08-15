package com.yandelaroli.rpgsolo.core.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CharacterBuilder {
    public static final int STARTING_ATTRIBUTE_VALUE = 1;
    public static final int ATTRIBUTE_POINTS_TO_SPEND = 8;
    public static final int MAX_STARTING_ATTRIBUTE = 5;
    public static final int TRAINED_SKILL_COUNT = 3;

    private String name;
    private Appearance appearance = Appearance.defaultAppearance();
    private Origin origin = Origin.WARDEN;
    private final EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
    private final EnumSet<Skill> skills = EnumSet.noneOf(Skill.class);
    private Talent talent = Talent.TOUGH;
    private Flaw flaw = Flaw.IMPULSIVE;

    public CharacterBuilder() {
        for (Attribute attribute : Attribute.values()) {
            attributes.put(attribute, STARTING_ATTRIBUTE_VALUE);
        }
    }

    public CharacterBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public CharacterBuilder setAppearance(Appearance appearance) {
        this.appearance = appearance;
        return this;
    }

    public CharacterBuilder setOrigin(Origin origin) {
        this.origin = origin;
        return this;
    }

    public CharacterBuilder setAttribute(Attribute attribute, int value) {
        attributes.put(attribute, value);
        return this;
    }

    public CharacterBuilder setAttributes(Map<Attribute, Integer> values) {
        attributes.clear();
        attributes.putAll(values);
        return this;
    }

    public CharacterBuilder setSkills(Set<Skill> selectedSkills) {
        skills.clear();
        skills.addAll(selectedSkills);
        return this;
    }

    public CharacterBuilder setTalent(Talent talent) {
        this.talent = talent;
        return this;
    }

    public CharacterBuilder setFlaw(Flaw flaw) {
        this.flaw = flaw;
        return this;
    }

    public CharacterProfile build() {
        validate();
        return CharacterProfile.newCharacter(
                UUID.randomUUID().toString(), name.trim(), appearance, origin,
                attributes, skills, talent, flaw
        );
    }

    private void validate() {
        if (name == null || name.trim().length() < 2 || name.trim().length() > 24) {
            throw new CharacterValidationException("Use um nome com 2 a 24 caracteres.");
        }
        if (appearance == null || origin == null || talent == null || flaw == null) {
            throw new CharacterValidationException("Preencha todas as escolhas do personagem.");
        }
        int total = 0;
        for (Attribute attribute : Attribute.values()) {
            int value = attributes.getOrDefault(attribute, STARTING_ATTRIBUTE_VALUE);
            if (value < STARTING_ATTRIBUTE_VALUE || value > MAX_STARTING_ATTRIBUTE) {
                throw new CharacterValidationException(
                        attribute.getDisplayName() + " deve ficar entre 1 e " + MAX_STARTING_ATTRIBUTE + "."
                );
            }
            total += value;
        }
        int expectedTotal = Attribute.values().length * STARTING_ATTRIBUTE_VALUE + ATTRIBUTE_POINTS_TO_SPEND;
        if (total != expectedTotal) {
            throw new CharacterValidationException("Distribua todos os " + ATTRIBUTE_POINTS_TO_SPEND + " pontos de atributo.");
        }
        if (skills.size() != TRAINED_SKILL_COUNT) {
            throw new CharacterValidationException("Escolha exatamente " + TRAINED_SKILL_COUNT + " habilidades treinadas.");
        }
    }
}
