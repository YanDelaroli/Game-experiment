package com.yandelaroli.rpgsolo.core.narrative;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import org.junit.Test;

public class NarrativeConditionTest {
    @Test
    public void matchesRequiredAndForbiddenFlags() {
        NarrativeProgress progress = NarrativeProgress.restore(
                "story",
                "scene",
                new LinkedHashSet<>(Arrays.asList("trusted", "proof")),
                Collections.emptyList(),
                Collections.emptyMap(),
                ""
        );

        assertTrue(new NarrativeCondition(
                Collections.singleton("proof"),
                Collections.singleton("exposed")
        ).matches(progress));
        assertFalse(new NarrativeCondition(
                Collections.singleton("proof"),
                Collections.singleton("trusted")
        ).matches(progress));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsContradictoryFlagCondition() {
        new NarrativeCondition(Collections.singleton("same"), Collections.singleton("same"));
    }
}
