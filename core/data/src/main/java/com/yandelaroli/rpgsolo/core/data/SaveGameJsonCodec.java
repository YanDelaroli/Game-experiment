package com.yandelaroli.rpgsolo.core.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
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
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Specialization;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEventType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class SaveGameJsonCodec {
    private static final Gson GSON = new Gson();
    private static final int SCHEMA_VERSION = 10;
    private static final int OLDEST_SUPPORTED_SCHEMA_VERSION = 1;

    String encode(SaveGame saveGame) {
        JsonObject root = new JsonObject();
        root.addProperty("schemaVersion", SCHEMA_VERSION);
        root.addProperty("slotId", saveGame.getSlotId());
        root.addProperty("lastScreen", saveGame.getLastScreen());
        root.addProperty("createdAt", saveGame.getCreatedAtEpochMillis());
        root.addProperty("updatedAt", saveGame.getUpdatedAtEpochMillis());
        root.add("position", encodePosition(saveGame.getPosition()));
        root.add("exploration", encodeExploration(saveGame.getExplorationProgress()));
        root.add("narrative", encodeNarrative(saveGame.getNarrativeProgress()));
        root.add("campaign", encodeNarrative(saveGame.getCampaignProgress()));
        root.add("worldMemory", encodeWorldMemory(saveGame.getWorldMemory()));
        root.add("npcRoster", encodeNpcRoster(saveGame.getNpcRosterProgress()));
        root.add("factions", encodeFactionProgress(saveGame.getFactionProgress()));
        root.add("inventory", encodeInventoryProgress(saveGame.getInventoryProgress()));
        root.add("procedural", encodeProceduralProgress(saveGame.getProceduralProgress()));
        root.add("character", encodeCharacter(saveGame.getCharacter()));
        return GSON.toJson(root);
    }

    SaveGame decode(String payload) {
        try {
            JsonObject root = JsonParser.parseString(payload).getAsJsonObject();
            int version = required(root, "schemaVersion").getAsInt();
            if (version < OLDEST_SUPPORTED_SCHEMA_VERSION || version > SCHEMA_VERSION) {
                throw new SaveStorageException("Versão de save ainda não suportada: " + version);
            }

            String slotId = required(root, "slotId").getAsString();
            long createdAt = required(root, "createdAt").getAsLong();
            long updatedAt = required(root, "updatedAt").getAsLong();
            JsonObject positionJson = required(root, "position").getAsJsonObject();
            WorldPosition position = decodePosition(positionJson);
            CharacterProfile character = decodeCharacter(
                    required(root, "character").getAsJsonObject(),
                    version
            );
            ExplorationProgress exploration = version >= 2 && root.has("exploration")
                    ? decodeExploration(required(root, "exploration").getAsJsonObject())
                    : ExplorationProgress.initial(position);
            NarrativeProgress narrative = version >= 3 && root.has("narrative")
                    ? decodeNarrative(required(root, "narrative").getAsJsonObject())
                    : NarrativeProgress.empty();
            NarrativeProgress campaign = version >= 10 && root.has("campaign")
                    ? decodeNarrative(required(root, "campaign").getAsJsonObject())
                    : NarrativeProgress.empty();
            WorldMemory worldMemory = version >= 4 && root.has("worldMemory")
                    ? decodeWorldMemory(required(root, "worldMemory").getAsJsonObject())
                    : WorldMemory.empty();
            NpcRosterProgress npcRoster = version >= 5 && root.has("npcRoster")
                    ? decodeNpcRoster(required(root, "npcRoster").getAsJsonObject())
                    : NpcRosterProgress.empty();
            FactionProgress factionProgress = version >= 6 && root.has("factions")
                    ? decodeFactionProgress(required(root, "factions").getAsJsonObject())
                    : FactionProgress.empty();
            InventoryProgress inventoryProgress = version >= 7 && root.has("inventory")
                    ? decodeInventoryProgress(required(root, "inventory").getAsJsonObject())
                    : InventoryProgress.empty();
            ProceduralProgress proceduralProgress = version >= 9
                    ? decodeProceduralProgress(required(root, "procedural").getAsJsonObject())
                    : ProceduralProgress.initial(SaveGame.deriveProceduralSeed(
                            slotId,
                            character.getId(),
                            createdAt
                    ));

            return new SaveGame(
                    slotId,
                    character,
                    position,
                    exploration,
                    narrative,
                    campaign,
                    worldMemory,
                    npcRoster,
                    factionProgress,
                    inventoryProgress,
                    proceduralProgress,
                    optionalString(root, "lastScreen", "game"),
                    createdAt,
                    updatedAt
            );
        } catch (SaveStorageException error) {
            throw error;
        } catch (RuntimeException error) {
            throw new SaveStorageException("O save local está corrompido ou incompleto.", error);
        }
    }

    private JsonObject encodeCharacter(CharacterProfile character) {
        JsonObject attributes = new JsonObject();
        for (Attribute attribute : Attribute.values()) {
            attributes.addProperty(attribute.name(), character.getBaseAttribute(attribute));
        }

        JsonArray skills = new JsonArray();
        for (Skill skill : character.getTrainedSkills()) {
            skills.add(skill.name());
        }

        JsonArray talents = new JsonArray();
        for (Talent talent : character.getTalents()) {
            talents.add(talent.name());
        }

        JsonArray specializations = new JsonArray();
        for (Specialization specialization : character.getSpecializations()) {
            specializations.add(specialization.name());
        }

        Appearance appearance = character.getAppearance();
        JsonObject appearanceJson = new JsonObject();
        appearanceJson.addProperty("bodyType", appearance.getBodyType().name());
        appearanceJson.addProperty("skinTone", appearance.getSkinTone().name());
        appearanceJson.addProperty("hairStyle", appearance.getHairStyle().name());
        appearanceJson.addProperty("hairColor", appearance.getHairColor().name());

        JsonObject json = new JsonObject();
        json.addProperty("id", character.getId());
        json.addProperty("name", character.getName());
        json.add("appearance", appearanceJson);
        json.addProperty("origin", character.getOrigin().name());
        json.add("attributes", attributes);
        json.add("skills", skills);
        json.addProperty("talent", character.getTalent().name());
        json.add("talents", talents);
        json.add("specializations", specializations);
        json.addProperty("flaw", character.getFlaw().name());
        json.addProperty("level", character.getLevel());
        json.addProperty("experience", character.getExperience());
        json.addProperty("unspentAttributePoints", character.getUnspentAttributePoints());
        json.addProperty("unspentTalentPoints", character.getUnspentTalentPoints());
        json.addProperty("unspentSkillPoints", character.getUnspentSkillPoints());
        json.addProperty("unspentSpecializationPoints", character.getUnspentSpecializationPoints());
        json.addProperty("currentHealth", character.getCurrentHealth());
        json.addProperty("currentEnergy", character.getCurrentEnergy());
        return json;
    }

    private CharacterProfile decodeCharacter(JsonObject json, int schemaVersion) {
        JsonObject appearanceJson = required(json, "appearance").getAsJsonObject();
        Appearance appearance = new Appearance(
                Appearance.BodyType.valueOf(required(appearanceJson, "bodyType").getAsString()),
                Appearance.SkinTone.valueOf(required(appearanceJson, "skinTone").getAsString()),
                Appearance.HairStyle.valueOf(required(appearanceJson, "hairStyle").getAsString()),
                Appearance.HairColor.valueOf(required(appearanceJson, "hairColor").getAsString())
        );

        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        JsonObject attributesJson = required(json, "attributes").getAsJsonObject();
        for (Attribute attribute : Attribute.values()) {
            attributes.put(attribute, required(attributesJson, attribute.name()).getAsInt());
        }

        EnumSet<Skill> skills = EnumSet.noneOf(Skill.class);
        JsonArray skillsJson = required(json, "skills").getAsJsonArray();
        for (JsonElement skill : skillsJson) {
            skills.add(Skill.valueOf(skill.getAsString()));
        }

        Talent primaryTalent = Talent.valueOf(required(json, "talent").getAsString());
        EnumSet<Talent> talents = EnumSet.of(primaryTalent);
        EnumSet<Specialization> specializations = EnumSet.noneOf(Specialization.class);
        int level = required(json, "level").getAsInt();
        int unspentSkillPoints;
        int unspentSpecializationPoints;
        if (schemaVersion >= 8) {
            talents.clear();
            for (JsonElement talent : required(json, "talents").getAsJsonArray()) {
                talents.add(Talent.valueOf(talent.getAsString()));
            }
            talents.add(primaryTalent);
            for (JsonElement specialization : required(json, "specializations").getAsJsonArray()) {
                specializations.add(Specialization.valueOf(specialization.getAsString()));
            }
            unspentSkillPoints = required(json, "unspentSkillPoints").getAsInt();
            unspentSpecializationPoints = required(json, "unspentSpecializationPoints").getAsInt();
        } else {
            unspentSkillPoints = CharacterProfile.skillPointsEarnedThroughLevel(level);
            unspentSpecializationPoints = CharacterProfile.specializationPointsEarnedThroughLevel(level);
        }

        return CharacterProfile.restore(
                required(json, "id").getAsString(),
                required(json, "name").getAsString(),
                appearance,
                Origin.valueOf(required(json, "origin").getAsString()),
                attributes,
                skills,
                primaryTalent,
                talents,
                specializations,
                Flaw.valueOf(required(json, "flaw").getAsString()),
                level,
                required(json, "experience").getAsInt(),
                required(json, "unspentAttributePoints").getAsInt(),
                required(json, "unspentTalentPoints").getAsInt(),
                unspentSkillPoints,
                unspentSpecializationPoints,
                required(json, "currentHealth").getAsInt(),
                required(json, "currentEnergy").getAsInt()
        );
    }

    private JsonObject encodePosition(WorldPosition position) {
        JsonObject json = new JsonObject();
        json.addProperty("x", position.getX());
        json.addProperty("y", position.getY());
        return json;
    }

    private WorldPosition decodePosition(JsonObject json) {
        return new WorldPosition(required(json, "x").getAsInt(), required(json, "y").getAsInt());
    }

    private JsonObject encodeExploration(ExplorationProgress progress) {
        JsonObject json = new JsonObject();
        json.add("currentPosition", encodePosition(progress.getCurrentPosition()));
        json.add("visitedCells", encodeStrings(progress.getVisitedCellKeys()));
        json.add("discoveredLocations", encodeStrings(progress.getDiscoveredLocationIds()));
        json.addProperty("traveledHours", progress.getTraveledHours());
        json.addProperty("eventCount", progress.getEventCount());
        return json;
    }

    private ExplorationProgress decodeExploration(JsonObject json) {
        return ExplorationProgress.restore(
                decodePosition(required(json, "currentPosition").getAsJsonObject()),
                decodeStrings(required(json, "visitedCells").getAsJsonArray()),
                decodeStrings(required(json, "discoveredLocations").getAsJsonArray()),
                optionalInt(json, "traveledHours", 0),
                optionalInt(json, "eventCount", 0)
        );
    }

    private JsonObject encodeNarrative(NarrativeProgress progress) {
        JsonObject json = new JsonObject();
        json.addProperty("storyId", progress.getStoryId());
        json.addProperty("currentSceneId", progress.getCurrentSceneId());
        json.add("flags", encodeStrings(progress.getFlags()));
        json.add("decisions", encodeStrings(progress.getDecisionIds()));
        JsonObject quests = new JsonObject();
        for (Map.Entry<String, QuestProgress> entry : progress.getQuests().entrySet()) {
            JsonObject quest = new JsonObject();
            quest.addProperty("status", entry.getValue().getStatus().name());
            quest.addProperty("outcomeId", entry.getValue().getOutcomeId());
            quests.add(entry.getKey(), quest);
        }
        json.add("quests", quests);
        json.addProperty("endingId", progress.getEndingId());
        return json;
    }

    private NarrativeProgress decodeNarrative(JsonObject json) {
        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        JsonObject questsJson = required(json, "quests").getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : questsJson.entrySet()) {
            JsonObject quest = entry.getValue().getAsJsonObject();
            quests.put(
                    entry.getKey(),
                    QuestProgress.restore(
                            QuestStatus.valueOf(required(quest, "status").getAsString()),
                            optionalString(quest, "outcomeId", "")
                    )
            );
        }
        return NarrativeProgress.restore(
                optionalString(json, "storyId", ""),
                optionalString(json, "currentSceneId", ""),
                decodeStrings(required(json, "flags").getAsJsonArray()),
                decodeStringList(required(json, "decisions").getAsJsonArray()),
                quests,
                optionalString(json, "endingId", "")
        );
    }

    private JsonObject encodeWorldMemory(WorldMemory memory) {
        JsonObject json = new JsonObject();
        JsonObject npcs = new JsonObject();
        for (Map.Entry<String, NpcStatus> entry : memory.getNpcStatuses().entrySet()) {
            npcs.addProperty(entry.getKey(), entry.getValue().name());
        }
        json.add("npcs", npcs);

        JsonObject cities = new JsonObject();
        for (Map.Entry<String, CityStatus> entry : memory.getCityStatuses().entrySet()) {
            cities.addProperty(entry.getKey(), entry.getValue().name());
        }
        json.add("cities", cities);

        JsonObject quests = new JsonObject();
        for (Map.Entry<String, QuestProgress> entry : memory.getQuests().entrySet()) {
            JsonObject quest = new JsonObject();
            quest.addProperty("status", entry.getValue().getStatus().name());
            quest.addProperty("outcomeId", entry.getValue().getOutcomeId());
            quests.add(entry.getKey(), quest);
        }
        json.add("quests", quests);
        json.add("enemyFactions", encodeStrings(memory.getEnemyFactionIds()));
        json.add("betrayedCharacters", encodeStrings(memory.getBetrayedCharacterIds()));
        json.add("foundItems", encodeStrings(memory.getFoundItemIds()));

        JsonObject decisions = new JsonObject();
        for (Map.Entry<String, ImportantDecision> entry : memory.getImportantDecisions().entrySet()) {
            JsonObject decision = new JsonObject();
            decision.addProperty("outcomeId", entry.getValue().getOutcomeId());
            decision.addProperty("summary", entry.getValue().getSummary());
            decisions.add(entry.getKey(), decision);
        }
        json.add("importantDecisions", decisions);

        JsonArray history = new JsonArray();
        for (WorldMemoryEvent event : memory.getHistory()) {
            JsonObject eventJson = new JsonObject();
            eventJson.addProperty("sequence", event.getSequence());
            eventJson.addProperty("type", event.getType().name());
            eventJson.addProperty("subjectId", event.getSubjectId());
            eventJson.addProperty("previousValue", event.getPreviousValue());
            eventJson.addProperty("newValue", event.getNewValue());
            eventJson.addProperty("sourceId", event.getSourceId());
            eventJson.addProperty("summary", event.getSummary());
            history.add(eventJson);
        }
        json.add("history", history);
        return json;
    }

    private WorldMemory decodeWorldMemory(JsonObject json) {
        LinkedHashMap<String, NpcStatus> npcs = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : required(json, "npcs").getAsJsonObject().entrySet()) {
            npcs.put(entry.getKey(), NpcStatus.valueOf(entry.getValue().getAsString()));
        }

        LinkedHashMap<String, CityStatus> cities = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : required(json, "cities").getAsJsonObject().entrySet()) {
            cities.put(entry.getKey(), CityStatus.valueOf(entry.getValue().getAsString()));
        }

        LinkedHashMap<String, QuestProgress> quests = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : required(json, "quests").getAsJsonObject().entrySet()) {
            JsonObject quest = entry.getValue().getAsJsonObject();
            quests.put(
                    entry.getKey(),
                    QuestProgress.restore(
                            QuestStatus.valueOf(required(quest, "status").getAsString()),
                            optionalString(quest, "outcomeId", "")
                    )
            );
        }

        LinkedHashMap<String, ImportantDecision> decisions = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "importantDecisions").getAsJsonObject().entrySet()) {
            JsonObject decision = entry.getValue().getAsJsonObject();
            decisions.put(
                    entry.getKey(),
                    new ImportantDecision(
                            required(decision, "outcomeId").getAsString(),
                            required(decision, "summary").getAsString()
                    )
            );
        }

        ArrayList<WorldMemoryEvent> history = new ArrayList<>();
        for (JsonElement element : required(json, "history").getAsJsonArray()) {
            JsonObject event = element.getAsJsonObject();
            history.add(new WorldMemoryEvent(
                    required(event, "sequence").getAsInt(),
                    WorldMemoryEventType.valueOf(required(event, "type").getAsString()),
                    required(event, "subjectId").getAsString(),
                    optionalString(event, "previousValue", ""),
                    required(event, "newValue").getAsString(),
                    required(event, "sourceId").getAsString(),
                    required(event, "summary").getAsString()
            ));
        }

        return WorldMemory.restore(
                npcs,
                cities,
                quests,
                decodeStrings(required(json, "enemyFactions").getAsJsonArray()),
                decodeStrings(required(json, "betrayedCharacters").getAsJsonArray()),
                decodeStrings(required(json, "foundItems").getAsJsonArray()),
                decisions,
                history
        );
    }

    private JsonObject encodeNpcRoster(NpcRosterProgress progress) {
        JsonObject json = new JsonObject();
        JsonObject relationships = new JsonObject();
        for (Map.Entry<String, NpcRelationshipState> entry : progress.getRelationships().entrySet()) {
            NpcRelationshipState state = entry.getValue();
            JsonObject stateJson = new JsonObject();
            stateJson.addProperty("approval", state.getApproval());
            stateJson.addProperty("companionStatus", state.getCompanionStatus().name());
            JsonObject objectives = new JsonObject();
            for (Map.Entry<String, NpcObjectiveStatus> objective : state.getObjectives().entrySet()) {
                objectives.addProperty(objective.getKey(), objective.getValue().name());
            }
            stateJson.add("objectives", objectives);
            stateJson.add("resolvedInteractions", encodeStrings(state.getResolvedInteractionIds()));
            relationships.add(entry.getKey(), stateJson);
        }
        json.add("relationships", relationships);

        JsonArray history = new JsonArray();
        for (NpcRelationshipEvent event : progress.getHistory()) {
            JsonObject eventJson = new JsonObject();
            eventJson.addProperty("sequence", event.getSequence());
            eventJson.addProperty("type", event.getType().name());
            eventJson.addProperty("npcId", event.getNpcId());
            eventJson.addProperty("actionId", event.getActionId());
            eventJson.addProperty("approvalBefore", event.getApprovalBefore());
            eventJson.addProperty("approvalAfter", event.getApprovalAfter());
            eventJson.addProperty("statusBefore", event.getStatusBefore().name());
            eventJson.addProperty("statusAfter", event.getStatusAfter().name());
            eventJson.addProperty("summary", event.getSummary());
            history.add(eventJson);
        }
        json.add("history", history);
        return json;
    }

    private NpcRosterProgress decodeNpcRoster(JsonObject json) {
        LinkedHashMap<String, NpcRelationshipState> relationships = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "relationships").getAsJsonObject().entrySet()) {
            JsonObject state = entry.getValue().getAsJsonObject();
            LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> objective
                    : required(state, "objectives").getAsJsonObject().entrySet()) {
                objectives.put(
                        objective.getKey(),
                        NpcObjectiveStatus.valueOf(objective.getValue().getAsString())
                );
            }
            relationships.put(
                    entry.getKey(),
                    NpcRelationshipState.restore(
                            entry.getKey(),
                            required(state, "approval").getAsInt(),
                            CompanionStatus.valueOf(required(state, "companionStatus").getAsString()),
                            objectives,
                            decodeStrings(required(state, "resolvedInteractions").getAsJsonArray())
                    )
            );
        }

        ArrayList<NpcRelationshipEvent> history = new ArrayList<>();
        for (JsonElement element : required(json, "history").getAsJsonArray()) {
            JsonObject event = element.getAsJsonObject();
            history.add(new NpcRelationshipEvent(
                    required(event, "sequence").getAsInt(),
                    NpcRelationshipEventType.valueOf(required(event, "type").getAsString()),
                    required(event, "npcId").getAsString(),
                    required(event, "actionId").getAsString(),
                    required(event, "approvalBefore").getAsInt(),
                    required(event, "approvalAfter").getAsInt(),
                    CompanionStatus.valueOf(required(event, "statusBefore").getAsString()),
                    CompanionStatus.valueOf(required(event, "statusAfter").getAsString()),
                    required(event, "summary").getAsString()
            ));
        }
        return NpcRosterProgress.restore(relationships, history);
    }

    private JsonObject encodeFactionProgress(FactionProgress progress) {
        JsonObject json = new JsonObject();
        JsonObject reputations = new JsonObject();
        for (Map.Entry<String, Integer> entry : progress.getReputations().entrySet()) {
            reputations.addProperty(entry.getKey(), entry.getValue());
        }
        json.add("reputations", reputations);

        JsonObject missions = new JsonObject();
        for (Map.Entry<String, FactionMissionStatus> entry : progress.getMissions().entrySet()) {
            missions.addProperty(entry.getKey(), entry.getValue().name());
        }
        json.add("missions", missions);

        JsonObject conflicts = new JsonObject();
        for (Map.Entry<String, FactionConflictState> entry : progress.getConflicts().entrySet()) {
            JsonObject conflict = new JsonObject();
            conflict.addProperty("status", entry.getValue().getStatus().name());
            conflict.addProperty("dominantFactionId", entry.getValue().getDominantFactionId());
            conflicts.add(entry.getKey(), conflict);
        }
        json.add("conflicts", conflicts);

        JsonObject consequences = new JsonObject();
        for (Map.Entry<String, PoliticalConsequence> entry
                : progress.getPoliticalConsequences().entrySet()) {
            JsonObject consequence = new JsonObject();
            consequence.addProperty("outcomeId", entry.getValue().getOutcomeId());
            consequence.addProperty("summary", entry.getValue().getSummary());
            consequences.add(entry.getKey(), consequence);
        }
        json.add("politicalConsequences", consequences);
        json.add("resolvedActions", encodeStrings(progress.getResolvedActionIds()));

        JsonArray history = new JsonArray();
        for (FactionEvent event : progress.getHistory()) {
            JsonObject eventJson = new JsonObject();
            eventJson.addProperty("sequence", event.getSequence());
            eventJson.addProperty("type", event.getType().name());
            eventJson.addProperty("subjectId", event.getSubjectId());
            eventJson.addProperty("sourceId", event.getSourceId());
            eventJson.addProperty("previousValue", event.getPreviousValue());
            eventJson.addProperty("newValue", event.getNewValue());
            eventJson.addProperty("summary", event.getSummary());
            history.add(eventJson);
        }
        json.add("history", history);
        return json;
    }

    private FactionProgress decodeFactionProgress(JsonObject json) {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "reputations").getAsJsonObject().entrySet()) {
            reputations.put(entry.getKey(), entry.getValue().getAsInt());
        }

        LinkedHashMap<String, FactionMissionStatus> missions = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "missions").getAsJsonObject().entrySet()) {
            missions.put(entry.getKey(), FactionMissionStatus.valueOf(entry.getValue().getAsString()));
        }

        LinkedHashMap<String, FactionConflictState> conflicts = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "conflicts").getAsJsonObject().entrySet()) {
            JsonObject conflict = entry.getValue().getAsJsonObject();
            conflicts.put(
                    entry.getKey(),
                    FactionConflictState.restore(
                            entry.getKey(),
                            FactionConflictStatus.valueOf(required(conflict, "status").getAsString()),
                            optionalString(conflict, "dominantFactionId", "")
                    )
            );
        }

        LinkedHashMap<String, PoliticalConsequence> consequences = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "politicalConsequences").getAsJsonObject().entrySet()) {
            JsonObject consequence = entry.getValue().getAsJsonObject();
            consequences.put(
                    entry.getKey(),
                    new PoliticalConsequence(
                            required(consequence, "outcomeId").getAsString(),
                            required(consequence, "summary").getAsString()
                    )
            );
        }

        ArrayList<FactionEvent> history = new ArrayList<>();
        for (JsonElement element : required(json, "history").getAsJsonArray()) {
            JsonObject event = element.getAsJsonObject();
            history.add(new FactionEvent(
                    required(event, "sequence").getAsInt(),
                    FactionEventType.valueOf(required(event, "type").getAsString()),
                    required(event, "subjectId").getAsString(),
                    required(event, "sourceId").getAsString(),
                    optionalString(event, "previousValue", ""),
                    required(event, "newValue").getAsString(),
                    required(event, "summary").getAsString()
            ));
        }
        return FactionProgress.restore(
                reputations,
                missions,
                conflicts,
                consequences,
                decodeStrings(required(json, "resolvedActions").getAsJsonArray()),
                history
        );
    }

    private JsonObject encodeInventoryProgress(InventoryProgress progress) {
        JsonObject json = new JsonObject();
        JsonObject quantities = new JsonObject();
        for (Map.Entry<String, Integer> entry : progress.getQuantities().entrySet()) {
            quantities.addProperty(entry.getKey(), entry.getValue());
        }
        json.add("quantities", quantities);

        JsonObject equipment = new JsonObject();
        for (Map.Entry<EquipmentSlot, String> entry : progress.getEquippedItems().entrySet()) {
            equipment.addProperty(entry.getKey().name(), entry.getValue());
        }
        json.add("equipment", equipment);
        json.add("discoveredItems", encodeStrings(progress.getDiscoveredItemIds()));

        JsonArray history = new JsonArray();
        for (InventoryEvent event : progress.getHistory()) {
            JsonObject eventJson = new JsonObject();
            eventJson.addProperty("sequence", event.getSequence());
            eventJson.addProperty("type", event.getType().name());
            eventJson.addProperty("itemId", event.getItemId());
            eventJson.addProperty("sourceId", event.getSourceId());
            eventJson.addProperty("slot", event.getSlot().map(Enum::name).orElse(""));
            eventJson.addProperty("quantityBefore", event.getQuantityBefore());
            eventJson.addProperty("quantityAfter", event.getQuantityAfter());
            eventJson.addProperty("summary", event.getSummary());
            history.add(eventJson);
        }
        json.add("history", history);
        return json;
    }

    private InventoryProgress decodeInventoryProgress(JsonObject json) {
        LinkedHashMap<String, Integer> quantities = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : required(json, "quantities").getAsJsonObject().entrySet()) {
            quantities.put(entry.getKey(), entry.getValue().getAsInt());
        }

        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        for (Map.Entry<String, JsonElement> entry
                : required(json, "equipment").getAsJsonObject().entrySet()) {
            equipment.put(EquipmentSlot.valueOf(entry.getKey()), entry.getValue().getAsString());
        }

        ArrayList<InventoryEvent> history = new ArrayList<>();
        for (JsonElement element : required(json, "history").getAsJsonArray()) {
            JsonObject event = element.getAsJsonObject();
            String slotName = optionalString(event, "slot", "");
            history.add(new InventoryEvent(
                    required(event, "sequence").getAsInt(),
                    InventoryEventType.valueOf(required(event, "type").getAsString()),
                    required(event, "itemId").getAsString(),
                    required(event, "sourceId").getAsString(),
                    slotName.isEmpty() ? null : EquipmentSlot.valueOf(slotName),
                    required(event, "quantityBefore").getAsInt(),
                    required(event, "quantityAfter").getAsInt(),
                    required(event, "summary").getAsString()
            ));
        }
        return InventoryProgress.restore(
                quantities,
                equipment,
                decodeStrings(required(json, "discoveredItems").getAsJsonArray()),
                history
        );
    }

    private JsonObject encodeProceduralProgress(ProceduralProgress progress) {
        JsonObject json = new JsonObject();
        json.addProperty("worldSeed", progress.getWorldSeed());
        json.addProperty("nextSequence", progress.getNextSequence());
        JsonArray history = new JsonArray();
        for (ProceduralRecord record : progress.getHistory()) {
            JsonObject recordJson = new JsonObject();
            recordJson.addProperty("sequence", record.getSequence());
            recordJson.addProperty("type", record.getType().name());
            recordJson.addProperty("contentSeed", record.getContentSeed());
            recordJson.addProperty("contentId", record.getContentId());
            recordJson.addProperty("title", record.getTitle());
            recordJson.addProperty("summary", record.getSummary());
            JsonObject details = new JsonObject();
            for (Map.Entry<String, String> entry : record.getDetails().entrySet()) {
                details.addProperty(entry.getKey(), entry.getValue());
            }
            recordJson.add("details", details);
            history.add(recordJson);
        }
        json.add("history", history);
        return json;
    }

    private ProceduralProgress decodeProceduralProgress(JsonObject json) {
        ArrayList<ProceduralRecord> history = new ArrayList<>();
        for (JsonElement element : required(json, "history").getAsJsonArray()) {
            JsonObject record = element.getAsJsonObject();
            LinkedHashMap<String, String> details = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry
                    : required(record, "details").getAsJsonObject().entrySet()) {
                details.put(entry.getKey(), entry.getValue().getAsString());
            }
            history.add(new ProceduralRecord(
                    required(record, "sequence").getAsInt(),
                    ProceduralContentType.valueOf(required(record, "type").getAsString()),
                    required(record, "contentSeed").getAsLong(),
                    required(record, "contentId").getAsString(),
                    required(record, "title").getAsString(),
                    required(record, "summary").getAsString(),
                    details
            ));
        }
        return ProceduralProgress.restore(
                required(json, "worldSeed").getAsLong(),
                required(json, "nextSequence").getAsInt(),
                history
        );
    }

    private JsonArray encodeStrings(Set<String> values) {
        JsonArray json = new JsonArray();
        for (String value : values) json.add(value);
        return json;
    }

    private JsonArray encodeStrings(List<String> values) {
        JsonArray json = new JsonArray();
        for (String value : values) json.add(value);
        return json;
    }

    private Set<String> decodeStrings(JsonArray json) {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (JsonElement value : json) values.add(value.getAsString());
        return values;
    }

    private List<String> decodeStringList(JsonArray json) {
        ArrayList<String> values = new ArrayList<>();
        for (JsonElement value : json) values.add(value.getAsString());
        return values;
    }

    private static JsonElement required(JsonObject json, String key) {
        JsonElement value = json.get(key);
        if (value == null || value.isJsonNull()) {
            throw new IllegalArgumentException("Campo obrigatório ausente: " + key);
        }
        return value;
    }

    private static String optionalString(JsonObject json, String key, String fallback) {
        JsonElement value = json.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsString();
    }

    private static int optionalInt(JsonObject json, String key, int fallback) {
        JsonElement value = json.get(key);
        return value == null || value.isJsonNull() ? fallback : value.getAsInt();
    }
}
