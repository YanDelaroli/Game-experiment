package com.yandelaroli.rpgsolo.core.campaign;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;

import java.util.EnumMap;
import java.util.EnumSet;

import org.junit.Test;

public class CampaignEngineTest {
    @Test
    public void initializesOwnProgressWithoutReplacingNarrativeLab() {
        SaveGame save = SaveGame.newGame(character()).withNarrativeProgress(
                NarrativeProgress.started("bridge-bell-demo", "closed-gate")
        );

        CampaignEngine engine = new CampaignEngine(save, sides -> 20);

        assertTrue(engine.wasProgressInitialized());
        assertEquals(OriginalCampaignFactory.STORY_ID, engine.getProgress().getStoryId());
        assertEquals(QuestStatus.ACTIVE, engine.getProgress()
                .getQuestProgress(OriginalCampaignFactory.QUEST_EMBERS_ID).getStatus());
        assertEquals("bridge-bell-demo", engine.getSaveGame().getNarrativeProgress().getStoryId());
    }

    @Test
    public void concordRouteReachesBeaconAndUpdatesEverySharedSystem() {
        CampaignEngine engine = freshEngine();

        choose(engine,
                OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID,
                OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID,
                OriginalCampaignFactory.SUPPORT_CONCORD_CHOICE_ID,
                OriginalCampaignFactory.CONCORD_PARLEY_CHOICE_ID,
                OriginalCampaignFactory.END_GUARD_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.GUARD_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(CityStatus.SAVED, engine.getSaveGame().getWorldMemory()
                .findCityStatus(OriginalCampaignFactory.VILLAGE_ID).orElseThrow());
        assertEquals(CompanionStatus.HELPING, engine.getSaveGame().getNpcRosterProgress()
                .requireRelationship(NpcDemoFactory.BRANN_ID).getCompanionStatus());
        assertEquals(FactionMissionStatus.COMPLETED, engine.getSaveGame().getFactionProgress()
                .requireMissionStatus(OriginalCampaignFactory.CONCORD_MISSION_ID));
        assertTrue(engine.getSaveGame().getWorldMemory()
                .findImportantDecision(OriginalCampaignFactory.FINAL_DECISION_ID).isPresent());
    }

    @Test
    public void leagueRouteReachesFreeDawn() {
        CampaignEngine engine = freshEngine();
        choose(engine,
                OriginalCampaignFactory.FOLLOW_WHISPERS_CHOICE_ID,
                OriginalCampaignFactory.RECRUIT_MAELIS_CHOICE_ID,
                OriginalCampaignFactory.SUPPORT_LEAGUE_CHOICE_ID,
                OriginalCampaignFactory.LEAGUE_FREE_CHOICE_ID,
                OriginalCampaignFactory.END_FREE_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.FREE_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(FactionMissionStatus.COMPLETED, engine.getSaveGame().getFactionProgress()
                .requireMissionStatus(OriginalCampaignFactory.LEAGUE_MISSION_ID));
    }

    @Test
    public void circleRouteReachesAshCrown() {
        CampaignEngine engine = freshEngine();
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.RECRUIT_VESPER_CHOICE_ID,
                OriginalCampaignFactory.SUPPORT_CIRCLE_CHOICE_ID,
                OriginalCampaignFactory.CIRCLE_DEBT_CHOICE_ID,
                OriginalCampaignFactory.END_ASH_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.ASH_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(FactionMissionStatus.COMPLETED, engine.getSaveGame().getFactionProgress()
                .requireMissionStatus(OriginalCampaignFactory.CIRCLE_MISSION_ID));
    }

    @Test
    public void independentRouteCanDestroyHeart() {
        CampaignEngine engine = freshEngine();
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.TRAVEL_ALONE_CHOICE_ID,
                OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID,
                OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID,
                OriginalCampaignFactory.END_DESTROY_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.DESTROY_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(NpcStatus.DEAD, engine.getSaveGame().getWorldMemory()
                .findNpcStatus(OriginalCampaignFactory.VOSS_ID).orElseThrow());
        assertTrue(engine.getSaveGame().getWorldMemory().hasFoundItem(OriginalCampaignFactory.HEART_ITEM_ID));
    }

    @Test
    public void surrenderReachesHollowPeaceAndRecordsBetrayal() {
        CampaignEngine engine = freshEngine();
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID,
                OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID,
                OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID,
                OriginalCampaignFactory.END_SURRENDER_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.SURRENDER_ENDING_ID, engine.getProgress().getEndingId());
        assertTrue(engine.getSaveGame().getWorldMemory().hasBetrayedCharacter(NpcDemoFactory.BRANN_ID));
        assertEquals(QuestStatus.FAILED, engine.getSaveGame().getWorldMemory()
                .getQuestProgress(OriginalCampaignFactory.WORLD_QUEST_ID).getStatus());
    }

    @Test
    public void previousWorldAndFactionFactsBecomeCampaignContext() {
        com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine world =
                new com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine(
                        com.yandelaroli.rpgsolo.core.model.WorldMemory.empty()
                );
        world.recordNpcStatus(NpcDemoFactory.IARA_ID, NpcStatus.DEAD, "prior", "Iara morreu antes da campanha.");
        com.yandelaroli.rpgsolo.core.faction.FactionEngine factions = FactionDemoFactory.createEngine(
                com.yandelaroli.rpgsolo.core.model.FactionProgress.empty()
        );
        factions.resolveAction(FactionDemoFactory.SUPPORT_LEAGUE_ID);
        SaveGame save = SaveGame.newGame(character())
                .withWorldMemory(world.getMemory())
                .withFactionProgress(factions.getProgress());

        CampaignEngine engine = new CampaignEngine(save, sides -> 20);

        assertTrue(engine.getProgress().hasFlag("legacy-iara-dead"));
        assertTrue(engine.getProgress().hasFlag("legacy-league-favored"));
        assertTrue(engine.getCurrentText().contains("mensagem gravada"));
    }

    @Test
    public void completedCampaignRejectsMoreDecisionsAndKeepsEnding() {
        CampaignEngine engine = freshEngine();
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.TRAVEL_ALONE_CHOICE_ID,
                OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID,
                OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID,
                OriginalCampaignFactory.END_DESTROY_CHOICE_ID);

        CampaignResult rejected = engine.choose(OriginalCampaignFactory.END_SURRENDER_CHOICE_ID);

        assertFalse(rejected.isAccepted());
        assertEquals(OriginalCampaignFactory.DESTROY_ENDING_ID, engine.getProgress().getEndingId());
    }

