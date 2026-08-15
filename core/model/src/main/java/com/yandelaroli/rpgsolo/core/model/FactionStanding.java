package com.yandelaroli.rpgsolo.core.model;

public enum FactionStanding {
    HOSTILE("Hostil"),
    DISTRUSTED("Desconfiada"),
    NEUTRAL("Neutra"),
    RESPECTED("Respeitada"),
    ALLIED("Aliada");

    private final String displayName;

    FactionStanding(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static FactionStanding fromReputation(int reputation) {
        if (reputation <= -60) return HOSTILE;
        if (reputation <= -20) return DISTRUSTED;
        if (reputation >= 60) return ALLIED;
        if (reputation >= 20) return RESPECTED;
        return NEUTRAL;
    }
}
