package com.yandelaroli.rpgsolo.core.model;

public enum RelationshipTier {
    HOSTILE("Hostil"),
    WARY("Desconfiado"),
    NEUTRAL("Neutro"),
    TRUSTED("Confiante"),
    DEVOTED("Leal");

    private final String displayName;

    RelationshipTier(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RelationshipTier fromApproval(int approval) {
        if (approval <= -70) return HOSTILE;
        if (approval <= -20) return WARY;
        if (approval >= 70) return DEVOTED;
        if (approval >= 40) return TRUSTED;
        return NEUTRAL;
    }
}
