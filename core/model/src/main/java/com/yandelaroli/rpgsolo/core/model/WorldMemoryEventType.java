package com.yandelaroli.rpgsolo.core.model;

public enum WorldMemoryEventType {
    NPC_STATUS("Estado de NPC"),
    CITY_STATUS("Destino de cidade"),
    QUEST_STATUS("Estado de missão"),
    FACTION_ENEMY("Facção inimiga"),
    CHARACTER_BETRAYED("Personagem traído"),
    ITEM_FOUND("Item encontrado"),
    IMPORTANT_DECISION("Decisão importante");

    private final String displayName;

    WorldMemoryEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
