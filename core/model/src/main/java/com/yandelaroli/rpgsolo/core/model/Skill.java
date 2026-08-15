package com.yandelaroli.rpgsolo.core.model;

public enum Skill {
    ATHLETICS("Atletismo", Attribute.STRENGTH),
    MELEE("Combate direto", Attribute.STRENGTH),
    ACROBATICS("Acrobacia", Attribute.AGILITY),
    RANGED("Pontaria", Attribute.AGILITY),
    ENDURANCE("Resistência", Attribute.VIGOR),
    MEDICINE("Medicina", Attribute.INTELLECT),
    LORE("Conhecimento", Attribute.INTELLECT),
    INVESTIGATION("Investigação", Attribute.PERCEPTION),
    SURVIVAL("Sobrevivência", Attribute.PERCEPTION),
    INFLUENCE("Persuasão", Attribute.PRESENCE),
    DECEPTION("Enganação", Attribute.PRESENCE),
    INTIMIDATION("Intimidação", Attribute.PRESENCE);

    private final String displayName;
    private final Attribute governingAttribute;

    Skill(String displayName, Attribute governingAttribute) {
        this.displayName = displayName;
        this.governingAttribute = governingAttribute;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Attribute getGoverningAttribute() {
        return governingAttribute;
    }
}
