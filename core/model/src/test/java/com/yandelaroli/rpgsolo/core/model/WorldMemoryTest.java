package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class WorldMemoryTest {
    @Test
    public void emptyMemoryReturnsNeutralQueries() {
        WorldMemory memory = WorldMemory.empty();

        assertEquals(0, memory.getFactCount());
        assertEquals(1, memory.getNextSequence());
        assertFalse(memory.findNpcStatus("unknown").isPresent());
        assertFalse(memory.findCityStatus("unknown").isPresent());
        assertEquals(QuestStatus.NOT_STARTED, memory.getQuestProgress("unknown").getStatus());
        assertFalse(memory.isFactionEnemy("unknown"));
        assertFalse(memory.hasBetrayedCharacter("unknown"));
        assertFalse(memory.hasFoundItem("unknown"));
        assertFalse(memory.findImportantDecision("unknown").isPresent());
    }

    @Test
    public void restoreDefensivelyCopiesEveryCollection() {
        LinkedHashMap<String, NpcStatus> npcs = new LinkedHashMap<>();
        npcs.put("iara", NpcStatus.ALIVE);
        LinkedHashSet<String> items = new LinkedHashSet<>();
        items.add("seal");
        LinkedHashMap<String, ImportantDecision> decisions = new LinkedHashMap<>();
        decisions.put("verdict", new ImportantDecision("open", "A ponte foi aberta."));
        ArrayList<WorldMemoryEvent> history = new ArrayList<>();
        history.add(event(1));

        WorldMemory memory = WorldMemory.restore(
                npcs,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptySet(),
                items,
                decisions,
                history
        );
        npcs.clear();
        items.clear();
        decisions.clear();
        history.clear();

        assertEquals(NpcStatus.ALIVE, memory.findNpcStatus("iara").orElseThrow());
        assertTrue(memory.hasFoundItem("seal"));
        assertEquals("open", memory.findImportantDecision("verdict").orElseThrow().getOutcomeId());
        assertEquals(1, memory.getHistory().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedCollectionsCannotBeMutated() {
        WorldMemory.empty().getFoundItemIds().add("forbidden");
    }

    @Test(expected = IllegalArgumentException.class)
    public void restoreRejectsBrokenEventSequence() {
        WorldMemory.restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.singletonList(event(2))
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void importantDecisionRequiresAnOutcome() {
        new ImportantDecision(" ", "Resumo válido");
    }

    private WorldMemoryEvent event(int sequence) {
        return new WorldMemoryEvent(
                sequence,
                WorldMemoryEventType.ITEM_FOUND,
                "seal",
                "",
                "FOUND",
                "test",
                "O selo foi encontrado."
        );
    }
}
