package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckRequest;
import com.yandelaroli.rpgsolo.core.rules.ActionCheckResult;
import com.yandelaroli.rpgsolo.core.rules.EquipmentQuality;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class NarrativeEngine {
    private final NarrativeStory story;
    private final CharacterProfile character;
    private final RuleEngine ruleEngine;
    private NarrativeProgress progress;

    public NarrativeEngine(
            NarrativeStory story,
            CharacterProfile character,
            RuleEngine ruleEngine,
            NarrativeProgress savedProgress
    ) {
        this.story = Objects.requireNonNull(story, "A história é obrigatória.");
        this.character = Objects.requireNonNull(character, "O personagem é obrigatório.");
        this.ruleEngine = Objects.requireNonNull(ruleEngine, "O motor de regras é obrigatório.");
        this.progress = initialize(Objects.requireNonNull(savedProgress, "O progresso é obrigatório."));
    }

    public List<NarrativeChoice> getAvailableChoices() {
        if (progress.isComplete()) return Collections.emptyList();
        ArrayList<NarrativeChoice> available = new ArrayList<>();
        for (NarrativeChoice choice : getCurrentScene().getChoices()) {
            if (choice.isAvailable(character, progress)) available.add(choice);
        }
        return Collections.unmodifiableList(available);
    }

    public NarrativeResult choose(String choiceId) {
        NarrativeScene current = getCurrentScene();
        if (progress.isComplete()) {
            return NarrativeResult.rejected("Esta história já alcançou um final.", progress, current);
        }

        NarrativeChoice selected = null;
        for (NarrativeChoice choice : current.getChoices()) {
            if (choice.getId().equals(choiceId) && choice.isAvailable(character, progress)) {
                selected = choice;
                break;
            }
        }
        if (selected == null) {
            return NarrativeResult.rejected("Esta opção não está disponível no estado atual.", progress, current);
        }

        ActionCheckResult check = null;
        boolean success = true;
        if (selected.requiresCheck()) {
            check = ruleEngine.resolve(new ActionCheckRequest(
                    character,
                    selected.getSkill().orElseThrow(),
                    selected.getDifficulty().orElseThrow(),
                    EquipmentQuality.NEUTRAL,
                    Collections.emptySet()
            ));
            success = check.getOutcome().isSuccess();
        }

        NarrativeEffect effect = success ? selected.getSuccessEffect() : selected.getFailureEffect();
        String nextSceneId = success ? selected.getSuccessSceneId() : selected.getFailureSceneId();
        progress = transition(progress, selected.getId(), nextSceneId, effect);
        NarrativeScene next = getCurrentScene();
        String message = check == null
                ? "Decisão registrada."
                : check.getOutcome().getDisplayName() + " — d20 " + check.getNaturalRoll()
                    + " " + signed(check.getTotalModifier()) + " = " + check.getTotal()
                    + " contra " + check.getRequest().getDifficulty().getTargetNumber() + ".";
        return NarrativeResult.accepted(
                message,
                progress,
                next,
                selected,
                check,
                success,
                effect.getSummary()
        );
    }

    public NarrativeProgress restart() {
        progress = initialize(NarrativeProgress.empty());
        return progress;
    }

    public NarrativeScene getCurrentScene() {
        return story.requireScene(progress.getCurrentSceneId());
    }

    public String getCurrentText() {
        return getCurrentScene().resolveText(progress);
    }

    public NarrativeProgress getProgress() { return progress; }
    public NarrativeStory getStory() { return story; }
    public CharacterProfile getCharacter() { return character; }

    private NarrativeProgress initialize(NarrativeProgress savedProgress) {
        if (!savedProgress.isStarted()) {
            NarrativeProgress started = NarrativeProgress.started(story.getId(), story.getFirstSceneId());
            return enterScene(started, story.requireScene(story.getFirstSceneId()));
        }
        if (!story.getId().equals(savedProgress.getStoryId())) {
            throw new IllegalArgumentException("O progresso pertence a outra história.");
        }
        NarrativeScene scene = story.requireScene(savedProgress.getCurrentSceneId());
        if (scene.isEndingScene() != savedProgress.isComplete()) {
            throw new IllegalArgumentException("O estado final salvo não corresponde à cena atual.");
        }
        if (savedProgress.isComplete()) {
            story.requireEnding(savedProgress.getEndingId());
            if (!scene.getEndingId().orElse("").equals(savedProgress.getEndingId())) {
                throw new IllegalArgumentException("O final salvo não corresponde à cena atual.");
            }
        }
        return savedProgress;
    }

    private NarrativeProgress transition(
            NarrativeProgress source,
            String decisionId,
            String nextSceneId,
            NarrativeEffect effect
    ) {
        LinkedHashSet<String> flags = new LinkedHashSet<>(source.getFlags());
        flags.removeAll(effect.getFlagsToRemove());
        flags.addAll(effect.getFlagsToAdd());
        ArrayList<String> decisions = new ArrayList<>(source.getDecisionIds());
        decisions.add(decisionId);
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>(source.getQuests());
        quests.putAll(effect.getQuestUpdates());
        NarrativeScene nextScene = story.requireScene(nextSceneId);
        String endingId = nextScene.getEndingId().orElse("");
        NarrativeProgress moved = NarrativeProgress.restore(
                story.getId(), nextSceneId, flags, decisions, quests, endingId
        );
        return enterScene(moved, nextScene);
    }

    private NarrativeProgress enterScene(NarrativeProgress source, NarrativeScene scene) {
        NarrativeEffect effect = scene.getOnEnterEffect();
        LinkedHashSet<String> flags = new LinkedHashSet<>(source.getFlags());
        flags.removeAll(effect.getFlagsToRemove());
        flags.addAll(effect.getFlagsToAdd());
        Map<String, QuestProgress> quests = new LinkedHashMap<>(source.getQuests());
        quests.putAll(effect.getQuestUpdates());
        return NarrativeProgress.restore(
                source.getStoryId(),
                source.getCurrentSceneId(),
                flags,
                source.getDecisionIds(),
                quests,
                source.getEndingId()
        );
    }

    private static String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}
