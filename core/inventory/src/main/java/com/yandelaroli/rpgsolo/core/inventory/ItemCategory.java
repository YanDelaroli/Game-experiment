package com.yandelaroli.rpgsolo.core.inventory;

public enum ItemCategory {
    WEAPON("Arma"),
    ARMOR("Armadura"),
    CONSUMABLE("Consumível"),
    QUEST_ITEM("Item de missão"),
    ARTIFACT("Artefato");

    private final String displayName;

    ItemCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
