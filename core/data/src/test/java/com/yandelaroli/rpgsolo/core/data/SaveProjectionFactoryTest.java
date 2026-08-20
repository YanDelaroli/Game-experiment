package com.yandelaroli.rpgsolo.core.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionEventType;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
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
import com.yandelaroli.rpgsolo.core.model.PoliticalConsequence;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEventType;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;

public class SaveProjectionFactoryTest {
    private final SaveProjectionFactory factory = new SaveProjectionFactory();

    @Test
    public void projectsEveryRequiredOfflineDomainFromOneRichSave() {
        SaveProjection projection = factory.create(richSave());

        assertEquals("projection-test", projection.getSlotId());
        assertEquals(2_000L, projection.getSaveUpdatedAt());
        assertEquals("Edda", projection.getCharacter().getName());
        assertEquals(2, projection.getInventoryItems().size());
        assertEquals(1, projection.getEquipment().size());
        assertEquals(12, projection.getWorldFacts().size());
        assertEquals(2, projection.getNpcs().size());
        assertEquals(4, projection.getQuests().size());
        assertEquals(2, projection.getFactions().size());
        assertEquals(13, projection.getHistory().size());

        SaveProjection.NpcRow worldOnlyNpc = projection.getNpcs().stream()
                .filter(row -> row.getNpcId().equals("watcher-iara"))
                .findFirst()
                .orElseThrow();
        assertEquals("ALIVE", worldOnlyNpc.getWorldStatus());
        assertFalse(worldOnlyNpc.isTracksRelationship());

        SaveProjection.NpcRow companion = projection.getNpcs().stream()
                .filter(row -> row.getNpcId().equals("brann-varo"))
                .findFirst()
                .orElseThrow();
        assertTrue(companion.isTracksRelationship());
        assertEquals(45, companion.getApproval());
        assertEquals("HELPING", companion.getCompanionStatus());

        assertTrue(projection.getQuests().stream().anyMatch(
                row -> row.getScope().equals("NARRATIVE") && row.getOutcomeId().equals("evidence")
        ));
        assertTrue(projection.getQuests().stream().anyMatch(
                row -> row.getScope().equals("CAMPAIGN") && row.getStatus().equals("ACTIVE")
        ));
        assertTrue(projection.getQuests().stream().anyMatch(
                row -> row.getScope().equals("WORLD") && row.getStatus().equals("COMPLETED")
        ));
        assertTrue(projection.getQuests().stream().anyMatch(
                row -> row.getScope().equals("FACTION") && row.getStatus().equals("COMPLETED")
        ));
        assertEquals(7, projection.getHistory().stream().map(SaveProjection.HistoryRow::getDomain)
                .distinct().count());
    }

    @Test
    public void projectionIsDeterministicAndDefensivelyImmutable() {
        SaveGame save = richSave();
        SaveProjection first = factory.create(save);
        SaveProjection second = factory.create(save);

        assertEquals(first.getWorldFacts().size(), second.getWorldFacts().size());
        for (int index = 0; index < first.getWorldFacts().size(); index++) {
            assertEquals(first.getWorldFacts().get(index).getType(), second.getWorldFacts().get(index).getType());
            assertEquals(first.getWorldFacts().get(index).getSubjectId(), second.getWorldFacts().get(index).getSubjectId());
            assertEquals(first.getWorldFacts().get(index).getValue(), second.getWorldFacts().get(index).getValue());
        }
        assertThrows(UnsupportedOperationException.class, () -> first.getQuests().clear());
        assertThrows(UnsupportedOperationException.class, () -> first.getHistory().clear());
    }

    @Test
    public void newGameStillCreatesValidMinimalIndexes() {
        SaveProjection projection = factory.create(SaveGame.newGame(character()));

        assertEquals(1, projection.getWorldFacts().stream()
                .filter(row -> row.getType().equals("EXPLORATION_POSITION")).count());
        assertEquals(1, projection.getWorldFacts().stream()
                .filter(row -> row.getType().equals("PROCEDURAL_STATE")).count());
        assertTrue(projection.getInventoryItems().isEmpty());
        assertTrue(projection.getNpcs().isEmpty());
        assertTrue(projection.getQuests().isEmpty());
        assertTrue(projection.getHistory().isEmpty());
    }

    @Test
    public void storageReportOnlyPassesWhenCanonicalAndProjectionAreCoherent() {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<>();
        counts.put(OfflineStorageReport.CHARACTERS, 1);
        OfflineStorageReport healthy = new OfflineStorageReport(
                "slot", 2, 1, true, true, 10L, counts, Collections.emptyList()
        );
        OfflineStorageReport broken = new OfflineStorageReport(
                "slot", 2, 1, true, false, 10L, counts,
                Collections.singletonList("índice ausente")
        );

        assertTrue(healthy.isHealthy());
        assertFalse(broken.isHealthy());
        assertThrows(UnsupportedOperationException.class, () -> healthy.getRecordCounts().clear());
        assertThrows(UnsupportedOperationException.class, () -> broken.getValidationIssues().clear());
    }

    private SaveGame richSave() {
        ExplorationProgress exploration = ExplorationProgress.initial(new WorldPosition(5, 4))
                .arriveAt(new WorldPosition(6, 4), "lantern-bridge", 2, true);
        return new SaveGame(
                "projection-test",
                character(),
                new WorldPosition(5, 4),
                exploration,
                narrative(),
                campaign(),
                world(),
                npcs(),
                factions(),
                inventory(),
                procedural(),
                "game",
                1_000L,
                2_000L
        );
    }

    private CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Edda")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }

