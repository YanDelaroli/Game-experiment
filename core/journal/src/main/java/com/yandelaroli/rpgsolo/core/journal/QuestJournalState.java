package com.yandelaroli.rpgsolo.core.journal;

public enum QuestJournalState {
    ACTIVE("Em andamento", false, 0),
    AVAILABLE("Disponível", false, 1),
    LOCKED("Bloqueada", false, 2),
    NOT_STARTED("Não iniciada", false, 3),
    COMPLETED("Concluída", true, 4),
    FAILED("Fracassou", true, 5),
    EXCLUDED("Excluída", true, 6);

    private final String displayName;
    private final boolean resolved;
    private final int sortOrder;

    QuestJournalState(String displayName, boolean resolved, int sortOrder) {
        this.displayName = displayName;
        this.resolved = resolved;
        this.sortOrder = sortOrder;
    }

    public String getDisplayName() { return displayName; }
    public boolean isResolved() { return resolved; }
    public boolean isActionable() { return this == ACTIVE || this == AVAILABLE; }
    int getSortOrder() { return sortOrder; }
}
