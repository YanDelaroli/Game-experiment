package com.yandelaroli.rpgsolo.core.inventory;

public enum ItemModifierType {
    MELEE_ATTACK("Ataque corpo a corpo"),
    RANGED_ATTACK("Ataque à distância"),
    DEFENSE("Defesa"),
    ACTION_CHECK("Testes de ação"),
    CARRY_CAPACITY("Capacidade de carga");

    private final String displayName;

    ItemModifierType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
