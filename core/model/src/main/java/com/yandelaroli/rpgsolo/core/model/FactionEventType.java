package com.yandelaroli.rpgsolo.core.model;

public enum FactionEventType {
    REPUTATION_CHANGED("Reputação"),
    CONFLICT_CHANGED("Conflito"),
    MISSION_CHANGED("Missão exclusiva"),
    POLITICAL_OUTCOME("Consequência política");

    private final String displayName;

    FactionEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
