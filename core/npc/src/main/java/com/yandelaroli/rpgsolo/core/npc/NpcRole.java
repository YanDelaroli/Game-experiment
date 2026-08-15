package com.yandelaroli.rpgsolo.core.npc;

public enum NpcRole {
    NPC("NPC"),
    COMPANION("Companheiro");

    private final String displayName;

    NpcRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
