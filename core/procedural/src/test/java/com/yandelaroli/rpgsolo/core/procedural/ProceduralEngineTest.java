package com.yandelaroli.rpgsolo.core.procedural;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;

import org.junit.Test;

public class ProceduralEngineTest {
    private final GenerationContext context = new GenerationContext(
            4,
            ProceduralBiome.FRONTIER_ROADS
    );

    @Test
    public void enginesWithSameProgressReplayTheSameSequence() {
        ProceduralProgress start = ProceduralProgress.initial(2025L);
        ProceduralEngine first = new ProceduralEngine(start);
        ProceduralEngine second = new ProceduralEngine(start);

        assertEquals(
                first.generate(ProceduralContentType.NAME, context),
                second.generate(ProceduralContentType.NAME, context)
        );
        assertEquals(
                first.generate(ProceduralContentType.RANDOM_ENCOUNTER, context),
                second.generate(ProceduralContentType.RANDOM_ENCOUNTER, context)
        );
        assertEquals(first.getProgress(), second.getProgress());
    }

    @Test
    public void sequenceChangesContentWithoutChangingWorldSeed() {
        ProceduralEngine engine = new ProceduralEngine(ProceduralProgress.initial(2025L));
        GeneratedContent first = engine.generate(ProceduralContentType.NAME, context);
        GeneratedContent second = engine.generate(ProceduralContentType.NAME, context);

        assertNotEquals(first.getId(), second.getId());
        assertEquals(2025L, engine.getProgress().getWorldSeed());
        assertEquals(2, engine.getProgress().getGeneratedCount());
    }

    @Test
    public void restoredProgressContinuesAtTheExpectedSeed() {
        ProceduralEngine original = new ProceduralEngine(ProceduralProgress.initial(77L));
        original.generate(ProceduralContentType.TREASURE, context);
        ProceduralProgress checkpoint = original.getProgress();

        GeneratedContent expected = original.generate(ProceduralContentType.SMALL_EVENT, context);
        ProceduralEngine restored = new ProceduralEngine(checkpoint);
        GeneratedContent actual = restored.generate(ProceduralContentType.SMALL_EVENT, context);

        assertEquals(expected, actual);
        assertEquals(original.getProgress(), restored.getProgress());
    }

    @Test
    public void historyLimitDoesNotResetTheGlobalSequence() {
        ProceduralEngine engine = new ProceduralEngine(ProceduralProgress.initial(5L));
        for (int index = 0; index < 40; index++) {
            engine.generate(ProceduralContentType.SMALL_EVENT, context);
        }

        assertEquals(40, engine.getProgress().getGeneratedCount());
        assertEquals(30, engine.getProgress().getHistory().size());
        assertEquals(11, engine.getProgress().getHistory().get(0).getSequence());
        assertEquals(41, engine.getProgress().getNextSequence());
    }
}
