package com.yandelaroli.rpgsolo.core.rules;

public enum ActionCondition {
    INSPIRED("Inspirado", 2, "Confiança renovada melhora a tentativa."),
    FOCUSED("Concentrado", 1, "Atenção total reduz distrações."),
    WOUNDED("Ferido", -2, "Dor e limitação física atrapalham."),
    EXHAUSTED("Exausto", -2, "O cansaço reduz a precisão."),
    OBSCURED("Visão prejudicada", -2, "Escuridão, fumaça ou cobertura dificultam a ação.");

    private final String displayName;
    private final int modifier;
    private final String description;

    ActionCondition(String displayName, int modifier, String description) {
        this.displayName = displayName;
        this.modifier = modifier;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getModifier() {
        return modifier;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        String signedModifier = modifier >= 0 ? "+" + modifier : String.valueOf(modifier);
        return displayName + " • " + signedModifier;
    }
}
