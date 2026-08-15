package com.yandelaroli.rpgsolo.core.rules;

import java.util.Random;

public final class RandomDiceRoller implements DiceRoller {
    private final Random random;

    public RandomDiceRoller() {
        this.random = new Random();
    }

    public RandomDiceRoller(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public int roll(int sides) {
        if (sides < 2) {
            throw new IllegalArgumentException("Um dado precisa ter ao menos 2 lados.");
        }
        return random.nextInt(sides) + 1;
    }
}
