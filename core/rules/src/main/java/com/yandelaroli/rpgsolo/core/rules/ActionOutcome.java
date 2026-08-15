package com.yandelaroli.rpgsolo.core.rules;

public enum ActionOutcome {
    CRITICAL_SUCCESS("Sucesso crítico", true, true, "A ação funciona e produz uma vantagem adicional."),
    SUCCESS("Sucesso", true, false, "A ação alcança o objetivo pretendido."),
    FAILURE("Falha", false, false, "A ação não alcança o objetivo, sem catástrofe automática."),
    CRITICAL_FAILURE("Falha crítica", false, true, "A falha cria uma complicação relevante.");

    private final String displayName;
    private final boolean success;
    private final boolean critical;
    private final String description;

    ActionOutcome(String displayName, boolean success, boolean critical, String description) {
        this.displayName = displayName;
        this.success = success;
        this.critical = critical;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isCritical() {
        return critical;
    }

    public String getDescription() {
        return description;
    }
}
