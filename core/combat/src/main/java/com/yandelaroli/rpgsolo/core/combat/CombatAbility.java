package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.rules.DieType;

public enum CombatAbility {
    MELEE_STRIKE(
            "Golpe corpo a corpo", "Ataque básico contra um inimigo adjacente.",
            AttackStyle.MELEE, 1, 0, 1, DieType.D6, null, 0, false
    ),
    RANGED_SHOT(
            "Disparo à distância", "Ataque básico com alcance de quatro espaços.",
            AttackStyle.RANGED, 4, 0, 0, DieType.D6, null, 0, false
    ),
    RENDING_BLOW(
            "Golpe lacerante", "Golpe poderoso que causa sangramento por três turnos.",
            AttackStyle.MELEE, 1, 2, 2, DieType.D6, CombatStatusType.BLEEDING, 3, false
    ),
    CONCUSSIVE_SHOT(
            "Disparo concussivo", "Projétil especial que faz o alvo perder uma ação inimiga.",
            AttackStyle.RANGED, 4, 3, 1, DieType.D6, CombatStatusType.STUNNED, 1, false
    ),
    FIRST_AID(
            "Primeiros socorros", "Recupera vida e remove sangramento e veneno.",
            AttackStyle.SUPPORT, 0, 3, 2, DieType.D6, null, 0, true
    );

    private final String displayName;
    private final String description;
    private final AttackStyle style;
    private final int range;
    private final int energyCost;
    private final int baseAmount;
    private final DieType effectDie;
    private final CombatStatusType appliedStatus;
    private final int statusDuration;
    private final boolean healing;

    CombatAbility(
            String displayName,
            String description,
            AttackStyle style,
            int range,
            int energyCost,
            int baseAmount,
            DieType effectDie,
            CombatStatusType appliedStatus,
            int statusDuration,
            boolean healing
    ) {
        this.displayName = displayName;
        this.description = description;
        this.style = style;
        this.range = range;
        this.energyCost = energyCost;
        this.baseAmount = baseAmount;
        this.effectDie = effectDie;
        this.appliedStatus = appliedStatus;
        this.statusDuration = statusDuration;
        this.healing = healing;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public AttackStyle getStyle() { return style; }
    public int getRange() { return range; }
    public int getEnergyCost() { return energyCost; }
    public int getBaseAmount() { return baseAmount; }
    public DieType getEffectDie() { return effectDie; }
    public CombatStatusType getAppliedStatus() { return appliedStatus; }
    public int getStatusDuration() { return statusDuration; }
    public boolean isHealing() { return healing; }

    public boolean requiresEnemyTarget() {
        return style != AttackStyle.SUPPORT;
    }
}
