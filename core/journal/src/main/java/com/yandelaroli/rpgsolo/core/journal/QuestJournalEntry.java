package com.yandelaroli.rpgsolo.core.journal;

import java.util.Objects;

public final class QuestJournalEntry {
    private final QuestJournalScope scope;
    private final String questId;
    private final String title;
    private final String context;
    private final QuestJournalState state;
    private final String outcomeId;

    public QuestJournalEntry(
            QuestJournalScope scope,
            String questId,
            String title,
            String context,
            QuestJournalState state,
            String outcomeId
    ) {
        this.scope = Objects.requireNonNull(scope, "O escopo da missão é obrigatório.");
        this.questId = requireText(questId, "O identificador da missão é obrigatório.");
        this.title = requireText(title, "O título da missão é obrigatório.");
        this.context = requireText(context, "O contexto da missão é obrigatório.");
        this.state = Objects.requireNonNull(state, "O estado da missão é obrigatório.");
        this.outcomeId = outcomeId == null ? "" : outcomeId.trim();
        if (!state.isResolved() && !this.outcomeId.isEmpty()) {
            throw new IllegalArgumentException("Uma missão aberta não pode ter desfecho.");
        }
    }

    public QuestJournalScope getScope() { return scope; }
    public String getQuestId() { return questId; }
    public String getTitle() { return title; }
    public String getContext() { return context; }
    public QuestJournalState getState() { return state; }
    public String getOutcomeId() { return outcomeId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof QuestJournalEntry)) return false;
        QuestJournalEntry that = (QuestJournalEntry) other;
        return scope == that.scope
                && questId.equals(that.questId)
                && title.equals(that.title)
                && context.equals(that.context)
                && state == that.state
                && outcomeId.equals(that.outcomeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scope, questId, title, context, state, outcomeId);
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
