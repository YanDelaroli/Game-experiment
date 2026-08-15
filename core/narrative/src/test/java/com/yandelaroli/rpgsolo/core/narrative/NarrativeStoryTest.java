package com.yandelaroli.rpgsolo.core.narrative;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class NarrativeStoryTest {
    @Test(expected = IllegalArgumentException.class)
    public void rejectsChoiceTargetThatDoesNotExist() {
        NarrativeScene start = new NarrativeScene.Builder("start", 1, "Ato", "Vigia", "Texto")
                .choice(new NarrativeChoice.Builder("go", "Ir").leadsTo("missing").build())
                .build();
        NarrativeScene end = new NarrativeScene.Builder("end", 1, "Ato", "Vigia", "Fim")
                .ending("ending")
                .build();

        new NarrativeStory(
                "story",
                "História",
                "start",
                Arrays.asList(start, end),
                Collections.singletonList(new NarrativeEnding("ending", "Final", "Descrição")),
                Collections.emptyList()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateChoiceIdsAcrossScenes() {
        NarrativeChoice firstChoice = new NarrativeChoice.Builder("same", "Primeira").leadsTo("middle").build();
        NarrativeChoice secondChoice = new NarrativeChoice.Builder("same", "Segunda").leadsTo("end").build();
        NarrativeScene start = new NarrativeScene.Builder("start", 1, "Ato", "A", "Texto")
                .choice(firstChoice)
                .build();
        NarrativeScene middle = new NarrativeScene.Builder("middle", 1, "Ato", "B", "Texto")
                .choice(secondChoice)
                .build();
        NarrativeScene end = new NarrativeScene.Builder("end", 1, "Ato", "C", "Fim")
                .ending("ending")
                .build();

        new NarrativeStory(
                "story",
                "História",
                "start",
                Arrays.asList(start, middle, end),
                Collections.singletonList(new NarrativeEnding("ending", "Final", "Descrição")),
                Collections.emptyList()
        );
    }
}
