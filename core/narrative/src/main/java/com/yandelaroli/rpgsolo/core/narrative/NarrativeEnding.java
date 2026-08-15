package com.yandelaroli.rpgsolo.core.narrative;

public final class NarrativeEnding {
    private final String id;
    private final String title;
    private final String description;

    public NarrativeEnding(String id, String title, String description) {
        this.id = NarrativeValidation.requireIdentifier(id, "O final precisa de identificador.");
        this.title = NarrativeValidation.requireText(title, "O final precisa de título.");
        this.description = NarrativeValidation.requireText(description, "O final precisa de descrição.");
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
