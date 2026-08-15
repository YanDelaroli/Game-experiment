package com.yandelaroli.rpgsolo.core.exploration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TravelEventTableTest {
    @Test
    public void lowTriggerSelectsOneBasedEventIndex() {
        TravelEventTable table = ExplorationWorldFactory.createEventTable(new SequenceDiceRoller(1, 2));
        TravelEvent event = table.rollFor(ExplorationWorldFactory.BROKEN_HEIGHTS_ID).get();

        assertEquals("heights-signal", event.getId());
        assertEquals(TravelEventType.DISCOVERY, event.getType());
    }

    @Test
    public void highTriggerProducesNoEvent() {
        TravelEventTable table = ExplorationWorldFactory.createEventTable(sides -> sides);
        assertFalse(table.rollFor(ExplorationWorldFactory.IRON_MIRE_ID).isPresent());
    }

    @Test
    public void unknownRegionProducesNoEvent() {
        TravelEventTable table = ExplorationWorldFactory.createEventTable(sides -> {
            throw new AssertionError("A fonte não deveria ser consultada.");
        });
        assertFalse(table.rollFor("unknown").isPresent());
    }

    @Test(expected = IllegalStateException.class)
    public void invalidDiceSourceIsRejected() {
        ExplorationWorldFactory.createEventTable(sides -> 0)
                .rollFor(ExplorationWorldFactory.AMBER_FIELDS_ID);
    }

    @Test(expected = IllegalArgumentException.class)
    public void eachRegionNeedsAtLeastTwoEvents() {
        TravelEvent only = new TravelEvent(
                "one", "Evento", "Descrição suficiente.", "region", TravelEventType.ENCOUNTER
        );
        Map<String, List<TravelEvent>> events = new LinkedHashMap<>();
        events.put("region", Arrays.asList(only));
        new TravelEventTable(events, sides -> 1);
    }

    private static final class SequenceDiceRoller implements com.yandelaroli.rpgsolo.core.rules.DiceRoller {
        private final int[] values;
        private int index;

        SequenceDiceRoller(int... values) { this.values = values; }

        @Override
        public int roll(int sides) { return values[index++]; }
    }
}
