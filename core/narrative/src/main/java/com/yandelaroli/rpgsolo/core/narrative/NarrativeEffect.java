package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.QuestProgress;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class NarrativeEffect {
    private static final NarrativeEffect NONE = new Builder().build();

    private final String summary;
    private final LinkedHashSet<String> flagsToAdd;
    private final LinkedHashSet<String> flagsToRemove;
    private final LinkedHashMap<String, QuestProgress> questUpdates;

    private NarrativeEffect(Builder builder) {
        this.summary = builder.summary == null ? "" : builder.summary.trim();
        this.flagsToAdd = new LinkedHashSet<>(builder.flagsToAdd);
        this.flagsToRemove = new LinkedHashSet<>(builder.flagsToRemove);
        this.questUpdates = new LinkedHashMap<>(builder.questUpdates);
        LinkedHashSet<String> overlap = new LinkedHashSet<>(flagsToAdd);
        overlap.retainAll(flagsToRemove);
        if (!overlap.isEmpty()) {
            throw new IllegalArgumentException("Um efeito não pode adicionar e remover a mesma marca.");
        }
    }

    public static NarrativeEffect none() {
        return NONE;
    }

    public String getSummary() { return summary; }
    public Set<String> getFlagsToAdd() { return Collections.unmodifiableSet(flagsToAdd); }
    public Set<String> getFlagsToRemove() { return Collections.unmodifiableSet(flagsToRemove); }
    public Map<String, QuestProgress> getQuestUpdates() { return Collections.unmodifiableMap(questUpdates); }

    public static final class Builder {
        private String summary = "";
        private final LinkedHashSet<String> flagsToAdd = new LinkedHashSet<>();
        private final LinkedHashSet<String> flagsToRemove = new LinkedHashSet<>();
        private final LinkedHashMap<String, QuestProgress> questUpdates = new LinkedHashMap<>();

        public Builder summary(String value) {
            this.summary = NarrativeValidation.requireText(value, "O resumo do efeito não pode estar vazio.");
            return this;
        }

        public Builder addFlag(String flag) {
            flagsToAdd.add(NarrativeValidation.requireIdentifier(flag, "A marca não pode estar vazia."));
            return this;
        }

        public Builder removeFlag(String flag) {
            flagsToRemove.add(NarrativeValidation.requireIdentifier(flag, "A marca não pode estar vazia."));
            return this;
        }

        public Builder updateQuest(String questId, QuestProgress progress) {
            questUpdates.put(
                    NarrativeValidation.requireIdentifier(questId, "A missão precisa de identificador."),
                    Objects.requireNonNull(progress, "O progresso da missão é obrigatório.")
            );
            return this;
        }

        public NarrativeEffect build() {
            return new NarrativeEffect(this);
        }
    }
}
