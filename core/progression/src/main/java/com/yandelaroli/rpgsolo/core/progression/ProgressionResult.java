package com.yandelaroli.rpgsolo.core.progression;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;

import java.util.Objects;

public final class ProgressionResult {
    private final boolean accepted;
    private final boolean changed;
    private final String message;
    private final CharacterProfile character;
    private final int levelsGained;

    private ProgressionResult(
            boolean accepted,
            boolean changed,
            String message,
            CharacterProfile character,
            int levelsGained
    ) {
        this.accepted = accepted;
        this.changed = changed;
        this.message = Objects.requireNonNull(message);
        this.character = Objects.requireNonNull(character);
        this.levelsGained = Math.max(0, levelsGained);
    }

    static ProgressionResult changed(String message, CharacterProfile character, int levelsGained) {
        return new ProgressionResult(true, true, message, character, levelsGained);
    }

    static ProgressionResult unchanged(String message, CharacterProfile character) {
        return new ProgressionResult(true, false, message, character, 0);
    }

    static ProgressionResult rejected(String message, CharacterProfile character) {
        return new ProgressionResult(false, false, message, character, 0);
    }

    public boolean isAccepted() { return accepted; }
    public boolean isChanged() { return changed; }
    public String getMessage() { return message; }
    public CharacterProfile getCharacter() { return character; }
    public int getLevelsGained() { return levelsGained; }
}
