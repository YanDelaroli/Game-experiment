package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class FactionEvent {
    private final int sequence;
    private final FactionEventType type;
    private final String subjectId;
    private final String sourceId;
    private final String previousValue;
    private final String newValue;
    private final String summary;

    public FactionEvent(
            int sequence,
            FactionEventType type,
            String subjectId,
            String sourceId,
            String previousValue,
            String newValue,
            String summary
    ) {
        if (sequence < 1) {
            throw new IllegalArgumentException("A sequência política precisa ser positiva.");
        }
        this.sequence = sequence;
        this.type = Objects.requireNonNull(type, "O tipo do acontecimento político é obrigatório.");
        this.subjectId = requireText(subjectId, "O alvo do acontecimento político é obrigatório.");
        this.sourceId = requireText(sourceId, "A origem do acontecimento político é obrigatória.");
        this.previousValue = previousValue == null ? "" : previousValue.trim();
        this.newValue = requireText(newValue, "O novo valor político é obrigatório.");
        this.summary = requireText(summary, "O resumo político é obrigatório.");
    }

    public int getSequence() { return sequence; }
    public FactionEventType getType() { return type; }
    public String getSubjectId() { return subjectId; }
    public String getSourceId() { return sourceId; }
    public String getPreviousValue() { return previousValue; }
    public String getNewValue() { return newValue; }
    public String getSummary() { return summary; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FactionEvent)) return false;
        FactionEvent that = (FactionEvent) other;
        return sequence == that.sequence
                && type == that.type
                && subjectId.equals(that.subjectId)
                && sourceId.equals(that.sourceId)
                && previousValue.equals(that.previousValue)
                && newValue.equals(that.newValue)
                && summary.equals(that.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sequence, type, subjectId, sourceId, previousValue, newValue, summary);
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
