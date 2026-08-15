package com.yandelaroli.rpgsolo.core.world;

import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;

import java.util.Objects;
import java.util.Optional;

public final class WorldMemoryUpdate {
    private final boolean accepted;
    private final boolean changed;
    private final String message;
    private final WorldMemory memory;
    private final WorldMemoryEvent event;

    static WorldMemoryUpdate changed(String message, WorldMemory memory, WorldMemoryEvent event) {
        return new WorldMemoryUpdate(true, true, message, memory, event);
    }

    static WorldMemoryUpdate unchanged(String message, WorldMemory memory) {
        return new WorldMemoryUpdate(true, false, message, memory, null);
    }

    static WorldMemoryUpdate rejected(String message, WorldMemory memory) {
        return new WorldMemoryUpdate(false, false, message, memory, null);
    }

    private WorldMemoryUpdate(
            boolean accepted,
            boolean changed,
            String message,
            WorldMemory memory,
            WorldMemoryEvent event
    ) {
        this.accepted = accepted;
        this.changed = changed;
        this.message = Objects.requireNonNull(message);
        this.memory = Objects.requireNonNull(memory);
        this.event = event;
    }

    public boolean isAccepted() { return accepted; }
    public boolean isChanged() { return changed; }
    public String getMessage() { return message; }
    public WorldMemory getMemory() { return memory; }
    public Optional<WorldMemoryEvent> getEvent() { return Optional.ofNullable(event); }
}
