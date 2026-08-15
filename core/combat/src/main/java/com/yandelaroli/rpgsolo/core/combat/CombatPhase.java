package com.yandelaroli.rpgsolo.core.combat;

public enum CombatPhase {
    PLAYER_TURN("Turno do jogador"),
    ENEMY_TURN("Turno dos inimigos"),
    VICTORY("Vitória"),
    DEFEAT("Derrota");

    private final String displayName;

    CombatPhase(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isFinished() {
        return this == VICTORY || this == DEFEAT;
    }
}
