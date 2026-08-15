package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class PoliticalConsequence {
    private final String outcomeId;
    private final String summary;

    public PoliticalConsequence(String outcomeId, String summary) {
        this.outcomeId = requireText(outcomeId, "O desfecho político é obrigatório.");
        this.summary = requireText(summary, "O resumo da consequência política é obrigatório.");
    }

    public String getOutcomeId() { return outcomeId; }
    public String getSummary() { return summary; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof PoliticalConsequence)) return false;
        PoliticalConsequence that = (PoliticalConsequence) other;
        return outcomeId.equals(that.outcomeId) && summary.equals(that.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(outcomeId, summary);
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
