package com.yandelaroli.rpgsolo.core.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionEventType;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.ImportantDecision;
import com.yandelaroli.rpgsolo.core.model.InventoryEvent;
import com.yandelaroli.rpgsolo.core.model.InventoryEventType;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEvent;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEventType;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.PoliticalConsequence;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEventType;

import org.junit.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Collections;

public class SaveGameJsonCodecTest {
    private static final String LEGACY_V1_PAYLOAD = """
            {
              "schemaVersion": 1,
              "slotId": "main-slot",
              "lastScreen": "game",
              "createdAt": 100,
              "updatedAt": 200,
              "position": {"x": 7, "y": 3},
              "character": {
                "id": "legacy-hero",
                "name": "Nara",
                "appearance": {
                  "bodyType": "BALANCED",
                  "skinTone": "BROWN",
                  "hairStyle": "SHORT",
                  "hairColor": "BLACK"
                },
                "origin": "TRACKER",
                "attributes": {
                  "STRENGTH": 3,
                  "AGILITY": 3,
                  "VIGOR": 3,
                  "INTELLECT": 2,
                  "PERCEPTION": 2,
                  "PRESENCE": 1
                },
                "skills": ["MELEE", "RANGED", "SURVIVAL"],
                "talent": "RESOURCEFUL",
                "flaw": "NAIVE",
                "level": 2,
                "experience": 35,
                "unspentAttributePoints": 1,
                "unspentTalentPoints": 0,
                "currentHealth": 30,
                "currentEnergy": 12
              }
            }
            """;

    private final SaveGameJsonCodec codec = new SaveGameJsonCodec();

