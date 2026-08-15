package com.yandelaroli.rpgsolo.core.faction;

import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class FactionResult {
    private final boolean accepted;
    private final boolean changed;
    private final String message;
    private final FactionProgress progress;
    private final ArrayList<FactionEvent> events;

    static FactionResult changed(
            String message,
            FactionProgress progress,
            List<FactionEvent> events
    ) {
        return new FactionResult(true, true, message, progress, events);
    }

    static FactionResult unchanged(String message, FactionProgress progress) {
        return new FactionResult(true, false, message, progress, Collections.emptyList());
    }

    static FactionResult rejected(String message, FactionProgress progress) {
        return new FactionResult(false, false, message, progress, Collections.emptyList());
    }

    private FactionResult(
            boolean accepted,
            boolean changed,
            String message,
            FactionProgress progress,
            List<FactionEvent> events
    ) {
        this.accepted = accepted;
        this.changed = changed;
        this.message = Objects.requireNonNull(message);
        this.progress = Objects.requireNonNull(progress);
        this.events = new ArrayList<>(Objects.requireNonNull(events));
        if (changed && this.events.isEmpty()) {
            throw new IllegalArgumentException("Uma mudança política precisa gerar eventos.");
        }
    }

    public boolean isAccepted() { return accepted; }
    public boolean isChanged() { return changed; }
    public String getMessage() { return message; }
    public FactionProgress getProgress() { return progress; }
    public List<FactionEvent> getEvents() { return Collections.unmodifiableList(events); }
}
