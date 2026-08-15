package com.yandelaroli.rpgsolo.core.exploration;

public enum TravelEventType {
    DISCOVERY("Descoberta"),
    HAZARD("Perigo"),
    ENCOUNTER("Encontro"),
    OPPORTUNITY("Oportunidade");

    private final String displayName;

    TravelEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
