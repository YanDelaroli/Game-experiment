package com.yandelaroli.rpgsolo.core.faction;

import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionEventType;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.PoliticalConsequence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class FactionEngine {
    private final ArrayList<FactionDefinition> factions;
    private final ArrayList<FactionConflictDefinition> conflicts;
    private final ArrayList<FactionMissionDefinition> missions;
    private final ArrayList<FactionAction> actions;
    private final LinkedHashMap<String, FactionDefinition> factionsById;
    private final LinkedHashMap<String, FactionConflictDefinition> conflictsById;
    private final LinkedHashMap<String, FactionMissionDefinition> missionsById;
    private final LinkedHashMap<String, FactionAction> actionsById;
    private final boolean progressReconciled;
    private FactionProgress progress;

    public FactionEngine(
            List<FactionDefinition> factions,
            List<FactionConflictDefinition> conflicts,
            List<FactionMissionDefinition> missions,
            List<FactionAction> actions,
            FactionProgress savedProgress
    ) {
        this.factions = copyRequired(factions, "As facções são obrigatórias.");
        if (this.factions.isEmpty()) throw new IllegalArgumentException("Ao menos uma facção é obrigatória.");
        this.conflicts = copyRequired(conflicts, "Os conflitos são obrigatórios.");
        this.missions = copyRequired(missions, "As missões são obrigatórias.");
        this.actions = copyRequired(actions, "As decisões políticas são obrigatórias.");
        this.factionsById = indexFactions(this.factions);
        this.conflictsById = indexConflicts(this.conflicts);
        this.missionsById = indexMissions(this.missions);
        this.actionsById = indexActions(this.actions);
        validateDefinitions();
        Reconciliation reconciliation = reconcile(
                Objects.requireNonNull(savedProgress, "O progresso político é obrigatório.")
        );
        this.progress = reconciliation.progress;
        this.progressReconciled = reconciliation.changed;
        validateSavedProgress();
    }

    public FactionProgress getProgress() { return progress; }
    public boolean wasProgressReconciled() { return progressReconciled; }
    public List<FactionDefinition> getFactions() { return Collections.unmodifiableList(factions); }
    public List<FactionConflictDefinition> getConflicts() { return Collections.unmodifiableList(conflicts); }
    public List<FactionMissionDefinition> getMissions() { return Collections.unmodifiableList(missions); }
    public List<FactionAction> getActions() { return Collections.unmodifiableList(actions); }

    public Optional<FactionDefinition> findFaction(String factionId) {
        return Optional.ofNullable(factionsById.get(normalize(factionId)));
    }

    public Optional<FactionConflictDefinition> findConflict(String conflictId) {
        return Optional.ofNullable(conflictsById.get(normalize(conflictId)));
    }

    public Optional<FactionMissionDefinition> findMission(String missionId) {
        return Optional.ofNullable(missionsById.get(normalize(missionId)));
    }

    public List<FactionMissionDefinition> missionsFor(String factionId) {
        String id = normalize(factionId);
        ArrayList<FactionMissionDefinition> result = new ArrayList<>();
        for (FactionMissionDefinition mission : missions) {
            if (mission.getFactionId().equals(id)) result.add(mission);
        }
        return Collections.unmodifiableList(result);
    }

    public boolean isActionAvailable(FactionAction action) {
        Objects.requireNonNull(action, "A decisão política é obrigatória.");
        if (progress.hasResolvedAction(action.getId())) return false;
        if (action.getExclusiveGroupId().isEmpty()) return true;
        for (FactionAction candidate : actions) {
            if (!candidate.getId().equals(action.getId())
                    && candidate.getExclusiveGroupId().equals(action.getExclusiveGroupId())
                    && progress.hasResolvedAction(candidate.getId())) {
                return false;
            }
        }
        return true;
    }

    public FactionResult resolveAction(String actionId) {
        FactionAction action = requireAction(actionId);
        if (progress.hasResolvedAction(action.getId())) {
            return FactionResult.unchanged("Essa decisão política já foi registrada.", progress);
        }
        if (!isActionAvailable(action)) {
            return FactionResult.rejected(
                    "Outra aliança exclusiva já foi escolhida para essa disputa.",
                    progress
            );
        }

        FactionConflictState previousConflict = null;
        FactionConflictStatus targetConflictStatus = null;
        if (action.getConflictId().isPresent()) {
            String conflictId = action.getConflictId().orElseThrow();
            previousConflict = progress.requireConflict(conflictId);
            targetConflictStatus = action.getConflictStatus().orElseThrow();
            if (!isAllowedTransition(previousConflict.getStatus(), targetConflictStatus)) {
                return FactionResult.rejected("A transição solicitada não é válida para o conflito atual.", progress);
            }
        }

        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>(progress.getReputations());
        LinkedHashMap<String, FactionMissionStatus> missionStates = new LinkedHashMap<>(progress.getMissions());
        LinkedHashMap<String, FactionConflictState> conflictStates = new LinkedHashMap<>(progress.getConflicts());
        LinkedHashSet<String> resolvedActions = new LinkedHashSet<>(progress.getResolvedActionIds());
        ArrayList<FactionEvent> history = new ArrayList<>(progress.getHistory());
        ArrayList<FactionEvent> newEvents = new ArrayList<>();

        applyReputationChanges(
                action.getReputationChanges(),
                action.getId(),
                action.getSummary(),
                reputations,
                history,
                newEvents
        );
        if (previousConflict != null && previousConflict.getStatus() != targetConflictStatus) {
            FactionConflictState updated = FactionConflictState.restore(
                    previousConflict.getConflictId(),
                    targetConflictStatus,
                    ""
            );
            conflictStates.put(updated.getConflictId(), updated);
            addEvent(
                    history,
                    newEvents,
                    FactionEventType.CONFLICT_CHANGED,
                    updated.getConflictId(),
                    action.getId(),
                    previousConflict.getStatus().name(),
                    updated.getStatus().name(),
                    action.getSummary()
            );
        }
        refreshMissionAvailability(
                reputations,
                missionStates,
                action.getId(),
                history,
                newEvents
        );
        if (newEvents.isEmpty()) {
            return FactionResult.unchanged("A decisão não produziria nenhuma mudança política.", progress);
        }
        resolvedActions.add(action.getId());
        progress = FactionProgress.restore(
                reputations,
                missionStates,
                conflictStates,
                progress.getPoliticalConsequences(),
                resolvedActions,
                history
        );
        return FactionResult.changed(action.getSummary(), progress, newEvents);
    }

    public FactionResult acceptMission(String missionId) {
        FactionMissionDefinition mission = requireMission(missionId);
        FactionMissionStatus status = progress.requireMissionStatus(mission.getId());
        if (status == FactionMissionStatus.ACTIVE || status == FactionMissionStatus.COMPLETED) {
            return FactionResult.unchanged("Essa missão exclusiva já foi assumida.", progress);
        }
        if (status != FactionMissionStatus.AVAILABLE) {
            return FactionResult.rejected(
                    "A missão exige reputação " + signed(mission.getMinimumReputation())
                            + " e nenhuma aliança rival ativa.",
                    progress
            );
        }
        Optional<FactionMissionDefinition> claimed = findClaimedMission(
                mission.getExclusiveGroupId(),
                progress.getMissions()
        );
        if (claimed.isPresent() && !claimed.orElseThrow().getId().equals(mission.getId())) {
            return FactionResult.rejected("Uma missão rival desse grupo já foi assumida.", progress);
        }

        LinkedHashMap<String, FactionMissionStatus> missionStates = new LinkedHashMap<>(progress.getMissions());
        ArrayList<FactionEvent> history = new ArrayList<>(progress.getHistory());
        ArrayList<FactionEvent> newEvents = new ArrayList<>();
        String sourceId = "accept-" + mission.getId();
        changeMissionStatus(
                mission,
                FactionMissionStatus.ACTIVE,
                sourceId,
                "A missão exclusiva foi aceita para " + factionName(mission.getFactionId()) + ".",
                missionStates,
                history,
                newEvents
        );
        for (FactionMissionDefinition rival : missions) {
            if (rival.getId().equals(mission.getId())) continue;
            if (!rival.getExclusiveGroupId().equals(mission.getExclusiveGroupId())) continue;
            FactionMissionStatus rivalStatus = missionStates.get(rival.getId());
            if (rivalStatus == FactionMissionStatus.LOCKED
                    || rivalStatus == FactionMissionStatus.AVAILABLE) {
                changeMissionStatus(
                        rival,
                        FactionMissionStatus.EXCLUDED,
                        sourceId,
                        "A aliança com " + factionName(mission.getFactionId())
                                + " excluiu a missão rival de " + factionName(rival.getFactionId()) + ".",
                        missionStates,
                        history,
                        newEvents
                );
            }
        }
        progress = FactionProgress.restore(
                progress.getReputations(),
                missionStates,
                progress.getConflicts(),
                progress.getPoliticalConsequences(),
                progress.getResolvedActionIds(),
                history
        );
        return FactionResult.changed("Missão exclusiva aceita: " + mission.getTitle() + ".", progress, newEvents);
    }

    public FactionResult completeMission(String missionId) {
        FactionMissionDefinition mission = requireMission(missionId);
        FactionMissionStatus status = progress.requireMissionStatus(mission.getId());
        if (status == FactionMissionStatus.COMPLETED) {
            return FactionResult.unchanged("Essa missão exclusiva já foi concluída.", progress);
        }
        if (status != FactionMissionStatus.ACTIVE) {
            return FactionResult.rejected("Somente uma missão ativa pode ser concluída.", progress);
        }
        FactionConflictState conflict = progress.requireConflict(mission.getConflictId());
        if (conflict.getStatus().isTerminal()) {
            return FactionResult.rejected("O conflito político já possui outro vencedor.", progress);
        }
        Optional<PoliticalConsequence> previousConsequence = progress.findPoliticalConsequence(
                mission.getPoliticalConsequenceId()
        );
        if (previousConsequence.isPresent()
                && !previousConsequence.orElseThrow().getOutcomeId().equals(mission.getOutcomeId())) {
            return FactionResult.rejected("Essa consequência política já possui outro desfecho.", progress);
        }

        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>(progress.getReputations());
        LinkedHashMap<String, FactionMissionStatus> missionStates = new LinkedHashMap<>(progress.getMissions());
        LinkedHashMap<String, FactionConflictState> conflictStates = new LinkedHashMap<>(progress.getConflicts());
        LinkedHashMap<String, PoliticalConsequence> consequences = new LinkedHashMap<>(
                progress.getPoliticalConsequences()
        );
        ArrayList<FactionEvent> history = new ArrayList<>(progress.getHistory());
        ArrayList<FactionEvent> newEvents = new ArrayList<>();
        String sourceId = "complete-" + mission.getId();

        changeMissionStatus(
                mission,
                FactionMissionStatus.COMPLETED,
                sourceId,
                "A missão exclusiva foi concluída para " + factionName(mission.getFactionId()) + ".",
                missionStates,
                history,
                newEvents
        );
        applyReputationChanges(
                mission.getCompletionReputationChanges(),
                sourceId,
                mission.getOutcomeSummary(),
                reputations,
                history,
                newEvents
        );
        FactionConflictState resolvedConflict = FactionConflictState.restore(
                conflict.getConflictId(),
                FactionConflictStatus.RESOLVED,
                mission.getFactionId()
        );
        conflictStates.put(conflict.getConflictId(), resolvedConflict);
        addEvent(
                history,
                newEvents,
                FactionEventType.CONFLICT_CHANGED,
                conflict.getConflictId(),
                sourceId,
                conflict.getStatus().name(),
                FactionConflictStatus.RESOLVED.name() + ":" + mission.getFactionId(),
                factionName(mission.getFactionId()) + " tornou-se dominante no conflito."
        );
        PoliticalConsequence consequence = new PoliticalConsequence(
                mission.getOutcomeId(),
                mission.getOutcomeSummary()
        );
        consequences.put(mission.getPoliticalConsequenceId(), consequence);
        addEvent(
                history,
                newEvents,
                FactionEventType.POLITICAL_OUTCOME,
                mission.getPoliticalConsequenceId(),
                sourceId,
                previousConsequence.map(PoliticalConsequence::getOutcomeId).orElse(""),
                consequence.getOutcomeId(),
                consequence.getSummary()
        );
        progress = FactionProgress.restore(
                reputations,
                missionStates,
                conflictStates,
                consequences,
                progress.getResolvedActionIds(),
                history
        );
        return FactionResult.changed(mission.getOutcomeSummary(), progress, newEvents);
    }

    private Reconciliation reconcile(FactionProgress savedProgress) {
        LinkedHashMap<String, Integer> reputations = new LinkedHashMap<>(savedProgress.getReputations());
        LinkedHashMap<String, FactionMissionStatus> missionStates = new LinkedHashMap<>(savedProgress.getMissions());
        LinkedHashMap<String, FactionConflictState> conflictStates = new LinkedHashMap<>(savedProgress.getConflicts());
        boolean changed = false;
        for (FactionDefinition faction : factions) {
            if (!reputations.containsKey(faction.getId())) {
                reputations.put(faction.getId(), 0);
                changed = true;
            }
        }
        for (FactionConflictDefinition conflict : conflicts) {
            if (!conflictStates.containsKey(conflict.getId())) {
                conflictStates.put(conflict.getId(), conflict.createInitialState());
                changed = true;
            }
        }
        for (FactionMissionDefinition mission : missions) {
            if (!missionStates.containsKey(mission.getId())) {
                boolean claimed = findClaimedMission(mission.getExclusiveGroupId(), missionStates).isPresent();
                FactionMissionStatus initial = claimed
                        ? FactionMissionStatus.EXCLUDED
                        : reputationFor(reputations, mission.getFactionId()) >= mission.getMinimumReputation()
                            ? FactionMissionStatus.AVAILABLE
                            : FactionMissionStatus.LOCKED;
                missionStates.put(mission.getId(), initial);
                changed = true;
            }
        }
        if (refreshMissionAvailabilitySilently(reputations, missionStates)) changed = true;
        FactionProgress reconciled = changed
                ? FactionProgress.restore(
                        reputations,
                        missionStates,
                        conflictStates,
                        savedProgress.getPoliticalConsequences(),
                        savedProgress.getResolvedActionIds(),
                        savedProgress.getHistory()
                )
                : savedProgress;
        return new Reconciliation(reconciled, changed);
    }

    private void validateDefinitions() {
        for (FactionConflictDefinition conflict : conflicts) {
            for (String factionId : conflict.getParticipantFactionIds()) requireFaction(factionId);
        }
        for (FactionMissionDefinition mission : missions) {
            requireFaction(mission.getFactionId());
            FactionConflictDefinition conflict = requireConflictDefinition(mission.getConflictId());
            if (!conflict.hasParticipant(mission.getFactionId())) {
                throw new IllegalArgumentException("A facção da missão não participa do conflito indicado.");
            }
            for (String factionId : mission.getCompletionReputationChanges().keySet()) requireFaction(factionId);
        }
        for (FactionAction action : actions) {
            for (String factionId : action.getReputationChanges().keySet()) requireFaction(factionId);
            action.getConflictId().ifPresent(this::requireConflictDefinition);
        }
    }

    private void validateSavedProgress() {
        LinkedHashMap<String, String> claimedGroups = new LinkedHashMap<>();
        for (FactionMissionDefinition mission : missions) {
            FactionMissionStatus status = progress.requireMissionStatus(mission.getId());
            if (status == FactionMissionStatus.ACTIVE || status == FactionMissionStatus.COMPLETED) {
                String previous = claimedGroups.put(mission.getExclusiveGroupId(), mission.getId());
                if (previous != null && !previous.equals(mission.getId())) {
                    throw new IllegalArgumentException("Duas missões exclusivas rivais não podem estar assumidas.");
                }
            }
        }
        for (FactionConflictDefinition definition : conflicts) {
            FactionConflictState state = progress.requireConflict(definition.getId());
            if (state.getStatus() == FactionConflictStatus.RESOLVED
                    && !definition.hasParticipant(state.getDominantFactionId())) {
                throw new IllegalArgumentException("A facção dominante não participa do conflito.");
            }
        }
    }

    private void applyReputationChanges(
            Map<String, Integer> changes,
            String sourceId,
            String summary,
            Map<String, Integer> reputations,
            List<FactionEvent> history,
            List<FactionEvent> newEvents
    ) {
        for (Map.Entry<String, Integer> entry : changes.entrySet()) {
            int before = reputationFor(reputations, entry.getKey());
            int after = clamp(before + entry.getValue());
            if (before == after) continue;
            reputations.put(entry.getKey(), after);
            addEvent(
                    history,
                    newEvents,
                    FactionEventType.REPUTATION_CHANGED,
                    entry.getKey(),
                    sourceId,
                    Integer.toString(before),
                    Integer.toString(after),
                    factionName(entry.getKey()) + ": " + summary
            );
        }
    }

    private void refreshMissionAvailability(
            Map<String, Integer> reputations,
            Map<String, FactionMissionStatus> missionStates,
            String sourceId,
            List<FactionEvent> history,
            List<FactionEvent> newEvents
    ) {
        for (FactionMissionDefinition mission : missions) {
            FactionMissionStatus current = missionStates.get(mission.getId());
            if (current != FactionMissionStatus.LOCKED && current != FactionMissionStatus.AVAILABLE) continue;
            boolean claimedByOther = findClaimedMission(mission.getExclusiveGroupId(), missionStates)
                    .map(claimed -> !claimed.getId().equals(mission.getId()))
                    .orElse(false);
            FactionMissionStatus target = claimedByOther
                    ? FactionMissionStatus.EXCLUDED
                    : reputationFor(reputations, mission.getFactionId()) >= mission.getMinimumReputation()
                        ? FactionMissionStatus.AVAILABLE
                        : FactionMissionStatus.LOCKED;
            if (current != target) {
                changeMissionStatus(
                        mission,
                        target,
                        sourceId,
                        "A reputação alterou o acesso à missão " + mission.getTitle() + ".",
                        missionStates,
                        history,
                        newEvents
                );
            }
        }
    }

    private boolean refreshMissionAvailabilitySilently(
            Map<String, Integer> reputations,
            Map<String, FactionMissionStatus> missionStates
    ) {
        boolean changed = false;
        for (FactionMissionDefinition mission : missions) {
            FactionMissionStatus current = missionStates.get(mission.getId());
            if (current != FactionMissionStatus.LOCKED && current != FactionMissionStatus.AVAILABLE) continue;
            boolean claimedByOther = findClaimedMission(mission.getExclusiveGroupId(), missionStates)
                    .map(claimed -> !claimed.getId().equals(mission.getId()))
                    .orElse(false);
            FactionMissionStatus target = claimedByOther
                    ? FactionMissionStatus.EXCLUDED
                    : reputationFor(reputations, mission.getFactionId()) >= mission.getMinimumReputation()
                        ? FactionMissionStatus.AVAILABLE
                        : FactionMissionStatus.LOCKED;
            if (current != target) {
                missionStates.put(mission.getId(), target);
                changed = true;
            }
        }
        return changed;
    }

    private void changeMissionStatus(
            FactionMissionDefinition mission,
            FactionMissionStatus target,
            String sourceId,
            String summary,
            Map<String, FactionMissionStatus> missionStates,
            List<FactionEvent> history,
            List<FactionEvent> newEvents
    ) {
        FactionMissionStatus previous = missionStates.put(mission.getId(), target);
        addEvent(
                history,
                newEvents,
                FactionEventType.MISSION_CHANGED,
                mission.getId(),
                sourceId,
                previous == null ? "" : previous.name(),
                target.name(),
                summary
        );
    }

    private Optional<FactionMissionDefinition> findClaimedMission(
            String groupId,
            Map<String, FactionMissionStatus> missionStates
    ) {
        for (FactionMissionDefinition mission : missions) {
            if (!mission.getExclusiveGroupId().equals(groupId)) continue;
            FactionMissionStatus status = missionStates.get(mission.getId());
            if (status == FactionMissionStatus.ACTIVE || status == FactionMissionStatus.COMPLETED) {
                return Optional.of(mission);
            }
        }
        return Optional.empty();
    }

    private static void addEvent(
            List<FactionEvent> history,
            List<FactionEvent> newEvents,
            FactionEventType type,
            String subjectId,
            String sourceId,
            String previousValue,
            String newValue,
            String summary
    ) {
        FactionEvent event = new FactionEvent(
                history.size() + 1,
                type,
                subjectId,
                sourceId,
                previousValue,
                newValue,
                summary
        );
        history.add(event);
        newEvents.add(event);
    }

    private static boolean isAllowedTransition(
            FactionConflictStatus current,
            FactionConflictStatus target
    ) {
        if (current == target) return true;
        if (current == FactionConflictStatus.RESOLVED || target == FactionConflictStatus.RESOLVED) {
            return false;
        }
        if (current == FactionConflictStatus.TENSION) {
            return target == FactionConflictStatus.OPEN_CONFLICT || target == FactionConflictStatus.TRUCE;
        }
        if (current == FactionConflictStatus.OPEN_CONFLICT) return target == FactionConflictStatus.TRUCE;
        return current == FactionConflictStatus.TRUCE && target == FactionConflictStatus.OPEN_CONFLICT;
    }

    private FactionDefinition requireFaction(String factionId) {
        String id = normalize(factionId);
        return findFaction(id).orElseThrow(
                () -> new IllegalArgumentException("Facção desconhecida: " + id)
        );
    }

    private FactionConflictDefinition requireConflictDefinition(String conflictId) {
        String id = normalize(conflictId);
        return findConflict(id).orElseThrow(
                () -> new IllegalArgumentException("Definição de conflito desconhecida: " + id)
        );
    }

    private FactionMissionDefinition requireMission(String missionId) {
        String id = normalize(missionId);
        return findMission(id).orElseThrow(
                () -> new IllegalArgumentException("Definição de missão desconhecida: " + id)
        );
    }

    private FactionAction requireAction(String actionId) {
        String id = normalize(actionId);
        FactionAction action = actionsById.get(id);
        if (action == null) throw new IllegalArgumentException("Decisão política desconhecida: " + id);
        return action;
    }

    private String factionName(String factionId) {
        return requireFaction(factionId).getName();
    }

    private static int reputationFor(Map<String, Integer> values, String factionId) {
        return values.getOrDefault(factionId, 0);
    }

    private static int clamp(int value) {
        return Math.max(-100, Math.min(100, value));
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static <T> ArrayList<T> copyRequired(List<T> source, String message) {
        Objects.requireNonNull(source, message);
        ArrayList<T> copy = new ArrayList<>();
        for (T value : source) copy.add(Objects.requireNonNull(value));
        return copy;
    }

    private static LinkedHashMap<String, FactionDefinition> indexFactions(List<FactionDefinition> source) {
        LinkedHashMap<String, FactionDefinition> index = new LinkedHashMap<>();
        for (FactionDefinition value : source) {
            if (index.put(value.getId(), value) != null) {
                throw new IllegalArgumentException("Facção duplicada: " + value.getId());
            }
        }
        return index;
    }

    private static LinkedHashMap<String, FactionConflictDefinition> indexConflicts(
            List<FactionConflictDefinition> source
    ) {
        LinkedHashMap<String, FactionConflictDefinition> index = new LinkedHashMap<>();
        for (FactionConflictDefinition value : source) {
            if (index.put(value.getId(), value) != null) {
                throw new IllegalArgumentException("Conflito duplicado: " + value.getId());
            }
        }
        return index;
    }

    private static LinkedHashMap<String, FactionMissionDefinition> indexMissions(
            List<FactionMissionDefinition> source
    ) {
        LinkedHashMap<String, FactionMissionDefinition> index = new LinkedHashMap<>();
        for (FactionMissionDefinition value : source) {
            if (index.put(value.getId(), value) != null) {
                throw new IllegalArgumentException("Missão de facção duplicada: " + value.getId());
            }
        }
        return index;
    }

    private static LinkedHashMap<String, FactionAction> indexActions(List<FactionAction> source) {
        LinkedHashMap<String, FactionAction> index = new LinkedHashMap<>();
        for (FactionAction value : source) {
            if (index.put(value.getId(), value) != null) {
                throw new IllegalArgumentException("Decisão política duplicada: " + value.getId());
            }
        }
        return index;
    }

    private static final class Reconciliation {
        final FactionProgress progress;
        final boolean changed;

        Reconciliation(FactionProgress progress, boolean changed) {
            this.progress = progress;
            this.changed = changed;
        }
    }
}
