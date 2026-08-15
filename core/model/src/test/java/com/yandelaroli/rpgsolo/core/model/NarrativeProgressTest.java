package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

import org.junit.Test;

public class NarrativeProgressTest {
    @Test
    public void emptyProgressHasNoStoryOrEnding() {
        NarrativeProgress progress = NarrativeProgress.empty();

        assertFalse(progress.isStarted());
        assertFalse(progress.isComplete());
        assertEquals(QuestStatus.NOT_STARTED, progress.getQuestProgress("unknown").getStatus());
    }

    @Test
    public void restoresFlagsDecisionsQuestAndEnding() {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("bridge", QuestProgress.completed("evidence"));
        NarrativeProgress progress = NarrativeProgress.restore(
                "story",
                "final-scene",
                new LinkedHashSet<>(Arrays.asList("city-safe", "guard-trust")),
                Arrays.asList("inspect", "present-proof"),
                quests,
                "accord"
        );

        assertTrue(progress.isStarted());
        assertTrue(progress.isComplete());
        assertTrue(progress.hasFlag("city-safe"));
        assertEquals(2, progress.getDecisionIds().size());
        assertEquals("evidence", progress.getQuestProgress("bridge").getOutcomeId());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedFlagsRemainImmutable() {
        NarrativeProgress.started("story", "scene").getFlags().add("invalid");
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyStoryCannotContainDecisions() {
        NarrativeProgress.restore(
                "",
                "",
                Collections.emptySet(),
                Collections.singletonList("choice"),
                Collections.emptyMap(),
                ""
        );
    }
}
