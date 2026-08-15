package com.yandelaroli.rpgsolo.core.model;

public enum CityStatus {
    STANDING("De pé"),
    SAVED("Salva"),
    DESTROYED("Destruída");

    private final String displayName;

    CityStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
