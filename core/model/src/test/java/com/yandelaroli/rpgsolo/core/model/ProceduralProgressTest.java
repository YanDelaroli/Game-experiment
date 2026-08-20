package com.yandelaroli.rpgsolo.core.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProceduralProgressTest {
    @Test
    public void appendsRecordsWithoutMutatingPreviousSnapshot() {
        ProceduralProgress initial = ProceduralProgress.initial(42L);
        ProceduralProgress updated = initial.append(record(1));

        assertEquals(0, initial.getGeneratedCount());
        assertEquals(1, updated.getGeneratedCount());
        assertEquals(2, updated.getNextSequence());
        assertEquals("content-1", updated.getHistory().get(0).getContentId());
    }

    @Test
    public void keepsOnlyTheMostRecentThirtyRecords() {
        ProceduralProgress progress = ProceduralProgress.initial(7L);
        for (int sequence = 1; sequence <= 35; sequence++) {
            progress = progress.append(record(sequence));
        }

        assertEquals(35, progress.getGeneratedCount());
        assertEquals(ProceduralProgress.HISTORY_LIMIT, progress.getHistory().size());
        assertEquals(6, progress.getHistory().get(0).getSequence());
        assertEquals(35, progress.getHistory().get(29).getSequence());
    }

    @Test
    public void rejectsDiscontinuousRestoredHistory() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ProceduralProgress.restore(7L, 4, Collections.singletonList(record(2)))
        );
    }

    @Test
    public void detailsAreDefensivelyCopiedAndReadOnly() {
        LinkedHashMap<String, String> details = new LinkedHashMap<>();
        details.put("Bioma", "Fronteira");
        ProceduralRecord record = new ProceduralRecord(
                1, ProceduralContentType.NAME, 9L, "name-9", "Aryn", "Um nome.", details
        );
        details.put("Uso", "NPC");

        assertEquals(1, record.getDetails().size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> record.getDetails().put("Uso", "NPC")
        );
    }

    private ProceduralRecord record(int sequence) {
        Map<String, String> details = Collections.singletonMap("Bioma", "Fronteira");
        return new ProceduralRecord(
                sequence,
                ProceduralContentType.NAME,
                sequence * 17L,
                "content-" + sequence,
                "Nome " + sequence,
                "Resumo " + sequence,
                details
        );
    }
}
