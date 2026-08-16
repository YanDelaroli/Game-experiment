package com.yandelaroli.rpgsolo.core.progression;

import java.util.Objects;

public final class ProgressionBonuses {
    private final int maxHealthBonus;
    private final int maxEnergyBonus;
    private final int meleeAttackBonus;
    private final int rangedAttackBonus;
    private final int defenseBonus;
    private final int actionCheckBonus;

    public ProgressionBonuses(
            int maxHealthBonus,
            int maxEnergyBonus,
            int meleeAttackBonus,
            int rangedAttackBonus,
            int defenseBonus,
            int actionCheckBonus
    ) {
        this.maxHealthBonus = nonNegative(maxHealthBonus, "vida");
        this.maxEnergyBonus = nonNegative(maxEnergyBonus, "energia");
        this.meleeAttackBonus = nonNegative(meleeAttackBonus, "ataque corpo a corpo");
        this.rangedAttackBonus = nonNegative(rangedAttackBonus, "ataque à distância");
        this.defenseBonus = nonNegative(defenseBonus, "defesa");
        this.actionCheckBonus = nonNegative(actionCheckBonus, "testes de ação");
    }

    public static ProgressionBonuses none() {
        return new ProgressionBonuses(0, 0, 0, 0, 0, 0);
    }

    public ProgressionBonuses plus(ProgressionBonuses other) {
        Objects.requireNonNull(other, "Os bônus adicionais são obrigatórios.");
        return new ProgressionBonuses(
                maxHealthBonus + other.maxHealthBonus,
                maxEnergyBonus + other.maxEnergyBonus,
                meleeAttackBonus + other.meleeAttackBonus,
                rangedAttackBonus + other.rangedAttackBonus,
                defenseBonus + other.defenseBonus,
                actionCheckBonus + other.actionCheckBonus
        );
    }

    public boolean isEmpty() {
        return maxHealthBonus == 0 && maxEnergyBonus == 0
                && meleeAttackBonus == 0 && rangedAttackBonus == 0
                && defenseBonus == 0 && actionCheckBonus == 0;
    }

    public int getMaxHealthBonus() { return maxHealthBonus; }
    public int getMaxEnergyBonus() { return maxEnergyBonus; }
    public int getMeleeAttackBonus() { return meleeAttackBonus; }
    public int getRangedAttackBonus() { return rangedAttackBonus; }
    public int getDefenseBonus() { return defenseBonus; }
    public int getActionCheckBonus() { return actionCheckBonus; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ProgressionBonuses)) return false;
        ProgressionBonuses that = (ProgressionBonuses) other;
        return maxHealthBonus == that.maxHealthBonus
                && maxEnergyBonus == that.maxEnergyBonus
                && meleeAttackBonus == that.meleeAttackBonus
                && rangedAttackBonus == that.rangedAttackBonus
                && defenseBonus == that.defenseBonus
                && actionCheckBonus == that.actionCheckBonus;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                maxHealthBonus, maxEnergyBonus, meleeAttackBonus,
                rangedAttackBonus, defenseBonus, actionCheckBonus
        );
    }

    private static int nonNegative(int value, String label) {
        if (value < 0) throw new IllegalArgumentException("O bônus de " + label + " não pode ser negativo.");
        return value;
    }
}
