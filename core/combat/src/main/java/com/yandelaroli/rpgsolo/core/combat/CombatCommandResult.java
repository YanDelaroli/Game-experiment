package com.yandelaroli.rpgsolo.core.combat;

public final class CombatCommandResult {
    private final boolean accepted;
    private final String message;

    private CombatCommandResult(boolean accepted, String message) {
        this.accepted = accepted;
        this.message = message;
    }

    static CombatCommandResult accepted(String message) {
        return new CombatCommandResult(true, message);
    }

    static CombatCommandResult rejected(String message) {
        return new CombatCommandResult(false, message);
    }

    public boolean isAccepted() {
        return accepted;
    }

    public String getMessage() {
        return message;
    }
}
