package com.yandelaroli.rpgsolo.core.exploration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;

import org.junit.Test;

import java.util.Collections;

public class ExplorationEngineTest {
    @Test
    public void startingLocationIsDiscoveredWhenEngineLoads() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);

        assertTrue(engine.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.STARTING_CITY_ID));
        assertEquals(0, engine.getProgress().getTraveledHours());
    }

    @Test
    public void cardinalMovementRecordsCellAndTerrainHours() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);
        TravelResult result = engine.move(1, 0);

        assertTrue(result.isAccepted());
        assertEquals(new WorldPosition(6, 4), engine.getProgress().getCurrentPosition());
        assertTrue(engine.getProgress().hasVisited(new WorldPosition(6, 4)));
        assertEquals(1, engine.getProgress().getTraveledHours());
    }

    @Test
    public void diagonalMovementIsRejectedWithoutChangingProgress() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);
        ExplorationProgress before = engine.getProgress();

        assertFalse(engine.move(1, 1).isAccepted());
        assertEquals(before, engine.getProgress());
    }

    @Test
    public void movementOutsideMapIsRejected() {
        ExplorationEngine engine = engineAt(new WorldPosition(0, 0), sides -> sides);

        assertFalse(engine.move(-1, 0).isAccepted());
        assertEquals(new WorldPosition(0, 0), engine.getProgress().getCurrentPosition());
    }

    @Test
    public void deepWaterRejectsMovementAndDoesNotRollEvent() {
        CountingDiceRoller dice = new CountingDiceRoller();
        ExplorationEngine engine = engineAt(new WorldPosition(1, 2), dice);

        assertFalse(engine.move(0, 1).isAccepted());
        assertEquals(0, dice.calls);
        assertEquals(new WorldPosition(1, 2), engine.getProgress().getCurrentPosition());
    }

    @Test
    public void arrivingAtPointOfInterestDiscoversItOnce() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);
        engine.move(1, 0);
        TravelResult discovery = engine.move(1, 0);

        assertTrue(discovery.isAccepted());
        assertTrue(discovery.isNewlyDiscoveredLocation());
        assertEquals(ExplorationWorldFactory.LANTERN_BRIDGE_ID, discovery.getLocation().get().getId());
        assertTrue(engine.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.LANTERN_BRIDGE_ID));

        engine.move(-1, 0);
        TravelResult returnTrip = engine.move(1, 0);
        assertFalse(returnTrip.isNewlyDiscoveredLocation());
    }

    @Test
    public void travelEventIsRecordedInResultAndProgress() {
        ExplorationEngine engine = engineAt(
                ExplorationWorldFactory.STARTING_POSITION,
                new SequenceDiceRoller(1, 2)
        );
        TravelResult result = engine.move(1, 0);

        assertTrue(result.getEvent().isPresent());
        assertEquals("heights-signal", result.getEvent().get().getId());
        assertEquals(1, engine.getProgress().getEventCount());
    }

    @Test
    public void highRollProducesOrdinaryTravel() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);
        TravelResult result = engine.move(1, 0);

        assertFalse(result.getEvent().isPresent());
        assertEquals(0, engine.getProgress().getEventCount());
    }

    @Test
    public void restoredProgressKeepsCountersAndDiscoveries() {
        ExplorationProgress restored = ExplorationProgress.restore(
                new WorldPosition(6, 4),
                Collections.singleton("6:4"),
                Collections.singleton(ExplorationWorldFactory.STARTING_CITY_ID),
                9,
                3
        );
        ExplorationEngine engine = ExplorationWorldFactory.createEngine(restored, sides -> sides);
        engine.move(1, 0);

        assertEquals(10, engine.getProgress().getTraveledHours());
        assertEquals(3, engine.getProgress().getEventCount());
        assertTrue(engine.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.STARTING_CITY_ID));
        assertTrue(engine.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.LANTERN_BRIDGE_ID));
    }

    @Test
    public void logRetainsOnlyRecentEntries() {
        ExplorationEngine engine = engineAt(ExplorationWorldFactory.STARTING_POSITION, sides -> sides);
        for (int index = 0; index < 20; index++) {
            engine.move(index % 2 == 0 ? 1 : -1, 0);
        }

        assertTrue(engine.getLog().size() <= 16);
    }

    @Test(expected = IllegalArgumentException.class)
    public void savedPositionOutsideMapIsRejected() {
        engineAt(new WorldPosition(99, 99), sides -> sides);
    }

    private ExplorationEngine engineAt(WorldPosition position, DiceRoller diceRoller) {
        return ExplorationWorldFactory.createEngine(ExplorationProgress.initial(position), diceRoller);
    }

    private static final class SequenceDiceRoller implements DiceRoller {
        private final int[] values;
        private int index;

        SequenceDiceRoller(int... values) { this.values = values; }

        @Override
        public int roll(int sides) { return values[index++]; }
    }

    private static final class CountingDiceRoller implements DiceRoller {
        int calls;

        @Override
        public int roll(int sides) {
            calls++;
            return sides;
        }
    }
}
