package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class QuestProgressTest {
    @Test
    public void activeQuestHasNoOutcome() {
        QuestProgress progress = QuestProgress.active();

        assertEquals(QuestStatus.ACTIVE, progress.getStatus());
        assertEquals("", progress.getOutcomeId());
        assertFalse(progress.isResolved());
    }

    @Test
    public void completedQuestKeepsChosenOutcome() {
        QuestProgress progress = QuestProgress.completed("peaceful-path");

        assertEquals(QuestStatus.COMPLETED, progress.getStatus());
        assertEquals("peaceful-path", progress.getOutcomeId());
        assertTrue(progress.isResolved());
    }

    @Test(expected = IllegalArgumentException.class)
    public void resolvedQuestRequiresOutcome() {
        QuestProgress.failed(" ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void openQuestRejectsOutcomeDuringRestore() {
        QuestProgress.restore(QuestStatus.ACTIVE, "too-early");
    }
}
