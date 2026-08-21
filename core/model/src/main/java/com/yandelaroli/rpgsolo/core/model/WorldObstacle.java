package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;

/** Objeto sólido que ocupa exatamente uma célula do cenário. */
public final class WorldObstacle {
    public enum Type {
        TREE("Árvore", "uma árvore"),
        CAMPFIRE("Fogueira", "a fogueira"),
        RUIN("Ruína", "a ruína"),
        PILLAR("Pilar", "um pilar"),
        WALL("Parede", "uma parede"),
        ROCK("Rocha", "uma formação rochosa");

        private final String displayName;
        private final String blockerLabel;

        Type(String displayName, String blockerLabel) {
            this.displayName = displayName;
            this.blockerLabel = blockerLabel;
        }

        public String getDisplayName() { return displayName; }
        public String getBlockerLabel() { return blockerLabel; }
    }

    private final Type type;
    private final WorldPosition position;

    public WorldObstacle(Type type, WorldPosition position) {
        this.type = Objects.requireNonNull(type, "O tipo de obstáculo é obrigatório.");
        this.position = Objects.requireNonNull(position, "A posição do obstáculo é obrigatória.");
    }

    public Type getType() { return type; }
    public WorldPosition getPosition() { return position; }
}
