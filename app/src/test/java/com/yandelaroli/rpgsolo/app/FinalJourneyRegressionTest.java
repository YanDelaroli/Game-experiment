package com.yandelaroli.rpgsolo.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.campaign.CampaignEngine;
import com.yandelaroli.rpgsolo.core.campaign.CampaignRegressionAudit;
import com.yandelaroli.rpgsolo.core.campaign.CampaignResult;
import com.yandelaroli.rpgsolo.core.campaign.OriginalCampaignFactory;
import com.yandelaroli.rpgsolo.core.combat.CombatAbility;
import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatScenarioFactory;
import com.yandelaroli.rpgsolo.core.data.SaveCompatibilityAudit;
import com.yandelaroli.rpgsolo.core.data.SaveProjection;
import com.yandelaroli.rpgsolo.core.data.SaveProjectionFactory;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationEngine;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationWorldFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryDemoFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryEngine;
import com.yandelaroli.rpgsolo.core.journal.QuestJournal;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalAssembler;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalScope;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.procedural.GeneratedContent;
import com.yandelaroli.rpgsolo.core.procedural.GenerationContext;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralBiome;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralEngine;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;

import java.util.EnumSet;

import org.junit.Test;

public class FinalJourneyRegressionTest {
    @Test
    public void fullCampaignMatrixCompletesWithoutImpossibleQuests() {
        CampaignRegressionAudit.Report report = new CampaignRegressionAudit().inspect(
                SaveGame.newGame(character())
        );

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(5, report.getEndingIds().size());
        assertEquals(0, report.getDeadEndCount());
    }

    @Test
    public void interruptedCampaignCanResumeAcrossEveryDecisionBoundary() {
        SaveGame checkpoint = SaveGame.newGame(character());
        for (String choice : new String[]{
                OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID,
                OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID,
                OriginalCampaignFactory.SUPPORT_CONCORD_CHOICE_ID,
                OriginalCampaignFactory.CONCORD_PARLEY_CHOICE_ID,
                OriginalCampaignFactory.END_GUARD_CHOICE_ID
        }) {
            CampaignEngine reopened = new CampaignEngine(checkpoint, sides -> Math.min(20, sides));
            CampaignResult result = reopened.choose(choice);
            assertTrue(choice + ": " + result.getFeedback(), result.isAccepted());
            checkpoint = result.getSaveGame();
        }

        assertEquals(OriginalCampaignFactory.GUARD_ENDING_ID,
                checkpoint.getCampaignProgress().getEndingId());
        assertTrue(new SaveCompatibilityAudit().inspect(checkpoint).isSuccessful());
    }

    @Test
    public void completedEndingCannotBeOverwrittenAfterReopening() {
        CampaignEngine engine = new CampaignEngine(SaveGame.newGame(character()), sides -> Math.min(20, sides));
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.TRAVEL_ALONE_CHOICE_ID,
                OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID,
                OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID,
                OriginalCampaignFactory.END_DESTROY_CHOICE_ID);
        SaveGame completed = engine.getSaveGame();
        CampaignEngine reopened = new CampaignEngine(completed, sides -> Math.min(20, sides));

        CampaignResult rejected = reopened.choose(OriginalCampaignFactory.END_SURRENDER_CHOICE_ID);

