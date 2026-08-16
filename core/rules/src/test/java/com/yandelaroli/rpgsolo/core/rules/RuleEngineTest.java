package com.yandelaroli.rpgsolo.core.rules;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.Skill;

import org.junit.Test;

import java.util.EnumSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RuleEngineTest {
    @Test
    public void trainedSkillAttributeEquipmentAndConditionReachThreshold() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MELEE,
                Difficulty.DEMANDING,
                EquipmentQuality.SUITABLE,
                EnumSet.of(ActionCondition.FOCUSED)
        );

        ActionCheckResult result = new RuleEngine(sides -> 9).resolve(request);

        assertEquals(9, result.getNaturalRoll());
        assertEquals(6, result.getTotalModifier());
        assertEquals(15, result.getTotal());
        assertEquals(0, result.getMargin());
        assertEquals(ActionOutcome.SUCCESS, result.getOutcome());
        assertEquals(4, result.getModifiers().size());
    }

    @Test
    public void naturalTwentyIsCriticalSuccessEvenBelowLegendaryTarget() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MEDICINE,
                Difficulty.LEGENDARY,
                EquipmentQuality.IMPROVISED,
                EnumSet.of(ActionCondition.WOUNDED, ActionCondition.EXHAUSTED)
        );

        ActionCheckResult result = new RuleEngine(sides -> 20).resolve(request);

        assertEquals(ActionOutcome.CRITICAL_SUCCESS, result.getOutcome());
        assertTrue(result.getOutcome().isSuccess());
        assertTrue(result.getOutcome().isCritical());
    }

    @Test
    public void naturalOneIsCriticalFailureEvenWhenTotalWouldPass() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MELEE,
                Difficulty.ROUTINE,
                EquipmentQuality.SUPERIOR,
                EnumSet.of(ActionCondition.INSPIRED, ActionCondition.FOCUSED)
        );

        ActionCheckResult result = new RuleEngine(sides -> 1).resolve(request);

        assertTrue(result.getTotal() >= Difficulty.ROUTINE.getTargetNumber());
        assertEquals(ActionOutcome.CRITICAL_FAILURE, result.getOutcome());
        assertFalse(result.getOutcome().isSuccess());
    }

    @Test
    public void totalBelowTargetIsOrdinaryFailure() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.INVESTIGATION,
                Difficulty.EXTREME,
                EquipmentQuality.NEUTRAL,
                EnumSet.noneOf(ActionCondition.class)
        );

        ActionCheckResult result = new RuleEngine(sides -> 10).resolve(request);

        assertEquals(ActionOutcome.FAILURE, result.getOutcome());
        assertTrue(result.getMargin() < 0);
    }

    @Test
    public void untrainedSkillReceivesNoTrainingBonus() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MEDICINE,
                Difficulty.STANDARD,
                EquipmentQuality.NEUTRAL,
                EnumSet.noneOf(ActionCondition.class)
        );

        ActionCheckResult result = new RuleEngine(sides -> 10).resolve(request);

        RuleModifier training = result.getModifiers().get(1);
        assertEquals(ModifierSource.TRAINING, training.getSource());
        assertEquals(0, training.getValue());
    }

    @Test
    public void positiveAndNegativeConditionsStack() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MELEE,
                Difficulty.STANDARD,
                EquipmentQuality.NEUTRAL,
                EnumSet.of(ActionCondition.INSPIRED, ActionCondition.WOUNDED, ActionCondition.EXHAUSTED)
        );

        ActionCheckResult result = new RuleEngine(sides -> 10).resolve(request);

        assertEquals(2, result.getTotalModifier());
        assertEquals(12, result.getTotal());
        assertEquals(ActionOutcome.SUCCESS, result.getOutcome());
    }

    @Test(expected = IllegalStateException.class)
    public void rejectsBrokenDiceSource() {
        new RuleEngine(sides -> sides + 1).rollDie(DieType.D20);
    }

    @Test
    public void originBonusUsesEffectiveAttribute() {
        CharacterProfile character = trainedCharacter();
        assertEquals(4, character.getEffectiveAttribute(Attribute.STRENGTH));
        assertEquals(2, RuleEngine.attributeModifierFor(4));
    }

    @Test
    public void genericOutcomeCanBeReusedByOtherSystems() {
        assertEquals(ActionOutcome.SUCCESS, RuleEngine.determineOutcome(12, 15, 15));
        assertEquals(ActionOutcome.CRITICAL_FAILURE, RuleEngine.determineOutcome(1, 30, 10));
    }

    @Test
    public void persistentEquippedItemBonusJoinsEquipmentModifier() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.MELEE,
                Difficulty.DEMANDING,
                EquipmentQuality.NEUTRAL,
                1,
                EnumSet.noneOf(ActionCondition.class)
        );

        ActionCheckResult result = new RuleEngine(sides -> 10).resolve(request);

        RuleModifier equipment = result.getModifiers().get(2);
        assertEquals(ModifierSource.EQUIPMENT, equipment.getSource());
        assertEquals(1, equipment.getValue());
        assertEquals(5, result.getTotalModifier());
        assertEquals(ActionOutcome.SUCCESS, result.getOutcome());
    }

    @Test
    public void specializationBonusHasItsOwnTransparentModifier() {
        ActionCheckRequest request = new ActionCheckRequest(
                trainedCharacter(),
                Skill.SURVIVAL,
                Difficulty.DEMANDING,
                EquipmentQuality.NEUTRAL,
                1,
                2,
                EnumSet.noneOf(ActionCondition.class)
        );

        ActionCheckResult result = new RuleEngine(sides -> 10).resolve(request);

        assertEquals(4, result.getModifiers().size());
        assertEquals(ModifierSource.PROGRESSION, result.getModifiers().get(3).getSource());
        assertEquals(2, result.getModifiers().get(3).getValue());
        assertEquals(5, result.getTotalModifier());
    }

    private CharacterProfile trainedCharacter() {
        return new CharacterBuilder()
                .setName("Ari")
                .setOrigin(Origin.WARDEN)
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }
}
