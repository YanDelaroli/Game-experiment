package com.yandelaroli.rpgsolo.core.npc;

import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class NpcInteraction {
    private final String id;
    private final String label;
    private final String summary;
    private final EnumSet<BehaviorTag> behaviors;
    private final String objectiveId;
    private final NpcObjectiveStatus objectiveStatus;

    private NpcInteraction(Builder builder) {
        this.id = requireText(builder.id, "O identificador da interação é obrigatório.");
        this.label = requireText(builder.label, "O texto da interação é obrigatório.");
        this.summary = requireText(builder.summary, "O resumo da interação é obrigatório.");
        this.behaviors = builder.behaviors.isEmpty()
                ? EnumSet.noneOf(BehaviorTag.class)
                : EnumSet.copyOf(builder.behaviors);
        if (this.behaviors.isEmpty()) {
            throw new IllegalArgumentException("A interação precisa representar ao menos um comportamento.");
        }
        this.objectiveId = builder.objectiveId == null ? "" : builder.objectiveId.trim();
        this.objectiveStatus = builder.objectiveStatus;
        if (this.objectiveId.isEmpty() != (this.objectiveStatus == null)) {
            throw new IllegalArgumentException("Objetivo e novo estado precisam ser informados juntos.");
        }
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getSummary() { return summary; }
    public Set<BehaviorTag> getBehaviors() { return Collections.unmodifiableSet(behaviors); }
    public Optional<String> getObjectiveId() {
        return objectiveId.isEmpty() ? Optional.empty() : Optional.of(objectiveId);
    }
    public Optional<NpcObjectiveStatus> getObjectiveStatus() {
        return Optional.ofNullable(objectiveStatus);
    }

    public static final class Builder {
        private final String id;
        private final String label;
        private final String summary;
        private final EnumSet<BehaviorTag> behaviors = EnumSet.noneOf(BehaviorTag.class);
        private String objectiveId = "";
        private NpcObjectiveStatus objectiveStatus;

        public Builder(String id, String label, String summary) {
            this.id = id;
            this.label = label;
            this.summary = summary;
        }

        public Builder behavior(BehaviorTag behavior) {
            behaviors.add(Objects.requireNonNull(behavior));
            return this;
        }

        public Builder affectsObjective(String objectiveId, NpcObjectiveStatus status) {
            this.objectiveId = objectiveId;
            this.objectiveStatus = Objects.requireNonNull(status);
            return this;
        }

        public NpcInteraction build() {
            return new NpcInteraction(this);
        }
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
