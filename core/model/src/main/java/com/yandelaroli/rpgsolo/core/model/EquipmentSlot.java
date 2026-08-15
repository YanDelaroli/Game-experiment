package com.yandelaroli.rpgsolo.core.model;

public enum EquipmentSlot {
    MAIN_HAND("Mão principal"),
    OFF_HAND("Mão secundária"),
    HEAD("Cabeça"),
    BODY("Corpo"),
    ACCESSORY("Acessório");

    private final String displayName;

    EquipmentSlot(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    public boolean isHandSlot() {
        return this == MAIN_HAND || this == OFF_HAND;
    }
}
