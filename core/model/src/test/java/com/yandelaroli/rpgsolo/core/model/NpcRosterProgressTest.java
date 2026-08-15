package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class NpcRosterProgressTest {
    @Test
    public void initialRelationshipStartsNeutralWithActiveObjectives() {
        NpcRelationshipState state = NpcRelationshipState.initial(
                "brann",
                CompanionStatus.AVAILABLE,
                new LinkedHashSet<>(Collections.singletonList("protect"))
        );

        assertEquals(0, state.getApproval());
        assertEquals(RelationshipTier.NEUTRAL, state.getRelationshipTier());
        assertEquals(CompanionStatus.AVAILABLE, state.getCompanionStatus());
        assertEquals(NpcObjectiveStatus.ACTIVE, state.getObjectiveStatus("protect"));
        assertFalse(state.hasResolvedInteraction("unknown"));
    }

    @Test
    public void relationshipTierUsesStableApprovalBoundaries() {
        assertEquals(RelationshipTier.HOSTILE, RelationshipTier.fromApproval(-70));
        assertEquals(RelationshipTier.WARY, RelationshipTier.fromApproval(-20));
        assertEquals(RelationshipTier.NEUTRAL, RelationshipTier.fromApproval(0));
        assertEquals(RelationshipTier.TRUSTED, RelationshipTier.fromApproval(40));
        assertEquals(RelationshipTier.DEVOTED, RelationshipTier.fromApproval(70));
    }

    @Test
    public void rosterCountsCompanionOutcomes() {
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put("npc", state("npc", CompanionStatus.NPC_ONLY));
        relationships.put("active", state("active", CompanionStatus.ACTIVE));
        relationships.put("helping", state("helping", CompanionStatus.HELPING));
        relationships.put("left", state("left", CompanionStatus.LEFT));
        relationships.put("betrayed", state("betrayed", CompanionStatus.BETRAYED));
        NpcRosterProgress progress = NpcRosterProgress.restore(relationships, Collections.emptyList());

        assertTrue(progress.isInitialized());
        assertEquals(5, progress.getKnownNpcCount());
        assertEquals(2, progress.getActiveCompanionCount());
        assertEquals(1, progress.getHelpingCompanionCount());
        assertEquals(1, progress.getLeftCompanionCount());
        assertEquals(1, progress.getBetrayedCompanionCount());
    }

    @Test
    public void stateAndRosterDefensivelyCopyCollections() {
        LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>();
        objectives.put("goal", NpcObjectiveStatus.ACTIVE);
        LinkedHashSet<String> interactions = new LinkedHashSet<>();
        interactions.add("choice");
        NpcRelationshipState state = NpcRelationshipState.restore(
                "npc", 10, CompanionStatus.ACTIVE, objectives, interactions
        );
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put("npc", state);
        NpcRosterProgress progress = NpcRosterProgress.restore(relationships, Collections.emptyList());
        objectives.clear();
        interactions.clear();
        relationships.clear();

        assertEquals(NpcObjectiveStatus.ACTIVE, state.getObjectiveStatus("goal"));
        assertTrue(state.hasResolvedInteraction("choice"));
        assertTrue(progress.findRelationship("npc").isPresent());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void exposedRelationshipMapCannotBeMutated() {
        NpcRosterProgress.empty().getRelationships().put("npc", state("npc", CompanionStatus.NPC_ONLY));
    }

    @Test(expected = IllegalArgumentException.class)
    public void approvalOutsideRangeIsRejected() {
        NpcRelationshipState.restore(
                "npc", 101, CompanionStatus.ACTIVE, Collections.emptyMap(), Collections.emptySet()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void rosterRejectsMismatchedRelationshipKey() {
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put("wrong", state("npc", CompanionStatus.NPC_ONLY));
        NpcRosterProgress.restore(relationships, Collections.emptyList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rosterRejectsBrokenHistorySequence() {
        ArrayList<NpcRelationshipEvent> history = new ArrayList<>();
        history.add(event(2));
        NpcRosterProgress.restore(Collections.emptyMap(), history);
    }

    @Test
    public void relationshipEventExposesApprovalDelta() {
        NpcRelationshipEvent event = event(1);

        assertEquals(15, event.getApprovalDelta());
        assertEquals(NpcRelationshipEventType.INTERACTION, event.getType());
    }

    private NpcRelationshipState state(String id, CompanionStatus status) {
        return NpcRelationshipState.restore(
                id, 0, status, Collections.emptyMap(), Collections.emptySet()
        );
    }

    private NpcRelationshipEvent event(int sequence) {
        return new NpcRelationshipEvent(
                sequence,
                NpcRelationshipEventType.INTERACTION,
                "npc",
                "choice",
                0,
                15,
                CompanionStatus.ACTIVE,
                CompanionStatus.ACTIVE,
                "O NPC aprovou a escolha."
        );
    }
}
