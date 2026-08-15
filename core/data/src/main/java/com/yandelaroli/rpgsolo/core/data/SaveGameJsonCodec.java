package com.yandelaroli.rpgsolo.core.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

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
    private static final int SCHEMA_VERSION = 3;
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

            JsonObject positionJson = required(root, "position").getAsJsonObject();
            WorldPosition position = decodePosition(positionJson);
            CharacterProfile character = decodeCharacter(required(root, "character").getAsJsonObject());
            ExplorationProgress exploration = version >= 2 && root.has("exploration")
                    ? decodeExploration(required(root, "exploration").getAsJsonObject())
                    : ExplorationProgress.initial(position);
            NarrativeProgress narrative = version >= 3 && root.has("narrative")
                    ? decodeNarrative(required(root, "narrative").getAsJsonObject())
                    : NarrativeProgress.empty();

            return new SaveGame(
                    required(root, "slotId").getAsString(),
                    character,
                    position,
                    exploration,
                    narrative,
                    optionalString(root, "lastScreen", "game"),
                    required(root, "createdAt").getAsLong(),
                    required(root, "updatedAt").getAsLong()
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
        json.addProperty("flaw", character.getFlaw().name());
        json.addProperty("level", character.getLevel());
        json.addProperty("experience", character.getExperience());
        json.addProperty("unspentAttributePoints", character.getUnspentAttributePoints());
        json.addProperty("unspentTalentPoints", character.getUnspentTalentPoints());
        json.addProperty("currentHealth", character.getCurrentHealth());
        json.addProperty("currentEnergy", character.getCurrentEnergy());
        return json;
    }

    private CharacterProfile decodeCharacter(JsonObject json) {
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

        return CharacterProfile.restore(
                required(json, "id").getAsString(),
                required(json, "name").getAsString(),
                appearance,
                Origin.valueOf(required(json, "origin").getAsString()),
                attributes,
                skills,
                Talent.valueOf(required(json, "talent").getAsString()),
                Flaw.valueOf(required(json, "flaw").getAsString()),
                required(json, "level").getAsInt(),
                required(json, "experience").getAsInt(),
                required(json, "unspentAttributePoints").getAsInt(),
                required(json, "unspentTalentPoints").getAsInt(),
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
