package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.inventory.InventoryBonuses;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.progression.ProgressionAbility;
import com.yandelaroli.rpgsolo.core.progression.ProgressionBonuses;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.DieType;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.EnumSet;
import java.util.Set;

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
        ProgressionEngine progression = new ProgressionEngine(character);
        return createTraining(
                character,
                equipmentBonuses,
                progression.getBonuses(),
                progression.getUnlockedAbilities(),
                diceRoller
        );
    }

    public static CombatEngine createTraining(
            CharacterProfile character,
            InventoryBonuses equipmentBonuses,
            ProgressionBonuses progressionBonuses,
            Set<ProgressionAbility> unlockedAbilities,
            DiceRoller diceRoller
    ) {
        Objects.requireNonNull(character, "O personagem é obrigatório.");
        Objects.requireNonNull(equipmentBonuses, "Os bônus de equipamento são obrigatórios.");
        Objects.requireNonNull(progressionBonuses, "Os bônus de progressão são obrigatórios.");
        Objects.requireNonNull(unlockedAbilities, "As habilidades liberadas são obrigatórias.");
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
                character.getMaxHealth() + progressionBonuses.getMaxHealthBonus(),
                character.getMaxHealth() + progressionBonuses.getMaxHealthBonus(),
                character.getMaxEnergy() + progressionBonuses.getMaxEnergyBonus(),
                character.getMaxEnergy() + progressionBonuses.getMaxEnergyBonus(),
                Math.max(8, 10 + agilityBonus + equipmentBonuses.getDefenseBonus()
                        + progressionBonuses.getDefenseBonus()),
                strengthBonus + meleeTraining + equipmentBonuses.getMeleeAttackBonus()
                        + progressionBonuses.getMeleeAttackBonus(),
                agilityBonus + rangedTraining + equipmentBonuses.getRangedAttackBonus()
                        + progressionBonuses.getRangedAttackBonus(),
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
                diceRoller,
                mapCombatAbilities(unlockedAbilities)
        );
    }

    private static Set<CombatAbility> mapCombatAbilities(Set<ProgressionAbility> abilities) {
        EnumSet<CombatAbility> combatAbilities = EnumSet.noneOf(CombatAbility.class);
        if (abilities.contains(ProgressionAbility.MELEE_STRIKE)) {
            combatAbilities.add(CombatAbility.MELEE_STRIKE);
        }
        if (abilities.contains(ProgressionAbility.RANGED_SHOT)) {
            combatAbilities.add(CombatAbility.RANGED_SHOT);
        }
        if (abilities.contains(ProgressionAbility.RENDING_BLOW)) {
            combatAbilities.add(CombatAbility.RENDING_BLOW);
        }
        if (abilities.contains(ProgressionAbility.CONCUSSIVE_SHOT)) {
            combatAbilities.add(CombatAbility.CONCUSSIVE_SHOT);
        }
        if (abilities.contains(ProgressionAbility.FIRST_AID)) {
            combatAbilities.add(CombatAbility.FIRST_AID);
        }
        return combatAbilities;
    }
}
