package com.yandelaroli.rpgsolo.core.campaign;

import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.ImportantDecision;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeChoice;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEnding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Explora todas as escolhas alcançáveis e seus resultados críticos sem alterar a jornada real. */
public final class CampaignRegressionAudit {
    private static final int MAX_STATES = 12_000;
    private static final int MAX_DEPTH = 12;

    public Report inspect(SaveGame initialSave) {
        Objects.requireNonNull(initialSave, "O save de regressão da campanha é obrigatório.");
        CampaignEngine initial = new CampaignEngine(initialSave, sides -> Math.min(20, sides));
        ArrayDeque<Node> pending = new ArrayDeque<>();
        pending.push(new Node(initial.getSaveGame(), 0, "início"));

        LinkedHashSet<String> endingIds = new LinkedHashSet<>();
        LinkedHashSet<String> sceneIds = new LinkedHashSet<>();
        ArrayList<String> issues = new ArrayList<>();
        int visitedStates = 0;
        int exploredBranches = 0;
        int failedChecks = 0;
        int successfulChecks = 0;
        int deadEnds = 0;

        while (!pending.isEmpty()) {
            Node node = pending.pop();
            if (++visitedStates > MAX_STATES) {
                issues.add("A campanha excedeu o limite seguro de " + MAX_STATES + " estados.");
                break;
            }

            CampaignEngine state = new CampaignEngine(node.save, sides -> Math.min(20, sides));
            sceneIds.add(state.getCurrentScene().getId());
            if (state.getProgress().isComplete()) {
                endingIds.add(state.getProgress().getEndingId());
                validateEnding(state, node.path, issues);
                continue;
            }
            if (node.depth >= MAX_DEPTH) {
                issues.add("Profundidade excessiva sem final: " + node.path);
                continue;
            }

            List<NarrativeChoice> choices = state.getAvailableChoices();
            if (choices.isEmpty()) {
                deadEnds++;
                issues.add("Cena sem escolha possível: " + state.getCurrentScene().getId());
                continue;
            }

            for (NarrativeChoice choice : choices) {
                int[] rolls = choice.requiresCheck() ? new int[]{1, 20} : new int[]{20};
                for (int roll : rolls) {
                    exploredBranches++;
                    CampaignEngine branch = new CampaignEngine(
                            node.save,
                            sides -> Math.min(roll, sides)
                    );
                    String path = node.path + " → " + choice.getId() + ":" + roll;
                    CampaignResult result = branch.choose(choice.getId());
                    if (!result.isAccepted()) {
                        issues.add("Escolha disponível rejeitada em " + path + ": " + result.getFeedback());
                        continue;
                    }
                    if (choice.requiresCheck()) {
                        if (result.getNarrativeResult().isSuccessfulPath()) successfulChecks++;
                        else failedChecks++;
                    }
                    validateTransition(node.save, result, path, issues);
                    pending.push(new Node(result.getSaveGame(), node.depth + 1, path));
                }
            }
        }

        for (NarrativeEnding ending : initial.getStory().getEndings()) {
            if (!endingIds.contains(ending.getId())) {
                issues.add("Final inalcançável: " + ending.getId());
            }
        }
        if (failedChecks == 0) issues.add("Nenhuma falha crítica foi exercitada.");
        if (successfulChecks == 0) issues.add("Nenhum sucesso crítico foi exercitado.");
        return new Report(
                visitedStates,
                exploredBranches,
                failedChecks,
                successfulChecks,
                deadEnds,
                sceneIds,
                endingIds,
                issues
        );
    }

    private static void validateTransition(
            SaveGame previous,
            CampaignResult result,
            String path,
            List<String> issues
    ) {
        WorldMemory before = previous.getWorldMemory();
        WorldMemory after = result.getSaveGame().getWorldMemory();
        for (Map.Entry<String, NpcStatus> entry : before.getNpcStatuses().entrySet()) {
            if (entry.getValue() == NpcStatus.DEAD
                    && after.findNpcStatus(entry.getKey()).orElse(null) != NpcStatus.DEAD) {
                issues.add("NPC morto ressuscitou em " + path + ": " + entry.getKey());
            }
        }
        for (Map.Entry<String, CityStatus> entry : before.getCityStatuses().entrySet()) {
            CityStatus current = after.findCityStatus(entry.getKey()).orElse(null);
            if (entry.getValue() == CityStatus.DESTROYED && current != CityStatus.DESTROYED) {
                issues.add("Cidade destruída mudou de estado em " + path + ": " + entry.getKey());
            }
            if (entry.getValue() == CityStatus.SAVED && current == CityStatus.STANDING) {
                issues.add("Cidade salva perdeu esse registro em " + path + ": " + entry.getKey());
            }
        }
        for (Map.Entry<String, ImportantDecision> entry : before.getImportantDecisions().entrySet()) {
            if (!entry.getValue().equals(after.findImportantDecision(entry.getKey()).orElse(null))) {
                issues.add("Decisão permanente foi alterada em " + path + ": " + entry.getKey());
            }
        }
        for (Map.Entry<String, QuestProgress> entry : before.getQuests().entrySet()) {
            if (entry.getValue().isResolved()
                    && !entry.getValue().equals(after.getQuestProgress(entry.getKey()))) {
                issues.add("Missão encerrada foi reaberta em " + path + ": " + entry.getKey());
            }
        }
        for (String consequence : result.getConsequences()) {
            if (consequence.startsWith("Conflito preservado:")) {
                issues.add("A escolha tentou produzir uma contradição em " + path + ": " + consequence);
            }
        }
    }