    @Test
    public void migratesSchemaOneIntoInitialExplorationProgress() {
        SaveGame migrated = codec.decode(LEGACY_V1_PAYLOAD);

        assertEquals("legacy-hero", migrated.getCharacter().getId());
        assertEquals("Nara", migrated.getCharacter().getName());
        assertEquals(2, migrated.getCharacter().getLevel());
        assertEquals(1, migrated.getCharacter().getUnspentSkillPoints());
        assertEquals(0, migrated.getCharacter().getUnspentSpecializationPoints());
        assertEquals(new WorldPosition(7, 3), migrated.getPosition());
        assertEquals(new WorldPosition(7, 3), migrated.getExplorationProgress().getCurrentPosition());
        assertTrue(migrated.getExplorationProgress().hasVisited(new WorldPosition(7, 3)));
        assertTrue(migrated.getExplorationProgress().getDiscoveredLocationIds().isEmpty());
        assertEquals(0, migrated.getExplorationProgress().getTraveledHours());
        assertEquals(0, migrated.getExplorationProgress().getEventCount());
        assertFalse(migrated.getNarrativeProgress().isStarted());
        assertEquals(WorldMemory.empty(), migrated.getWorldMemory());
        assertEquals(NpcRosterProgress.empty(), migrated.getNpcRosterProgress());
        assertEquals(FactionProgress.empty(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
        assertEquals(0, migrated.getProceduralProgress().getGeneratedCount());
        assertEquals(
                SaveGame.deriveProceduralSeed("main-slot", "legacy-hero", 100L),
                migrated.getProceduralProgress().getWorldSeed()
        );
    }

    @Test
    public void migratesSchemaTwoWithoutLosingExploration() {
        JsonObject legacy = JsonParser.parseString(LEGACY_V1_PAYLOAD).getAsJsonObject();
        legacy.addProperty("schemaVersion", 2);
        JsonObject exploration = new JsonObject();
        exploration.add("currentPosition", JsonParser.parseString("{\"x\":8,\"y\":3}"));
        exploration.add("visitedCells", JsonParser.parseString("[\"7:3\",\"8:3\"]"));
        exploration.add("discoveredLocations", JsonParser.parseString("[\"lantern-bridge\"]"));
        exploration.addProperty("traveledHours", 4);
        exploration.addProperty("eventCount", 2);
        legacy.add("exploration", exploration);

        SaveGame migrated = codec.decode(legacy.toString());

        assertEquals(new WorldPosition(8, 3), migrated.getExplorationProgress().getCurrentPosition());
        assertTrue(migrated.getExplorationProgress().hasDiscoveredLocation("lantern-bridge"));
        assertEquals(4, migrated.getExplorationProgress().getTraveledHours());
        assertFalse(migrated.getNarrativeProgress().isStarted());
        assertEquals(WorldMemory.empty(), migrated.getWorldMemory());
        assertEquals(NpcRosterProgress.empty(), migrated.getNpcRosterProgress());
        assertEquals(FactionProgress.empty(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
    }

    @Test
    public void migratesSchemaThreeWithoutLosingNarrative() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 3);
        legacy.remove("worldMemory");
        legacy.remove("npcRoster");
        legacy.remove("factions");
        legacy.remove("inventory");

        SaveGame migrated = codec.decode(legacy.toString());

        assertEquals(current.getCharacter().getName(), migrated.getCharacter().getName());
        assertEquals(current.getExplorationProgress(), migrated.getExplorationProgress());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(WorldMemory.empty(), migrated.getWorldMemory());
        assertEquals(NpcRosterProgress.empty(), migrated.getNpcRosterProgress());
        assertEquals(FactionProgress.empty(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
    }

    @Test
    public void migratesSchemaFourWithoutLosingWorldMemory() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 4);
        legacy.remove("npcRoster");
        legacy.remove("factions");
        legacy.remove("inventory");

        SaveGame migrated = codec.decode(legacy.toString());

        assertEquals(current.getCharacter().getName(), migrated.getCharacter().getName());
        assertEquals(current.getExplorationProgress(), migrated.getExplorationProgress());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(current.getWorldMemory(), migrated.getWorldMemory());
        assertEquals(NpcRosterProgress.empty(), migrated.getNpcRosterProgress());
        assertEquals(FactionProgress.empty(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
    }

    @Test
    public void migratesSchemaFiveWithoutLosingNpcRelationships() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 5);
        legacy.remove("factions");
        legacy.remove("inventory");

        SaveGame migrated = codec.decode(legacy.toString());

        assertEquals(current.getCharacter().getName(), migrated.getCharacter().getName());
        assertEquals(current.getExplorationProgress(), migrated.getExplorationProgress());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(current.getWorldMemory(), migrated.getWorldMemory());
        assertEquals(current.getNpcRosterProgress(), migrated.getNpcRosterProgress());
        assertEquals(FactionProgress.empty(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
    }

    @Test
    public void migratesSchemaSixWithoutLosingFactionProgress() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 6);
        legacy.remove("inventory");

        SaveGame migrated = codec.decode(legacy.toString());

        assertEquals(current.getCharacter().getName(), migrated.getCharacter().getName());
        assertEquals(current.getExplorationProgress(), migrated.getExplorationProgress());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(current.getWorldMemory(), migrated.getWorldMemory());
        assertEquals(current.getNpcRosterProgress(), migrated.getNpcRosterProgress());
        assertEquals(current.getFactionProgress(), migrated.getFactionProgress());
        assertEquals(InventoryProgress.empty(), migrated.getInventoryProgress());
    }

    @Test
    public void migratesSchemaSevenWithRetroactiveProgressionPointsOnlyOnce() {
        JsonObject legacy = JsonParser.parseString(LEGACY_V1_PAYLOAD).getAsJsonObject();
        legacy.addProperty("schemaVersion", 7);
        JsonObject character = legacy.getAsJsonObject("character");
        character.addProperty("level", 10);
        legacy.add("inventory", JsonParser.parseString("{\"quantities\":{},\"equipment\":{},\"discoveredItems\":[],\"history\":[]}"));

        SaveGame migrated = codec.decode(legacy.toString());
        String upgradedPayload = codec.encode(migrated);
        SaveGame restoredAgain = codec.decode(upgradedPayload);

        assertEquals(5, migrated.getCharacter().getUnspentSkillPoints());
        assertEquals(2, migrated.getCharacter().getUnspentSpecializationPoints());
        assertEquals(5, restoredAgain.getCharacter().getUnspentSkillPoints());
        assertEquals(2, restoredAgain.getCharacter().getUnspentSpecializationPoints());
    }

    @Test
    public void migratesSchemaEightIntoStableEmptyProceduralProgressOnlyOnce() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 8);
        legacy.remove("procedural");

        SaveGame migrated = codec.decode(legacy.toString());
        SaveGame restoredAgain = codec.decode(codec.encode(migrated));
        long expectedSeed = SaveGame.deriveProceduralSeed(
                current.getSlotId(),
                current.getCharacter().getId(),
                current.getCreatedAtEpochMillis()
        );

        assertEquals(expectedSeed, migrated.getProceduralProgress().getWorldSeed());
        assertEquals(0, migrated.getProceduralProgress().getGeneratedCount());
        assertEquals(current.getCharacter().getSpecializations(), migrated.getCharacter().getSpecializations());
        assertEquals(current.getExplorationProgress(), migrated.getExplorationProgress());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(current.getWorldMemory(), migrated.getWorldMemory());
        assertEquals(current.getNpcRosterProgress(), migrated.getNpcRosterProgress());
        assertEquals(current.getFactionProgress(), migrated.getFactionProgress());
        assertEquals(current.getInventoryProgress(), migrated.getInventoryProgress());
        assertEquals(migrated.getProceduralProgress(), restoredAgain.getProceduralProgress());
    }