    @Test
    public void companionWhoPreviouslyLeftCannotBeSelectedAgain() {
        com.yandelaroli.rpgsolo.core.npc.NpcRelationshipEngine npcs =
                NpcDemoFactory.createEngine(com.yandelaroli.rpgsolo.core.model.NpcRosterProgress.empty());
        npcs.recruit(NpcDemoFactory.MAELIS_ID);
        npcs.interact(
                NpcDemoFactory.MAELIS_ID,
                NpcDemoFactory.requireInteraction(NpcDemoFactory.MAELIS_ID, NpcDemoFactory.MAELIS_LEAVE_ID)
        );
        CampaignEngine engine = new CampaignEngine(
                SaveGame.newGame(character()).withNpcRosterProgress(npcs.getProgress()),
                sides -> 20
        );
        engine.choose(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID);

        assertTrue(engine.getProgress().hasFlag("legacy-maelis-unavailable"));
        assertFalse(engine.getAvailableChoices().stream().anyMatch(
                choice -> choice.getId().equals(OriginalCampaignFactory.RECRUIT_MAELIS_CHOICE_ID)
        ));
        assertFalse(engine.choose(OriginalCampaignFactory.RECRUIT_MAELIS_CHOICE_ID).isAccepted());
    }

    @Test
    public void deadIaraCannotBeResurrectedByAnOpeningChoice() {
        com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine world =
                new com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine(
                        com.yandelaroli.rpgsolo.core.model.WorldMemory.empty()
                );
        world.recordNpcStatus(NpcDemoFactory.IARA_ID, NpcStatus.DEAD, "legacy", "Iara morreu antes da campanha.");
        CampaignEngine engine = new CampaignEngine(
                SaveGame.newGame(character()).withWorldMemory(world.getMemory()),
                sides -> 20
        );

        assertTrue(engine.getProgress().hasFlag("legacy-iara-dead"));
        assertFalse(engine.getAvailableChoices().stream().anyMatch(
                choice -> choice.getId().equals(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID)
        ));
        assertFalse(engine.choose(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID).isAccepted());
        assertEquals(NpcStatus.DEAD, engine.getSaveGame().getWorldMemory()
                .findNpcStatus(NpcDemoFactory.IARA_ID).orElseThrow());
    }

