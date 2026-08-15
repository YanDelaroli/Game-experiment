package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.InventoryEvent;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class InventoryResult {
    private final boolean accepted;
    private final boolean changed;
    private final String message;
    private final InventoryProgress progress;
    private final CharacterProfile character;
    private final List<InventoryEvent> events;

    InventoryResult(
            boolean accepted,
            boolean changed,
            String message,
            InventoryProgress progress,
            CharacterProfile character,
            List<InventoryEvent> events
    ) {
        this.accepted = accepted;
        this.changed = changed;
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("O resultado do inventário precisa de uma mensagem.");
        }
        this.message = message.trim();
        this.progress = Objects.requireNonNull(progress);
        this.character = Objects.requireNonNull(character);
        this.events = Collections.unmodifiableList(new ArrayList<>(events));
    }

    public boolean isAccepted() { return accepted; }
    public boolean isChanged() { return changed; }
    public String getMessage() { return message; }
    public InventoryProgress getProgress() { return progress; }
    public CharacterProfile getCharacter() { return character; }
    public List<InventoryEvent> getEvents() { return events; }
}
