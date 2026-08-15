package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class NarrativeProgress {
    private final String storyId;
    private final String currentSceneId;
    private final LinkedHashSet<String> flags;
    private final ArrayList<String> decisionIds;
    private final LinkedHashMap<String, QuestProgress> quests;
    private final String endingId;

    private NarrativeProgress(
            String storyId,
            String currentSceneId,
            Set<String> flags,
            List<String> decisionIds,
            Map<String, QuestProgress> quests,
            String endingId
    ) {
        this.storyId = optionalIdentifier(storyId);
        this.currentSceneId = optionalIdentifier(currentSceneId);
        this.flags = copyIdentifiers(flags, "As marcas narrativas são obrigatórias.");
        this.decisionIds = copyDecisionIds(decisionIds);
        this.quests = copyQuests(quests);
        this.endingId = optionalIdentifier(endingId);

        if (this.storyId.isEmpty() != this.currentSceneId.isEmpty()) {
            throw new IllegalArgumentException("História e cena precisam iniciar juntas.");
        }
        if (this.storyId.isEmpty()
                && (!this.flags.isEmpty() || !this.decisionIds.isEmpty()
                    || !this.quests.isEmpty() || !this.endingId.isEmpty())) {
            throw new IllegalArgumentException("Um progresso não iniciado não pode conter decisões.");
        }
        if (!this.endingId.isEmpty() && this.currentSceneId.isEmpty()) {
            throw new IllegalArgumentException("Um final precisa estar associado a uma cena.");
        }
    }

    public static NarrativeProgress empty() {
        return new NarrativeProgress(
                "", "", Collections.emptySet(), Collections.emptyList(), Collections.emptyMap(), ""
        );
    }

    public static NarrativeProgress started(String storyId, String firstSceneId) {
        return new NarrativeProgress(
                requireIdentifier(storyId),
                requireIdentifier(firstSceneId),
                Collections.emptySet(),
                Collections.emptyList(),
                Collections.emptyMap(),
                ""
        );
    }

    public static NarrativeProgress restore(
            String storyId,
            String currentSceneId,
            Set<String> flags,
            List<String> decisionIds,
            Map<String, QuestProgress> quests,
            String endingId
    ) {
        return new NarrativeProgress(storyId, currentSceneId, flags, decisionIds, quests, endingId);
    }

    public boolean isStarted() {
        return !storyId.isEmpty();
    }

    public boolean isComplete() {
        return !endingId.isEmpty();
    }

    public boolean hasFlag(String flag) {
        return flag != null && flags.contains(flag.trim());
    }

    public QuestProgress getQuestProgress(String questId) {
        if (questId == null) return QuestProgress.notStarted();
        QuestProgress progress = quests.get(questId.trim());
        return progress == null ? QuestProgress.notStarted() : progress;
    }

    public String getStoryId() { return storyId; }
    public String getCurrentSceneId() { return currentSceneId; }
    public Set<String> getFlags() { return Collections.unmodifiableSet(flags); }
    public List<String> getDecisionIds() { return Collections.unmodifiableList(decisionIds); }
    public Map<String, QuestProgress> getQuests() { return Collections.unmodifiableMap(quests); }
    public String getEndingId() { return endingId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof NarrativeProgress)) return false;
        NarrativeProgress that = (NarrativeProgress) other;
        return storyId.equals(that.storyId)
                && currentSceneId.equals(that.currentSceneId)
                && flags.equals(that.flags)
                && decisionIds.equals(that.decisionIds)
                && quests.equals(that.quests)
                && endingId.equals(that.endingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(storyId, currentSceneId, flags, decisionIds, quests, endingId);
    }

    private static LinkedHashSet<String> copyIdentifiers(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static ArrayList<String> copyDecisionIds(List<String> source) {
        Objects.requireNonNull(source, "O histórico de decisões é obrigatório.");
        ArrayList<String> copy = new ArrayList<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static LinkedHashMap<String, QuestProgress> copyQuests(Map<String, QuestProgress> source) {
        Objects.requireNonNull(source, "O progresso das missões é obrigatório.");
        LinkedHashMap<String, QuestProgress> copy = new LinkedHashMap<>();
        for (Map.Entry<String, QuestProgress> entry : source.entrySet()) {
            copy.put(requireIdentifier(entry.getKey()), Objects.requireNonNull(entry.getValue()));
        }
        return copy;
    }

    private static String optionalIdentifier(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireIdentifier(String value) {
        String result = optionalIdentifier(value);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O identificador narrativo não pode estar vazio.");
        }
        return result;
    }
}
