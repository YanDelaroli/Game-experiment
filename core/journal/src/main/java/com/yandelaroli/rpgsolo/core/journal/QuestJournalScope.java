package com.yandelaroli.rpgsolo.core.journal;

public enum QuestJournalScope {
    NARRATIVE("Narrativa"),
    CAMPAIGN("Campanha"),
    WORLD("Mundo"),
    FACTION("Facção");

    private final String displayName;

    QuestJournalScope(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
