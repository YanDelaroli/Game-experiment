package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class NpcRosterProgress {
    private final LinkedHashMap<String, NpcRelationshipState> relationships;
    private final ArrayList<NpcRelationshipEvent> history;

    private NpcRosterProgress(
            Map<String, NpcRelationshipState> relationships,
            List<NpcRelationshipEvent> history
    ) {
        this.relationships = copyRelationships(relationships);
        this.history = copyHistory(history);
    }

    public static NpcRosterProgress empty() {
        return new NpcRosterProgress(Collections.emptyMap(), Collections.emptyList());
    }

    public static NpcRosterProgress restore(
            Map<String, NpcRelationshipState> relationships,
            List<NpcRelationshipEvent> history
    ) {
        return new NpcRosterProgress(relationships, history);
    }

    public boolean isInitialized() {
        return !relationships.isEmpty();
    }

    public Optional<NpcRelationshipState> findRelationship(String npcId) {
        return Optional.ofNullable(relationships.get(normalize(npcId)));
    }

    public NpcRelationshipState requireRelationship(String npcId) {
        return findRelationship(npcId).orElseThrow(
                () -> new IllegalArgumentException("NPC desconhecido no progresso: " + normalize(npcId))
        );
    }

    public int getNextSequence() {
        return history.size() + 1;
    }

    public int getKnownNpcCount() {
        return relationships.size();
    }

    public int getActiveCompanionCount() {
        return (int) relationships.values().stream()
                .filter(state -> state.getCompanionStatus().isInParty())
                .count();
    }

    public int getHelpingCompanionCount() {
        return (int) relationships.values().stream()
                .filter(state -> state.getCompanionStatus() == CompanionStatus.HELPING)
                .count();
    }

    public int getLeftCompanionCount() {
        return (int) relationships.values().stream()
                .filter(state -> state.getCompanionStatus() == CompanionStatus.LEFT)
                .count();
    }

    public int getBetrayedCompanionCount() {
        return (int) relationships.values().stream()
                .filter(state -> state.getCompanionStatus() == CompanionStatus.BETRAYED)
                .count();
    }

    public Map<String, NpcRelationshipState> getRelationships() {
        return Collections.unmodifiableMap(relationships);
    }

    public List<NpcRelationshipEvent> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof NpcRosterProgress)) return false;
        NpcRosterProgress that = (NpcRosterProgress) other;
        return relationships.equals(that.relationships) && history.equals(that.history);
    }

    @Override
    public int hashCode() {
        return Objects.hash(relationships, history);
    }

    private static LinkedHashMap<String, NpcRelationshipState> copyRelationships(
            Map<String, NpcRelationshipState> source
    ) {
        Objects.requireNonNull(source, "Os relacionamentos são obrigatórios.");
        LinkedHashMap<String, NpcRelationshipState> copy = new LinkedHashMap<>();
        for (Map.Entry<String, NpcRelationshipState> entry : source.entrySet()) {
            String id = requireIdentifier(entry.getKey());
            NpcRelationshipState state = Objects.requireNonNull(entry.getValue());
            if (!id.equals(state.getNpcId())) {
                throw new IllegalArgumentException("A chave do relacionamento diverge do NPC armazenado.");
            }
            copy.put(id, state);
        }
        return copy;
    }

    private static ArrayList<NpcRelationshipEvent> copyHistory(List<NpcRelationshipEvent> source) {
        Objects.requireNonNull(source, "O histórico de relacionamentos é obrigatório.");
        ArrayList<NpcRelationshipEvent> copy = new ArrayList<>();
        for (int index = 0; index < source.size(); index++) {
            NpcRelationshipEvent event = Objects.requireNonNull(source.get(index));
            if (event.getSequence() != index + 1) {
                throw new IllegalArgumentException(
                        "O histórico de relacionamentos precisa ter sequência contínua."
                );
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
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O identificador do NPC não pode estar vazio.");
        }
        return result;
    }
}
