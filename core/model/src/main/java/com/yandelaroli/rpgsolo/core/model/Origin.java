package com.yandelaroli.rpgsolo.core.model;

public enum Origin {
    WARDEN("Guardião das Estradas", "Protegeu rotas isoladas e aprendeu a enfrentar ameaças de perto.", Attribute.STRENGTH),
    TRACKER("Rastreador do Ermo", "Sobreviveu longe das cidades seguindo sinais quase invisíveis.", Attribute.PERCEPTION),
    EXILE("Exilado", "Perdeu seu lar, mas ganhou a resistência de quem recusou desaparecer.", Attribute.VIGOR),
    SCRIBE("Escriba Itinerante", "Reuniu relatos, mapas e segredos que outros preferiam esquecer.", Attribute.INTELLECT),
    ARTISAN("Artesão de Feira", "Aprendeu ofícios e a negociar com todo tipo de viajante.", Attribute.PRESENCE),
    COURIER("Mensageiro das Fronteiras", "Cruzou territórios perigosos confiando na própria velocidade.", Attribute.AGILITY);

    private final String displayName;
    private final String description;
    private final Attribute bonusAttribute;

    Origin(String displayName, String description, Attribute bonusAttribute) {
        this.displayName = displayName;
        this.description = description;
        this.bonusAttribute = bonusAttribute;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Attribute getBonusAttribute() {
        return bonusAttribute;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
