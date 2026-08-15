package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class QuestProgress {
    private final QuestStatus status;
    private final String outcomeId;

    private QuestProgress(QuestStatus status, String outcomeId) {
        this.status = Objects.requireNonNull(status, "O estado da missão é obrigatório.");
        this.outcomeId = outcomeId == null ? "" : outcomeId.trim();
        boolean resolved = status == QuestStatus.COMPLETED || status == QuestStatus.FAILED;
        if (resolved && this.outcomeId.isEmpty()) {
            throw new IllegalArgumentException("Uma missão encerrada precisa registrar seu desfecho.");
        }
        if (!resolved && !this.outcomeId.isEmpty()) {
            throw new IllegalArgumentException("Uma missão em aberto não pode ter desfecho.");
        }
    }

    public static QuestProgress notStarted() {
        return new QuestProgress(QuestStatus.NOT_STARTED, "");
    }

    public static QuestProgress active() {
        return new QuestProgress(QuestStatus.ACTIVE, "");
    }

    public static QuestProgress completed(String outcomeId) {
        return new QuestProgress(QuestStatus.COMPLETED, outcomeId);
    }

    public static QuestProgress failed(String outcomeId) {
        return new QuestProgress(QuestStatus.FAILED, outcomeId);
    }

    public static QuestProgress restore(QuestStatus status, String outcomeId) {
        return new QuestProgress(status, outcomeId);
    }

    public QuestStatus getStatus() {
        return status;
    }

    public String getOutcomeId() {
        return outcomeId;
    }

    public boolean isResolved() {
        return status == QuestStatus.COMPLETED || status == QuestStatus.FAILED;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof QuestProgress)) return false;
        QuestProgress that = (QuestProgress) other;
        return status == that.status && outcomeId.equals(that.outcomeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, outcomeId);
    }
}
