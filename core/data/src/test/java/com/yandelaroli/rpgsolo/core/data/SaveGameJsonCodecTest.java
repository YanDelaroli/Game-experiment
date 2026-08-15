package com.yandelaroli.rpgsolo.core.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.JsonParser;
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

import org.junit.Test;

import java.util.EnumMap;
import java.util.EnumSet;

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
        assertEquals(new WorldPosition(7, 3), migrated.getPosition());
        assertEquals(new WorldPosition(7, 3), migrated.getExplorationProgress().getCurrentPosition());
        assertTrue(migrated.getExplorationProgress().hasVisited(new WorldPosition(7, 3)));
        assertTrue(migrated.getExplorationProgress().getDiscoveredLocationIds().isEmpty());
        assertEquals(0, migrated.getExplorationProgress().getTraveledHours());
        assertEquals(0, migrated.getExplorationProgress().getEventCount());
    }

    @Test
    public void roundTripPreservesCurrentSchemaExplorationData() {
        ExplorationProgress exploration = ExplorationProgress.initial(new WorldPosition(5, 4))
                .arriveAt(new WorldPosition(6, 4), "lantern-bridge", 2, true)
                .arriveAt(new WorldPosition(6, 5), "silent-ruins", 3, false);
        SaveGame original = new SaveGame(
                SaveGame.MAIN_SLOT_ID,
                character(),
                new WorldPosition(5, 4),
                exploration,
                "exploration",
                1_000L,
                2_000L
        );

        String payload = codec.encode(original);
        SaveGame restored = codec.decode(payload);

        assertEquals(2, JsonParser.parseString(payload).getAsJsonObject().get("schemaVersion").getAsInt());
        assertEquals(original.getSlotId(), restored.getSlotId());
        assertEquals(original.getCharacter().getName(), restored.getCharacter().getName());
        assertEquals(original.getPosition(), restored.getPosition());
        assertEquals(exploration, restored.getExplorationProgress());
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
                Flaw.NAIVE,
                1,
                0,
                0,
                0,
                35,
                12
        );
    }
}
