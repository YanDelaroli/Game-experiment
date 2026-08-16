package com.yandelaroli.rpgsolo.core.rules;

public enum ModifierSource {
    ATTRIBUTE("Atributo"),
    TRAINING("Treinamento"),
    EQUIPMENT("Equipamento"),
    PROGRESSION("Progressão"),
    CONDITION("Condição");

    private final String displayName;

    ModifierSource(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
