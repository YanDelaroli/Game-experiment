package com.yandelaroli.rpgsolo.core.faction;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class FactionMissionDefinition {
    private final String id;
    private final String factionId;
    private final String exclusiveGroupId;
    private final String title;
    private final String description;
    private final int minimumReputation;
    private final LinkedHashMap<String, Integer> completionReputationChanges;
    private final String conflictId;
    private final String politicalConsequenceId;
    private final String outcomeId;
    private final String outcomeSummary;

    public FactionMissionDefinition(
            String id,
            String factionId,
            String exclusiveGroupId,
            String title,
            String description,
            int minimumReputation,
            Map<String, Integer> completionReputationChanges,
            String conflictId,
            String politicalConsequenceId,
            String outcomeId,
            String outcomeSummary
    ) {
        this.id = requireText(id, "O identificador da missão é obrigatório.");
        this.factionId = requireText(factionId, "A facção da missão é obrigatória.");
        this.exclusiveGroupId = requireText(exclusiveGroupId, "O grupo exclusivo da missão é obrigatório.");
        this.title = requireText(title, "O título da missão é obrigatório.");
        this.description = requireText(description, "A descrição da missão é obrigatória.");
        if (minimumReputation < -100 || minimumReputation > 100) {
            throw new IllegalArgumentException("A reputação mínima precisa ficar entre -100 e 100.");
        }
        this.minimumReputation = minimumReputation;
        this.completionReputationChanges = copyChanges(completionReputationChanges);
        if (this.completionReputationChanges.isEmpty()) {
            throw new IllegalArgumentException("A conclusão precisa alterar alguma reputação.");
        }
        this.conflictId = requireText(conflictId, "O conflito da missão é obrigatório.");
        this.politicalConsequenceId = requireText(
                politicalConsequenceId,
                "A consequência política da missão é obrigatória."
        );
        this.outcomeId = requireText(outcomeId, "O desfecho da missão é obrigatório.");
        this.outcomeSummary = requireText(outcomeSummary, "O resumo do desfecho é obrigatório.");
    }

    public String getId() { return id; }
    public String getFactionId() { return factionId; }
    public String getExclusiveGroupId() { return exclusiveGroupId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getMinimumReputation() { return minimumReputation; }
    public Map<String, Integer> getCompletionReputationChanges() {
        return Collections.unmodifiableMap(completionReputationChanges);
    }
    public String getConflictId() { return conflictId; }
    public String getPoliticalConsequenceId() { return politicalConsequenceId; }
    public String getOutcomeId() { return outcomeId; }
    public String getOutcomeSummary() { return outcomeSummary; }

    private static LinkedHashMap<String, Integer> copyChanges(Map<String, Integer> source) {
        Objects.requireNonNull(source, "As mudanças de reputação são obrigatórias.");
        LinkedHashMap<String, Integer> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : source.entrySet()) {
            String id = requireText(entry.getKey(), "A facção afetada é obrigatória.");
            int delta = Objects.requireNonNull(entry.getValue());
            if (delta == 0) throw new IllegalArgumentException("A mudança de reputação não pode ser zero.");
            copy.put(id, delta);
        }
        return copy;
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
