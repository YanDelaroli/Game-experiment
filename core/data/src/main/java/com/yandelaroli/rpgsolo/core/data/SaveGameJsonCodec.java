package com.yandelaroli.rpgsolo.core.data;

import com.yandelaroli.rpgsolo.core.model.Appearance;
import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.Flaw;
import com.yandelaroli.rpgsolo.core.model.Origin;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.Talent;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

final class SaveGameJsonCodec {
    private static final int SCHEMA_VERSION = 2;
    private static final int OLDEST_SUPPORTED_SCHEMA_VERSION = 1;

    String encode(SaveGame saveGame) {
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("slotId", saveGame.getSlotId());
            root.put("lastScreen", saveGame.getLastScreen());
            root.put("createdAt", saveGame.getCreatedAtEpochMillis());
            root.put("updatedAt", saveGame.getUpdatedAtEpochMillis());
            root.put("position", encodePosition(saveGame.getPosition()));
            root.put("exploration", encodeExploration(saveGame.getExplorationProgress()));
            root.put("character", encodeCharacter(saveGame.getCharacter()));
            return root.toString();
        } catch (JSONException error) {
            throw new SaveStorageException("Não foi possível preparar o save.", error);
        }
    }

    SaveGame decode(String payload) {
        try {
            JSONObject root = new JSONObject(payload);
            int version = root.getInt("schemaVersion");
            if (version < OLDEST_SUPPORTED_SCHEMA_VERSION || version > SCHEMA_VERSION) {
                throw new SaveStorageException("Versão de save ainda não suportada: " + version);
            }

            JSONObject positionJson = root.getJSONObject("position");
            WorldPosition position = new WorldPosition(positionJson.getInt("x"), positionJson.getInt("y"));
            CharacterProfile character = decodeCharacter(root.getJSONObject("character"));
            ExplorationProgress exploration = version >= 2 && root.has("exploration")
                    ? decodeExploration(root.getJSONObject("exploration"))
                    : ExplorationProgress.initial(position);

            return new SaveGame(
                    root.getString("slotId"),
                    character,
                    position,
                    exploration,
                    root.optString("lastScreen", "game"),
                    root.getLong("createdAt"),
                    root.getLong("updatedAt")
            );
        } catch (JSONException | IllegalArgumentException error) {
            throw new SaveStorageException("O save local está corrompido ou incompleto.", error);
        }
    }

    private JSONObject encodeCharacter(CharacterProfile character) throws JSONException {
        JSONObject attributes = new JSONObject();
        for (Attribute attribute : Attribute.values()) {
            attributes.put(attribute.name(), character.getBaseAttribute(attribute));
        }

        JSONArray skills = new JSONArray();
        for (Skill skill : character.getTrainedSkills()) {
            skills.put(skill.name());
        }

        Appearance appearance = character.getAppearance();
        JSONObject appearanceJson = new JSONObject();
        appearanceJson.put("bodyType", appearance.getBodyType().name());
        appearanceJson.put("skinTone", appearance.getSkinTone().name());
        appearanceJson.put("hairStyle", appearance.getHairStyle().name());
        appearanceJson.put("hairColor", appearance.getHairColor().name());

        JSONObject json = new JSONObject();
        json.put("id", character.getId());
        json.put("name", character.getName());
        json.put("appearance", appearanceJson);
        json.put("origin", character.getOrigin().name());
        json.put("attributes", attributes);
        json.put("skills", skills);
        json.put("talent", character.getTalent().name());
        json.put("flaw", character.getFlaw().name());
        json.put("level", character.getLevel());
        json.put("experience", character.getExperience());
        json.put("unspentAttributePoints", character.getUnspentAttributePoints());
        json.put("unspentTalentPoints", character.getUnspentTalentPoints());
        json.put("currentHealth", character.getCurrentHealth());
        json.put("currentEnergy", character.getCurrentEnergy());
        return json;
    }

    private CharacterProfile decodeCharacter(JSONObject json) throws JSONException {
        JSONObject appearanceJson = json.getJSONObject("appearance");
        Appearance appearance = new Appearance(
                Appearance.BodyType.valueOf(appearanceJson.getString("bodyType")),
                Appearance.SkinTone.valueOf(appearanceJson.getString("skinTone")),
                Appearance.HairStyle.valueOf(appearanceJson.getString("hairStyle")),
                Appearance.HairColor.valueOf(appearanceJson.getString("hairColor"))
        );

        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        JSONObject attributesJson = json.getJSONObject("attributes");
        for (Attribute attribute : Attribute.values()) {
            attributes.put(attribute, attributesJson.getInt(attribute.name()));
        }

        EnumSet<Skill> skills = EnumSet.noneOf(Skill.class);
        JSONArray skillsJson = json.getJSONArray("skills");
        for (int index = 0; index < skillsJson.length(); index++) {
            skills.add(Skill.valueOf(skillsJson.getString(index)));
        }

        return CharacterProfile.restore(
                json.getString("id"),
                json.getString("name"),
                appearance,
                Origin.valueOf(json.getString("origin")),
                attributes,
                skills,
                Talent.valueOf(json.getString("talent")),
                Flaw.valueOf(json.getString("flaw")),
                json.getInt("level"),
                json.getInt("experience"),
                json.getInt("unspentAttributePoints"),
                json.getInt("unspentTalentPoints"),
                json.getInt("currentHealth"),
                json.getInt("currentEnergy")
        );
    }

    private JSONObject encodePosition(WorldPosition position) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("x", position.getX());
        json.put("y", position.getY());
        return json;
    }

    private JSONObject encodeExploration(ExplorationProgress progress) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("currentPosition", encodePosition(progress.getCurrentPosition()));
        json.put("visitedCells", encodeStrings(progress.getVisitedCellKeys()));
        json.put("discoveredLocations", encodeStrings(progress.getDiscoveredLocationIds()));
        json.put("traveledHours", progress.getTraveledHours());
        json.put("eventCount", progress.getEventCount());
        return json;
    }

    private ExplorationProgress decodeExploration(JSONObject json) throws JSONException {
        JSONObject positionJson = json.getJSONObject("currentPosition");
        WorldPosition position = new WorldPosition(positionJson.getInt("x"), positionJson.getInt("y"));
        return ExplorationProgress.restore(
                position,
                decodeStrings(json.getJSONArray("visitedCells")),
                decodeStrings(json.getJSONArray("discoveredLocations")),
                json.optInt("traveledHours", 0),
                json.optInt("eventCount", 0)
        );
    }

    private JSONArray encodeStrings(Set<String> values) {
        JSONArray json = new JSONArray();
        for (String value : values) json.put(value);
        return json;
    }

    private Set<String> decodeStrings(JSONArray json) throws JSONException {
        LinkedHashSet<String> values = new LinkedHashSet<>();
        for (int index = 0; index < json.length(); index++) values.add(json.getString(index));
        return values;
    }
}
