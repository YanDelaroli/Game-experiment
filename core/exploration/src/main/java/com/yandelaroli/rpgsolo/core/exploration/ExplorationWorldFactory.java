package com.yandelaroli.rpgsolo.core.exploration;

import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExplorationWorldFactory {
    public static final int MAP_WIDTH = 12;
    public static final int MAP_HEIGHT = 8;
    public static final WorldPosition STARTING_POSITION = new WorldPosition(5, 4);

    public static final String AMBER_FIELDS_ID = "amber-fields";
    public static final String WHISPERING_WOODS_ID = "whispering-woods";
    public static final String IRON_MIRE_ID = "iron-mire";
    public static final String BROKEN_HEIGHTS_ID = "broken-heights";

    public static final String STARTING_CITY_ID = "waystone-village";
    public static final String LANTERN_BRIDGE_ID = "lantern-bridge";

    private ExplorationWorldFactory() {}

    public static ExplorationEngine createEngine(ExplorationProgress progress, DiceRoller diceRoller) {
        ExplorationMap map = createMap();
        return new ExplorationEngine(map, progress, createEventTable(diceRoller));
    }

    public static ExplorationMap createMap() {
        List<RegionDefinition> regions = Arrays.asList(
                new RegionDefinition(
                        AMBER_FIELDS_ID,
                        "Campos de Âmbar",
                        "Campinas abertas cortadas por estradas antigas e ventos constantes."
                ),
                new RegionDefinition(
                        WHISPERING_WOODS_ID,
                        "Mata dos Sussurros",
                        "Uma floresta fechada onde folhas e galhos abafam passos distantes."
                ),
                new RegionDefinition(
                        IRON_MIRE_ID,
                        "Brejo de Ferro",
                        "Águas rasas e solo escuro tornam cada travessia lenta e incerta."
                ),
                new RegionDefinition(
                        BROKEN_HEIGHTS_ID,
                        "Altos Partidos",
                        "Colinas rochosas guardam ruínas expostas ao céu e às tempestades."
                )
        );

        List<ExplorationTile> tiles = new ArrayList<>();
        for (int y = 0; y < MAP_HEIGHT; y++) {
            for (int x = 0; x < MAP_WIDTH; x++) {
                String regionId = regionIdFor(x, y);
                TerrainType terrain = defaultTerrainFor(regionId);
                if (x == 5 || y == 4) terrain = TerrainType.ROAD;
                if (isDeepWater(x, y)) terrain = TerrainType.WATER;
                tiles.add(new ExplorationTile(regionId, terrain));
            }
        }

        List<ExplorationLocation> locations = Arrays.asList(
                location("mist-harbor", "Porto da Bruma", LocationType.CITY, 1, 1, AMBER_FIELDS_ID,
                        "Um pequeno entreposto que liga as campinas às rotas do oeste."),
                location(STARTING_CITY_ID, "Vila do Marco", LocationType.CITY, 5, 4, IRON_MIRE_ID,
                        "Povoado de viajantes erguido onde quatro estradas se encontram."),
                location("hollow-bell-crypt", "Cripta do Sino Oco", LocationType.DUNGEON, 9, 1,
                        WHISPERING_WOODS_ID, "Degraus cobertos de musgo descem sob uma torre sem sino."),
                location("root-well", "Poço das Raízes", LocationType.DUNGEON, 2, 6, IRON_MIRE_ID,
                        "Um poço seco abre caminho para túneis tomados por raízes."),
                location("bannerless-tower", "Torre Sem Bandeira", LocationType.RUIN, 6, 2,
                        WHISPERING_WOODS_ID, "Restos de uma torre de vigia escondida entre as copas."),
                location("broken-observatory", "Observatório Partido", LocationType.RUIN, 9, 6,
                        BROKEN_HEIGHTS_ID, "Cúpulas rachadas ainda apontam para constelações esquecidas."),
                location(LANTERN_BRIDGE_ID, "Ponte das Lanternas", LocationType.POINT_OF_INTEREST, 7, 4,
                        BROKEN_HEIGHTS_ID, "Uma ponte de pedra marcada por lanternas que nunca se apagam."),
                location("echo-spring", "Fonte do Eco", LocationType.POINT_OF_INTEREST, 4, 6,
                        IRON_MIRE_ID, "A água repete palavras horas depois de serem pronunciadas.")
        );
        return new ExplorationMap(MAP_WIDTH, MAP_HEIGHT, tiles, regions, locations);
    }

    public static TravelEventTable createEventTable(DiceRoller diceRoller) {
        Map<String, List<TravelEvent>> events = new LinkedHashMap<>();
        events.put(AMBER_FIELDS_ID, Arrays.asList(
                event("amber-lost-cart", "Carroça abandonada", "Marcas recentes cercam uma carroça sem condutor.",
                        AMBER_FIELDS_ID, TravelEventType.DISCOVERY),
                event("amber-travelers", "Viajantes cautelosos", "Uma pequena caravana troca notícias antes de seguir caminho.",
                        AMBER_FIELDS_ID, TravelEventType.ENCOUNTER),
                event("amber-clear-sky", "Atalho sob céu aberto", "O terreno firme revela uma passagem mais tranquila.",
                        AMBER_FIELDS_ID, TravelEventType.OPPORTUNITY)
        ));
        events.put(WHISPERING_WOODS_ID, Arrays.asList(
                event("woods-snare", "Laço escondido", "Uma armadilha antiga quase fecha sobre seus passos.",
                        WHISPERING_WOODS_ID, TravelEventType.HAZARD),
                event("woods-lights", "Luzes entre as árvores", "Pequenas luzes acompanham você sem se aproximar.",
                        WHISPERING_WOODS_ID, TravelEventType.ENCOUNTER),
                event("woods-stone", "Pedra coberta de runas", "Musgo removido revela sinais talhados na rocha.",
                        WHISPERING_WOODS_ID, TravelEventType.DISCOVERY)
        ));
        events.put(IRON_MIRE_ID, Arrays.asList(
                event("mire-deep-mud", "Lama traiçoeira", "O solo cede e obriga você a procurar uma faixa mais firme.",
                        IRON_MIRE_ID, TravelEventType.HAZARD),
                event("mire-herbalist", "Coletora solitária", "Uma viajante indica plantas seguras antes de desaparecer na névoa.",
                        IRON_MIRE_ID, TravelEventType.ENCOUNTER),
                event("mire-dry-path", "Caminho de pedras", "Pedras quase submersas formam uma rota antiga pelo brejo.",
                        IRON_MIRE_ID, TravelEventType.OPPORTUNITY)
        ));
        events.put(BROKEN_HEIGHTS_ID, Arrays.asList(
                event("heights-rockfall", "Pedras em queda", "Um ruído acima anuncia rochas descendo a encosta.",
                        BROKEN_HEIGHTS_ID, TravelEventType.HAZARD),
                event("heights-signal", "Fumaça distante", "Uma coluna de fumaça surge além das colinas.",
                        BROKEN_HEIGHTS_ID, TravelEventType.DISCOVERY),
                event("heights-shelter", "Abrigo de pedra", "Uma formação rochosa protege do vento por alguns instantes.",
                        BROKEN_HEIGHTS_ID, TravelEventType.OPPORTUNITY)
        ));
        return new TravelEventTable(events, diceRoller);
    }

    private static String regionIdFor(int x, int y) {
        if (y < 4) return x < 6 ? AMBER_FIELDS_ID : WHISPERING_WOODS_ID;
        return x < 6 ? IRON_MIRE_ID : BROKEN_HEIGHTS_ID;
    }

    private static TerrainType defaultTerrainFor(String regionId) {
        switch (regionId) {
            case WHISPERING_WOODS_ID: return TerrainType.FOREST;
            case IRON_MIRE_ID: return TerrainType.SWAMP;
            case BROKEN_HEIGHTS_ID: return TerrainType.HILLS;
            case AMBER_FIELDS_ID:
            default: return TerrainType.GRASSLAND;
        }
    }

    private static boolean isDeepWater(int x, int y) {
        return (y == 3 && x <= 2) || (x == 11 && y >= 5) || (x == 7 && y == 0);
    }

    private static ExplorationLocation location(
            String id,
            String name,
            LocationType type,
            int x,
            int y,
            String regionId,
            String description
    ) {
        return new ExplorationLocation(id, name, type, new WorldPosition(x, y), regionId, description);
    }

    private static TravelEvent event(
            String id,
            String title,
            String description,
            String regionId,
            TravelEventType type
    ) {
        return new TravelEvent(id, title, description, regionId, type);
    }
}
