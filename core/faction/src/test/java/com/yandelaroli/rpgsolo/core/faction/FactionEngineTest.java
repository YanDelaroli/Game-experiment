package com.yandelaroli.rpgsolo.core.faction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionEventType;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.FactionStanding;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class FactionEngineTest {
    @Test
    public void emptyProgressIsReconciledWithAllDefinitions() {
        FactionEngine engine = engine();

        assertTrue(engine.wasProgressReconciled());
        assertEquals(3, engine.getProgress().getKnownFactionCount());
        assertEquals(0, engine.getProgress().getReputation(FactionDemoFactory.CONCORD_ID));
        assertEquals(FactionMissionStatus.LOCKED, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.LEAGUE_MISSION_ID
        ));
        assertEquals(FactionConflictStatus.TENSION, engine.getProgress().requireConflict(
                FactionDemoFactory.CONFLICT_ID
        ).getStatus());
    }

    @Test
    public void endorsementChangesIndependentReputationsAndEscalatesConflict() {
        FactionEngine engine = engine();

        FactionResult result = engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        assertTrue(result.isAccepted());
        assertTrue(result.isChanged());
        assertEquals(30, engine.getProgress().getReputation(FactionDemoFactory.LEAGUE_ID));
        assertEquals(-15, engine.getProgress().getReputation(FactionDemoFactory.CONCORD_ID));
        assertEquals(-15, engine.getProgress().getReputation(FactionDemoFactory.CIRCLE_ID));
        assertEquals(FactionConflictStatus.OPEN_CONFLICT, engine.getProgress().requireConflict(
                FactionDemoFactory.CONFLICT_ID
        ).getStatus());
        assertEquals(FactionMissionStatus.AVAILABLE, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.LEAGUE_MISSION_ID
        ));
        assertEquals(5, result.getEvents().size());
    }

    @Test
    public void repeatedEndorsementIsIdempotent() {
        FactionEngine engine = engine();
        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        FactionResult replay = engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(5, engine.getProgress().getHistory().size());
    }

    @Test
    public void rivalEndorsementIsRejectedAfterExclusiveChoice() {
        FactionEngine engine = engine();
        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        FactionResult rival = engine.resolveAction(FactionDemoFactory.SUPPORT_CONCORD_ID);

        assertFalse(rival.isAccepted());
        assertEquals(30, engine.getProgress().getReputation(FactionDemoFactory.LEAGUE_ID));
        assertEquals(5, engine.getProgress().getHistory().size());
    }

    @Test
    public void lockedMissionCannotBeAccepted() {
        FactionResult result = engine().acceptMission(FactionDemoFactory.LEAGUE_MISSION_ID);

        assertFalse(result.isAccepted());
        assertEquals(FactionMissionStatus.LOCKED, result.getProgress().requireMissionStatus(
                FactionDemoFactory.LEAGUE_MISSION_ID
        ));
    }

    @Test
    public void acceptingMissionExcludesEveryRivalMission() {
        FactionEngine engine = engine();
        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        FactionResult result = engine.acceptMission(FactionDemoFactory.LEAGUE_MISSION_ID);

        assertTrue(result.isChanged());
        assertEquals(FactionMissionStatus.ACTIVE, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.LEAGUE_MISSION_ID
        ));
        assertEquals(FactionMissionStatus.EXCLUDED, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.CONCORD_MISSION_ID
        ));
        assertEquals(FactionMissionStatus.EXCLUDED, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.CIRCLE_MISSION_ID
        ));
        assertEquals(3, result.getEvents().size());
        assertEquals(1, engine.getProgress().getActiveMissionCount());
    }

    @Test
    public void inactiveMissionCannotBeCompleted() {
        FactionEngine engine = engine();
        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        assertFalse(engine.completeMission(FactionDemoFactory.LEAGUE_MISSION_ID).isAccepted());
    }

    @Test
    public void completedMissionResolvesConflictAndCreatesPoliticalConsequence() {
        FactionEngine engine = completeLeaguePath();

        assertEquals(70, engine.getProgress().getReputation(FactionDemoFactory.LEAGUE_ID));
        assertEquals(-35, engine.getProgress().getReputation(FactionDemoFactory.CONCORD_ID));
        assertEquals(-35, engine.getProgress().getReputation(FactionDemoFactory.CIRCLE_ID));
        assertEquals(FactionStanding.ALLIED, engine.getProgress().getStanding(FactionDemoFactory.LEAGUE_ID));
        assertEquals(FactionStanding.DISTRUSTED, engine.getProgress().getStanding(FactionDemoFactory.CONCORD_ID));
        assertEquals(FactionMissionStatus.COMPLETED, engine.getProgress().requireMissionStatus(
                FactionDemoFactory.LEAGUE_MISSION_ID
        ));
        assertEquals(FactionConflictStatus.RESOLVED, engine.getProgress().requireConflict(
                FactionDemoFactory.CONFLICT_ID
        ).getStatus());
        assertEquals(FactionDemoFactory.LEAGUE_ID, engine.getProgress().requireConflict(
                FactionDemoFactory.CONFLICT_ID
        ).getDominantFactionId());
        assertEquals("open-charter", engine.getProgress().findPoliticalConsequence(
                FactionDemoFactory.CONSEQUENCE_ID
        ).orElseThrow().getOutcomeId());
        assertEquals(14, engine.getProgress().getHistory().size());
    }

    @Test
    public void completingSameMissionTwiceIsIdempotent() {
        FactionEngine engine = completeLeaguePath();

        FactionResult replay = engine.completeMission(FactionDemoFactory.LEAGUE_MISSION_ID);

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(14, engine.getProgress().getHistory().size());
    }

    @Test
    public void everyFactionPathProducesItsOwnPoliticalOutcome() {
        assertPathOutcome(
                FactionDemoFactory.SUPPORT_CONCORD_ID,
                FactionDemoFactory.CONCORD_MISSION_ID,
                FactionDemoFactory.CONCORD_ID,
                "guarded-charter"
        );
        assertPathOutcome(
                FactionDemoFactory.SUPPORT_LEAGUE_ID,
                FactionDemoFactory.LEAGUE_MISSION_ID,
                FactionDemoFactory.LEAGUE_ID,
                "open-charter"
        );
        assertPathOutcome(
                FactionDemoFactory.SUPPORT_CIRCLE_ID,
                FactionDemoFactory.CIRCLE_MISSION_ID,
                FactionDemoFactory.CIRCLE_ID,
                "shadow-compact"
        );
    }

    @Test
    public void previousProgressSnapshotRemainsUnchanged() {
        FactionEngine engine = engine();
        FactionProgress before = engine.getProgress();

        FactionResult result = engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        assertNotSame(before, result.getProgress());
        assertEquals(0, before.getReputation(FactionDemoFactory.LEAGUE_ID));
        assertEquals(30, result.getProgress().getReputation(FactionDemoFactory.LEAGUE_ID));
    }

    @Test
    public void eventHistoryRemainsContinuousAndTyped() {
        FactionEngine engine = completeLeaguePath();

        for (int index = 0; index < engine.getProgress().getHistory().size(); index++) {
            assertEquals(index + 1, engine.getProgress().getHistory().get(index).getSequence());
        }
        assertEquals(FactionEventType.REPUTATION_CHANGED, engine.getProgress().getHistory().get(0).getType());
        assertEquals(FactionEventType.POLITICAL_OUTCOME, engine.getProgress().getHistory().get(13).getType());
    }

    @Test
    public void actionAvailabilityReflectsExclusiveEndorsement() {
        FactionEngine engine = engine();
        FactionAction league = FactionDemoFactory.createActions().get(1);
        FactionAction concord = FactionDemoFactory.createActions().get(0);
        assertTrue(engine.isActionAvailable(league));

        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);

        assertFalse(engine.isActionAvailable(league));
        assertFalse(engine.isActionAvailable(concord));
    }

    @Test
    public void reconciliationAddsMissingDefinitionsWithoutLosingReputation() {
        FactionProgress partial = FactionProgress.restore(
                Collections.singletonMap(FactionDemoFactory.CONCORD_ID, 25),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );

        FactionEngine engine = FactionDemoFactory.createEngine(partial);

        assertTrue(engine.wasProgressReconciled());
        assertEquals(3, engine.getProgress().getKnownFactionCount());
        assertEquals(25, engine.getProgress().getReputation(FactionDemoFactory.CONCORD_ID));
    }

    @Test
    public void reputationIsClampedToSupportedRange() {
        FactionAction boost = new FactionAction.Builder("boost", "Impulso", "Apoio extremo.")
                .reputation(FactionDemoFactory.CONCORD_ID, 150)
                .build();
        FactionEngine engine = new FactionEngine(
                FactionDemoFactory.createFactions(),
                FactionDemoFactory.createConflicts(),
                FactionDemoFactory.createMissions(),
                Collections.singletonList(boost),
                FactionProgress.empty()
        );

        engine.resolveAction("boost");

        assertEquals(100, engine.getProgress().getReputation(FactionDemoFactory.CONCORD_ID));
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateFactionDefinitionsAreRejected() {
        FactionDefinition faction = FactionDemoFactory.createFactions().get(0);
        new FactionEngine(
                Arrays.asList(faction, faction),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                FactionProgress.empty()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void conflictWithUnknownParticipantIsRejected() {
        FactionConflictDefinition invalid = new FactionConflictDefinition(
                "invalid",
                "Inválido",
                "Conflito inválido.",
                new LinkedHashSet<>(Arrays.asList(FactionDemoFactory.CONCORD_ID, "unknown")),
                FactionConflictStatus.TENSION
        );
        new FactionEngine(
                FactionDemoFactory.createFactions(),
                Collections.singletonList(invalid),
                Collections.emptyList(),
                Collections.emptyList(),
                FactionProgress.empty()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void saveCannotClaimTwoRivalMissions() {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        reputations.put(FactionDemoFactory.CONCORD_ID, 30);
        reputations.put(FactionDemoFactory.LEAGUE_ID, 30);
        reputations.put(FactionDemoFactory.CIRCLE_ID, 0);
        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        missions.put(FactionDemoFactory.CONCORD_MISSION_ID, FactionMissionStatus.ACTIVE);
        missions.put(FactionDemoFactory.LEAGUE_MISSION_ID, FactionMissionStatus.ACTIVE);
        missions.put(FactionDemoFactory.CIRCLE_MISSION_ID, FactionMissionStatus.EXCLUDED);
        FactionProgress invalid = FactionProgress.restore(
                reputations,
                missions,
                Collections.singletonMap(
                        FactionDemoFactory.CONFLICT_ID,
                        FactionConflictState.initial(
                                FactionDemoFactory.CONFLICT_ID,
                                FactionConflictStatus.OPEN_CONFLICT
                        )
                ),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
        FactionDemoFactory.createEngine(invalid);
    }

    private FactionEngine engine() {
        return FactionDemoFactory.createEngine(FactionProgress.empty());
    }

    private FactionEngine completeLeaguePath() {
        FactionEngine engine = engine();
        engine.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);
        engine.acceptMission(FactionDemoFactory.LEAGUE_MISSION_ID);
        engine.completeMission(FactionDemoFactory.LEAGUE_MISSION_ID);
        return engine;
    }

    private void assertPathOutcome(String actionId, String missionId, String factionId, String outcomeId) {
        FactionEngine engine = engine();
        assertTrue(engine.resolveAction(actionId).isChanged());
        assertTrue(engine.acceptMission(missionId).isChanged());
        assertTrue(engine.completeMission(missionId).isChanged());
        assertEquals(factionId, engine.getProgress().requireConflict(
                FactionDemoFactory.CONFLICT_ID
        ).getDominantFactionId());
        assertEquals(outcomeId, engine.getProgress().findPoliticalConsequence(
                FactionDemoFactory.CONSEQUENCE_ID
        ).orElseThrow().getOutcomeId());
    }
}
