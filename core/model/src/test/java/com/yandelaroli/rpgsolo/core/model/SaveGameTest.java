package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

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
}
