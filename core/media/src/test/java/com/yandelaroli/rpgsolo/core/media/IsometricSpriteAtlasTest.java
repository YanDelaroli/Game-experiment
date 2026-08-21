package com.yandelaroli.rpgsolo.core.media;

import com.yandelaroli.rpgsolo.core.model.Appearance;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public final class IsometricSpriteAtlasTest {
    @Test
    public void allTwelveBodiesAndSkinTonesHaveUniqueTiles() {
        Set<String> seen = new HashSet<>();
        for (Appearance.BodyType body : Appearance.BodyType.values()) {
            for (Appearance.SkinTone skin : Appearance.SkinTone.values()) {
                IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(
                        appearance(body, skin)
                );
                assertTrue(seen.add(tile.getColumn() + ":" + tile.getRow()));
                assertEquals(body.ordinal(), tile.getColumn());
                assertEquals(skin.ordinal(), tile.getRow());
            }
        }
        assertEquals(12, seen.size());
    }

    @Test
    public void balancedBrownHeroUsesSecondColumnAndSecondRow() {
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(
                appearance(Appearance.BodyType.BALANCED, Appearance.SkinTone.BROWN)
        );
        assertEquals(1, tile.getColumn());
        assertEquals(1, tile.getRow());
        assertEquals(256, tile.left(768));
        assertEquals(512, tile.right(768));
        assertEquals(288, tile.top(1152));
        assertEquals(576, tile.bottom(1152));
    }

    @Test
    public void robustLightHeroEndsAtTheAtlasBoundary() {
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(
                appearance(Appearance.BodyType.ROBUST, Appearance.SkinTone.LIGHT)
        );
        assertEquals(512, tile.left(768));
        assertEquals(768, tile.right(768));
        assertEquals(864, tile.top(1152));
        assertEquals(1152, tile.bottom(1152));
    }

    @Test
    public void foliageVariantsOccupyDistinctQuadrants() {
        assertQuadrant(IsometricSpriteAtlas.foliage(IsometricSpriteAtlas.Foliage.OAK), 0, 0);
        assertQuadrant(IsometricSpriteAtlas.foliage(IsometricSpriteAtlas.Foliage.PINE), 1, 0);
        assertQuadrant(IsometricSpriteAtlas.foliage(IsometricSpriteAtlas.Foliage.WILLOW), 0, 1);
        assertQuadrant(IsometricSpriteAtlas.foliage(IsometricSpriteAtlas.Foliage.ROCKS), 1, 1);
    }

    @Test
    public void landmarkVariantsOccupyDistinctQuadrants() {
        assertQuadrant(IsometricSpriteAtlas.landmark(IsometricSpriteAtlas.Landmark.CITY), 0, 0);
        assertQuadrant(IsometricSpriteAtlas.landmark(IsometricSpriteAtlas.Landmark.DUNGEON), 1, 0);
        assertQuadrant(IsometricSpriteAtlas.landmark(IsometricSpriteAtlas.Landmark.RUIN), 0, 1);
        assertQuadrant(IsometricSpriteAtlas.landmark(
                IsometricSpriteAtlas.Landmark.POINT_OF_INTEREST
        ), 1, 1);
    }

    @Test
    public void irregularAtlasStillPartitionsWithoutGaps() {
        IsometricSpriteAtlas.Tile first = IsometricSpriteAtlas.adventurer(
                appearance(Appearance.BodyType.LIGHT, Appearance.SkinTone.DEEP)
        );
        IsometricSpriteAtlas.Tile middle = IsometricSpriteAtlas.adventurer(
                appearance(Appearance.BodyType.BALANCED, Appearance.SkinTone.DEEP)
        );
        IsometricSpriteAtlas.Tile last = IsometricSpriteAtlas.adventurer(
                appearance(Appearance.BodyType.ROBUST, Appearance.SkinTone.DEEP)
        );
        assertEquals(first.right(1000), middle.left(1000));
        assertEquals(middle.right(1000), last.left(1000));
        assertEquals(1000, last.right(1000));
    }

    @Test
    public void atlasSmallerThanGridIsRejected() {
        IsometricSpriteAtlas.Tile tile = IsometricSpriteAtlas.adventurer(
                Appearance.defaultAppearance()
        );
        assertThrows(IllegalArgumentException.class, () -> tile.left(2));
        assertThrows(IllegalArgumentException.class, () -> tile.top(3));
    }

    @Test
    public void missingAppearanceAndVariantsAreRejected() {
        assertThrows(NullPointerException.class, () -> IsometricSpriteAtlas.adventurer(null));
        assertThrows(NullPointerException.class, () -> IsometricSpriteAtlas.foliage(null));
        assertThrows(NullPointerException.class, () -> IsometricSpriteAtlas.landmark(null));
    }

    private static Appearance appearance(Appearance.BodyType body, Appearance.SkinTone skin) {
        return new Appearance(body, skin, Appearance.HairStyle.SHAVED, Appearance.HairColor.BLACK);
    }

    private static void assertQuadrant(IsometricSpriteAtlas.Tile tile, int column, int row) {
        assertEquals(column, tile.getColumn());
        assertEquals(row, tile.getRow());
        assertEquals(2, tile.getColumns());
        assertEquals(2, tile.getRows());
    }
}
