package com.yandelaroli.rpgsolo.core.combat;

public enum CombatStatusType {
    BLEEDING("Sangramento", 1, 0),
    POISONED("Veneno", 1, -1),
    STUNNED("Atordoamento", 0, 0);

    private final String displayName;
    private final int turnDamage;
    private final int attackModifier;

    CombatStatusType(String displayName, int turnDamage, int attackModifier) {
        this.displayName = displayName;
        this.turnDamage = turnDamage;
        this.attackModifier = attackModifier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getTurnDamage() {
        return turnDamage;
    }

    public int getAttackModifier() {
        return attackModifier;
    }
}
