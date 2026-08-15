package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.LinkedHashSet;
import java.util.Set;

public class ExplorationProgressTest {
    @Test
    public void initialProgressMarksStartingCellAsVisited() {
        ExplorationProgress progress = ExplorationProgress.initial(new WorldPosition(5, 4));

        assertTrue(progress.hasVisited(new WorldPosition(5, 4)));
        assertEquals(1, progress.getVisitedCellKeys().size());
        assertEquals(0, progress.getTraveledHours());
        assertEquals(0, progress.getEventCount());
    }

    @Test
    public void arrivalCreatesImmutableProgressSnapshot() {
        ExplorationProgress initial = ExplorationProgress.initial(new WorldPosition(5, 4));
        ExplorationProgress arrived = initial.arriveAt(
                new WorldPosition(6, 4),
                "lantern-bridge",
                3,
                true
        );

        assertNotSame(initial, arrived);
        assertFalse(initial.hasVisited(new WorldPosition(6, 4)));
        assertTrue(arrived.hasVisited(new WorldPosition(6, 4)));
        assertTrue(arrived.hasDiscoveredLocation("lantern-bridge"));
        assertEquals(3, arrived.getTraveledHours());
        assertEquals(1, arrived.getEventCount());
    }

    @Test
    public void restoredCollectionsAreDefensivelyCopied() {
        Set<String> visited = new LinkedHashSet<>();
        visited.add("1:1");
        Set<String> discovered = new LinkedHashSet<>();
        discovered.add("old-tower");
        ExplorationProgress progress = ExplorationProgress.restore(
                new WorldPosition(1, 1), visited, discovered, 7, 2
        );

        visited.add("2:1");
        discovered.clear();

        assertFalse(progress.hasVisited(new WorldPosition(2, 1)));
        assertTrue(progress.hasDiscoveredLocation("old-tower"));
        assertEquals(7, progress.getTraveledHours());
        assertEquals(2, progress.getEventCount());
    }
}
