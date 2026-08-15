package com.yandelaroli.rpgsolo.core.npc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEventType;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;

public class NpcRelationshipEngineTest {
    @Test
    public void emptyProgressIsInitializedWithEveryDemoNpc() {
        NpcRelationshipEngine engine = engine();

        assertTrue(engine.wasProgressReconciled());
        assertEquals(4, engine.getProgress().getKnownNpcCount());
        assertEquals(CompanionStatus.AVAILABLE, state(engine, NpcDemoFactory.BRANN_ID).getCompanionStatus());
        assertEquals(CompanionStatus.NPC_ONLY, state(engine, NpcDemoFactory.IARA_ID).getCompanionStatus());
        assertEquals(
                NpcObjectiveStatus.ACTIVE,
                state(engine, NpcDemoFactory.BRANN_ID).getObjectiveStatus(NpcDemoFactory.BRANN_OBJECTIVE_ID)
        );
    }

    @Test
    public void recruitMovesAvailableCompanionIntoParty() {
        NpcRelationshipEngine engine = engine();

        NpcRelationshipResult result = engine.recruit(NpcDemoFactory.BRANN_ID);

        assertTrue(result.isAccepted());
        assertTrue(result.isChanged());
        assertEquals(CompanionStatus.ACTIVE, state(engine, NpcDemoFactory.BRANN_ID).getCompanionStatus());
        assertEquals(NpcRelationshipEventType.RECRUITED, result.getEvent().orElseThrow().getType());
        assertEquals(1, engine.getProgress().getActiveCompanionCount());
    }

