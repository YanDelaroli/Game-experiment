package com.yandelaroli.rpgsolo.core.faction;

import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class FactionAction {
    private final String id;
    private final String label;
    private final String summary;
    private final String exclusiveGroupId;
    private final LinkedHashMap<String, Integer> reputationChanges;
    private final String conflictId;
    private final FactionConflictStatus conflictStatus;

    private FactionAction(Builder builder) {
        this.id = requireText(builder.id, "O identificador da decisão política é obrigatório.");
        this.label = requireText(builder.label, "O texto da decisão política é obrigatório.");
        this.summary = requireText(builder.summary, "O resumo da decisão política é obrigatório.");
        this.exclusiveGroupId = builder.exclusiveGroupId == null ? "" : builder.exclusiveGroupId.trim();
        this.reputationChanges = new LinkedHashMap<>(builder.reputationChanges);
        if (reputationChanges.isEmpty()) {
            throw new IllegalArgumentException("A decisão precisa afetar ao menos uma reputação.");
        }
        this.conflictId = builder.conflictId == null ? "" : builder.conflictId.trim();
        this.conflictStatus = builder.conflictStatus;
        if (conflictId.isEmpty() != (conflictStatus == null)) {
            throw new IllegalArgumentException("Conflito e novo estado precisam ser informados juntos.");
        }
        if (conflictStatus == FactionConflictStatus.RESOLVED) {
            throw new IllegalArgumentException("Decisões comuns não podem resolver um conflito sem vencedor.");
        }
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getSummary() { return summary; }
    public String getExclusiveGroupId() { return exclusiveGroupId; }
    public Map<String, Integer> getReputationChanges() {
        return Collections.unmodifiableMap(reputationChanges);
    }
    public Optional<String> getConflictId() {
        return conflictId.isEmpty() ? Optional.empty() : Optional.of(conflictId);
    }
    public Optional<FactionConflictStatus> getConflictStatus() {
        return Optional.ofNullable(conflictStatus);
    }

    public static final class Builder {
        private final String id;
        private final String label;
        private final String summary;
        private String exclusiveGroupId = "";
        private final LinkedHashMap<String, Integer> reputationChanges = new LinkedHashMap<>();
        private String conflictId = "";
        private FactionConflictStatus conflictStatus;

        public Builder(String id, String label, String summary) {
            this.id = id;
            this.label = label;
            this.summary = summary;
        }

        public Builder exclusiveGroup(String groupId) {
            this.exclusiveGroupId = requireText(groupId, "O grupo exclusivo é obrigatório.");
            return this;
        }

        public Builder reputation(String factionId, int delta) {
            String id = requireText(factionId, "A facção afetada é obrigatória.");
            if (delta == 0) throw new IllegalArgumentException("A mudança de reputação não pode ser zero.");
            reputationChanges.merge(id, delta, Integer::sum);
            if (reputationChanges.get(id) == 0) reputationChanges.remove(id);
            return this;
        }

        public Builder conflict(String conflictId, FactionConflictStatus status) {
            this.conflictId = requireText(conflictId, "O conflito afetado é obrigatório.");
            this.conflictStatus = Objects.requireNonNull(status);
            return this;
        }

        public FactionAction build() { return new FactionAction(this); }
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
