package com.yandelaroli.rpgsolo.core.media;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class IsometricTerrainVisualsTest {
    @Test
    public void sixMaterialsOccupyAnExactThreeByTwoAtlas() {
        IsometricSpriteAtlas.Terrain[] materials = IsometricSpriteAtlas.Terrain.values();
        assertEquals(6, materials.length);
        for (int index = 0; index < materials.length; index++) {
            IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.terrain(materials[index]);
            assertEquals(index % 3, tile.getColumn());
            assertEquals(index / 3, tile.getRow());
            assertEquals(3, tile.getColumns());
            assertEquals(2, tile.getRows());
        }
    }

    @Test
    public void terrainAtlasPartitionsExpectedPixelDimensions() {
        IsometricSpriteAtlas.Tile forest = IsometricSpriteAtlas.terrain(
                IsometricSpriteAtlas.Terrain.FOREST);
        IsometricSpriteAtlas.Tile water = IsometricSpriteAtlas.terrain(
                IsometricSpriteAtlas.Terrain.WATER);
        assertEquals(512, forest.left(768));
        assertEquals(768, forest.right(768));
        assertEquals(256, water.top(512));
        assertEquals(512, water.bottom(512));
    }

    @Test
    public void hillsHaveMoreVolumeThanRoadsAndWater() {
        float hills = IsometricTerrainVisuals.thickness(IsometricSpriteAtlas.Terrain.HILLS);
        float road = IsometricTerrainVisuals.thickness(IsometricSpriteAtlas.Terrain.ROAD);
        float water = IsometricTerrainVisuals.thickness(IsometricSpriteAtlas.Terrain.WATER);
        assertTrue(hills > road);
        assertTrue(road > water);
    }

    @Test
    public void everyTerrainHasVisibleExtrudedSides() {
        for (IsometricSpriteAtlas.Terrain terrain : IsometricSpriteAtlas.Terrain.values()) {
            assertTrue(IsometricTerrainVisuals.thickness(terrain) >= 0.18f);
        }
    }

    @Test
    public void hillsRiseAboveRoadsWhileWaterSinksBelowThem() {
        float hills = IsometricTerrainVisuals.surfaceLift(IsometricSpriteAtlas.Terrain.HILLS);
        float road = IsometricTerrainVisuals.surfaceLift(IsometricSpriteAtlas.Terrain.ROAD);
        float water = IsometricTerrainVisuals.surfaceLift(IsometricSpriteAtlas.Terrain.WATER);
        assertTrue(hills > road);
        assertTrue(water < 0f);
    }

    @Test
    public void treesRemainFullyOpaqueEvenBeforeDiscovery() {
        assertEquals(255, IsometricTerrainVisuals.foliageOpacity(false));
        assertEquals(255, IsometricTerrainVisuals.foliageOpacity(true));
    }

    @Test
    public void explorationFogOnlyDimsTheGround() {
        assertEquals(0, IsometricTerrainVisuals.terrainFogOpacity(true));
        assertTrue(IsometricTerrainVisuals.terrainFogOpacity(false) < 100);
    }

    @Test
    public void textureVariationIsStableAndBounded() {
        assertEquals(IsometricTerrainVisuals.textureVariant(7, 5),
                IsometricTerrainVisuals.textureVariant(7, 5));
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 12; column++) {
                int variant = IsometricTerrainVisuals.textureVariant(column, row);
                assertTrue(variant >= 0 && variant < 4);
            }
        }
    }

    @Test
    public void missingOrInvalidMaterialsAreRejected() {
        assertThrows(NullPointerException.class, () -> IsometricSpriteAtlas.terrain(null));
        assertThrows(NullPointerException.class, () -> IsometricTerrainVisuals.thickness(null));
        assertThrows(NullPointerException.class, () -> IsometricTerrainVisuals.surfaceLift(null));
        assertThrows(IllegalArgumentException.class,
                () -> IsometricTerrainVisuals.textureVariant(-1, 2));
    }
}
