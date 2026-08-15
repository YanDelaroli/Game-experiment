package com.yandelaroli.rpgsolo.core.exploration;

import java.util.Objects;

public final class ExplorationTile {
    private final String regionId;
    private final TerrainType terrain;

    public ExplorationTile(String regionId, TerrainType terrain) {
        if (regionId == null || regionId.trim().isEmpty()) {
            throw new IllegalArgumentException("A célula precisa pertencer a uma região.");
        }
        this.regionId = regionId.trim();
        this.terrain = Objects.requireNonNull(terrain, "O terreno é obrigatório.");
    }

    public String getRegionId() { return regionId; }
    public TerrainType getTerrain() { return terrain; }
}
