package com.yandelaroli.rpgsolo.core.journal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class QuestJournal {
    private final List<QuestJournalEntry> entries;

    QuestJournal(List<QuestJournalEntry> entries) {
        Objects.requireNonNull(entries);
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
    }

    public List<QuestJournalEntry> getEntries() { return entries; }
    public int getTotalCount() { return entries.size(); }
    public int getActionableCount() {
        return (int) entries.stream().filter(entry -> entry.getState().isActionable()).count();
    }
    public int getResolvedCount() {
        return (int) entries.stream().filter(entry -> entry.getState().isResolved()).count();
    }
    public int getLockedCount() {
        return (int) entries.stream().filter(
                entry -> entry.getState() == QuestJournalState.LOCKED
        ).count();
    }

    public List<QuestJournalEntry> filter(QuestJournalFilter filter) {
        Objects.requireNonNull(filter);
        List<QuestJournalEntry> result = new ArrayList<>();
        for (QuestJournalEntry entry : entries) {
            if (filter.accepts(entry)) result.add(entry);
        }
        return Collections.unmodifiableList(result);
    }
}
