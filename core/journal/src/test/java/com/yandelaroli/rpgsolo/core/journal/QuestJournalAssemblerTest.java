package com.yandelaroli.rpgsolo.core.journal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.yandelaroli.rpgsolo.core.model.Attribute;
import com.yandelaroli.rpgsolo.core.model.CharacterBuilder;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import org.junit.Test;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;

public class QuestJournalAssemblerTest {
    private final QuestJournalAssembler assembler = new QuestJournalAssembler();

    @Test
    public void combinesCampaignNarrativeWorldAndFactionMissionsWithoutIdentifierCollisions() {
        QuestJournal journal = assembler.assemble(richSave());

        assertEquals(10, journal.getTotalCount());
        assertEquals(4, journal.getActionableCount());
        assertEquals(5, journal.getResolvedCount());
        assertEquals(1, journal.getLockedCount());
        assertEquals(2, journal.getEntries().stream()
                .filter(entry -> entry.getQuestId().equals("bridge-crisis"))
                .count());
        assertTrue(journal.getEntries().stream().anyMatch(
                entry -> entry.getQuestId().equals("bridge-crisis")
                        && entry.getScope() == QuestJournalScope.NARRATIVE
        ));
        assertTrue(journal.getEntries().stream().anyMatch(
                entry -> entry.getQuestId().equals("campaign-heart-of-the-veil")
                        && entry.getScope() == QuestJournalScope.CAMPAIGN
        ));
        assertTrue(journal.getEntries().stream().anyMatch(
                entry -> entry.getQuestId().equals("bridge-crisis")
                        && entry.getScope() == QuestJournalScope.WORLD
        ));
    }

    @Test
    public void mapsEveryFactionMissionState() {
        QuestJournal journal = assembler.assemble(richSave());

        for (FactionMissionStatus status : FactionMissionStatus.values()) {
            QuestJournalState expected = QuestJournalState.valueOf(status.name());
            assertTrue(journal.getEntries().stream().anyMatch(
                    entry -> entry.getScope() == QuestJournalScope.FACTION
                            && entry.getState() == expected
            ));
        }
    }

    @Test
    public void prioritizesActiveMissionsBeforeResolvedOnes() {
        QuestJournal journal = assembler.assemble(richSave());

        assertEquals(QuestJournalState.ACTIVE, journal.getEntries().get(0).getState());
        int firstResolved = -1;
        for (int index = 0; index < journal.getEntries().size(); index++) {
            if (journal.getEntries().get(index).getState().isResolved()) {
                firstResolved = index;
                break;
            }
        }
        assertTrue(firstResolved >= journal.getActionableCount());
    }

    @Test
    public void filtersReturnImmutableIndependentViews() {
        QuestJournal journal = assembler.assemble(richSave());

        assertEquals(4, journal.filter(QuestJournalFilter.ACTIONABLE).size());
        assertEquals(5, journal.filter(QuestJournalFilter.RESOLVED).size());
        assertEquals(1, journal.filter(QuestJournalFilter.LOCKED).size());
        assertThrows(
                UnsupportedOperationException.class,
                () -> journal.filter(QuestJournalFilter.ALL).clear()
        );
        assertThrows(UnsupportedOperationException.class, () -> journal.getEntries().clear());
    }

    @Test
    public void producesReadableFallbackTitlesAndNarrativeContext() {
        QuestJournal journal = assembler.assemble(richSave());
        QuestJournalEntry narrative = journal.getEntries().stream()
                .filter(entry -> entry.getScope() == QuestJournalScope.NARRATIVE)
                .findFirst()
                .orElseThrow();

        assertFalse(narrative.getTitle().contains("-"));
        assertTrue(narrative.getContext().contains("Bridge Bell Demo"));
        assertEquals("Open Charter", QuestJournalAssembler.humanize("open_charter"));
    }

    @Test
    public void emptySaveCreatesEmptyJournal() {
        QuestJournal journal = assembler.assemble(SaveGame.newGame(character()));

        assertEquals(0, journal.getTotalCount());
        assertTrue(journal.getEntries().isEmpty());
        assertTrue(journal.filter(QuestJournalFilter.RESOLVED).isEmpty());
    }

    @Test
    public void refusesOutcomeOnUnresolvedEntry() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new QuestJournalEntry(
                        QuestJournalScope.WORLD,
                        "quest",
                        "Quest",
                        "Context",
                        QuestJournalState.ACTIVE,
                        "premature-outcome"
                )
        );
    }

    private SaveGame richSave() {
        LinkedHashMap<String, QuestProgress> narrativeQuests = new LinkedHashMap<>();
        narrativeQuests.put("bridge-crisis", QuestProgress.active());
        narrativeQuests.put("sealed-verdict", QuestProgress.completed("evidence"));
        NarrativeProgress narrative = NarrativeProgress.restore(
                "bridge-bell-demo",
                "crossroads",
                new LinkedHashSet<>(),
                Collections.emptyList(),
                narrativeQuests,
                ""
        );

        LinkedHashMap<String, QuestProgress> campaignQuests = new LinkedHashMap<>();
        campaignQuests.put("campaign-heart-of-the-veil", QuestProgress.active());
        NarrativeProgress campaign = NarrativeProgress.restore(
                "campaign-veil-of-ashes",
                "campaign-broken-heart",
                new LinkedHashSet<>(),
                Collections.singletonList("campaign-support-league"),
                campaignQuests,
                ""
        );

        LinkedHashMap<String, QuestProgress> worldQuests = new LinkedHashMap<>();
        worldQuests.put("bridge-crisis", QuestProgress.failed("bridge-fell"));
        WorldMemory world = WorldMemory.restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                worldQuests,
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList()
        );

        LinkedHashMap<String, FactionMissionStatus> factionMissions = new LinkedHashMap<>();
        for (FactionMissionStatus status : FactionMissionStatus.values()) {
            factionMissions.put("faction-" + status.name().toLowerCase(Locale.ROOT), status);
        }
        FactionProgress factions = FactionProgress.restore(
                Collections.emptyMap(),
                factionMissions,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );

        return new SaveGame(
                "journal-test",
                character(),
                new WorldPosition(5, 4),
                ExplorationProgress.initial(new WorldPosition(5, 4)),
                narrative,
                campaign,
                world,
                NpcRosterProgress.empty(),
                factions,
                InventoryProgress.empty(),
                ProceduralProgress.initial(42L),
                "game",
                10L,
                20L
        );
    }

    private CharacterProfile character() {
        return new CharacterBuilder()
                .setName("Journal Tester")
                .setAttribute(Attribute.STRENGTH, 3)
                .setAttribute(Attribute.AGILITY, 3)
                .setAttribute(Attribute.VIGOR, 3)
                .setAttribute(Attribute.INTELLECT, 2)
                .setAttribute(Attribute.PERCEPTION, 2)
                .setAttribute(Attribute.PRESENCE, 1)
                .setSkills(EnumSet.of(Skill.MELEE, Skill.RANGED, Skill.SURVIVAL))
                .build();
    }
}
