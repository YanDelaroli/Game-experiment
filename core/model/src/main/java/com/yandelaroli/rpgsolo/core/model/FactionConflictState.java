package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class FactionConflictState {
    private final String conflictId;
    private final FactionConflictStatus status;
    private final String dominantFactionId;

    private FactionConflictState(
            String conflictId,
            FactionConflictStatus status,
            String dominantFactionId
    ) {
        this.conflictId = requireIdentifier(conflictId, "O conflito é obrigatório.");
        this.status = Objects.requireNonNull(status, "O estado do conflito é obrigatório.");
        this.dominantFactionId = dominantFactionId == null ? "" : dominantFactionId.trim();
        if (status == FactionConflictStatus.RESOLVED && this.dominantFactionId.isEmpty()) {
            throw new IllegalArgumentException("Um conflito resolvido precisa indicar a facção dominante.");
        }
        if (status != FactionConflictStatus.RESOLVED && !this.dominantFactionId.isEmpty()) {
            throw new IllegalArgumentException("Somente um conflito resolvido pode ter facção dominante.");
        }
    }

    public static FactionConflictState initial(String conflictId, FactionConflictStatus status) {
        if (status == FactionConflictStatus.RESOLVED) {
            throw new IllegalArgumentException("O estado inicial não pode ser resolvido sem vencedor.");
        }
        return new FactionConflictState(conflictId, status, "");
    }

    public static FactionConflictState restore(
            String conflictId,
            FactionConflictStatus status,
            String dominantFactionId
    ) {
        return new FactionConflictState(conflictId, status, dominantFactionId);
    }

    public String getConflictId() { return conflictId; }
    public FactionConflictStatus getStatus() { return status; }
    public String getDominantFactionId() { return dominantFactionId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FactionConflictState)) return false;
        FactionConflictState that = (FactionConflictState) other;
        return conflictId.equals(that.conflictId)
                && status == that.status
                && dominantFactionId.equals(that.dominantFactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(conflictId, status, dominantFactionId);
    }

    private static String requireIdentifier(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
