package com.yandelaroli.rpgsolo.core.model;

public enum Specialization {
    VANGUARD(
            "Vanguarda",
            "Especialista em sustentar a linha de frente e abrir brechas no combate corpo a corpo."
    ),
    WAYFINDER(
            "Desbravador",
            "Batedor que transforma leitura do terreno e precisão em vantagem tática."
    ),
    RUNESAGE(
            "Sábio das Runas",
            "Estudioso de símbolos antigos, proteção mística e reservas de energia."
    ),
    ENVOY(
            "Arauto",
            "Mediador capaz de conduzir aliados e alterar conflitos com presença e palavra."
    );

    private final String displayName;
    private final String description;

    Specialization(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }

    @Override
    public String toString() { return displayName; }
}