    private NarrativeProgress narrative() {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("bridge-crisis", QuestProgress.completed("evidence"));
        return NarrativeProgress.restore(
                "bridge-demo",
                "ending-accord",
                new LinkedHashSet<>(Collections.singletonList("proof-found")),
                Arrays.asList("inspect-seal", "present-proof"),
                quests,
                "accord"
        );
    }

    private NarrativeProgress campaign() {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("campaign-heart", QuestProgress.active());
        return NarrativeProgress.restore(
                "campaign-veil-of-ashes",
                "campaign-broken-heart",
                new LinkedHashSet<>(),
                Arrays.asList("campaign-recruit-maelis", "campaign-support-league"),
                quests,
                ""
        );
    }

    private WorldMemory world() {
        LinkedHashMap<String, NpcStatus> npcs = new LinkedHashMap<>();
        npcs.put("watcher-iara", NpcStatus.ALIVE);
        LinkedHashMap<String, CityStatus> cities = new LinkedHashMap<>();
        cities.put("lantern-bridge", CityStatus.SAVED);
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        quests.put("bridge-crisis", QuestProgress.completed("evidence"));
        LinkedHashMap<String, ImportantDecision> decisions = new LinkedHashMap<>();
        decisions.put("bridge-verdict", new ImportantDecision("reopen", "A ponte foi reaberta."));
        return WorldMemory.restore(
                npcs,
                cities,
                quests,
                new LinkedHashSet<>(Collections.singletonList("broken-seal")),
                new LinkedHashSet<>(Collections.singletonList("merchant-sera")),
                new LinkedHashSet<>(Collections.singletonList("seal-mold")),
                decisions,
                Arrays.asList(
                        new WorldMemoryEvent(
                                1, WorldMemoryEventType.NPC_STATUS, "watcher-iara", "", "ALIVE",
                                "test", "Iara sobreviveu."
                        ),
                        new WorldMemoryEvent(
                                2, WorldMemoryEventType.CITY_STATUS, "lantern-bridge", "", "SAVED",
                                "test", "A ponte foi salva."
                        )
                )
        );
    }

    private NpcRosterProgress npcs() {
        LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>();
        objectives.put("protect-refugees", NpcObjectiveStatus.FULFILLED);
        NpcRelationshipState brann = NpcRelationshipState.restore(
                "brann-varo",
                45,
                CompanionStatus.HELPING,
                objectives,
                new LinkedHashSet<>(Collections.singletonList("brann-help"))
        );
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        relationships.put("brann-varo", brann);
        return NpcRosterProgress.restore(
                relationships,
                Arrays.asList(
                        new NpcRelationshipEvent(
                                1, NpcRelationshipEventType.RECRUITED, "brann-varo", "recruit",
                                0, 0, CompanionStatus.AVAILABLE, CompanionStatus.ACTIVE,
                                "Brann entrou no grupo."
                        ),
                        new NpcRelationshipEvent(
                                2, NpcRelationshipEventType.HELP_OFFERED, "brann-varo", "brann-help",
                                0, 45, CompanionStatus.ACTIVE, CompanionStatus.HELPING,
                                "Brann decidiu ajudar."
                        )
                )
        );
    }

    private FactionProgress factions() {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        reputations.put("free-route-league", 70);
        reputations.put("lantern-concord", -35);
        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        missions.put("open-charter", FactionMissionStatus.COMPLETED);
        LinkedHashMap<String, FactionConflictState> conflicts = new LinkedHashMap<>();
        conflicts.put(
                "frontier-charter",
                FactionConflictState.restore(
                        "frontier-charter", FactionConflictStatus.RESOLVED, "free-route-league"
                )
        );
        LinkedHashMap<String, PoliticalConsequence> consequences = new LinkedHashMap<>();
        consequences.put("government", new PoliticalConsequence("open", "Conselhos livres."));
        return FactionProgress.restore(
                reputations,
                missions,
                conflicts,
                consequences,
                new LinkedHashSet<>(Collections.singletonList("endorse-league")),
                Arrays.asList(
                        new FactionEvent(
                                1, FactionEventType.REPUTATION_CHANGED, "free-route-league",
                                "endorse-league", "0", "30", "A Liga recebeu apoio."
                        ),
                        new FactionEvent(
                                2, FactionEventType.POLITICAL_OUTCOME, "government",
                                "open-charter", "", "open", "O governo mudou."
                        )
                )
        );
    }

    private InventoryProgress inventory() {
        LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();
        quantities.put("iron-sword", 1);
        quantities.put("healing-draught", 2);
        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        equipment.put(EquipmentSlot.MAIN_HAND, "iron-sword");
        return InventoryProgress.restore(
                quantities,
                equipment,
                new LinkedHashSet<>(quantities.keySet()),
                Arrays.asList(
                        new InventoryEvent(
                                1, InventoryEventType.ITEM_ADDED, "iron-sword", "test", null,
                                0, 1, "Espada recebida."
                        ),
                        new InventoryEvent(
                                2, InventoryEventType.EQUIPPED, "iron-sword", "test",
                                EquipmentSlot.MAIN_HAND, 1, 1, "Espada equipada."
                        )
                )
        );
    }

    private ProceduralProgress procedural() {
        LinkedHashMap<String, String> details = new LinkedHashMap<>();
        details.put("Bioma", "Fronteira");
        ProceduralRecord record = new ProceduralRecord(
                1, ProceduralContentType.TREASURE, 99L, "treasure-99", "Bússola",
                "Tesouro reproduzível.", details
        );
        return ProceduralProgress.initial(123L).append(record);
    }
}
