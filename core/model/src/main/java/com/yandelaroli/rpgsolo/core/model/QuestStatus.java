package com.yandelaroli.rpgsolo.core.model;

public enum QuestStatus {
    NOT_STARTED("Não iniciada"),
    ACTIVE("Em andamento"),
    COMPLETED("Concluída"),
    FAILED("Falhou");

    private final String displayName;

    QuestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
