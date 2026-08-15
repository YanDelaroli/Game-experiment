package com.yandelaroli.rpgsolo.core.model;

public enum FactionMissionStatus {
    LOCKED("Bloqueada"),
    AVAILABLE("Disponível"),
    ACTIVE("Em andamento"),
    COMPLETED("Concluída"),
    FAILED("Fracassou"),
    EXCLUDED("Excluída pela aliança rival");

    private final String displayName;

    FactionMissionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == EXCLUDED;
    }
}
