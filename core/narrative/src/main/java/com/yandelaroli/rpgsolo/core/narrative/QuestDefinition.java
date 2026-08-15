package com.yandelaroli.rpgsolo.core.narrative;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class QuestDefinition {
    private final String id;
    private final String title;
    private final String description;
    private final LinkedHashMap<String, String> outcomeLabels;

    public QuestDefinition(String id, String title, String description, Map<String, String> outcomeLabels) {
        this.id = NarrativeValidation.requireIdentifier(id, "A missão precisa de identificador.");
        this.title = NarrativeValidation.requireText(title, "A missão precisa de título.");
        this.description = NarrativeValidation.requireText(description, "A missão precisa de descrição.");
        Objects.requireNonNull(outcomeLabels, "Os desfechos da missão são obrigatórios.");
        if (outcomeLabels.isEmpty()) {
            throw new IllegalArgumentException("A missão precisa aceitar ao menos um desfecho.");
        }
        this.outcomeLabels = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : outcomeLabels.entrySet()) {
            this.outcomeLabels.put(
                    NarrativeValidation.requireIdentifier(entry.getKey(), "O desfecho precisa de identificador."),
                    NarrativeValidation.requireText(entry.getValue(), "O desfecho precisa de descrição.")
            );
        }
    }

    public Optional<String> findOutcomeLabel(String outcomeId) {
        return Optional.ofNullable(outcomeLabels.get(outcomeId));
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Map<String, String> getOutcomeLabels() { return Collections.unmodifiableMap(outcomeLabels); }
}