    @Test
    public void recruitingSameCompanionTwiceIsIdempotent() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.BRANN_ID);

        NpcRelationshipResult replay = engine.recruit(NpcDemoFactory.BRANN_ID);

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(1, engine.getProgress().getHistory().size());
    }

    @Test
    public void regularNpcCannotBeRecruited() {
        NpcRelationshipResult result = engine().recruit(NpcDemoFactory.IARA_ID);

        assertFalse(result.isAccepted());
        assertEquals(CompanionStatus.NPC_ONLY, result.getProgress()
                .requireRelationship(NpcDemoFactory.IARA_ID).getCompanionStatus());
    }

    @Test
    public void companionInteractionRequiresRecruitment() {
        NpcRelationshipEngine engine = engine();

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.BRANN_ID,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        );

        assertFalse(result.isAccepted());
        assertEquals(0, engine.getProgress().getHistory().size());
    }

    @Test
    public void personalityTagsProduceTransparentApprovalDelta() {
        NpcRelationshipEngine engine = engine();
        NpcDefinition brann = engine.findDefinition(NpcDemoFactory.BRANN_ID).orElseThrow();

        int positive = engine.calculateApprovalDelta(
                brann,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        );
        int negative = engine.calculateApprovalDelta(
                brann,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_LEAVE_ID)
        );

        assertEquals(45, positive);
        assertEquals(-45, negative);
    }

    @Test
    public void trustedCompanionOffersActiveHelp() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.BRANN_ID);

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.BRANN_ID,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        );

        NpcRelationshipState brann = state(engine, NpcDemoFactory.BRANN_ID);
        assertEquals(45, result.getApprovalDelta());
        assertEquals(45, brann.getApproval());
        assertEquals(CompanionStatus.HELPING, brann.getCompanionStatus());
        assertEquals(NpcObjectiveStatus.FULFILLED, brann.getObjectiveStatus(NpcDemoFactory.BRANN_OBJECTIVE_ID));
        assertEquals(NpcRelationshipEventType.HELP_OFFERED, result.getEvent().orElseThrow().getType());
    }

    @Test
    public void disapprovingCompanionCanLeaveGroup() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.MAELIS_ID);

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.MAELIS_ID,
                interaction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_LEAVE_ID)
        );

        assertEquals(-45, result.getApprovalDelta());
        assertEquals(CompanionStatus.LEFT, state(engine, NpcDemoFactory.MAELIS_ID).getCompanionStatus());
        assertEquals(NpcRelationshipEventType.LEFT_GROUP, result.getEvent().orElseThrow().getType());
    }

    @Test
    public void severeBetrayalCanMakeCompanionBetrayPlayer() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.VESPER_ID);

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.VESPER_ID,
                interaction(NpcDemoFactory.VESPER_ID, NpcDemoFactory.VESPER_BETRAY_ID)
        );

        assertEquals(-75, result.getApprovalDelta());
        assertEquals(CompanionStatus.BETRAYED, state(engine, NpcDemoFactory.VESPER_ID).getCompanionStatus());
        assertEquals(NpcRelationshipEventType.BETRAYED_PLAYER, result.getEvent().orElseThrow().getType());
        assertTrue(result.getMessage().contains("traiu o jogador"));
    }

    @Test
    public void regularNpcReactsWithoutBecomingCompanion() {
        NpcRelationshipEngine engine = engine();

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.IARA_ID,
                interaction(NpcDemoFactory.IARA_ID, NpcDemoFactory.IARA_APPROVE_ID)
        );

        NpcRelationshipState iara = state(engine, NpcDemoFactory.IARA_ID);
        assertEquals(30, result.getApprovalDelta());
        assertEquals(30, iara.getApproval());
        assertEquals(CompanionStatus.NPC_ONLY, iara.getCompanionStatus());
        assertEquals(NpcObjectiveStatus.FULFILLED, iara.getObjectiveStatus(NpcDemoFactory.IARA_OBJECTIVE_ID));
    }

    @Test
    public void resolvedInteractionCannotFarmApproval() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.BRANN_ID);
        NpcInteraction interaction = interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID);
        engine.interact(NpcDemoFactory.BRANN_ID, interaction);

        NpcRelationshipResult replay = engine.interact(NpcDemoFactory.BRANN_ID, interaction);

        assertTrue(replay.isAccepted());
        assertFalse(replay.isChanged());
        assertEquals(45, state(engine, NpcDemoFactory.BRANN_ID).getApproval());
        assertEquals(2, engine.getProgress().getHistory().size());
    }

    @Test
    public void terminalCompanionRejectsNewInteractions() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.MAELIS_ID);
        engine.interact(
                NpcDemoFactory.MAELIS_ID,
                interaction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_LEAVE_ID)
        );

        NpcRelationshipResult result = engine.interact(
                NpcDemoFactory.MAELIS_ID,
                interaction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_HELP_ID)
        );

        assertFalse(result.isAccepted());
        assertEquals(CompanionStatus.LEFT, state(engine, NpcDemoFactory.MAELIS_ID).getCompanionStatus());
    }

    @Test
    public void previousProgressSnapshotRemainsUnchanged() {
        NpcRelationshipEngine engine = engine();
        NpcRosterProgress before = engine.getProgress();

        NpcRelationshipResult result = engine.recruit(NpcDemoFactory.BRANN_ID);

        assertNotSame(before, result.getProgress());
        assertEquals(CompanionStatus.AVAILABLE, before.requireRelationship(
                NpcDemoFactory.BRANN_ID
        ).getCompanionStatus());
        assertEquals(CompanionStatus.ACTIVE, result.getProgress().requireRelationship(
                NpcDemoFactory.BRANN_ID
        ).getCompanionStatus());
    }

    @Test
    public void eventsKeepContinuousSequenceAndStatusAudit() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.BRANN_ID);
        engine.interact(
                NpcDemoFactory.BRANN_ID,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        );

        assertEquals(1, engine.getProgress().getHistory().get(0).getSequence());
        assertEquals(2, engine.getProgress().getHistory().get(1).getSequence());
        assertEquals(CompanionStatus.ACTIVE, engine.getProgress().getHistory().get(1).getStatusBefore());
        assertEquals(CompanionStatus.HELPING, engine.getProgress().getHistory().get(1).getStatusAfter());
    }

    @Test
    public void progressAddsMissingDefinitionsWithoutLosingKnownState() {
        NpcRelationshipState existing = NpcRelationshipState.restore(
                NpcDemoFactory.BRANN_ID,
                25,
                CompanionStatus.ACTIVE,
                Collections.singletonMap(NpcDemoFactory.BRANN_OBJECTIVE_ID, NpcObjectiveStatus.ACTIVE),
                Collections.emptySet()
        );
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put(NpcDemoFactory.BRANN_ID, existing);

        NpcRelationshipEngine engine = NpcDemoFactory.createEngine(
                NpcRosterProgress.restore(relationships, Collections.emptyList())
        );

        assertTrue(engine.wasProgressReconciled());
        assertEquals(4, engine.getProgress().getKnownNpcCount());
        assertEquals(25, state(engine, NpcDemoFactory.BRANN_ID).getApproval());
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateNpcDefinitionsAreRejected() {
        NpcDefinition definition = NpcDemoFactory.createDefinitions().get(0);
        new NpcRelationshipEngine(
                Arrays.asList(definition, definition),
                NpcRosterProgress.empty()
        );
    }

    @Test
    public void oneRosterCanDemonstrateHelpLeaveBetrayalAndNpcReaction() {
        NpcRelationshipEngine engine = engine();
        engine.recruit(NpcDemoFactory.BRANN_ID);
        engine.interact(
                NpcDemoFactory.BRANN_ID,
                interaction(NpcDemoFactory.BRANN_ID, NpcDemoFactory.BRANN_HELP_ID)
        );
        engine.recruit(NpcDemoFactory.MAELIS_ID);
        engine.interact(
                NpcDemoFactory.MAELIS_ID,
                interaction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_LEAVE_ID)
        );
        engine.recruit(NpcDemoFactory.VESPER_ID);
        engine.interact(
                NpcDemoFactory.VESPER_ID,
                interaction(NpcDemoFactory.VESPER_ID, NpcDemoFactory.VESPER_BETRAY_ID)
        );
        engine.interact(
                NpcDemoFactory.IARA_ID,
                interaction(NpcDemoFactory.IARA_ID, NpcDemoFactory.IARA_APPROVE_ID)
        );

        assertEquals(1, engine.getProgress().getHelpingCompanionCount());
        assertEquals(1, engine.getProgress().getLeftCompanionCount());
        assertEquals(1, engine.getProgress().getBetrayedCompanionCount());
        assertEquals(7, engine.getProgress().getHistory().size());
    }

    private NpcRelationshipEngine engine() {
        return NpcDemoFactory.createEngine(NpcRosterProgress.empty());
    }

    private NpcRelationshipState state(NpcRelationshipEngine engine, String npcId) {
        return engine.getProgress().requireRelationship(npcId);
    }

    private NpcInteraction interaction(String npcId, String interactionId) {
        return NpcDemoFactory.requireInteraction(npcId, interactionId);
    }
}