    private static void validateEnding(CampaignEngine engine, String path, List<String> issues) {
        NarrativeProgress progress = engine.getProgress();
        for (String questId : new String[]{
                OriginalCampaignFactory.QUEST_EMBERS_ID,
                OriginalCampaignFactory.QUEST_OATHS_ID,
                OriginalCampaignFactory.QUEST_HEART_ID
        }) {
            if (!progress.getQuestProgress(questId).isResolved()) {
                issues.add("Missão principal permaneceu aberta em " + path + ": " + questId);
            }
        }

        String expectedOutcome = expectedOutcome(progress.getEndingId());
        String actualOutcome = engine.getSaveGame().getWorldMemory()
                .findImportantDecision(OriginalCampaignFactory.FINAL_DECISION_ID)
                .map(ImportantDecision::getOutcomeId)
                .orElse("");
        if (!expectedOutcome.equals(actualOutcome)) {
            issues.add("O final diverge da memória do mundo em " + path);
        }

        QuestStatus expectedWorldStatus = OriginalCampaignFactory.SURRENDER_ENDING_ID
                .equals(progress.getEndingId()) ? QuestStatus.FAILED : QuestStatus.COMPLETED;
        QuestStatus actualWorldStatus = engine.getSaveGame().getWorldMemory()
                .getQuestProgress(OriginalCampaignFactory.WORLD_QUEST_ID)
                .getStatus();
        if (expectedWorldStatus != actualWorldStatus) {
            issues.add("Missão mundial incompatível com o final em " + path);
        }

        String missionId = "";
        if (progress.hasFlag(OriginalCampaignFactory.CONCORD_FLAG)) {
            missionId = OriginalCampaignFactory.CONCORD_MISSION_ID;
        } else if (progress.hasFlag(OriginalCampaignFactory.LEAGUE_FLAG)) {
            missionId = OriginalCampaignFactory.LEAGUE_MISSION_ID;
        } else if (progress.hasFlag(OriginalCampaignFactory.CIRCLE_FLAG)) {
            missionId = OriginalCampaignFactory.CIRCLE_MISSION_ID;
        }
        if (!missionId.isEmpty()
                && engine.getSaveGame().getFactionProgress().requireMissionStatus(missionId)
                    != FactionMissionStatus.COMPLETED) {
            issues.add("Missão da facção aliada não foi concluída em " + path);
        }
    }

    private static String expectedOutcome(String endingId) {
        return switch (endingId) {
            case OriginalCampaignFactory.GUARD_ENDING_ID -> "guard";
            case OriginalCampaignFactory.FREE_ENDING_ID -> "free";
            case OriginalCampaignFactory.ASH_ENDING_ID -> "ash";
            case OriginalCampaignFactory.DESTROY_ENDING_ID -> "destroy";
            case OriginalCampaignFactory.SURRENDER_ENDING_ID -> "voss";
            default -> "";
        };
    }

    private static final class Node {
        final SaveGame save;
        final int depth;
        final String path;

        Node(SaveGame save, int depth, String path) {
            this.save = save;
            this.depth = depth;
            this.path = path;
        }
    }

    public static final class Report {
        private final int visitedStateCount;
        private final int exploredBranchCount;
        private final int failedCheckCount;
        private final int successfulCheckCount;
        private final int deadEndCount;
        private final Set<String> sceneIds;
        private final Set<String> endingIds;
        private final List<String> issues;

        Report(
                int visitedStateCount,
                int exploredBranchCount,
                int failedCheckCount,
                int successfulCheckCount,
                int deadEndCount,
                Set<String> sceneIds,
                Set<String> endingIds,
                List<String> issues
        ) {
            this.visitedStateCount = visitedStateCount;
            this.exploredBranchCount = exploredBranchCount;
            this.failedCheckCount = failedCheckCount;
            this.successfulCheckCount = successfulCheckCount;
            this.deadEndCount = deadEndCount;
            this.sceneIds = Collections.unmodifiableSet(new LinkedHashSet<>(sceneIds));
            this.endingIds = Collections.unmodifiableSet(new LinkedHashSet<>(endingIds));
            this.issues = Collections.unmodifiableList(new ArrayList<>(issues));
        }

        public boolean isSuccessful() { return issues.isEmpty(); }
        public int getVisitedStateCount() { return visitedStateCount; }
        public int getExploredBranchCount() { return exploredBranchCount; }
        public int getFailedCheckCount() { return failedCheckCount; }
        public int getSuccessfulCheckCount() { return successfulCheckCount; }
        public int getDeadEndCount() { return deadEndCount; }
        public Set<String> getSceneIds() { return sceneIds; }
        public Set<String> getEndingIds() { return endingIds; }
        public List<String> getIssues() { return issues; }
    }
}
