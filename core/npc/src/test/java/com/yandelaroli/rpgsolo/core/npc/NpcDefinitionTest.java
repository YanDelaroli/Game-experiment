package com.yandelaroli.rpgsolo.core.npc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.CompanionStatus;

import org.junit.Test;

import java.util.Collections;
import java.util.EnumSet;

public class NpcDefinitionTest {
    @Test
    public void demoDefinesOriginalProfilesWithPersonalityHistoryAndGoals() {
        assertEquals(4, NpcDemoFactory.createDefinitions().size());
        for (NpcDefinition definition : NpcDemoFactory.createDefinitions()) {
            assertFalse(definition.getHistory().isEmpty());
            assertFalse(definition.getPersonalitySummary().isEmpty());
            assertFalse(definition.getPersonalityTraits().isEmpty());
            assertFalse(definition.getObjectives().isEmpty());
            assertFalse(definition.getApprovedBehaviors().isEmpty());
            assertFalse(definition.getDisapprovedBehaviors().isEmpty());
        }
    }

    @Test
    public void roleDeterminesInitialRelationshipState() {
        NpcDefinition companion = NpcDemoFactory.createDefinitions().get(0);
        NpcDefinition npc = NpcDemoFactory.createDefinitions().get(3);

        assertEquals(CompanionStatus.AVAILABLE, companion.createInitialRelationship().getCompanionStatus());
        assertEquals(CompanionStatus.NPC_ONLY, npc.createInitialRelationship().getCompanionStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void contradictoryPreferencesAreRejected() {
        new NpcDefinition(
                "npc",
                "NPC",
                NpcRole.NPC,
                "Título",
                "História",
                "Personalidade",
                EnumSet.of(PersonalityTrait.HONORABLE),
                Collections.singletonList(new NpcObjectiveDefinition("goal", "Objetivo", "Descrição")),
                EnumSet.of(BehaviorTag.TRUTH),
                EnumSet.of(BehaviorTag.TRUTH)
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void duplicateObjectiveIdsAreRejected() {
        NpcObjectiveDefinition first = new NpcObjectiveDefinition("goal", "Primeiro", "Descrição");
        NpcObjectiveDefinition second = new NpcObjectiveDefinition("goal", "Segundo", "Descrição");
        new NpcDefinition(
                "npc",
                "NPC",
                NpcRole.NPC,
                "Título",
                "História",
                "Personalidade",
                EnumSet.of(PersonalityTrait.HONORABLE),
                java.util.Arrays.asList(first, second),
                EnumSet.of(BehaviorTag.TRUTH),
                EnumSet.noneOf(BehaviorTag.class)
        );
    }

    @Test
    public void interactionRequiresBehaviorsAndKeepsObjectivePair() {
        NpcInteraction interaction = NpcDemoFactory.requireInteraction(
                NpcDemoFactory.BRANN_ID,
                NpcDemoFactory.BRANN_HELP_ID
        );

        assertTrue(interaction.getBehaviors().contains(BehaviorTag.MERCY));
        assertEquals(NpcDemoFactory.BRANN_OBJECTIVE_ID, interaction.getObjectiveId().orElseThrow());
        assertTrue(interaction.getObjectiveStatus().isPresent());
    }
}
