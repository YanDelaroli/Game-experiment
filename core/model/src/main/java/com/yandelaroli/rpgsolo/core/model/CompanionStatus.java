package com.yandelaroli.rpgsolo.core.model;

public enum CompanionStatus {
    NPC_ONLY("NPC"),
    AVAILABLE("Disponível para recrutamento"),
    ACTIVE("No grupo"),
    HELPING("Ajudando ativamente"),
    LEFT("Abandonou o grupo"),
    BETRAYED("Traiu o jogador");

    private final String displayName;

    CompanionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isCompanion() {
        return this != NPC_ONLY;
    }

    public boolean isInParty() {
        return this == ACTIVE || this == HELPING;
    }

    public boolean isTerminal() {
        return this == LEFT || this == BETRAYED;
    }
}
