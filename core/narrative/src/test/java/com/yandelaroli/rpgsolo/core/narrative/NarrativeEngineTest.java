package com.yandelaroli.rpgsolo.core.narrative;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.rules.ActionOutcome;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.junit.Test;

public class NarrativeEngineTest {
    @Test
    public void startsFirstActAndActivatesQuest() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(10));

        assertEquals(NarrativeDemoFactory.CLOSED_GATE_SCENE_ID, engine.getCurrentScene().getId());
        assertEquals(1, engine.getCurrentScene().getActNumber());
        assertEquals(
                QuestStatus.ACTIVE,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getStatus()
        );
        assertTrue(engine.getProgress().hasFlag("crisis-started"));
    }

    @Test
    public void hidesSpecialDialogueWithoutTraining() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(10));
        List<String> choices = choiceIds(engine);

        assertTrue(choices.contains(NarrativeDemoFactory.INSPECT_CHOICE_ID));
        assertTrue(choices.contains(NarrativeDemoFactory.HEAR_WITNESS_CHOICE_ID));
        assertFalse(choices.contains(NarrativeDemoFactory.PERSUADE_CHOICE_ID));
        assertFalse(choices.contains(NarrativeDemoFactory.INTIMIDATE_CHOICE_ID));
        assertFalse(choices.contains(NarrativeDemoFactory.DECEIVE_CHOICE_ID));
    }

    @Test
    public void revealsSpecialDialogueForTrainedSkill() {
        NarrativeEngine engine = engine(skills(Skill.INFLUENCE), always(10));

        assertTrue(choiceIds(engine).contains(NarrativeDemoFactory.PERSUADE_CHOICE_ID));
    }

    @Test
    public void criticalInvestigationStoresProofAndDecision() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(20));
        NarrativeResult result = engine.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);

        assertTrue(result.isAccepted());
        assertTrue(result.isSuccessfulPath());
        assertEquals(ActionOutcome.CRITICAL_SUCCESS, result.getActionCheck().orElseThrow().getOutcome());
        assertEquals(NarrativeDemoFactory.COUNCIL_SCENE_ID, engine.getCurrentScene().getId());
        assertTrue(engine.getProgress().hasFlag(NarrativeDemoFactory.PROOF_FLAG));
        assertEquals(
                NarrativeDemoFactory.INSPECT_CHOICE_ID,
                engine.getProgress().getDecisionIds().get(0)
        );
    }

    @Test
    public void failedInvestigationAppliesDifferentConsequence() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(1));
        NarrativeResult result = engine.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);

        assertEquals(ActionOutcome.CRITICAL_FAILURE, result.getActionCheck().orElseThrow().getOutcome());
        assertTrue(engine.getProgress().hasFlag(NarrativeDemoFactory.WARY_FLAG));
        assertFalse(engine.getProgress().hasFlag(NarrativeDemoFactory.PROOF_FLAG));
        assertFalse(choiceIds(engine).contains(NarrativeDemoFactory.PRESENT_PROOF_CHOICE_ID));
    }

    @Test
    public void witnessCreatesASecondRouteToEvidence() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(20));

        assertTrue(engine.choose(NarrativeDemoFactory.HEAR_WITNESS_CHOICE_ID).isAccepted());
        assertEquals(NarrativeDemoFactory.WITNESS_SCENE_ID, engine.getCurrentScene().getId());
        assertTrue(engine.choose(NarrativeDemoFactory.TRACK_CHOICE_ID).isAccepted());
        assertTrue(engine.getProgress().hasFlag(NarrativeDemoFactory.PROOF_FLAG));
    }

    @Test
    public void npcTextReactsToEarlierEvidence() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(20));

        engine.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);

        assertTrue(engine.getCurrentText().contains("molde falsificado"));
    }

    @Test
    public void evidenceSolutionCompletesQuestAndAccordEnding() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(20));

        engine.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);
        NarrativeResult ending = engine.choose(NarrativeDemoFactory.PRESENT_PROOF_CHOICE_ID);

        assertTrue(ending.isAccepted());
        assertTrue(engine.getProgress().isComplete());
        assertEquals(NarrativeDemoFactory.ACCORD_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(
                NarrativeDemoFactory.EVIDENCE_OUTCOME_ID,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getOutcomeId()
        );
    }

    @Test
    public void persuasionIsAnIndependentQuestSolution() {
        NarrativeEngine engine = engine(skills(Skill.INFLUENCE), always(20));

        engine.choose(NarrativeDemoFactory.PERSUADE_CHOICE_ID);
        engine.choose(NarrativeDemoFactory.FORGE_ACCORD_CHOICE_ID);

        assertEquals(NarrativeDemoFactory.ACCORD_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(
                NarrativeDemoFactory.ACCORD_OUTCOME_ID,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getOutcomeId()
        );
    }

    @Test
    public void intimidationReachesIronRuleEnding() {
        NarrativeEngine engine = engine(skills(Skill.INTIMIDATION), always(20));

        engine.choose(NarrativeDemoFactory.INTIMIDATE_CHOICE_ID);
        engine.choose(NarrativeDemoFactory.COMMAND_GATE_CHOICE_ID);

        assertEquals(NarrativeDemoFactory.RULE_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(
                NarrativeDemoFactory.DOMINATION_OUTCOME_ID,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getOutcomeId()
        );
    }

    @Test
    public void deceptionReachesShadowEnding() {
        NarrativeEngine engine = engine(skills(Skill.DECEPTION), always(20));

        engine.choose(NarrativeDemoFactory.DECEIVE_CHOICE_ID);
        engine.choose(NarrativeDemoFactory.KEEP_MASK_CHOICE_ID);

        assertEquals(NarrativeDemoFactory.SHADOW_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(
                NarrativeDemoFactory.DECEPTION_OUTCOME_ID,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getOutcomeId()
        );
    }

    @Test
    public void failedFinalCheckReachesExileAndFailsQuest() {
        NarrativeEngine engine = engine(skills(Skill.INFLUENCE), sequence(20, 1));

        engine.choose(NarrativeDemoFactory.PERSUADE_CHOICE_ID);
        NarrativeResult failed = engine.choose(NarrativeDemoFactory.FORGE_ACCORD_CHOICE_ID);

        assertFalse(failed.isSuccessfulPath());
        assertEquals(NarrativeDemoFactory.EXILE_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(
                QuestStatus.FAILED,
                engine.getProgress().getQuestProgress(NarrativeDemoFactory.QUEST_ID).getStatus()
        );
    }

    @Test
    public void restoredProgressDoesNotLosePriorConsequences() {
        NarrativeEngine first = engine(skills(Skill.SURVIVAL), always(20));
        first.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);

        NarrativeEngine restored = NarrativeDemoFactory.createEngine(
                character(skills(Skill.SURVIVAL)),
                first.getProgress(),
                always(1)
        );

        assertEquals(NarrativeDemoFactory.COUNCIL_SCENE_ID, restored.getCurrentScene().getId());
        assertTrue(restored.getProgress().hasFlag(NarrativeDemoFactory.PROOF_FLAG));
        assertEquals(1, restored.getProgress().getDecisionIds().size());
    }

    @Test
    public void completedStoryRejectsAdditionalChoicesAndCanRestart() {
        NarrativeEngine engine = engine(skills(Skill.SURVIVAL), always(20));
        engine.choose(NarrativeDemoFactory.INSPECT_CHOICE_ID);
        engine.choose(NarrativeDemoFactory.PRESENT_PROOF_CHOICE_ID);

        NarrativeResult rejected = engine.choose(NarrativeDemoFactory.WITHDRAW_CHOICE_ID);
        assertFalse(rejected.isAccepted());
        assertTrue(engine.getAvailableChoices().isEmpty());

        NarrativeProgress restarted = engine.restart();
        assertFalse(restarted.isComplete());
        assertTrue(restarted.getDecisionIds().isEmpty());
        assertEquals(QuestStatus.ACTIVE, restarted.getQuestProgress(NarrativeDemoFactory.QUEST_ID).getStatus());
    }

    private static NarrativeEngine engine(EnumSet<Skill> trainedSkills, DiceRoller diceRoller) {
        return NarrativeDemoFactory.createEngine(character(trainedSkills), NarrativeProgress.empty(), diceRoller);
    }

    private static CharacterProfile character(EnumSet<Skill> trainedSkills) {
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) attributes.put(attribute, 3);
        return CharacterProfile.restore(
                "narrative-hero",
                "Nara",
                Appearance.defaultAppearance(),
                Origin.ARTISAN,
                attributes,
                trainedSkills,
                Talent.RESOURCEFUL,
                Flaw.NAIVE,
                1,
                0,
                0,
                0,
                35,
                16
        );
    }

    private static EnumSet<Skill> skills(Skill... values) {
        return values.length == 0 ? EnumSet.noneOf(Skill.class) : EnumSet.of(values[0], values);
    }

    private static List<String> choiceIds(NarrativeEngine engine) {
        return engine.getAvailableChoices().stream().map(NarrativeChoice::getId).collect(Collectors.toList());
    }

    private static DiceRoller always(int value) {
        return sides -> value;
    }

    private static DiceRoller sequence(int... values) {
        AtomicInteger index = new AtomicInteger();
        return sides -> values[Math.min(index.getAndIncrement(), values.length - 1)];
    }
}
