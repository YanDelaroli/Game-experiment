package com.yandelaroli.rpgsolo.core.faction;

import java.util.Objects;

public final class FactionDefinition {
    private final String id;
    private final String name;
    private final String title;
    private final String description;
    private final String ideology;
    private final String goal;

    public FactionDefinition(
            String id,
            String name,
            String title,
            String description,
            String ideology,
            String goal
    ) {
        this.id = requireText(id, "O identificador da facção é obrigatório.");
        this.name = requireText(name, "O nome da facção é obrigatório.");
        this.title = requireText(title, "O título da facção é obrigatório.");
        this.description = requireText(description, "A descrição da facção é obrigatória.");
        this.ideology = requireText(ideology, "A ideologia da facção é obrigatória.");
        this.goal = requireText(goal, "O objetivo político da facção é obrigatório.");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getIdeology() { return ideology; }
    public String getGoal() { return goal; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof FactionDefinition)) return false;
        FactionDefinition that = (FactionDefinition) other;
        return id.equals(that.id)
                && name.equals(that.name)
                && title.equals(that.title)
                && description.equals(that.description)
                && ideology.equals(that.ideology)
                && goal.equals(that.goal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, title, description, ideology, goal);
    }

    private static String requireText(String value, String message) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
