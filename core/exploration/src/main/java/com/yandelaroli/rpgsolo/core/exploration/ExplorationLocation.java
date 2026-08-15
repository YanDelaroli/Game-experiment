package com.yandelaroli.rpgsolo.core.exploration;

import com.yandelaroli.rpgsolo.core.model.WorldPosition;

import java.util.Objects;

public final class ExplorationLocation {
    private final String id;
    private final String name;
    private final LocationType type;
    private final WorldPosition position;
    private final String regionId;
    private final String description;

    public ExplorationLocation(
            String id,
            String name,
            LocationType type,
            WorldPosition position,
            String regionId,
            String description
    ) {
        this.id = requireText(id, "O local precisa de um identificador.");
        this.name = requireText(name, "O local precisa de um nome.");
        this.type = Objects.requireNonNull(type, "O tipo de local é obrigatório.");
        this.position = Objects.requireNonNull(position, "A posição do local é obrigatória.");
        this.regionId = requireText(regionId, "A região do local é obrigatória.");
        this.description = requireText(description, "O local precisa de uma descrição.");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public LocationType getType() { return type; }
    public WorldPosition getPosition() { return position; }
    public String getRegionId() { return regionId; }
    public String getDescription() { return description; }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
