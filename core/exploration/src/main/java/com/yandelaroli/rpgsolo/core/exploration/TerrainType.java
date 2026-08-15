package com.yandelaroli.rpgsolo.core.exploration;

public enum TerrainType {
    ROAD("Estrada", 1, true),
    GRASSLAND("Campina", 2, true),
    FOREST("Floresta", 3, true),
    HILLS("Colinas", 3, true),
    SWAMP("Pântano", 4, true),
    WATER("Água profunda", 0, false);

    private final String displayName;
    private final int travelHours;
    private final boolean traversable;

    TerrainType(String displayName, int travelHours, boolean traversable) {
        this.displayName = displayName;
        this.travelHours = travelHours;
        this.traversable = traversable;
    }

    public String getDisplayName() { return displayName; }
    public int getTravelHours() { return travelHours; }
    public boolean isTraversable() { return traversable; }
}
