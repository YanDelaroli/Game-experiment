package com.yandelaroli.rpgsolo.core.exploration;

public enum LocationType {
    CITY("Cidade"),
    DUNGEON("Masmorra"),
    RUIN("Ruína"),
    POINT_OF_INTEREST("Ponto de interesse");

    private final String displayName;

    LocationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
