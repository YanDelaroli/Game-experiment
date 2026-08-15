package com.yandelaroli.rpgsolo.core.npc;

import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEvent;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;

import java.util.Objects;
import java.util.Optional;

public final class NpcRelationshipResult {
    private final boolean accepted;
    private final boolean changed;
    private final int approvalDelta;
    private final String message;
    private final NpcRosterProgress progress;
    private final NpcRelationshipEvent event;

    static NpcRelationshipResult changed(
            int approvalDelta,
            String message,
            NpcRosterProgress progress,
            NpcRelationshipEvent event
    ) {
        return new NpcRelationshipResult(true, true, approvalDelta, message, progress, event);
    }

    static NpcRelationshipResult unchanged(String message, NpcRosterProgress progress) {
        return new NpcRelationshipResult(true, false, 0, message, progress, null);
    }

    static NpcRelationshipResult rejected(String message, NpcRosterProgress progress) {
        return new NpcRelationshipResult(false, false, 0, message, progress, null);
    }

    private NpcRelationshipResult(
            boolean accepted,
            boolean changed,
            int approvalDelta,
            String message,
            NpcRosterProgress progress,
            NpcRelationshipEvent event
    ) {
        this.accepted = accepted;
        this.changed = changed;
        this.approvalDelta = approvalDelta;
        this.message = Objects.requireNonNull(message);
        this.progress = Objects.requireNonNull(progress);
        this.event = event;
    }

    public boolean isAccepted() { return accepted; }
    public boolean isChanged() { return changed; }
    public int getApprovalDelta() { return approvalDelta; }
    public String getMessage() { return message; }
    public NpcRosterProgress getProgress() { return progress; }
    public Optional<NpcRelationshipEvent> getEvent() { return Optional.ofNullable(event); }
}
