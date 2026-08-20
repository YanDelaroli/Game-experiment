package com.yandelaroli.rpgsolo.core.procedural;

import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ProceduralEngine {
    private static final long GOLDEN_GAMMA = 0x9E3779B97F4A7C15L;
    private static final long TYPE_GAMMA = 0xD1B54A32D192ED03L;

    private final ProceduralGenerator generator;
    private ProceduralProgress progress;

    public ProceduralEngine(ProceduralProgress progress) {
        this(progress, new ProceduralGenerator());
    }

    ProceduralEngine(ProceduralProgress progress, ProceduralGenerator generator) {
        this.progress = Objects.requireNonNull(progress, "O progresso procedural é obrigatório.");
        this.generator = Objects.requireNonNull(generator, "O gerador procedural é obrigatório.");
    }

    public GeneratedContent generate(ProceduralContentType type, GenerationContext context) {
        Objects.requireNonNull(type, "O tipo de conteúdo é obrigatório.");
        int sequence = progress.getNextSequence();
        long contentSeed = contentSeedFor(progress.getWorldSeed(), sequence, type);
        GeneratedContent content = generator.generate(type, contentSeed, context);
        progress = progress.append(content.toRecord(sequence, contentSeed));
        return content;
    }

    public List<GeneratedContent> generateAll(GenerationContext context) {
        ArrayList<GeneratedContent> generated = new ArrayList<>();
        for (ProceduralContentType type : ProceduralContentType.values()) {
            generated.add(generate(type, context));
        }
        return Collections.unmodifiableList(generated);
    }

    public ProceduralProgress getProgress() {
        return progress;
    }

    public static long contentSeedFor(
            long worldSeed,
            int sequence,
            ProceduralContentType type
    ) {
        if (sequence < 1) throw new IllegalArgumentException("A sequência precisa ser positiva.");
        Objects.requireNonNull(type, "O tipo de conteúdo é obrigatório.");
        long value = worldSeed + GOLDEN_GAMMA * sequence + TYPE_GAMMA * (type.ordinal() + 1L);
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return value == 0L ? GOLDEN_GAMMA : value;
    }
}
