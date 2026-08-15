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
    private final EnumSet<ActionCondition> conditions;

    public ActionCheckRequest(
            CharacterProfile character,
            Skill skill,
            Difficulty difficulty,
            EquipmentQuality equipmentQuality,
            Set<ActionCondition> conditions
    ) {
        this(character, skill, difficulty, equipmentQuality, 0, conditions);
    }

    public ActionCheckRequest(
            CharacterProfile character,
            Skill skill,
            Difficulty difficulty,
            EquipmentQuality equipmentQuality,
            int equippedItemBonus,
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

    public Set<ActionCondition> getConditions() {
        return Collections.unmodifiableSet(conditions);
    }
}
