package com.yandelaroli.rpgsolo.core.journal;

public enum QuestJournalFilter {
    ALL("Todas"),
    ACTIONABLE("Ativas"),
    RESOLVED("Resolvidas"),
    LOCKED("Bloqueadas");

    private final String displayName;

    QuestJournalFilter(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    boolean accepts(QuestJournalEntry entry) {
        switch (this) {
            case ACTIONABLE: return entry.getState().isActionable();
            case RESOLVED: return entry.getState().isResolved();
            case LOCKED: return entry.getState() == QuestJournalState.LOCKED;
            case ALL:
            default: return true;
        }
    }
}
