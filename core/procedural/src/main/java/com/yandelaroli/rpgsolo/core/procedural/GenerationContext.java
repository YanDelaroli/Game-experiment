package com.yandelaroli.rpgsolo.core.procedural;

import java.util.Objects;

public final class GenerationContext {
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 20;

    private final int playerLevel;
    private final ProceduralBiome biome;

    public GenerationContext(int playerLevel, ProceduralBiome biome) {
        if (playerLevel < MIN_LEVEL || playerLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("O nível de referência precisa ficar entre 1 e 20.");
        }
        this.playerLevel = playerLevel;
        this.biome = Objects.requireNonNull(biome, "O bioma procedural é obrigatório.");
    }

    public int getPlayerLevel() { return playerLevel; }
    public ProceduralBiome getBiome() { return biome; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof GenerationContext)) return false;
        GenerationContext that = (GenerationContext) other;
        return playerLevel == that.playerLevel && biome == that.biome;
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerLevel, biome);
    }
}
