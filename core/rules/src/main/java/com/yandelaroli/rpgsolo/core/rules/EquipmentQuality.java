package com.yandelaroli.rpgsolo.core.rules;

public enum EquipmentQuality {
    IMPROVISED("Improvisado", -2, "Ferramenta inadequada ou danificada."),
    NEUTRAL("Sem vantagem", 0, "Nenhuma ajuda ou penalidade relevante."),
    SUITABLE("Adequado", 1, "Equipamento correto para a tarefa."),
    SUPERIOR("Superior", 2, "Item raro, preciso ou excepcional.");

    private final String displayName;
    private final int modifier;
    private final String description;

    EquipmentQuality(String displayName, int modifier, String description) {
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
        return displayName + " • " + signed(modifier);
    }

    private static String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}
