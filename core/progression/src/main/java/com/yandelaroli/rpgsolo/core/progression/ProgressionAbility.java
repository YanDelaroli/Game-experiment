package com.yandelaroli.rpgsolo.core.progression;

public enum ProgressionAbility {
    MELEE_STRIKE("Golpe corpo a corpo", "Ação básica disponível desde o início."),
    RANGED_SHOT("Disparo à distância", "Ação básica disponível desde o início."),
    RENDING_BLOW("Golpe lacerante", "A Vanguarda aplica sangramento com um golpe poderoso."),
    CONCUSSIVE_SHOT("Disparo concussivo", "O Desbravador atordoa um alvo à distância."),
    FIRST_AID("Primeiros socorros", "Treinamento em Medicina cura e remove estados nocivos."),
    ARCANE_SURGE("Surto rúnico", "O Sábio das Runas converte símbolos antigos em energia de combate."),
    RALLYING_WORD("Palavra de comando", "O Arauto fortalece decisões por sua presença inspiradora.");

    private final String displayName;
    private final String description;

    ProgressionAbility(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
