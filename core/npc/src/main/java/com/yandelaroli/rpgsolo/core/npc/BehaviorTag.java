package com.yandelaroli.rpgsolo.core.npc;

public enum BehaviorTag {
    MERCY("Misericórdia"),
    LOYALTY("Lealdade"),
    COURAGE("Coragem"),
    TRUTH("Verdade"),
    FREEDOM("Liberdade"),
    DUTY("Dever"),
    PRAGMATISM("Pragmatismo"),
    AMBITION("Ambição"),
    DECEPTION("Enganação"),
    GREED("Ganância"),
    CRUELTY("Crueldade"),
    AUTHORITY("Autoritarismo"),
    BETRAYAL("Traição");

    private final String displayName;

    BehaviorTag(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
