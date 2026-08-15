package com.yandelaroli.rpgsolo.core.faction;

import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class FactionConflictDefinition {
    private final String id;
    private final String title;
    private final String description;
    private final LinkedHashSet<String> participantFactionIds;
    private final FactionConflictStatus initialStatus;

    public FactionConflictDefinition(
            String id,
            String title,
            String description,
            Set<String> participantFactionIds,
            FactionConflictStatus initialStatus
    ) {
        this.id = requireText(id, "O identificador do conflito é obrigatório.");
        this.title = requireText(title, "O título do conflito é obrigatório.");
        this.description = requireText(description, "A descrição do conflito é obrigatória.");
        this.participantFactionIds = copyParticipants(participantFactionIds);
        if (this.participantFactionIds.size() < 2) {
            throw new IllegalArgumentException("Um conflito precisa envolver ao menos duas facções.");
        }
        this.initialStatus = Objects.requireNonNull(initialStatus, "O estado inicial é obrigatório.");
        if (initialStatus == FactionConflictStatus.RESOLVED) {
            throw new IllegalArgumentException("Um conflito não pode começar resolvido sem vencedor.");
        }
    }

    public FactionConflictState createInitialState() {
        return FactionConflictState.initial(id, initialStatus);
    }

    public boolean hasParticipant(String factionId) {
        return participantFactionIds.contains(factionId == null ? "" : factionId.trim());
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Set<String> getParticipantFactionIds() {
        return Collections.unmodifiableSet(participantFactionIds);
    }
    public FactionConflictStatus getInitialStatus() { return initialStatus; }

    private static LinkedHashSet<String> copyParticipants(Set<String> source) {
        Objects.requireNonNull(source, "As facções participantes são obrigatórias.");
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String participant : source) {
            copy.add(requireText(participant, "O identificador da facção participante é obrigatório."));
        }
        return copy;
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
