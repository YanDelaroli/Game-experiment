package com.yandelaroli.rpgsolo.core.model;

public enum NpcObjectiveStatus {
    ACTIVE("Em andamento"),
    FULFILLED("Cumprido"),
    FAILED("Fracassou");

    private final String displayName;

    NpcObjectiveStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isResolved() {
        return this == FULFILLED || this == FAILED;
    }
}
