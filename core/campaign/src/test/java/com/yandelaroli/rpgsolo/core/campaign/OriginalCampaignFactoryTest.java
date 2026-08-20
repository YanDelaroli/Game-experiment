package com.yandelaroli.rpgsolo.core.campaign;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeStory;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;

public class OriginalCampaignFactoryTest {
    @Test
    public void definesOriginalWorldConflictVillainAndFourRegions() {
        CampaignCodex codex = OriginalCampaignFactory.createCodex();

        assertEquals("A Fronteira do Véu", codex.getWorldName());
        assertEquals("Magistrado Edran Voss", codex.getVillainName());
        assertEquals(4, codex.getRegions().size());
        assertTrue(codex.getCentralConflict().contains("Coração"));
    }

    @Test
    public void storyHasFourActsThreeQuestsAndFiveEndings() {
        NarrativeStory story = OriginalCampaignFactory.createStory();
        Set<Integer> acts = story.getScenes().stream()
                .map(scene -> scene.getActNumber())
                .collect(Collectors.toSet());

        assertEquals(Set.of(1, 2, 3, 4), acts);
        assertEquals(13, story.getScenes().size());
        assertEquals(3, story.getQuests().size());
        assertEquals(5, story.getEndings().size());
        assertEquals(QuestStatus.NOT_STARTED,
                com.yandelaroli.rpgsolo.core.model.QuestProgress.notStarted().getStatus());
    }

    @Test
    public void campaignPoliticalContentUsesIndependentIdentifiers() {
        assertEquals(3, OriginalCampaignFactory.createFactions().size());
        assertEquals(3, OriginalCampaignFactory.createFactionActions().size());
        assertEquals(3, OriginalCampaignFactory.createFactionMissions().size());
        assertTrue(OriginalCampaignFactory.CONFLICT_ID.startsWith("campaign-"));
        assertTrue(OriginalCampaignFactory.CONCORD_MISSION_ID.startsWith("campaign-"));
    }
}
