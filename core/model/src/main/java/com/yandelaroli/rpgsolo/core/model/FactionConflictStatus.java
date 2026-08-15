package com.yandelaroli.rpgsolo.core.model;

public enum FactionConflictStatus {
    TENSION("Tensão política"),
    OPEN_CONFLICT("Conflito aberto"),
    TRUCE("Trégua"),
    RESOLVED("Resolvido");

    private final String displayName;

    FactionConflictStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isTerminal() {
        return this == RESOLVED;
    }
}