    @Test
    public void migratesSchemaNineIntoEmptyCampaignWithoutLosingExistingProgress() {
        SaveGame current = saveWithAllProgress();
        JsonObject legacy = JsonParser.parseString(codec.encode(current)).getAsJsonObject();
        legacy.addProperty("schemaVersion", 9);
        legacy.remove("campaign");

        SaveGame migrated = codec.decode(legacy.toString());

        assertFalse(migrated.getCampaignProgress().isStarted());
        assertEquals(current.getNarrativeProgress(), migrated.getNarrativeProgress());
        assertEquals(current.getWorldMemory(), migrated.getWorldMemory());
        assertEquals(current.getProceduralProgress(), migrated.getProceduralProgress());
    }

    @Test
    public void roundTripPreservesCurrentSchemaExplorationData() {
        ExplorationProgress exploration = ExplorationProgress.initial(new WorldPosition(5, 4))
                .arriveAt(new WorldPosition(6, 4), "lantern-bridge", 2, true)
                .arriveAt(new WorldPosition(6, 5), "silent-ruins", 3, false);
        SaveGame original = saveWithAllProgress(exploration);

        String payload = codec.encode(original);
        SaveGame restored = codec.decode(payload);

        assertEquals(10, JsonParser.parseString(payload).getAsJsonObject().get("schemaVersion").getAsInt());
        assertEquals(original.getSlotId(), restored.getSlotId());
        assertEquals(original.getCharacter().getName(), restored.getCharacter().getName());
        assertEquals(original.getPosition(), restored.getPosition());
        assertEquals(exploration, restored.getExplorationProgress());
        assertEquals(original.getNarrativeProgress(), restored.getNarrativeProgress());
        assertEquals(original.getCampaignProgress(), restored.getCampaignProgress());
        assertEquals(original.getWorldMemory(), restored.getWorldMemory());
        assertEquals(original.getNpcRosterProgress(), restored.getNpcRosterProgress());
        assertEquals(original.getFactionProgress(), restored.getFactionProgress());
        assertEquals(original.getInventoryProgress(), restored.getInventoryProgress());
        assertEquals(original.getProceduralProgress(), restored.getProceduralProgress());
        assertEquals(original.getCharacter().getTalents(), restored.getCharacter().getTalents());
        assertEquals(
                original.getCharacter().getSpecializations(),
                restored.getCharacter().getSpecializations()
        );
        assertEquals(
                original.getCharacter().getUnspentSkillPoints(),
                restored.getCharacter().getUnspentSkillPoints()
        );
        assertEquals(
                original.getCharacter().getUnspentSpecializationPoints(),
                restored.getCharacter().getUnspentSpecializationPoints()
        );
        assertEquals("exploration", restored.getLastScreen());
        assertEquals(1_000L, restored.getCreatedAtEpochMillis());
        assertEquals(2_000L, restored.getUpdatedAtEpochMillis());
    }

    @Test(expected = SaveStorageException.class)
    public void rejectsUnsupportedFutureSchema() {
        codec.decode(LEGACY_V1_PAYLOAD.replace("\"schemaVersion\": 1", "\"schemaVersion\": 99"));
    }

