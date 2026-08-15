package com.yandelaroli.rpgsolo.core.model;

public enum NpcStatus {
    ALIVE("Vivo"),
    DEAD("Morto");

    private final String displayName;

    NpcStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
