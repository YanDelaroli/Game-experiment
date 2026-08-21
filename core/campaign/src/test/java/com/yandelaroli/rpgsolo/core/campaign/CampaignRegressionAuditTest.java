package com.yandelaroli.rpgsolo.core.campaign;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Set;

import org.junit.Test;

public class CampaignRegressionAuditTest {
    private final CampaignRegressionAudit audit = new CampaignRegressionAudit();

    @Test
    public void exhaustivelyReachesAllScenesAndFiveOriginalEndings() {
        CampaignRegressionAudit.Report report = audit.inspect(SaveGame.newGame(fullyTrainedCharacter()));

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(13, report.getSceneIds().size());
        assertEquals(Set.of(
                OriginalCampaignFactory.GUARD_ENDING_ID,
                OriginalCampaignFactory.FREE_ENDING_ID,
                OriginalCampaignFactory.ASH_ENDING_ID,
                OriginalCampaignFactory.DESTROY_ENDING_ID,
                OriginalCampaignFactory.SURRENDER_ENDING_ID
        ), report.getEndingIds());
        assertTrue(report.getVisitedStateCount() > 100);
        assertTrue(report.getExploredBranchCount() > 100);
    }

    @Test
    public void exploresBothCriticalResultsWithoutCreatingQuestDeadEnds() {
        CampaignRegressionAudit.Report report = audit.inspect(SaveGame.newGame(fullyTrainedCharacter()));

        assertTrue(report.getFailedCheckCount() > 0);
        assertTrue(report.getSuccessfulCheckCount() > 0);
        assertEquals(0, report.getDeadEndCount());
    }

    @Test
    public void basicStartingBuildStillRetainsAllFiveEndings() {
        CharacterProfile character = new CharacterBuilder()
                .setName("Regressão inicial")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();

        CampaignRegressionAudit.Report report = audit.inspect(SaveGame.newGame(character));

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(5, report.getEndingIds().size());
    }

    @Test
    public void deadIaraAndDestroyedVillageDoNotBlockEveryValidRoute() {
        WorldMemoryEngine world = new WorldMemoryEngine(WorldMemory.empty());
        world.recordNpcStatus(NpcDemoFactory.IARA_ID, NpcStatus.DEAD, "legacy", "Iara morreu.");
        world.recordCityStatus(
                OriginalCampaignFactory.VILLAGE_ID,
                CityStatus.DESTROYED,
                "legacy",
                "A vila foi destruída."
        );

        CampaignRegressionAudit.Report report = audit.inspect(
                SaveGame.newGame(fullyTrainedCharacter()).withWorldMemory(world.getMemory())
        );

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(0, report.getDeadEndCount());
        assertEquals(5, report.getEndingIds().size());
    }

    @Test
    public void allDeadCompanionsStillPermitTheIndependentCompanionRoute() {
        WorldMemoryEngine world = new WorldMemoryEngine(WorldMemory.empty());
        world.recordNpcStatus(NpcDemoFactory.BRANN_ID, NpcStatus.DEAD, "legacy", "Brann morreu.");
        world.recordNpcStatus(NpcDemoFactory.MAELIS_ID, NpcStatus.DEAD, "legacy", "Maelis morreu.");
        world.recordNpcStatus(NpcDemoFactory.VESPER_ID, NpcStatus.DEAD, "legacy", "Vesper morreu.");

        CampaignRegressionAudit.Report report = audit.inspect(
                SaveGame.newGame(fullyTrainedCharacter()).withWorldMemory(world.getMemory())
        );

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(5, report.getEndingIds().size());
    }

    @Test
    public void reportCollectionsRemainDefensivelyImmutable() {
        CampaignRegressionAudit.Report report = audit.inspect(SaveGame.newGame(fullyTrainedCharacter()));

        assertFalse(report.getEndingIds().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> report.getEndingIds().clear());
        assertThrows(UnsupportedOperationException.class, () -> report.getSceneIds().clear());
        assertThrows(UnsupportedOperationException.class, () -> report.getIssues().clear());
    }

    @Test
    public void nullSaveIsRejectedBeforeRunningAnyScenario() {
        assertThrows(NullPointerException.class, () -> audit.inspect(null));
    }

    private static CharacterProfile fullyTrainedCharacter() {
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) attributes.put(attribute, 4);
        return CharacterProfile.restore(
                "regression-hero",
                "Nara",
                Appearance.defaultAppearance(),
                Origin.ARTISAN,
                attributes,
                EnumSet.allOf(Skill.class),
                Talent.RESOURCEFUL,
                Flaw.NAIVE,
                1,
                0,
                0,
                0,
                35,
                16
        );
    }
}
