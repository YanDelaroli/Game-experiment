package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ProceduralProgress {
    public static final int HISTORY_LIMIT = 30;

    private final long worldSeed;
    private final int nextSequence;
    private final ArrayList<ProceduralRecord> history;

    private ProceduralProgress(long worldSeed, int nextSequence, List<ProceduralRecord> history) {
        if (nextSequence < 1) {
            throw new IllegalArgumentException("A próxima sequência procedural precisa ser positiva.");
        }
        this.worldSeed = worldSeed;
        this.nextSequence = nextSequence;
        this.history = copyHistory(nextSequence, history);
    }

    public static ProceduralProgress initial(long worldSeed) {
        return new ProceduralProgress(worldSeed, 1, Collections.emptyList());
    }

    public static ProceduralProgress restore(
            long worldSeed,
            int nextSequence,
            List<ProceduralRecord> history
    ) {
        return new ProceduralProgress(worldSeed, nextSequence, history);
    }

    public ProceduralProgress append(ProceduralRecord record) {
        Objects.requireNonNull(record, "O registro procedural é obrigatório.");
        if (record.getSequence() != nextSequence) {
            throw new IllegalArgumentException("O registro procedural não corresponde à próxima sequência.");
        }
        ArrayList<ProceduralRecord> updated = new ArrayList<>(history);
        updated.add(record);
        if (updated.size() > HISTORY_LIMIT) updated.remove(0);
        return new ProceduralProgress(worldSeed, nextSequence + 1, updated);
    }

    public long getWorldSeed() { return worldSeed; }
    public int getNextSequence() { return nextSequence; }
    public int getGeneratedCount() { return nextSequence - 1; }
    public List<ProceduralRecord> getHistory() { return Collections.unmodifiableList(history); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ProceduralProgress)) return false;
        ProceduralProgress that = (ProceduralProgress) other;
        return worldSeed == that.worldSeed
                && nextSequence == that.nextSequence
                && history.equals(that.history);
    }

    @Override
    public int hashCode() {
        return Objects.hash(worldSeed, nextSequence, history);
    }

    private static ArrayList<ProceduralRecord> copyHistory(
            int nextSequence,
            List<ProceduralRecord> source
    ) {
        Objects.requireNonNull(source, "O histórico procedural é obrigatório.");
        if (source.size() > HISTORY_LIMIT) {
            throw new IllegalArgumentException("O histórico procedural excedeu o limite persistente.");
        }
        if (source.size() > nextSequence - 1) {
            throw new IllegalArgumentException("O histórico procedural excede a quantidade gerada.");
        }
        int expectedSequence = nextSequence - source.size();
        ArrayList<ProceduralRecord> copy = new ArrayList<>();
        for (ProceduralRecord record : source) {
            ProceduralRecord required = Objects.requireNonNull(record);
            if (required.getSequence() != expectedSequence) {
                throw new IllegalArgumentException("O histórico procedural precisa ser contínuo.");
            }
            copy.add(required);
            expectedSequence++;
        }
        return copy;
    }
}
