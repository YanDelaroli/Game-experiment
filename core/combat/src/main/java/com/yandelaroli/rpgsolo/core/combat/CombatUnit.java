package com.yandelaroli.rpgsolo.core.combat;

import com.yandelaroli.rpgsolo.core.rules.DieType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class CombatUnit {
    private final String id;
    private final String name;
    private final CombatTeam team;
    private GridPosition position;
    private final int maxHealth;
    private int health;
    private final int maxEnergy;
    private int energy;
    private final int defense;
    private final int meleeAttackBonus;
    private final int rangedAttackBonus;
    private final int moveRange;
    private final int meleeBaseDamage;
    private final DieType meleeDamageDie;
    private final int rangedBaseDamage;
    private final DieType rangedDamageDie;
    private final int rangedRange;
    private final CombatStatusType meleeOnHitStatus;
    private final int meleeStatusDuration;
    private final EnumMap<CombatStatusType, Integer> statuses = new EnumMap<>(CombatStatusType.class);

    CombatUnit(
            String id,
            String name,
            CombatTeam team,
            GridPosition position,
            int maxHealth,
            int health,
            int maxEnergy,
            int energy,
            int defense,
            int meleeAttackBonus,
            int rangedAttackBonus,
            int moveRange,
            int meleeBaseDamage,
            DieType meleeDamageDie,
            int rangedBaseDamage,
            DieType rangedDamageDie,
            int rangedRange,
            CombatStatusType meleeOnHitStatus,
            int meleeStatusDuration
    ) {
        this.id = requireText(id, "A unidade precisa de um identificador.");
        this.name = requireText(name, "A unidade precisa de um nome.");
        this.team = Objects.requireNonNull(team, "A equipe é obrigatória.");
        this.position = Objects.requireNonNull(position, "A posição é obrigatória.");
        if (maxHealth < 1 || health < 0 || health > maxHealth) {
            throw new IllegalArgumentException("Vida inválida para " + name + ".");
        }
        if (maxEnergy < 0 || energy < 0 || energy > maxEnergy) {
            throw new IllegalArgumentException("Energia inválida para " + name + ".");
        }
        if (defense < 1 || moveRange < 1 || rangedRange < 0 || meleeStatusDuration < 0) {
            throw new IllegalArgumentException("Estatísticas de combate inválidas para " + name + ".");
        }
        this.maxHealth = maxHealth;
        this.health = health;
        this.maxEnergy = maxEnergy;
        this.energy = energy;
        this.defense = defense;
        this.meleeAttackBonus = meleeAttackBonus;
        this.rangedAttackBonus = rangedAttackBonus;
        this.moveRange = moveRange;
        this.meleeBaseDamage = Math.max(0, meleeBaseDamage);
        this.meleeDamageDie = Objects.requireNonNull(meleeDamageDie, "O dano corpo a corpo é obrigatório.");
        this.rangedBaseDamage = Math.max(0, rangedBaseDamage);
        this.rangedDamageDie = Objects.requireNonNull(rangedDamageDie, "O dano à distância é obrigatório.");
        this.rangedRange = rangedRange;
        this.meleeOnHitStatus = meleeOnHitStatus;
        this.meleeStatusDuration = meleeStatusDuration;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public CombatTeam getTeam() { return team; }
    public GridPosition getPosition() { return position; }
    public int getMaxHealth() { return maxHealth; }
    public int getHealth() { return health; }
    public int getMaxEnergy() { return maxEnergy; }
    public int getEnergy() { return energy; }
    public int getDefense() { return defense; }
    public int getMeleeAttackBonus() { return meleeAttackBonus; }
    public int getRangedAttackBonus() { return rangedAttackBonus; }
    public int getMoveRange() { return moveRange; }
    public int getMeleeBaseDamage() { return meleeBaseDamage; }
    public DieType getMeleeDamageDie() { return meleeDamageDie; }
    public int getRangedBaseDamage() { return rangedBaseDamage; }
    public DieType getRangedDamageDie() { return rangedDamageDie; }
    public int getRangedRange() { return rangedRange; }
    public CombatStatusType getMeleeOnHitStatus() { return meleeOnHitStatus; }
    public int getMeleeStatusDuration() { return meleeStatusDuration; }

    public boolean isAlive() {
        return health > 0;
    }

    public boolean canAttackAtRange() {
        return rangedRange > 0;
    }

    public boolean hasStatus(CombatStatusType status) {
        return statuses.containsKey(status);
    }

    public int getStatusDuration(CombatStatusType status) {
        return statuses.getOrDefault(status, 0);
    }

    public Map<CombatStatusType, Integer> getStatuses() {
        return Collections.unmodifiableMap(new EnumMap<>(statuses));
    }

    public int getStatusAttackModifier() {
        int modifier = 0;
        for (CombatStatusType status : statuses.keySet()) {
            modifier += status.getAttackModifier();
        }
        return modifier;
    }

    void setPosition(GridPosition position) {
        this.position = Objects.requireNonNull(position, "A posição é obrigatória.");
    }

    int applyDamage(int amount) {
        int applied = Math.min(health, Math.max(0, amount));
        health -= applied;
        return applied;
    }

    int heal(int amount) {
        int applied = Math.min(maxHealth - health, Math.max(0, amount));
        health += applied;
        return applied;
    }

    boolean spendEnergy(int amount) {
        if (amount < 0 || energy < amount) return false;
        energy -= amount;
        return true;
    }

    void addStatus(CombatStatusType status, int duration) {
        Objects.requireNonNull(status, "O estado é obrigatório.");
        if (duration < 1) {
            throw new IllegalArgumentException("A duração do estado precisa ser positiva.");
        }
        statuses.merge(status, duration, Math::max);
    }

    boolean removeStatus(CombatStatusType status) {
        return statuses.remove(status) != null;
    }

    void decrementStatus(CombatStatusType status) {
        Integer duration = statuses.get(status);
        if (duration == null) return;
        if (duration <= 1) statuses.remove(status); else statuses.put(status, duration - 1);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
