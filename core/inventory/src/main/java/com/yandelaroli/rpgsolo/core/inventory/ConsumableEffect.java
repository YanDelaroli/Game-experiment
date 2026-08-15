package com.yandelaroli.rpgsolo.core.inventory;

import java.util.Objects;

public final class ConsumableEffect {
    private final int healthRestored;
    private final int energyRestored;

    public ConsumableEffect(int healthRestored, int energyRestored) {
        if (healthRestored < 0 || energyRestored < 0 || healthRestored + energyRestored < 1) {
            throw new IllegalArgumentException("Um consumível precisa restaurar vida ou energia.");
        }
        this.healthRestored = healthRestored;
        this.energyRestored = energyRestored;
    }

    public int getHealthRestored() { return healthRestored; }
    public int getEnergyRestored() { return energyRestored; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ConsumableEffect)) return false;
        ConsumableEffect that = (ConsumableEffect) other;
        return healthRestored == that.healthRestored && energyRestored == that.energyRestored;
    }

    @Override
    public int hashCode() { return Objects.hash(healthRestored, energyRestored); }
}
