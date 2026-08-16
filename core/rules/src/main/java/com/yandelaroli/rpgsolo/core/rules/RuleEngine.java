package com.yandelaroli.rpgsolo.core.rules;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Skill;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class RuleEngine {
    public static final int TRAINED_SKILL_BONUS = 2;
    public static final int ATTRIBUTE_BASELINE = 2;

    private final DiceRoller diceRoller;

    public RuleEngine(DiceRoller diceRoller) {
        this.diceRoller = Objects.requireNonNull(diceRoller, "A fonte de dados é obrigatória.");
    }

    public ActionCheckResult resolve(ActionCheckRequest request) {
        Objects.requireNonNull(request, "A tentativa é obrigatória.");
        CharacterProfile character = request.getCharacter();
        Skill skill = request.getSkill();
        Attribute attribute = skill.getGoverningAttribute();
        int effectiveAttribute = character.getEffectiveAttribute(attribute);

        List<RuleModifier> modifiers = new ArrayList<>();
        modifiers.add(new RuleModifier(
                ModifierSource.ATTRIBUTE,
                attribute.getDisplayName() + " " + effectiveAttribute,
                attributeModifierFor(effectiveAttribute)
        ));

        int trainingBonus = character.getTrainedSkills().contains(skill) ? TRAINED_SKILL_BONUS : 0;
        modifiers.add(new RuleModifier(
                ModifierSource.TRAINING,
                trainingBonus == 0 ? skill.getDisplayName() + " sem treino" : skill.getDisplayName() + " treinada",
                trainingBonus
        ));

        EquipmentQuality equipment = request.getEquipmentQuality();
        int equippedItemBonus = request.getEquippedItemBonus();
        modifiers.add(new RuleModifier(
                ModifierSource.EQUIPMENT,
                equipment.getDisplayName()
                        + (equippedItemBonus == 0
                            ? ""
                            : " + itens equipados " + signed(equippedItemBonus)),
                equipment.getModifier() + equippedItemBonus
        ));

        if (request.getProgressionBonus() != 0) {
            modifiers.add(new RuleModifier(
                    ModifierSource.PROGRESSION,
                    "Especializações aprendidas",
                    request.getProgressionBonus()
            ));
        }

        for (ActionCondition condition : request.getConditions()) {
            modifiers.add(new RuleModifier(
                    ModifierSource.CONDITION,
                    condition.getDisplayName(),
                    condition.getModifier()
            ));
        }

        int naturalRoll = rollDie(DieType.D20);
        int totalModifier = 0;
        for (RuleModifier modifier : modifiers) {
            totalModifier += modifier.getValue();
        }
        int total = naturalRoll + totalModifier;
        ActionOutcome outcome = determineOutcome(naturalRoll, total, request.getDifficulty().getTargetNumber());
        return new ActionCheckResult(request, naturalRoll, modifiers, total, outcome);
    }

    public int rollDie(DieType dieType) {
        Objects.requireNonNull(dieType, "O tipo de dado é obrigatório.");
        int result = diceRoller.roll(dieType);
        if (result < 1 || result > dieType.getSides()) {
            throw new IllegalStateException("A fonte de dados retornou um valor fora de d" + dieType.getSides() + ".");
        }
        return result;
    }

    public static int attributeModifierFor(int effectiveAttribute) {
        if (effectiveAttribute < 1) {
            throw new IllegalArgumentException("O atributo efetivo precisa ser positivo.");
        }
        return effectiveAttribute - ATTRIBUTE_BASELINE;
    }

    public static ActionOutcome determineOutcome(int naturalRoll, int total, int targetNumber) {
        if (naturalRoll < 1 || naturalRoll > DieType.D20.getSides()) {
            throw new IllegalArgumentException("A rolagem natural precisa estar entre 1 e 20.");
        }
        if (targetNumber < 1) {
            throw new IllegalArgumentException("O alvo precisa ser positivo.");
        }
        if (naturalRoll == DieType.D20.getSides()) {
            return ActionOutcome.CRITICAL_SUCCESS;
        }
        if (naturalRoll == 1) {
            return ActionOutcome.CRITICAL_FAILURE;
        }
        return total >= targetNumber ? ActionOutcome.SUCCESS : ActionOutcome.FAILURE;
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}
