package com.yandelaroli.rpgsolo.core.procedural;

final class DeterministicRandom {
    private static final long NON_ZERO_FALLBACK = 0x6A09E667F3BCC909L;
    private long state;

    DeterministicRandom(long seed) {
        state = seed == 0L ? NON_ZERO_FALLBACK : seed;
    }

    int nextInt(int bound) {
        if (bound < 1) throw new IllegalArgumentException("O limite aleatório precisa ser positivo.");
        return (int) Long.remainderUnsigned(nextLong(), bound);
    }

    private long nextLong() {
        long value = state;
        value ^= value >>> 12;
        value ^= value << 25;
        value ^= value >>> 27;
        state = value;
        return value * 0x2545F4914F6CDD1DL;
    }
}
