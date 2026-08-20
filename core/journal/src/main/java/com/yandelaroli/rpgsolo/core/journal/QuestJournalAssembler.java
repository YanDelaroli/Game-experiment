package com.yandelaroli.rpgsolo.core.journal;

import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/** Reúne missões dos quatro domínios sem misturar identificadores ou alterar o save. */
public final class QuestJournalAssembler {
    public QuestJournal assemble(SaveGame saveGame) {
        Objects.requireNonNull(saveGame, "O save é obrigatório.");
        List<QuestJournalEntry> entries = new ArrayList<>();

        for (Map.Entry<String, QuestProgress> entry :
                saveGame.getNarrativeProgress().getQuests().entrySet()) {
            entries.add(fromQuest(
                    QuestJournalScope.NARRATIVE,
                    entry.getKey(),
                    entry.getValue(),
                    narrativeContext(saveGame)
            ));
        }
        for (Map.Entry<String, QuestProgress> entry :
                saveGame.getCampaignProgress().getQuests().entrySet()) {
            entries.add(fromQuest(
                    QuestJournalScope.CAMPAIGN,
                    entry.getKey(),
                    entry.getValue(),
                    campaignContext(saveGame)
            ));
        }
        for (Map.Entry<String, QuestProgress> entry : saveGame.getWorldMemory().getQuests().entrySet()) {
            entries.add(fromQuest(
                    QuestJournalScope.WORLD,
                    entry.getKey(),
                    entry.getValue(),
                    "Registro persistente da memória do mundo"
            ));
        }
        for (Map.Entry<String, FactionMissionStatus> entry :
                saveGame.getFactionProgress().getMissions().entrySet()) {
            entries.add(new QuestJournalEntry(
                    QuestJournalScope.FACTION,
                    entry.getKey(),
                    humanize(entry.getKey()),
                    "Missão política ligada à reputação de facção",
                    fromFactionStatus(entry.getValue()),
                    ""
            ));
        }

        entries.sort(Comparator
                .comparingInt((QuestJournalEntry entry) -> entry.getState().getSortOrder())
                .thenComparing(entry -> entry.getScope().ordinal())
                .thenComparing(QuestJournalEntry::getQuestId));
        return new QuestJournal(entries);
    }

    private QuestJournalEntry fromQuest(
            QuestJournalScope scope,
            String id,
            QuestProgress progress,
            String context
    ) {
        return new QuestJournalEntry(
                scope,
                id,
                humanize(id),
                context,
                fromQuestStatus(progress.getStatus()),
                progress.getOutcomeId()
        );
    }

    private QuestJournalState fromQuestStatus(QuestStatus status) {
        switch (status) {
            case ACTIVE: return QuestJournalState.ACTIVE;
            case COMPLETED: return QuestJournalState.COMPLETED;
            case FAILED: return QuestJournalState.FAILED;
            case NOT_STARTED:
            default: return QuestJournalState.NOT_STARTED;
        }
    }

    private QuestJournalState fromFactionStatus(FactionMissionStatus status) {
        switch (status) {
            case AVAILABLE: return QuestJournalState.AVAILABLE;
            case ACTIVE: return QuestJournalState.ACTIVE;
            case COMPLETED: return QuestJournalState.COMPLETED;
            case FAILED: return QuestJournalState.FAILED;
            case EXCLUDED: return QuestJournalState.EXCLUDED;
            case LOCKED:
            default: return QuestJournalState.LOCKED;
        }
    }

    private String narrativeContext(SaveGame saveGame) {
        String storyId = saveGame.getNarrativeProgress().getStoryId();
        return storyId.isEmpty()
                ? "Missão vinculada ao motor narrativo"
                : "História: " + humanize(storyId);
    }

    private String campaignContext(SaveGame saveGame) {
        String storyId = saveGame.getCampaignProgress().getStoryId();
        return storyId.isEmpty()
                ? "Missão vinculada à campanha principal"
                : "Campanha: " + humanize(storyId);
    }

    public static String humanize(String identifier) {
        String normalized = identifier == null ? "" : identifier.trim();
        if (normalized.isEmpty()) throw new IllegalArgumentException("O identificador é obrigatório.");
        String[] words = normalized.replace('_', '-').split("-+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(' ');
            String lower = word.toLowerCase(Locale.ROOT);
            result.append(Character.toUpperCase(lower.charAt(0))).append(lower.substring(1));
        }
        return result.toString();
    }
}
