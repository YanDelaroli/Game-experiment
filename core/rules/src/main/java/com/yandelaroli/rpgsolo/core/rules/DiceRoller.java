package com.yandelaroli.rpgsolo.core.rules;

import java.util.Objects;

@FunctionalInterface
public interface DiceRoller {
    int roll(int sides);

    default int roll(DieType dieType) {
        return roll(Objects.requireNonNull(dieType, "O tipo de dado é obrigatório.").getSides());
    }
}
