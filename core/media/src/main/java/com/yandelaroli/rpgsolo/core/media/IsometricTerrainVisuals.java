package com.yandelaroli.rpgsolo.core.media;

import java.util.Objects;

/** Contratos determinísticos de volume, descoberta e legibilidade do mapa 2.5D. */
public final class IsometricTerrainVisuals {
    private IsometricTerrainVisuals() {}

    public static float thickness(IsometricSpriteAtlas.Terrain terrain) {
        Objects.requireNonNull(terrain, "O material do terreno é obrigatório.");
        switch (terrain) {
            case HILLS: return 0.72f;
            case FOREST: return 0.47f;
            case GRASSLAND: return 0.40f;
            case ROAD: return 0.34f;
            case SWAMP: return 0.30f;
            case WATER:
            default: return 0.18f;
        }
    }

    public static float surfaceLift(IsometricSpriteAtlas.Terrain terrain) {
        Objects.requireNonNull(terrain, "O material do terreno é obrigatório.");
        switch (terrain) {
            case HILLS: return 0.21f;
            case FOREST: return 0.11f;
            case GRASSLAND: return 0.08f;
            case ROAD: return 0.05f;
            case SWAMP: return 0.02f;
            case WATER:
            default: return -0.05f;
        }
    }

    public static int foliageOpacity(boolean visited) {
        // Descoberta reduz a luz do chão, nunca a opacidade de árvores reais.
        return 255;
    }

    public static int terrainFogOpacity(boolean visited) {
        return visited ? 0 : 74;
    }

    public static int textureVariant(int column, int row) {
        if (column < 0 || row < 0) {
            throw new IllegalArgumentException("A célula da textura não pode ser negativa.");
        }
        return (column * 17 + row * 31) % 4;
    }
}
