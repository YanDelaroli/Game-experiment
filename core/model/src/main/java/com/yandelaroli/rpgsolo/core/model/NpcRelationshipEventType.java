package com.yandelaroli.rpgsolo.core.model;

public enum NpcRelationshipEventType {
    RECRUITED("Recrutamento"),
    INTERACTION("Reação"),
    HELP_OFFERED("Ajuda"),
    LEFT_GROUP("Abandono"),
    BETRAYED_PLAYER("Traição");

    private final String displayName;

    NpcRelationshipEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
