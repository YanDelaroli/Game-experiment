package com.yandelaroli.rpgsolo.core.npc;

public enum PersonalityTrait {
    HONORABLE("Honrado"),
    COMPASSIONATE("Compassivo"),
    DUTIFUL("Disciplinado"),
    CURIOUS("Curioso"),
    INDEPENDENT("Independente"),
    PRAGMATIC("Pragmático"),
    AMBITIOUS("Ambicioso"),
    SUSPICIOUS("Desconfiado");

    private final String displayName;

    PersonalityTrait(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
