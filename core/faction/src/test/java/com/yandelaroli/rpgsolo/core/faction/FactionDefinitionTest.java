package com.yandelaroli.rpgsolo.core.faction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;

import org.junit.Test;

import java.util.Collections;

public class FactionDefinitionTest {
    @Test
    public void demoDefinesThreeOriginalPoliticalGroups() {
        assertEquals(3, FactionDemoFactory.createFactions().size());
        for (FactionDefinition faction : FactionDemoFactory.createFactions()) {
            assertFalse(faction.getDescription().isEmpty());
            assertFalse(faction.getIdeology().isEmpty());
            assertFalse(faction.getGoal().isEmpty());
        }
    }

    @Test
    public void demoConflictIncludesEveryFaction() {
        FactionConflictDefinition conflict = FactionDemoFactory.createConflicts().get(0);

        assertEquals(3, conflict.getParticipantFactionIds().size());
        assertEquals(FactionConflictStatus.TENSION, conflict.getInitialStatus());
        assertTrue(conflict.hasParticipant(FactionDemoFactory.CIRCLE_ID));
    }

    @Test
    public void demoMissionsShareExclusiveGroupAndThreshold() {
        assertEquals(3, FactionDemoFactory.createMissions().size());
        for (FactionMissionDefinition mission : FactionDemoFactory.createMissions()) {
            assertEquals(FactionDemoFactory.MISSION_GROUP_ID, mission.getExclusiveGroupId());
            assertEquals(30, mission.getMinimumReputation());
            assertEquals(FactionDemoFactory.CONSEQUENCE_ID, mission.getPoliticalConsequenceId());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void conflictRequiresAtLeastTwoParticipants() {
        new FactionConflictDefinition(
                "conflict",
                "Conflito",
                "Descrição",
                Collections.singleton("one"),
                FactionConflictStatus.TENSION
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void actionRequiresReputationImpact() {
        new FactionAction.Builder("choice", "Escolha", "Resumo").build();
    }
}
