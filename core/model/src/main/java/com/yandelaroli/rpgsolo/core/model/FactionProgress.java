package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class FactionProgress {
    private final LinkedHashMap<String, Integer> reputations;
    private final LinkedHashMap<String, FactionMissionStatus> missions;
    private final LinkedHashMap<String, FactionConflictState> conflicts;
    private final LinkedHashMap<String, PoliticalConsequence> politicalConsequences;
    private final LinkedHashSet<String> resolvedActionIds;
    private final ArrayList<FactionEvent> history;

    private FactionProgress(
            Map<String, Integer> reputations,
            Map<String, FactionMissionStatus> missions,
            Map<String, FactionConflictState> conflicts,
            Map<String, PoliticalConsequence> politicalConsequences,
            Set<String> resolvedActionIds,
            List<FactionEvent> history
    ) {
        this.reputations = copyReputations(reputations);
        this.missions = copyValues(missions, "As missões de facção são obrigatórias.");
        this.conflicts = copyConflicts(conflicts);
        this.politicalConsequences = copyValues(
                politicalConsequences,
                "As consequências políticas são obrigatórias."
        );
        this.resolvedActionIds = copyIdentifiers(
                resolvedActionIds,
                "As ações políticas resolvidas são obrigatórias."
        );
        this.history = copyHistory(history);
    }

    public static FactionProgress empty() {
        return new FactionProgress(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptyList()
        );
    }

    public static FactionProgress restore(
            Map<String, Integer> reputations,
            Map<String, FactionMissionStatus> missions,
            Map<String, FactionConflictState> conflicts,
            Map<String, PoliticalConsequence> politicalConsequences,
            Set<String> resolvedActionIds,
            List<FactionEvent> history
    ) {
        return new FactionProgress(
                reputations,
                missions,
                conflicts,
                politicalConsequences,
                resolvedActionIds,
                history
        );
    }

    public boolean isInitialized() { return !reputations.isEmpty(); }
    public int getReputation(String factionId) {
        return reputations.getOrDefault(normalize(factionId), 0);
    }
    public FactionStanding getStanding(String factionId) {
        return FactionStanding.fromReputation(getReputation(factionId));
    }
    public Optional<FactionMissionStatus> findMissionStatus(String missionId) {
        return Optional.ofNullable(missions.get(normalize(missionId)));
    }
    public FactionMissionStatus requireMissionStatus(String missionId) {
        return findMissionStatus(missionId).orElseThrow(
                () -> new IllegalArgumentException("Missão de facção desconhecida: " + normalize(missionId))
        );
    }
    public Optional<FactionConflictState> findConflict(String conflictId) {
        return Optional.ofNullable(conflicts.get(normalize(conflictId)));
    }
    public FactionConflictState requireConflict(String conflictId) {
        return findConflict(conflictId).orElseThrow(
                () -> new IllegalArgumentException("Conflito desconhecido: " + normalize(conflictId))
        );
    }
    public Optional<PoliticalConsequence> findPoliticalConsequence(String consequenceId) {
        return Optional.ofNullable(politicalConsequences.get(normalize(consequenceId)));
    }
    public boolean hasResolvedAction(String actionId) {
        return resolvedActionIds.contains(normalize(actionId));
    }
    public int getNextSequence() { return history.size() + 1; }
    public int getKnownFactionCount() { return reputations.size(); }
    public int getActiveMissionCount() {
        return (int) missions.values().stream().filter(status -> status == FactionMissionStatus.ACTIVE).count();
    }
    public int getCompletedMissionCount() {
        return (int) missions.values().stream().filter(status -> status == FactionMissionStatus.COMPLETED).count();
    }
    public int getPoliticalConsequenceCount() { return politicalConsequences.size(); }
    public Map<String, Integer> getReputations() { return Collections.unmodifiableMap(reputations); }
    public Map<String, FactionMissionStatus> getMissions() { return Collections.unmodifiableMap(missions); }
    public Map<String, FactionConflictState> getConflicts() { return Collections.unmodifiableMap(conflicts); }
    public Map<String, PoliticalConsequence> getPoliticalConsequences() {
        return Collections.unmodifiableMap(politicalConsequences);
    }
    public Set<String> getResolvedActionIds() { return Collections.unmodifiableSet(resolvedActionIds); }
    public List<FactionEvent> getHistory() { return Collections.unmodifiableList(history); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FactionProgress)) return false;
        FactionProgress that = (FactionProgress) other;
        return reputations.equals(that.reputations)
                && missions.equals(that.missions)
                && conflicts.equals(that.conflicts)
                && politicalConsequences.equals(that.politicalConsequences)
                && resolvedActionIds.equals(that.resolvedActionIds)
                && history.equals(that.history);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                reputations,
                missions,
                conflicts,
                politicalConsequences,
                resolvedActionIds,
                history
        );
    }

    private static LinkedHashMap<String, Integer> copyReputations(Map<String, Integer> source) {
        Objects.requireNonNull(source, "As reputações são obrigatórias.");
        LinkedHashMap<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : source.entrySet()) {
            String id = requireIdentifier(entry.getKey());
            Integer reputation = Objects.requireNonNull(entry.getValue());
            if (reputation < -100 || reputation > 100) {
                throw new IllegalArgumentException("A reputação precisa ficar entre -100 e 100.");
            }
            copy.put(id, reputation);
        }
        return copy;
    }

    private static <T> LinkedHashMap<String, T> copyValues(Map<String, T> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashMap<String, T> copy = new LinkedHashMap<>();
        for (Map.Entry<String, T> entry : source.entrySet()) {
            copy.put(requireIdentifier(entry.getKey()), Objects.requireNonNull(entry.getValue()));
        }
        return copy;
    }

    private static LinkedHashMap<String, FactionConflictState> copyConflicts(
            Map<String, FactionConflictState> source
    ) {
        Objects.requireNonNull(source, "Os conflitos são obrigatórios.");
        LinkedHashMap<String, FactionConflictState> copy = new LinkedHashMap<>();
        for (Map.Entry<String, FactionConflictState> entry : source.entrySet()) {
            String id = requireIdentifier(entry.getKey());
            FactionConflictState state = Objects.requireNonNull(entry.getValue());
            if (!id.equals(state.getConflictId())) {
                throw new IllegalArgumentException("A chave do conflito diverge do estado armazenado.");
            }
            copy.put(id, state);
        }
        return copy;
    }

    private static LinkedHashSet<String> copyIdentifiers(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static ArrayList<FactionEvent> copyHistory(List<FactionEvent> source) {
        Objects.requireNonNull(source, "O histórico político é obrigatório.");
        ArrayList<FactionEvent> copy = new ArrayList<>();
        for (int index = 0; index < source.size(); index++) {
            FactionEvent event = Objects.requireNonNull(source.get(index));
            if (event.getSequence() != index + 1) {
                throw new IllegalArgumentException("O histórico político precisa ter sequência contínua.");
            }
            copy.add(event);
        }
        return copy;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireIdentifier(String value) {
        String result = normalize(value);
        if (result.isEmpty()) throw new IllegalArgumentException("O identificador político não pode estar vazio.");
        return result;
    }
}
