package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class FactionProgressTest {
    @Test
    public void emptyProgressHasNeutralDefaults() {
        FactionProgress progress = FactionProgress.empty();

        assertFalse(progress.isInitialized());
        assertEquals(0, progress.getReputation("unknown"));
        assertEquals(FactionStanding.NEUTRAL, progress.getStanding("unknown"));
        assertFalse(progress.findPoliticalConsequence("unknown").isPresent());
        assertEquals(1, progress.getNextSequence());
    }

    @Test
    public void standingUsesStableReputationBoundaries() {
        assertEquals(FactionStanding.HOSTILE, FactionStanding.fromReputation(-60));
        assertEquals(FactionStanding.DISTRUSTED, FactionStanding.fromReputation(-20));
        assertEquals(FactionStanding.NEUTRAL, FactionStanding.fromReputation(0));
        assertEquals(FactionStanding.RESPECTED, FactionStanding.fromReputation(20));
        assertEquals(FactionStanding.ALLIED, FactionStanding.fromReputation(60));
    }

    @Test
    public void restoredProgressExposesIndependentPoliticalState() {
        FactionProgress progress = progress();

        assertTrue(progress.isInitialized());
        assertEquals(70, progress.getReputation("league"));
        assertEquals(FactionStanding.ALLIED, progress.getStanding("league"));
        assertEquals(FactionMissionStatus.COMPLETED, progress.requireMissionStatus("mission"));
        assertEquals("league", progress.requireConflict("conflict").getDominantFactionId());
        assertEquals("open", progress.findPoliticalConsequence("government").orElseThrow().getOutcomeId());
        assertEquals(1, progress.getCompletedMissionCount());
        assertEquals(1, progress.getPoliticalConsequenceCount());
    }

    @Test
    public void constructorDefensivelyCopiesCollections() {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        reputations.put("league", 20);
        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        missions.put("mission", FactionMissionStatus.ACTIVE);
        LinkedHashMap<String, FactionConflictState> conflicts = new LinkedHashMap<>();
        conflicts.put("conflict", FactionConflictState.initial("conflict", FactionConflictStatus.TENSION));
        LinkedHashSet<String> actions = new LinkedHashSet<>();
        actions.add("choice");
        FactionProgress progress = FactionProgress.restore(
                reputations,
                missions,
                conflicts,
                Collections.emptyMap(),
                actions,
                Collections.emptyList()
        );
        reputations.clear();
        missions.clear();
        conflicts.clear();
        actions.clear();

        assertEquals(20, progress.getReputation("league"));
        assertEquals(FactionMissionStatus.ACTIVE, progress.requireMissionStatus("mission"));
        assertTrue(progress.hasResolvedAction("choice"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedReputationsCannotBeMutated() {
        progress().getReputations().put("other", 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void reputationOutsideRangeIsRejected() {
        FactionProgress.restore(
                Collections.singletonMap("faction", 101),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void conflictKeyMustMatchStoredState() {
        FactionProgress.restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.singletonMap(
                        "wrong",
                        FactionConflictState.initial("conflict", FactionConflictStatus.TENSION)
                ),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void resolvedConflictRequiresDominantFaction() {
        FactionConflictState.restore("conflict", FactionConflictStatus.RESOLVED, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void unresolvedConflictRejectsDominantFaction() {
        FactionConflictState.restore("conflict", FactionConflictStatus.TENSION, "league");
    }

    @Test(expected = IllegalArgumentException.class)
    public void historyRequiresContinuousSequence() {
        ArrayList<FactionEvent> history = new ArrayList<>();
        history.add(event(2));
        FactionProgress.restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                history
        );
    }

    @Test
    public void eventKeepsAuditValues() {
        FactionEvent event = event(1);

        assertEquals(FactionEventType.REPUTATION_CHANGED, event.getType());
        assertEquals("0", event.getPreviousValue());
        assertEquals("30", event.getNewValue());
    }

    private FactionProgress progress() {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        reputations.put("league", 70);
        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        missions.put("mission", FactionMissionStatus.COMPLETED);
        LinkedHashMap<String, FactionConflictState> conflicts = new LinkedHashMap<>();
        conflicts.put(
                "conflict",
                FactionConflictState.restore("conflict", FactionConflictStatus.RESOLVED, "league")
        );
        return FactionProgress.restore(
                reputations,
                missions,
                conflicts,
                Collections.singletonMap("government", new PoliticalConsequence("open", "Rotas livres.")),
                Collections.singleton("choice"),
                Collections.singletonList(event(1))
        );
    }

    private FactionEvent event(int sequence) {
        return new FactionEvent(
                sequence,
                FactionEventType.REPUTATION_CHANGED,
                "league",
                "choice",
                "0",
                "30",
                "A Liga aprovou a decisão."
        );
    }
}
