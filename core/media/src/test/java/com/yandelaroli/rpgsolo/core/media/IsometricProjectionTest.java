package com.yandelaroli.rpgsolo.core.media;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class IsometricProjectionTest {
    @Test
    public void centersRoundTripToEveryLogicalCell() {
        IsometricProjection projection = IsometricProjection.fit(12, 8, 360f, 240f, 20f);

        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 12; column++) {
                IsometricCell selected = projection.cellAt(
                        projection.centerX(column, row),
                        projection.centerY(column, row)
                ).orElseThrow();
                assertEquals(new IsometricCell(column, row), selected);
            }
        }
    }

    @Test
    public void fitKeepsDiamondInsideRequestedBounds() {
        IsometricProjection projection = IsometricProjection.fit(8, 6, 320f, 220f, 12f);
        float halfWidth = projection.getTileWidth() * 0.5f;
        float halfHeight = projection.getTileHeight() * 0.5f;

        assertTrue(projection.centerX(0, 5) - halfWidth >= -0.01f);
        assertTrue(projection.centerX(7, 0) + halfWidth <= 320.01f);
        assertTrue(projection.centerY(0, 0) - halfHeight >= 11.99f);
        assertTrue(projection.centerY(7, 5) + halfHeight <= 220.01f);
    }

    @Test
    public void pointsOutsideMapDoNotSelectPhantomCells() {
        IsometricProjection projection = IsometricProjection.fit(8, 6, 320f, 220f, 12f);

        assertFalse(projection.cellAt(-20f, -20f).isPresent());
        assertFalse(projection.cellAt(340f, 240f).isPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmptyGrid() {
        IsometricProjection.fit(0, 6, 320f, 220f, 12f);
    }
}
