package com.yandelaroli.rpgsolo.core.model;

public enum Talent {
    TOUGH("Casca Grossa", "Recebe +10 de vida máxima.", 10, 0),
    ENERGIZED("Fôlego Extra", "Recebe +5 de energia máxima.", 0, 5),
    QUICK_LEARNER("Aprendiz Veloz", "Recebe 10% de experiência adicional.", 0, 0),
    RESOURCEFUL("Improvisador", "Começa preparado para soluções criativas futuras.", 0, 0);

    private final String displayName;
    private final String description;
    private final int healthBonus;
    private final int energyBonus;

    Talent(String displayName, String description, int healthBonus, int energyBonus) {
        this.displayName = displayName;
        this.description = description;
        this.healthBonus = healthBonus;
        this.energyBonus = energyBonus;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getHealthBonus() {
        return healthBonus;
    }

    public int getEnergyBonus() {
        return energyBonus;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
