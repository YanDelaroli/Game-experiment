package com.yandelaroli.rpgsolo.core.exploration;

import java.util.Objects;

public final class RegionDefinition {
    private final String id;
    private final String name;
    private final String description;

    public RegionDefinition(String id, String name, String description) {
        this.id = requireText(id, "A região precisa de um identificador.");
        this.name = requireText(name, "A região precisa de um nome.");
        this.description = requireText(description, "A região precisa de uma descrição.");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof RegionDefinition)) return false;
        RegionDefinition that = (RegionDefinition) other;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