        assertFalse(rejected.isAccepted());
        assertEquals(OriginalCampaignFactory.DESTROY_ENDING_ID,
                reopened.getProgress().getEndingId());
        assertEquals(completed.getWorldMemory(), reopened.getSaveGame().getWorldMemory());
    }

    @Test
    public void specializationAndTwoHandedEquipmentReachCombatTogether() {
        ProgressionEngine progression = new ProgressionEngine(character());
        assertTrue(progression.awardExperience(700).isAccepted());
        assertTrue(progression.increaseAttribute(Attribute.PERCEPTION).isAccepted());
        assertTrue(progression.increaseAttribute(Attribute.PERCEPTION).isAccepted());
        assertTrue(progression.trainSkill(Skill.MEDICINE).isAccepted());
        assertTrue(progression.unlockSpecialization(Specialization.WAYFINDER).isAccepted());

        InventoryEngine inventory = InventoryDemoFactory.createEngine(
                InventoryProgress.empty(),
                progression.getCharacter()
        );
        InventoryDemoFactory.addDemoKit(inventory);
        assertTrue(inventory.equip(InventoryDemoFactory.ASH_BOW_ID, "regression").isAccepted());
        assertTrue(inventory.equip(InventoryDemoFactory.WARDEN_MAIL_ID, "regression").isAccepted());
        CombatEngine combat = CombatScenarioFactory.createTraining(
                progression.getCharacter(),
                inventory.getBonuses(),
                sides -> Math.min(20, sides)
        );

        assertTrue(combat.isPlayerAbilityUnlocked(CombatAbility.CONCUSSIVE_SHOT));
        assertTrue(combat.isPlayerAbilityUnlocked(CombatAbility.FIRST_AID));
        assertTrue(combat.getPlayer().getRangedAttackBonus() >= 6);
        assertTrue(combat.getPlayer().getDefense() >= 13);
    }

    @Test
    public void explorationCheckpointResumesWithoutLosingVisitsOrEvents() {
        ExplorationEngine initial = ExplorationWorldFactory.createEngine(
                ExplorationProgress.initial(ExplorationWorldFactory.STARTING_POSITION),
                sides -> 1
        );
        assertTrue(initial.move(1, 0).isAccepted());
        assertTrue(initial.move(1, 0).isAccepted());
        SaveGame checkpoint = SaveGame.newGame(character())
                .withExplorationProgress(initial.getProgress());

        ExplorationEngine reopened = ExplorationWorldFactory.createEngine(
                checkpoint.getExplorationProgress(),
                sides -> 1
        );
        assertTrue(reopened.move(0, 1).isAccepted());

        assertTrue(reopened.getProgress().hasDiscoveredLocation(ExplorationWorldFactory.LANTERN_BRIDGE_ID));
        assertEquals(3, reopened.getProgress().getEventCount());
        assertEquals(4, reopened.getProgress().getVisitedCellKeys().size());
    }

    @Test
    public void proceduralHistoryRemainsBoundedAndReplaysAfterLongSession() {
        GenerationContext context = new GenerationContext(5, ProceduralBiome.ANCIENT_RUINS);
        ProceduralEngine uninterrupted = new ProceduralEngine(ProceduralProgress.initial(77231L));
        for (int index = 0; index < 120; index++) {
            uninterrupted.generate(ProceduralContentType.ENEMY, context);
        }
        ProceduralProgress checkpoint = uninterrupted.getProgress();
        GeneratedContent expected = uninterrupted.generate(ProceduralContentType.SIDE_QUEST, context);
        ProceduralEngine reopened = new ProceduralEngine(checkpoint);

        GeneratedContent actual = reopened.generate(ProceduralContentType.SIDE_QUEST, context);

        assertEquals(expected, actual);
        assertEquals(121, reopened.getProgress().getGeneratedCount());
        assertEquals(ProceduralProgress.HISTORY_LIMIT, reopened.getProgress().getHistory().size());
    }

    @Test
    public void deadPeopleAndDestroyedCitiesCannotCreateContradictoryCampaignRoutes() {
        WorldMemoryEngine world = new WorldMemoryEngine(WorldMemory.empty());
        world.recordNpcStatus(NpcDemoFactory.IARA_ID, NpcStatus.DEAD, "legacy", "Iara morreu.");
        world.recordNpcStatus(NpcDemoFactory.BRANN_ID, NpcStatus.DEAD, "legacy", "Brann morreu.");
        world.recordCityStatus(
                OriginalCampaignFactory.VILLAGE_ID,
                CityStatus.DESTROYED,
                "legacy",
                "A vila foi destruída."
        );

        CampaignRegressionAudit.Report report = new CampaignRegressionAudit().inspect(
                SaveGame.newGame(character()).withWorldMemory(world.getMemory())
        );

        assertTrue(report.getIssues().toString(), report.isSuccessful());
        assertEquals(5, report.getEndingIds().size());
    }

    @Test
    public void narrativeAndCampaignQuestsRemainSeparateInJournalAndProjection() {
        SaveGame save = SaveGame.newGame(character())
                .withNarrativeProgress(NarrativeProgress.started("bridge-demo", "closed-gate"));
        CampaignEngine campaign = new CampaignEngine(save, sides -> Math.min(20, sides));
        SaveGame checkpoint = campaign.getSaveGame();

        QuestJournal journal = new QuestJournalAssembler().assemble(checkpoint);
        SaveProjection projection = new SaveProjectionFactory().create(checkpoint);

        assertTrue(journal.getEntries().stream().anyMatch(
                entry -> entry.getScope() == QuestJournalScope.CAMPAIGN
        ));
        assertTrue(projection.getQuests().stream().anyMatch(
                row -> row.getScope().equals("CAMPAIGN")
        ));
        assertEquals("bridge-demo", checkpoint.getNarrativeProgress().getStoryId());
        assertEquals(OriginalCampaignFactory.STORY_ID,
                checkpoint.getCampaignProgress().getStoryId());
    }

    private static void choose(CampaignEngine engine, String... choices) {
        for (String choice : choices) {
            CampaignResult result = engine.choose(choice);
            assertTrue(choice + ": " + result.getFeedback(), result.isAccepted());
        }
    }

    private static CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Nara")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }
}
