package com.yandelaroli.rpgsolo.core.npc;

import java.util.Objects;

public final class NpcObjectiveDefinition {
    private final String id;
    private final String title;
    private final String description;

    public NpcObjectiveDefinition(String id, String title, String description) {
        this.id = requireText(id, "O identificador do objetivo é obrigatório.");
        this.title = requireText(title, "O título do objetivo é obrigatório.");
        this.description = requireText(description, "A descrição do objetivo é obrigatória.");
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof NpcObjectiveDefinition)) return false;
        NpcObjectiveDefinition that = (NpcObjectiveDefinition) other;
        return id.equals(that.id) && title.equals(that.title) && description.equals(that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description);
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
