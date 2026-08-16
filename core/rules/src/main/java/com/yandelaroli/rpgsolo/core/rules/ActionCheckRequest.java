package com.yandelaroli.rpgsolo.core.rules;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class ActionCheckRequest {
    private final CharacterProfile character;
    private final Skill skill;
    private final Difficulty difficulty;
    private final EquipmentQuality equipmentQuality;
    private final int equippedItemBonus;
    private final int progressionBonus;
    private final EnumSet<ActionCondition> conditions;

    public ActionCheckRequest(
            CharacterProfile character,
            Skill skill,
            Difficulty difficulty,
            EquipmentQuality equipmentQuality,
            Set<ActionCondition> conditions
    ) {
        this(character, skill, difficulty, equipmentQuality, 0, 0, conditions);
    }

    public ActionCheckRequest(
            CharacterProfile character,
            Skill skill,
            Difficulty difficulty,
            EquipmentQuality equipmentQuality,
            int equippedItemBonus,
            Set<ActionCondition> conditions
    ) {
        this(character, skill, difficulty, equipmentQuality, equippedItemBonus, 0, conditions);
    }

    public ActionCheckRequest(
            CharacterProfile character,
            Skill skill,
            Difficulty difficulty,
            EquipmentQuality equipmentQuality,
            int equippedItemBonus,
            int progressionBonus,
            Set<ActionCondition> conditions
    ) {
        this.character = Objects.requireNonNull(character, "O personagem é obrigatório.");
        this.skill = Objects.requireNonNull(skill, "A habilidade é obrigatória.");
        this.difficulty = Objects.requireNonNull(difficulty, "A dificuldade é obrigatória.");
        this.equipmentQuality = Objects.requireNonNull(equipmentQuality, "O equipamento é obrigatório.");
        if (equippedItemBonus < -10 || equippedItemBonus > 10) {
            throw new IllegalArgumentException("O bônus dos itens equipados precisa ficar entre -10 e 10.");
        }
        this.equippedItemBonus = equippedItemBonus;
        if (progressionBonus < -10 || progressionBonus > 10) {
            throw new IllegalArgumentException("O bônus de progressão precisa ficar entre -10 e 10.");
        }
        this.progressionBonus = progressionBonus;
        Objects.requireNonNull(conditions, "A lista de condições é obrigatória.");
        this.conditions = conditions.isEmpty()
                ? EnumSet.noneOf(ActionCondition.class)
                : EnumSet.copyOf(conditions);
    }

    public CharacterProfile getCharacter() {
        return character;
    }

    public Skill getSkill() {
        return skill;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public EquipmentQuality getEquipmentQuality() {
        return equipmentQuality;
    }

    public int getEquippedItemBonus() { return equippedItemBonus; }

    public int getProgressionBonus() { return progressionBonus; }

    public Set<ActionCondition> getConditions() {
        return Collections.unmodifiableSet(conditions);
    }
}
