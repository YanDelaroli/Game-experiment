package com.yandelaroli.rpgsolo.core.campaign;

import java.util.Objects;

public final class CampaignRegion {
    private final String id;
    private final String name;
    private final String role;
    private final String description;

    public CampaignRegion(String id, String name, String role, String description) {
        this.id = requireText(id, "O identificador da região é obrigatório.");
        this.name = requireText(name, "O nome da região é obrigatório.");
        this.role = requireText(role, "O papel da região é obrigatório.");
        this.description = requireText(description, "A descrição da região é obrigatória.");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getDescription() { return description; }

    private static String requireText(String value, String message) {
        String result = Objects.requireNonNull(value, message).trim();
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
