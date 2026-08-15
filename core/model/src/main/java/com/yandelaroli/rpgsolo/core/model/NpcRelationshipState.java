package com.yandelaroli.rpgsolo.core.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class NpcRelationshipState {
    private final String npcId;
    private final int approval;
    private final CompanionStatus companionStatus;
    private final LinkedHashMap<String, NpcObjectiveStatus> objectives;
    private final LinkedHashSet<String> resolvedInteractionIds;

    private NpcRelationshipState(
            String npcId,
            int approval,
            CompanionStatus companionStatus,
            Map<String, NpcObjectiveStatus> objectives,
            Set<String> resolvedInteractionIds
    ) {
        this.npcId = requireIdentifier(npcId);
        if (approval < -100 || approval > 100) {
            throw new IllegalArgumentException("A aprovação precisa ficar entre -100 e 100.");
        }
        this.approval = approval;
        this.companionStatus = Objects.requireNonNull(
                companionStatus,
                "O estado do companheiro é obrigatório."
        );
        this.objectives = copyObjectives(objectives);
        this.resolvedInteractionIds = copyIdentifiers(
                resolvedInteractionIds,
                "As interações resolvidas são obrigatórias."
        );
    }

    public static NpcRelationshipState initial(
            String npcId,
            CompanionStatus companionStatus,
            Set<String> objectiveIds
    ) {
        Objects.requireNonNull(objectiveIds, "Os objetivos iniciais são obrigatórios.");
        LinkedHashMap<String, NpcObjectiveStatus> objectives = new LinkedHashMap<>();
        for (String objectiveId : objectiveIds) {
            objectives.put(requireIdentifier(objectiveId), NpcObjectiveStatus.ACTIVE);
        }
        return new NpcRelationshipState(
                npcId,
                0,
                companionStatus,
                objectives,
                Collections.emptySet()
        );
    }

    public static NpcRelationshipState restore(
            String npcId,
            int approval,
            CompanionStatus companionStatus,
            Map<String, NpcObjectiveStatus> objectives,
            Set<String> resolvedInteractionIds
    ) {
        return new NpcRelationshipState(
                npcId,
                approval,
                companionStatus,
                objectives,
                resolvedInteractionIds
        );
    }

    public String getNpcId() { return npcId; }
    public int getApproval() { return approval; }
    public CompanionStatus getCompanionStatus() { return companionStatus; }
    public RelationshipTier getRelationshipTier() { return RelationshipTier.fromApproval(approval); }
    public Map<String, NpcObjectiveStatus> getObjectives() {
        return Collections.unmodifiableMap(objectives);
    }
    public Set<String> getResolvedInteractionIds() {
        return Collections.unmodifiableSet(resolvedInteractionIds);
    }

    public NpcObjectiveStatus getObjectiveStatus(String objectiveId) {
        return objectives.get(normalize(objectiveId));
    }

    public boolean hasResolvedInteraction(String interactionId) {
        return resolvedInteractionIds.contains(normalize(interactionId));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof NpcRelationshipState)) return false;
        NpcRelationshipState that = (NpcRelationshipState) other;
        return approval == that.approval
                && npcId.equals(that.npcId)
                && companionStatus == that.companionStatus
                && objectives.equals(that.objectives)
                && resolvedInteractionIds.equals(that.resolvedInteractionIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(npcId, approval, companionStatus, objectives, resolvedInteractionIds);
    }

    private static LinkedHashMap<String, NpcObjectiveStatus> copyObjectives(
            Map<String, NpcObjectiveStatus> source
    ) {
        Objects.requireNonNull(source, "Os objetivos do NPC são obrigatórios.");
        LinkedHashMap<String, NpcObjectiveStatus> copy = new LinkedHashMap<>();
        for (Map.Entry<String, NpcObjectiveStatus> entry : source.entrySet()) {
            copy.put(requireIdentifier(entry.getKey()), Objects.requireNonNull(entry.getValue()));
        }
        return copy;
    }

    private static LinkedHashSet<String> copyIdentifiers(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireIdentifier(String value) {
        String result = normalize(value);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O identificador do relacionamento não pode estar vazio.");
        }
        return result;
    }
}
