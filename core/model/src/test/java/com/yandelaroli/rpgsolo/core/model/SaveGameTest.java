package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SaveGameTest {
    @Test
    public void movingCreatesNewSaveSnapshot() {
        CharacterProfile character = CharacterBuilderTest.validBuilder().build();
        SaveGame original = SaveGame.newGame(character);
        SaveGame moved = original.withPosition(original.getPosition().move(1, 0, 11, 7));

        assertEquals(new WorldPosition(5, 4), original.getPosition());
        assertEquals(new WorldPosition(6, 4), moved.getPosition());
        assertNotEquals(original, moved);
    }

    @Test
    public void worldPositionRespectsSceneLimits() {
        WorldPosition edge = new WorldPosition(0, 0)
                .move(-3, -2, 11, 7)
                .move(99, 99, 11, 7);

        assertEquals(new WorldPosition(11, 7), edge);
    }

    @Test
    public void explorationProgressIsIndependentFromCampPosition() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        ExplorationProgress traveled = original.getExplorationProgress().arriveAt(
                new WorldPosition(6, 4),
                "lantern-bridge",
                2,
                true
        );
        SaveGame updated = original.withExplorationProgress(traveled);

        assertEquals(new WorldPosition(5, 4), updated.getPosition());
        assertEquals(new WorldPosition(6, 4), updated.getExplorationProgress().getCurrentPosition());
        assertTrue(updated.getExplorationProgress().hasDiscoveredLocation("lantern-bridge"));
    }

    @Test
    public void narrativeProgressSurvivesOtherSaveUpdates() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        NarrativeProgress narrative = NarrativeProgress.started("demo", "opening");
        SaveGame updated = original.withNarrativeProgress(narrative)
                .withPosition(new WorldPosition(6, 4))
                .withExplorationProgress(original.getExplorationProgress());

        assertEquals(narrative, updated.getNarrativeProgress());
        assertEquals("exploration", updated.getLastScreen());
    }

    @Test
    public void campaignProgressIsIndependentAndSurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        NarrativeProgress lab = NarrativeProgress.started("demo", "opening");
        NarrativeProgress campaign = NarrativeProgress.started("campaign", "act-one");

        SaveGame updated = original.withNarrativeProgress(lab)
                .withCampaignProgress(campaign)
                .withPosition(new WorldPosition(6, 4))
                .withWorldMemory(original.getWorldMemory())
                .withProceduralProgress(original.getProceduralProgress());

        assertEquals(lab, updated.getNarrativeProgress());
        assertEquals(campaign, updated.getCampaignProgress());
        assertEquals("procedural", updated.getLastScreen());
    }

    @Test
    public void worldMemorySurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        WorldMemory memory = WorldMemory.restore(
                java.util.Collections.singletonMap("iara", NpcStatus.ALIVE),
                java.util.Collections.emptyMap(),
                java.util.Collections.emptyMap(),
                java.util.Collections.emptySet(),
                java.util.Collections.emptySet(),
                java.util.Collections.emptySet(),
                java.util.Collections.emptyMap(),
                java.util.Collections.emptyList()
        );

        SaveGame updated = original.withWorldMemory(memory)
                .withPosition(new WorldPosition(6, 4))
                .withNarrativeProgress(NarrativeProgress.started("demo", "opening"))
                .withExplorationProgress(original.getExplorationProgress());

        assertEquals(memory, updated.getWorldMemory());
        assertEquals(NpcStatus.ALIVE, updated.getWorldMemory().findNpcStatus("iara").orElseThrow());
    }

    @Test
    public void npcRosterSurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        NpcRelationshipState npc = NpcRelationshipState.initial(
                "brann",
                CompanionStatus.ACTIVE,
                java.util.Collections.singleton("protect")
        );
        NpcRosterProgress roster = NpcRosterProgress.restore(
                java.util.Collections.singletonMap("brann", npc),
                java.util.Collections.emptyList()
        );

        SaveGame updated = original.withNpcRosterProgress(roster)
                .withPosition(new WorldPosition(6, 4))
                .withNarrativeProgress(NarrativeProgress.started("demo", "opening"))
                .withWorldMemory(original.getWorldMemory());

        assertEquals(roster, updated.getNpcRosterProgress());
        assertEquals(CompanionStatus.ACTIVE, updated.getNpcRosterProgress()
                .requireRelationship("brann").getCompanionStatus());
    }

    @Test
    public void factionProgressSurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        FactionProgress factions = FactionProgress.restore(
                java.util.Collections.singletonMap("league", 30),
                java.util.Collections.singletonMap("mission", FactionMissionStatus.AVAILABLE),
                java.util.Collections.singletonMap(
                        "conflict",
                        FactionConflictState.initial("conflict", FactionConflictStatus.OPEN_CONFLICT)
                ),
                java.util.Collections.emptyMap(),
                java.util.Collections.singleton("endorsement"),
                java.util.Collections.emptyList()
        );

        SaveGame updated = original.withFactionProgress(factions)
                .withPosition(new WorldPosition(6, 4))
                .withNpcRosterProgress(original.getNpcRosterProgress())
                .withWorldMemory(original.getWorldMemory());

        assertEquals(factions, updated.getFactionProgress());
        assertEquals(FactionStanding.RESPECTED, updated.getFactionProgress().getStanding("league"));
    }

    @Test
    public void inventoryProgressSurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        InventoryProgress inventory = InventoryProgress.restore(
                java.util.Collections.singletonMap("sword", 1),
                java.util.Collections.singletonMap(EquipmentSlot.MAIN_HAND, "sword"),
                java.util.Collections.singleton("sword"),
                java.util.Collections.singletonList(new InventoryEvent(
                        1,
                        InventoryEventType.ITEM_ADDED,
                        "sword",
                        "test",
                        null,
                        0,
                        1,
                        "Espada recebida."
                ))
        );

        SaveGame updated = original.withInventoryProgress(inventory)
                .withPosition(new WorldPosition(6, 4))
                .withFactionProgress(original.getFactionProgress())
                .withNpcRosterProgress(original.getNpcRosterProgress());

        assertEquals(inventory, updated.getInventoryProgress());
        assertEquals("sword", updated.getInventoryProgress()
                .findEquippedItem(EquipmentSlot.MAIN_HAND).orElseThrow());
    }

    @Test
    public void proceduralProgressSurvivesEveryOtherSaveUpdate() {
        SaveGame original = SaveGame.newGame(CharacterBuilderTest.validBuilder().build());
        ProceduralRecord record = new ProceduralRecord(
                1,
                ProceduralContentType.NAME,
                77L,
                "name-77",
                "Mirawyn Pedralume",
                "Um nome original de prova.",
                java.util.Collections.singletonMap("Bioma", "Fronteira")
        );
        ProceduralProgress procedural = ProceduralProgress.initial(123L).append(record);

        SaveGame updated = original.withProceduralProgress(procedural)
                .withPosition(new WorldPosition(6, 4))
                .withInventoryProgress(original.getInventoryProgress())
                .withCharacter(original.getCharacter());

        assertEquals(procedural, updated.getProceduralProgress());
        assertEquals("procedural", original.withProceduralProgress(procedural).getLastScreen());
    }
}
