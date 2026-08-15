package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.QuestProgress;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class NarrativeStory {
    private final String id;
    private final String title;
    private final String firstSceneId;
    private final LinkedHashMap<String, NarrativeScene> scenes;
    private final LinkedHashMap<String, NarrativeEnding> endings;
    private final LinkedHashMap<String, QuestDefinition> quests;
    private final LinkedHashMap<String, NarrativeChoice> choices;

    public NarrativeStory(
            String id,
            String title,
            String firstSceneId,
            Collection<NarrativeScene> scenes,
            Collection<NarrativeEnding> endings,
            Collection<QuestDefinition> quests
    ) {
        this.id = NarrativeValidation.requireIdentifier(id, "A história precisa de identificador.");
        this.title = NarrativeValidation.requireText(title, "A história precisa de título.");
        this.firstSceneId = NarrativeValidation.requireIdentifier(
                firstSceneId,
                "A história precisa de uma cena inicial."
        );
        this.scenes = indexScenes(scenes);
        this.endings = indexEndings(endings);
        this.quests = indexQuests(quests);
        this.choices = new LinkedHashMap<>();
        validateGraph();
    }

    public NarrativeScene requireScene(String sceneId) {
        NarrativeScene scene = scenes.get(sceneId);
        if (scene == null) throw new IllegalArgumentException("Cena narrativa desconhecida: " + sceneId);
        return scene;
    }

    public NarrativeEnding requireEnding(String endingId) {
        NarrativeEnding ending = endings.get(endingId);
        if (ending == null) throw new IllegalArgumentException("Final narrativo desconhecido: " + endingId);
        return ending;
    }

    public QuestDefinition requireQuest(String questId) {
        QuestDefinition quest = quests.get(questId);
        if (quest == null) throw new IllegalArgumentException("Missão narrativa desconhecida: " + questId);
        return quest;
    }

    public Optional<NarrativeChoice> findChoice(String choiceId) {
        return Optional.ofNullable(choices.get(choiceId));
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getFirstSceneId() { return firstSceneId; }
    public List<NarrativeScene> getScenes() { return Collections.unmodifiableList(new ArrayList<>(scenes.values())); }
    public List<NarrativeEnding> getEndings() { return Collections.unmodifiableList(new ArrayList<>(endings.values())); }
    public List<QuestDefinition> getQuests() { return Collections.unmodifiableList(new ArrayList<>(quests.values())); }

    private void validateGraph() {
        if (!scenes.containsKey(firstSceneId)) {
            throw new IllegalArgumentException("A cena inicial não existe na história.");
        }
        if (endings.isEmpty()) {
            throw new IllegalArgumentException("A história precisa definir ao menos um final.");
        }
        Set<String> referencedEndings = new LinkedHashSet<>();
        for (NarrativeScene scene : scenes.values()) {
            validateEffect(scene.getOnEnterEffect());
            if (scene.isEndingScene()) {
                String endingId = scene.getEndingId().orElseThrow();
                requireEnding(endingId);
                referencedEndings.add(endingId);
            }
            for (NarrativeChoice choice : scene.getChoices()) {
                if (choices.put(choice.getId(), choice) != null) {
                    throw new IllegalArgumentException("Escolha duplicada na história: " + choice.getId());
                }
                requireScene(choice.getSuccessSceneId());
                requireScene(choice.getFailureSceneId());
                validateEffect(choice.getSuccessEffect());
                validateEffect(choice.getFailureEffect());
            }
        }
        if (!referencedEndings.containsAll(endings.keySet())) {
            throw new IllegalArgumentException("Todo final precisa estar ligado a uma cena terminal.");
        }
    }

    private void validateEffect(NarrativeEffect effect) {
        for (Map.Entry<String, QuestProgress> update : effect.getQuestUpdates().entrySet()) {
            QuestDefinition quest = requireQuest(update.getKey());
            String outcomeId = update.getValue().getOutcomeId();
            if (!outcomeId.isEmpty() && !quest.getOutcomeLabels().containsKey(outcomeId)) {
                throw new IllegalArgumentException(
                        "Desfecho " + outcomeId + " não pertence à missão " + quest.getId() + "."
                );
            }
        }
    }

    private static LinkedHashMap<String, NarrativeScene> indexScenes(Collection<NarrativeScene> values) {
        Objects.requireNonNull(values, "As cenas são obrigatórias.");
        if (values.isEmpty()) throw new IllegalArgumentException("A história precisa de cenas.");
        LinkedHashMap<String, NarrativeScene> result = new LinkedHashMap<>();
        for (NarrativeScene value : values) {
            NarrativeScene scene = Objects.requireNonNull(value);
            if (result.put(scene.getId(), scene) != null) {
                throw new IllegalArgumentException("Cena duplicada: " + scene.getId());
            }
        }
        return result;
    }

    private static LinkedHashMap<String, NarrativeEnding> indexEndings(Collection<NarrativeEnding> values) {
        Objects.requireNonNull(values, "Os finais são obrigatórios.");
        LinkedHashMap<String, NarrativeEnding> result = new LinkedHashMap<>();
        for (NarrativeEnding value : values) {
            NarrativeEnding ending = Objects.requireNonNull(value);
            if (result.put(ending.getId(), ending) != null) {
                throw new IllegalArgumentException("Final duplicado: " + ending.getId());
            }
        }
        return result;
    }

    private static LinkedHashMap<String, QuestDefinition> indexQuests(Collection<QuestDefinition> values) {
        Objects.requireNonNull(values, "As missões são obrigatórias.");
        LinkedHashMap<String, QuestDefinition> result = new LinkedHashMap<>();
        for (QuestDefinition value : values) {
            QuestDefinition quest = Objects.requireNonNull(value);
            if (result.put(quest.getId(), quest) != null) {
                throw new IllegalArgumentException("Missão duplicada: " + quest.getId());
            }
        }
        return result;
    }
}
