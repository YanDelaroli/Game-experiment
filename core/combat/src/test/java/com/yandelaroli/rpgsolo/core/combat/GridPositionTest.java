package com.yandelaroli.rpgsolo.core.combat;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class GridPositionTest {
    @Test
    public void distanceUsesCardinalGridSteps() {
        assertEquals(7, new GridPosition(1, 1).distanceTo(new GridPosition(5, 4)));
    }

    @Test
    public void translationCreatesAnotherValue() {
        GridPosition original = new GridPosition(2, 2);
        GridPosition translated = original.translate(-1, 2);

        assertEquals(new GridPosition(1, 4), translated);
        assertNotEquals(original, translated);
    }
}
