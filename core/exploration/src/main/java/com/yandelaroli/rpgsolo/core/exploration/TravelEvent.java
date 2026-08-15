package com.yandelaroli.rpgsolo.core.exploration;

import java.util.Objects;

public final class TravelEvent {
    private final String id;
    private final String title;
    private final String description;
    private final String regionId;
    private final TravelEventType type;

    public TravelEvent(
            String id,
            String title,
            String description,
            String regionId,
            TravelEventType type
    ) {
        this.id = requireText(id, "O evento precisa de um identificador.");
        this.title = requireText(title, "O evento precisa de um título.");
        this.description = requireText(description, "O evento precisa de uma descrição.");
        this.regionId = requireText(regionId, "O evento precisa de uma região.");
        this.type = Objects.requireNonNull(type, "O tipo de evento é obrigatório.");
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getRegionId() { return regionId; }
    public TravelEventType getType() { return type; }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
