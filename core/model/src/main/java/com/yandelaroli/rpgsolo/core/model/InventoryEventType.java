package com.yandelaroli.rpgsolo.core.model;

public enum InventoryEventType {
    ITEM_ADDED("Item recebido"),
    ITEM_REMOVED("Item removido"),
    EQUIPPED("Equipado"),
    UNEQUIPPED("Desequipado"),
    CONSUMED("Consumido");

    private final String displayName;

    InventoryEventType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
