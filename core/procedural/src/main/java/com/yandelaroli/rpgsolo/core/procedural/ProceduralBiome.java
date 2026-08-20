package com.yandelaroli.rpgsolo.core.procedural;

public enum ProceduralBiome {
    FRONTIER_ROADS(
            "Estradas da Fronteira",
            "postos de pedra e campos varridos pelo vento",
            "uma encruzilhada de marcos antigos"
    ),
    MIST_MARSH(
            "Pântano das Névoas",
            "juncos prateados e águas cobertas de bruma",
            "um passadiço afundado entre luzes frias"
    ),
    STONE_HIGHLANDS(
            "Terras Altas de Pedra",
            "penhascos, pinheiros escuros e trilhas íngremes",
            "um desfiladeiro marcado por sinos de vento"
    ),
    ANCIENT_RUINS(
            "Ruínas Antigas",
            "arcos partidos e inscrições de uma era esquecida",
            "um pátio soterrado sob colunas rachadas"
    );

    private final String displayName;
    private final String atmosphere;
    private final String landmark;

    ProceduralBiome(String displayName, String atmosphere, String landmark) {
        this.displayName = displayName;
        this.atmosphere = atmosphere;
        this.landmark = landmark;
    }

    public String getDisplayName() { return displayName; }
    public String getAtmosphere() { return atmosphere; }
    public String getLandmark() { return landmark; }

    @Override
    public String toString() {
        return displayName;
    }
}
