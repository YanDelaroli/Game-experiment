package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

public final class SaveGame {
    public static final String MAIN_SLOT_ID = "main-slot";

    private final String slotId;
    private final CharacterProfile character;
    private final WorldPosition position;
    private final ExplorationProgress explorationProgress;
    private final NarrativeProgress narrativeProgress;
    private final NarrativeProgress campaignProgress;
    private final WorldMemory worldMemory;
    private final NpcRosterProgress npcRosterProgress;
    private final FactionProgress factionProgress;
    private final InventoryProgress inventoryProgress;
    private final ProceduralProgress proceduralProgress;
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
                InventoryProgress.empty(),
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
                InventoryProgress.empty(),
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
                InventoryProgress.empty(),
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
                InventoryProgress.empty(),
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
                InventoryProgress.empty(),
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
        this(
                slotId,
                character,
                position,
                explorationProgress,
                narrativeProgress,
                worldMemory,
                npcRosterProgress,
                factionProgress,
                InventoryProgress.empty(),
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
            InventoryProgress inventoryProgress,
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
                factionProgress,
                inventoryProgress,
                ProceduralProgress.initial(deriveProceduralSeed(
                        slotId,
                        character == null ? "" : character.getId(),
                        createdAtEpochMillis
                )),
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
            InventoryProgress inventoryProgress,
            ProceduralProgress proceduralProgress,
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
                NarrativeProgress.empty(),
                worldMemory,
                npcRosterProgress,
                factionProgress,
                inventoryProgress,
                proceduralProgress,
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
            NarrativeProgress campaignProgress,
            WorldMemory worldMemory,
            NpcRosterProgress npcRosterProgress,
            FactionProgress factionProgress,
            InventoryProgress inventoryProgress,
            ProceduralProgress proceduralProgress,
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
        this.campaignProgress = Objects.requireNonNull(campaignProgress);
        this.worldMemory = Objects.requireNonNull(worldMemory);
        this.npcRosterProgress = Objects.requireNonNull(npcRosterProgress);
        this.factionProgress = Objects.requireNonNull(factionProgress);
        this.inventoryProgress = Objects.requireNonNull(inventoryProgress);
        this.proceduralProgress = Objects.requireNonNull(proceduralProgress);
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
                slotId, character, newPosition, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, "game",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withCharacter(CharacterProfile newCharacter) {
        return new SaveGame(
                slotId, newCharacter, position, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, lastScreen,
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withExplorationProgress(ExplorationProgress newProgress) {
        return new SaveGame(
                slotId, character, position, newProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, "exploration",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withNarrativeProgress(NarrativeProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, newProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, "narrative",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withCampaignProgress(NarrativeProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, newProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, "campaign",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withWorldMemory(WorldMemory newMemory) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, campaignProgress, newMemory,
                npcRosterProgress, factionProgress, inventoryProgress, proceduralProgress, "world",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withNpcRosterProgress(NpcRosterProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                newProgress, factionProgress, inventoryProgress, proceduralProgress, "npcs",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withFactionProgress(FactionProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, newProgress, inventoryProgress, proceduralProgress, "factions",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withInventoryProgress(InventoryProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, newProgress, proceduralProgress, "inventory",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public SaveGame withProceduralProgress(ProceduralProgress newProgress) {
        return new SaveGame(
                slotId, character, position, explorationProgress, narrativeProgress, campaignProgress, worldMemory,
                npcRosterProgress, factionProgress, inventoryProgress, newProgress, "procedural",
                createdAtEpochMillis, System.currentTimeMillis()
        );
    }

    public static long deriveProceduralSeed(String slotId, String characterId, long createdAtEpochMillis) {
        String material = (slotId == null ? "" : slotId.trim())
                + "\u001f" + (characterId == null ? "" : characterId.trim());
        long hash = 0xCBF29CE484222325L;
        for (int index = 0; index < material.length(); index++) {
            hash ^= material.charAt(index);
            hash *= 0x100000001B3L;
        }
        hash ^= createdAtEpochMillis;
        hash = (hash ^ (hash >>> 30)) * 0xBF58476D1CE4E5B9L;
        hash = (hash ^ (hash >>> 27)) * 0x94D049BB133111EBL;
        hash ^= hash >>> 31;
        return hash == 0L ? 0x9E3779B97F4A7C15L : hash;
    }

    public String getSlotId() { return slotId; }
    public CharacterProfile getCharacter() { return character; }
    public WorldPosition getPosition() { return position; }
    public ExplorationProgress getExplorationProgress() { return explorationProgress; }
    public NarrativeProgress getNarrativeProgress() { return narrativeProgress; }
    public NarrativeProgress getCampaignProgress() { return campaignProgress; }
    public WorldMemory getWorldMemory() { return worldMemory; }
    public NpcRosterProgress getNpcRosterProgress() { return npcRosterProgress; }
    public FactionProgress getFactionProgress() { return factionProgress; }
    public InventoryProgress getInventoryProgress() { return inventoryProgress; }
    public ProceduralProgress getProceduralProgress() { return proceduralProgress; }
    public String getLastScreen() { return lastScreen; }
    public long getCreatedAtEpochMillis() { return createdAtEpochMillis; }
    public long getUpdatedAtEpochMillis() { return updatedAtEpochMillis; }
}
