package com.yandelaroli.rpgsolo.core.model;

public enum Flaw {
    FRAGILE("Saúde Frágil", "Começa com -5 de vida máxima.", -5, 0),
    IMPULSIVE("Impulsivo", "Começa com -2 de energia máxima.", 0, -2),
    NAIVE("Ingênuo", "Pode sofrer opções desfavoráveis em diálogos futuros.", 0, 0),
    GREEDY("Ganancioso", "Terá dificuldade para ignorar recompensas perigosas.", 0, 0);

    private final String displayName;
    private final String description;
    private final int healthModifier;
    private final int energyModifier;

    Flaw(String displayName, String description, int healthModifier, int energyModifier) {
        this.displayName = displayName;
        this.description = description;
        this.healthModifier = healthModifier;
        this.energyModifier = energyModifier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getHealthModifier() {
        return healthModifier;
    }

    public int getEnergyModifier() {
        return energyModifier;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
