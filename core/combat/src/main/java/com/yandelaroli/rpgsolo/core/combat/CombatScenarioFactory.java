package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.inventory.InventoryBonuses;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.DieType;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CombatScenarioFactory {
    public static final int TRAINING_GRID_WIDTH = 8;
    public static final int TRAINING_GRID_HEIGHT = 6;
    public static final String PLAYER_ID = "player";
    public static final String RAIDER_ID = "raider";
    public static final String MIREFANG_ID = "mirefang";

    private CombatScenarioFactory() {}

    public static CombatEngine createTraining(CharacterProfile character, DiceRoller diceRoller) {
        return createTraining(character, InventoryBonuses.none(), diceRoller);
    }

    public static CombatEngine createTraining(
            CharacterProfile character,
            InventoryBonuses equipmentBonuses,
            DiceRoller diceRoller
    ) {
        Objects.requireNonNull(character, "O personagem é obrigatório.");
        Objects.requireNonNull(equipmentBonuses, "Os bônus de equipamento são obrigatórios.");
        int strengthBonus = RuleEngine.attributeModifierFor(character.getEffectiveAttribute(Attribute.STRENGTH));
        int agilityBonus = RuleEngine.attributeModifierFor(character.getEffectiveAttribute(Attribute.AGILITY));
        int meleeTraining = character.getTrainedSkills().contains(Skill.MELEE) ? RuleEngine.TRAINED_SKILL_BONUS : 0;
        int rangedTraining = character.getTrainedSkills().contains(Skill.RANGED) ? RuleEngine.TRAINED_SKILL_BONUS : 0;

        List<CombatUnit> units = new ArrayList<>();
        units.add(new CombatUnit(
                PLAYER_ID,
                character.getName(),
                CombatTeam.PLAYER,
                new GridPosition(1, 3),
                character.getMaxHealth(),
                character.getMaxHealth(),
                character.getMaxEnergy(),
                character.getMaxEnergy(),
                Math.max(8, 10 + agilityBonus + equipmentBonuses.getDefenseBonus()),
                strengthBonus + meleeTraining + equipmentBonuses.getMeleeAttackBonus(),
                agilityBonus + rangedTraining + equipmentBonuses.getRangedAttackBonus(),
                2,
                1,
                DieType.D6,
                0,
                DieType.D6,
                4,
                null,
                0
        ));
        units.add(new CombatUnit(
                RAIDER_ID,
                "Saqueador da Ponte",
                CombatTeam.ENEMY,
                new GridPosition(6, 1),
                14,
                14,
                0,
                0,
                11,
                2,
                2,
                2,
                1,
                DieType.D6,
                0,
                DieType.D6,
                4,
                CombatStatusType.BLEEDING,
                2
        ));
        units.add(new CombatUnit(
                MIREFANG_ID,
                "Rastejante do Brejo",
                CombatTeam.ENEMY,
                new GridPosition(6, 4),
                12,
                12,
                0,
                0,
                10,
                3,
                0,
                2,
                1,
                DieType.D4,
                0,
                DieType.D4,
                0,
                CombatStatusType.POISONED,
                3
        ));
        return new CombatEngine(
                TRAINING_GRID_WIDTH,
                TRAINING_GRID_HEIGHT,
                units,
                PLAYER_ID,
                diceRoller
        );
    }
}
