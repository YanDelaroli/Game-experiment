package com.yandelaroli.rpgsolo.core.model;

public enum ProceduralContentType {
    NAME("Nome"),
    ENEMY("Inimigo"),
    TREASURE("Tesouro"),
    SMALL_EVENT("Pequeno evento"),
    SIDE_QUEST("Missão secundária"),
    RANDOM_ENCOUNTER("Encontro aleatório");

    private final String displayName;

    ProceduralContentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
