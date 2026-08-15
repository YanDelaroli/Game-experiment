package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class WorldMemoryEvent {
    private final int sequence;
    private final WorldMemoryEventType type;
    private final String subjectId;
    private final String previousValue;
    private final String newValue;
    private final String sourceId;
    private final String summary;

    public WorldMemoryEvent(
            int sequence,
            WorldMemoryEventType type,
            String subjectId,
            String previousValue,
            String newValue,
            String sourceId,
            String summary
    ) {
        if (sequence < 1) {
            throw new IllegalArgumentException("A sequência do acontecimento precisa ser positiva.");
        }
        this.sequence = sequence;
        this.type = Objects.requireNonNull(type, "O tipo do acontecimento é obrigatório.");
        this.subjectId = requireIdentifier(subjectId, "O alvo do acontecimento é obrigatório.");
        this.previousValue = previousValue == null ? "" : previousValue.trim();
        this.newValue = requireIdentifier(newValue, "O novo estado do acontecimento é obrigatório.");
        this.sourceId = requireIdentifier(sourceId, "A origem do acontecimento é obrigatória.");
        this.summary = requireText(summary, "O resumo do acontecimento é obrigatório.");
    }

    public int getSequence() { return sequence; }
    public WorldMemoryEventType getType() { return type; }
    public String getSubjectId() { return subjectId; }
    public String getPreviousValue() { return previousValue; }
    public String getNewValue() { return newValue; }
    public String getSourceId() { return sourceId; }
    public String getSummary() { return summary; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof WorldMemoryEvent)) return false;
        WorldMemoryEvent that = (WorldMemoryEvent) other;
        return sequence == that.sequence
                && type == that.type
                && subjectId.equals(that.subjectId)
                && previousValue.equals(that.previousValue)
                && newValue.equals(that.newValue)
                && sourceId.equals(that.sourceId)
                && summary.equals(that.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequence, type, subjectId, previousValue, newValue, sourceId, summary);
    }

    private static String requireIdentifier(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
