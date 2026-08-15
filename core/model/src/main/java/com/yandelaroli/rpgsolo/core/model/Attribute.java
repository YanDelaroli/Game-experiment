package com.yandelaroli.rpgsolo.core.model;

public enum Attribute {
    STRENGTH("Força", "Potência física, carga e golpes corpo a corpo."),
    AGILITY("Agilidade", "Reflexos, equilíbrio, furtividade e precisão."),
    VIGOR("Vigor", "Resistência, saúde e tolerância a condições."),
    INTELLECT("Intelecto", "Conhecimento, raciocínio e domínio técnico."),
    PERCEPTION("Percepção", "Atenção, instinto e leitura do ambiente."),
    PRESENCE("Presença", "Influência, coragem e força de personalidade.");

    private final String displayName;
    private final String description;

    Attribute(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
