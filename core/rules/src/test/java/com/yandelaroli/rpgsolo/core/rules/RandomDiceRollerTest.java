package com.yandelaroli.rpgsolo.core.rules;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RandomDiceRollerTest {
    @Test
    public void everySupportedDieStaysInsideItsBounds() {
        RandomDiceRoller roller = new RandomDiceRoller(17L);

        for (DieType die : DieType.values()) {
            for (int attempt = 0; attempt < 500; attempt++) {
                int result = roller.roll(die);
                assertTrue(result >= 1);
                assertTrue(result <= die.getSides());
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDieWithFewerThanTwoSides() {
        new RandomDiceRoller(1L).roll(1);
    }

    @Test
    public void seededRollersAreReproducible() {
        RandomDiceRoller first = new RandomDiceRoller(99L);
        RandomDiceRoller second = new RandomDiceRoller(99L);

        for (int attempt = 0; attempt < 20; attempt++) {
            assertEquals(first.roll(20), second.roll(20));
        }
    }
}
