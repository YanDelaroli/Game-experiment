package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class SaveGame {
    public static final String MAIN_SLOT_ID = "main-slot";

    private final String slotId;
    private final CharacterProfile character;
    private final WorldPosition position;
    private final ExplorationProgress explorationProgress;
    private final NarrativeProgress narrativeProgress;
    private final WorldMemory worldMemory;
    private final NpcRosterProgress npcRosterProgress;
    private final FactionProgress factionProgress;
    private final String lastScreen;
    private final long createdAtEpochMillis;
    private final long updatedAtEpochMillis;

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        this(
                slotId,
                character,
                position,
                ExplorationProgress.initial(position),
                NarrativeProgress.empty(),
                WorldMemory.empty(),
                NpcRosterProgress.empty(),
                FactionProgress.empty(),
                lastScreen,
                createdAtEpochMillis,
                updatedAtEpochMillis
        );
    }

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            ExplorationProgress explorationProgress,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        this(
                slotId,
                character,
                position,
                explorationProgress,
                NarrativeProgress.empty(),
                WorldMemory.empty(),
                NpcRosterProgress.empty(),
                FactionProgress.empty(),
                lastScreen,
                createdAtEpochMillis,
                updatedAtEpochMillis
        );
    }

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            ExplorationProgress explorationProgress,
            NarrativeProgress narrativeProgress,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        this(
                slotId,
                character,
                position,
                explorationProgress,
                narrativeProgress,
                WorldMemory.empty(),
                NpcRosterProgress.empty(),
                FactionProgress.empty(),
                lastScreen,
                createdAtEpochMillis,
                updatedAtEpochMillis
        );
    }

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            ExplorationProgress explorationProgress,
            NarrativeProgress narrativeProgress,
            WorldMemory worldMemory,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        this(
                slotId,
                character,
                position,
                explorationProgress,
                narrativeProgress,
                worldMemory,
                NpcRosterProgress.empty(),
                FactionProgress.empty(),
                lastScreen,
                createdAtEpochMillis,
                updatedAtEpochMillis
        );
    }

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            ExplorationProgress explorationProgress,
            NarrativeProgress narrativeProgress,
            WorldMemory worldMemory,
            NpcRosterProgress npcRosterProgress,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        this(
                slotId,
                character,
                position,
                explorationProgress,
                narrativeProgress,
                worldMemory,
                npcRosterProgress,
                FactionProgress.empty(),
                lastScreen,
                createdAtEpochMillis,
                updatedAtEpochMillis
        );
    }

    public SaveGame(
            String slotId,
            CharacterProfile character,
            WorldPosition position,
            ExplorationProgress explorationProgress,
            NarrativeProgress narrativeProgress,
            WorldMemory worldMemory,
            NpcRosterProgress npcRosterProgress,
            FactionProgress factionProgress,
            String lastScreen,
            long createdAtEpochMillis,
            long updatedAtEpochMillis
    ) {
        if (slotId == null || slotId.trim().isEmpty()) {
            throw new IllegalArgumentException("O slot do save é obrigatório.");
        }
        this.slotId = slotId;
        this.character = Objects.requireNonNull(character);
        this.position = Objects.requireNonNull(position);
        this.explorationProgress = Objects.requireNonNull(explorationProgress);
        this.narrativeProgress = Objects.requireNonNull(narrativeProgress);
        this.worldMemory = Objects.requireNonNull(worldMemory);
        this.npcRosterProgress = Objects.requireNonNull(npcRosterProgress);
        this.factionProgress = Objects.requireNonNull(factionProgress);
        this.lastScreen = lastScreen == null ? "game" : lastScreen;
        this.createdAtEpochMillis = createdAtEpochMillis;
        this.updatedAtEpochMillis = updatedAtEpochMillis;
    }

    public static SaveGame newGame(CharacterProfile character) {
        long now = System.currentTimeMillis();
        return new SaveGame(MAIN_SLOT_ID, character, new WorldPosition(5, 4), "game", now, now);
    }

    public SaveGame withPosition(WorldPosition newPosition) {
        return new SaveGame(
                slotId, character, newPosition, explorationProgress, narrativeProgress, worldMemory,
                npcRosterProgress, factionProgress, "game",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withCharacter(CharacterProfile newCharacter) {
        return new SaveGame(
                slotId, newCharacter, position, explorationProgress, narrativeProgress, worldMemory,
                npcRosterProgress, factionProgress, lastScreen,
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withExplorationProgress(ExplorationProgress newProgress) {
        return new SaveGame(
                slotId, character, position, newProgress, narrativeProgress, worldMemory,
                npcRosterProgress, factionProgress, "exploration",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withNarrativeProgress(NarrativeProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, newProgress, worldMemory,
                npcRosterProgress, factionProgress, "narrative",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withWorldMemory(WorldMemory newMemory) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, newMemory,
                npcRosterProgress, factionProgress, "world",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withNpcRosterProgress(NpcRosterProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, worldMemory,
                newProgress, factionProgress, "npcs",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withFactionProgress(FactionProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, worldMemory,
                npcRosterProgress, newProgress, "factions",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public String getSlotId() { return slotId; }
    public CharacterProfile getCharacter() { return character; }
    public WorldPosition getPosition() { return position; }
    public ExplorationProgress getExplorationProgress() { return explorationProgress; }
    public NarrativeProgress getNarrativeProgress() { return narrativeProgress; }
    public WorldMemory getWorldMemory() { return worldMemory; }
    public NpcRosterProgress getNpcRosterProgress() { return npcRosterProgress; }
    public FactionProgress getFactionProgress() { return factionProgress; }
    public String getLastScreen() { return lastScreen; }
    public long getCreatedAtEpochMillis() { return createdAtEpochMillis; }
    public long getUpdatedAtEpochMillis() { return updatedAtEpochMillis; }
}