    @Test(expected = SaveStorageException.class)
    public void rejectsIncompletePayload() {
        codec.decode("{\"schemaVersion\":2,\"slotId\":\"main-slot\"}");
    }

    private CharacterProfile character() {
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        attributes.put(Attribute.STRENGTH, 3);
        attributes.put(Attribute.AGILITY, 3);
        attributes.put(Attribute.VIGOR, 3);
        attributes.put(Attribute.INTELLECT, 2);
        attributes.put(Attribute.PERCEPTION, 2);
        attributes.put(Attribute.PRESENCE, 1);
        return CharacterProfile.restore(
                "current-hero",
                "Nara",
                Appearance.defaultAppearance(),
                Origin.WARDEN,
                attributes,
                EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL),
                Talent.RESOURCEFUL,
                EnumSet.of(Talent.RESOURCEFUL, Talent.TOUGH),
                EnumSet.of(Specialization.WAYFINDER),
                Flaw.NAIVE,
                5,
                25,
                2,
                0,
                1,
                0,
                35,
                12
        );
    }

    private NarrativeProgress narrativeProgress() {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("bridge-crisis", QuestProgress.completed("evidence"));
        return NarrativeProgress.restore(
                "bridge-bell-demo",
                "ending-accord",
                new LinkedHashSet<>(Arrays.asList("proof-found", "bridge-saved")),
                Arrays.asList("inspect-seal", "present-proof"),
                quests,
                "accord"
        );
    }

    private NarrativeProgress campaignProgress() {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("campaign-heart-of-the-veil", QuestProgress.active());
        return NarrativeProgress.restore(
                "campaign-veil-of-ashes",
                "campaign-broken-heart",
                new LinkedHashSet<>(Collections.singletonList("campaign-alliance-league")),
                Arrays.asList("campaign-recruit-maelis", "campaign-support-league"),
                quests,
                ""
        );
    }

    private SaveGame saveWithAllProgress() {
        ExplorationProgress exploration = ExplorationProgress.initial(new WorldPosition(5, 4))
                .arriveAt(new WorldPosition(6, 4), "lantern-bridge", 2, true);
        return saveWithAllProgress(exploration);
    }

    private SaveGame saveWithAllProgress(ExplorationProgress exploration) {
        return new SaveGame(
                SaveGame.MAIN_SLOT_ID,
                character(),
                new WorldPosition(5, 4),
                exploration,
                narrativeProgress(),
                campaignProgress(),
                worldMemory(),
                npcRosterProgress(),
                factionProgress(),
                inventoryProgress(),
                proceduralProgress(),
                "exploration",
                1_000L,
                2_000L
        );
    }

    private WorldMemory worldMemory() {
        LinkedHashMap<String, NpcStatus> npcs = new LinkedHashMap<>();
        npcs.put("watcher-iara", NpcStatus.ALIVE);
        LinkedHashMap<String, CityStatus> cities = new LinkedHashMap<>();
        cities.put("lantern-bridge", CityStatus.SAVED);
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("bridge-crisis", QuestProgress.completed("evidence"));
        LinkedHashMap<String, ImportantDecision> decisions = new LinkedHashMap<>();
        decisions.put(
                "bridge-verdict",
                new ImportantDecision("reopen-with-evidence", "A ponte foi reaberta com provas.")
        );
        return WorldMemory.restore(
                npcs,
                cities,
                quests,
                new LinkedHashSet<>(Collections.singletonList("broken-seal-conspiracy")),
                new LinkedHashSet<>(Collections.singletonList("merchant-sera")),
                new LinkedHashSet<>(Collections.singletonList("forged-seal-mold")),
                decisions,
                Arrays.asList(
                        new WorldMemoryEvent(
                                1,
                                WorldMemoryEventType.NPC_STATUS,
                                "watcher-iara",
                                "",
                                "ALIVE",
                                "test",
                                "Iara sobreviveu."
                        ),
                        new WorldMemoryEvent(
                                2,
                                WorldMemoryEventType.CITY_STATUS,
                                "lantern-bridge",
                                "",
                                "SAVED",
                                "test",
                                "A ponte foi salva."
                        )
                )
        );
    }

    private NpcRosterProgress npcRosterProgress() {
        LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>();
        objectives.put("protect-refugees", NpcObjectiveStatus.FULFILLED);
        NpcRelationshipState brann = NpcRelationshipState.restore(
                "brann-varo",
                45,
                CompanionStatus.HELPING,
                objectives,
                new LinkedHashSet<>(Collections.singletonList("brann-defend-refugees"))
        );
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put("brann-varo", brann);
        return NpcRosterProgress.restore(
                relationships,
                Arrays.asList(
                        new NpcRelationshipEvent(
                                1,
                                NpcRelationshipEventType.RECRUITED,
                                "brann-varo",
                                "recruit-brann-varo",
                                0,
                                0,
                                CompanionStatus.AVAILABLE,
                                CompanionStatus.ACTIVE,
                                "Brann aceitou acompanhar o jogador."
                        ),
                        new NpcRelationshipEvent(
                                2,
                                NpcRelationshipEventType.HELP_OFFERED,
                                "brann-varo",
                                "brann-defend-refugees",
                                0,
                                45,
                                CompanionStatus.ACTIVE,
                                CompanionStatus.HELPING,
                                "Brann decidiu ajudar ativamente."
                        )
                )
        );
    }

    private FactionProgress factionProgress() {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        reputations.put("free-route-league", 70);
        reputations.put("lantern-concord", -35);
        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        missions.put("mission-open-charter", FactionMissionStatus.COMPLETED);
        LinkedHashMap<String, FactionConflictState> conflicts = new LinkedHashMap<>();
        conflicts.put(
                "frontier-charter",
                FactionConflictState.restore(
                        "frontier-charter",
                        FactionConflictStatus.RESOLVED,
                        "free-route-league"
                )
        );
        LinkedHashMap<String, PoliticalConsequence> consequences = new LinkedHashMap<>();
        consequences.put(
                "frontier-government",
                new PoliticalConsequence("open-charter", "Os mapas e conselhos ficaram livres.")
        );
        return FactionProgress.restore(
                reputations,
                missions,
                conflicts,
                consequences,
                new LinkedHashSet<>(Collections.singletonList("endorse-free-route-league")),
                Arrays.asList(
                        new FactionEvent(
                                1,
                                FactionEventType.REPUTATION_CHANGED,
                                "free-route-league",
                                "endorse-free-route-league",
                                "0",
                                "30",
                                "A Liga recebeu apoio."
                        ),
                        new FactionEvent(
                                2,
                                FactionEventType.POLITICAL_OUTCOME,
                                "frontier-government",
                                "complete-mission-open-charter",
                                "",
                                "open-charter",
                                "Os mapas e conselhos ficaram livres."
                        )
                )
        );
    }

    private InventoryProgress inventoryProgress() {
        LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();
        quantities.put("iron-longsword", 1);
        quantities.put("healing-draught", 2);
        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        equipment.put(EquipmentSlot.MAIN_HAND, "iron-longsword");
        LinkedHashSet<String> discoveries = new LinkedHashSet<>(quantities.keySet());
        return InventoryProgress.restore(
                quantities,
                equipment,
                discoveries,
                Arrays.asList(
                        new InventoryEvent(
                                1,
                                InventoryEventType.ITEM_ADDED,
                                "iron-longsword",
                                "test",
                                null,
                                0,
                                1,
                                "Espada recebida."
                        ),
                        new InventoryEvent(
                                2,
                                InventoryEventType.EQUIPPED,
                                "iron-longsword",
                                "test",
                                EquipmentSlot.MAIN_HAND,
                                1,
                                1,
                                "Espada equipada."
                        )
                )
        );
    }

    private ProceduralProgress proceduralProgress() {
        LinkedHashMap<String, String> details = new LinkedHashMap<>();
        details.put("Bioma", "Estradas da Fronteira");
        details.put("Nível de referência", "5");
        ProceduralRecord record = new ProceduralRecord(
                1,
                ProceduralContentType.TREASURE,
                991L,
                "treasure-r3",
                "Bússola de Âmbar",
                "Um tesouro de prova reproduzível.",
                details
        );
        return ProceduralProgress.initial(123456789L).append(record);
    }
}