    @Test
    public void deadCompanionCannotBeRecruitedWithoutAnExistingRelationship() {
        com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine world =
                new com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine(
                        com.yandelaroli.rpgsolo.core.model.WorldMemory.empty()
                );
        world.recordNpcStatus(NpcDemoFactory.BRANN_ID, NpcStatus.DEAD, "legacy", "Brann morreu anteriormente.");
        CampaignEngine engine = new CampaignEngine(
                SaveGame.newGame(character()).withWorldMemory(world.getMemory()),
                sides -> 20
        );
        assertTrue(engine.choose(OriginalCampaignFactory.RALLY_IARA_CHOICE_ID).isAccepted());

        assertTrue(engine.getProgress().hasFlag("legacy-brann-unavailable"));
        assertFalse(engine.getAvailableChoices().stream().anyMatch(
                choice -> choice.getId().equals(OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID)
        ));
        assertFalse(engine.choose(OriginalCampaignFactory.RECRUIT_BRANN_CHOICE_ID).isAccepted());
    }

    @Test
    public void destroyedVillageBlocksItsRescueButKeepsTheCampaignCompletable() {
        com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine world =
                new com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine(
                        com.yandelaroli.rpgsolo.core.model.WorldMemory.empty()
                );
        world.recordCityStatus(
                OriginalCampaignFactory.VILLAGE_ID,
                CityStatus.DESTROYED,
                "legacy",
                "A Vila do Marco já havia sido destruída."
        );
        CampaignEngine engine = new CampaignEngine(
                SaveGame.newGame(character()).withWorldMemory(world.getMemory()),
                sides -> 20
        );

        assertFalse(engine.getAvailableChoices().stream().anyMatch(
                choice -> choice.getId().equals(OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID)
        ));
        choose(engine,
                OriginalCampaignFactory.RALLY_IARA_CHOICE_ID,
                OriginalCampaignFactory.TRAVEL_ALONE_CHOICE_ID,
                OriginalCampaignFactory.REMAIN_INDEPENDENT_CHOICE_ID,
                OriginalCampaignFactory.ALONE_FORCE_CHOICE_ID,
                OriginalCampaignFactory.END_DESTROY_CHOICE_ID);

        assertEquals(OriginalCampaignFactory.DESTROY_ENDING_ID, engine.getProgress().getEndingId());
        assertEquals(CityStatus.DESTROYED, engine.getSaveGame().getWorldMemory()
                .findCityStatus(OriginalCampaignFactory.VILLAGE_ID).orElseThrow());
    }

    @Test
    public void failedRefugeeRescueCannotDowngradeVillageAlreadySaved() {
        com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine world =
                new com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine(
                        com.yandelaroli.rpgsolo.core.model.WorldMemory.empty()
                );
        world.recordCityStatus(
                OriginalCampaignFactory.VILLAGE_ID,
                CityStatus.SAVED,
                "legacy",
                "A vila havia sido salva anteriormente."
        );
        CampaignEngine engine = new CampaignEngine(
                SaveGame.newGame(character()).withWorldMemory(world.getMemory()),
                sides -> 1
        );

        CampaignResult result = engine.choose(OriginalCampaignFactory.RESCUE_REFUGEES_CHOICE_ID);

        assertTrue(result.isAccepted());
        assertFalse(result.getNarrativeResult().isSuccessfulPath());
        assertEquals(CityStatus.SAVED, engine.getSaveGame().getWorldMemory()
                .findCityStatus(OriginalCampaignFactory.VILLAGE_ID).orElseThrow());
        assertTrue(result.getConsequences().stream().noneMatch(
                consequence -> consequence.startsWith("Conflito preservado:")
        ));
    }

    private static CampaignEngine freshEngine() {
        return new CampaignEngine(SaveGame.newGame(character()), sides -> 20);
    }

    private static void choose(CampaignEngine engine, String... choiceIds) {
        for (String choiceId : choiceIds) {
            CampaignResult result = engine.choose(choiceId);
            assertTrue("Escolha rejeitada: " + choiceId + " — " + result.getFeedback(), result.isAccepted());
        }
    }

    private static CharacterProfile character() {
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) attributes.put(attribute, 4);
        return CharacterProfile.restore(
                "campaign-hero",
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
