package com.yandelaroli.rpgsolo.core.procedural;

import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class ProceduralGenerator {
    private static final String[] NAME_PREFIXES = {
            "Ae", "Bel", "Cor", "Dae", "Eri", "Fio", "Gal", "Ily", "Kael", "Lun",
            "Mira", "Nym", "Or", "Rhea", "Soren", "Tav", "Vael", "Ys"
    };
    private static final String[] NAME_SUFFIXES = {
            "dan", "dris", "fara", "ian", "ira", "orin", "riel", "sha", "var", "wyn", "zeth"
    };
    private static final String[] SURNAMES = {
            "Brumaclara", "Pedralume", "Valecinza", "Folha-de-Cobre", "Rastro Lunar",
            "Vento Norte", "Água Serena", "Sino Partido", "Chama Baixa", "Corvo Pálido"
    };
    private static final String[] NAME_USES = {
            "viajante", "artesã", "batedor", "curandeira", "cronista", "guardiã", "mercador"
    };
    private static final String[] ENEMY_DESCRIPTORS = {
            "Faminto", "Velado", "Ferrugento", "Cinzento", "Espinhoso", "Ecoante", "Maculado"
    };
    private static final String[] ENEMY_TRAITS = {
            "avança quando sente sangue",
            "protege o aliado mais ferido",
            "recua para atacar à distância",
            "deixa uma trilha venenosa",
            "fica mais agressivo sob metade da vida",
            "resiste ao primeiro estado negativo"
    };
    private static final String[] TREASURE_FORMS = {
            "broche", "lâmina curta", "ampola", "bússola", "manto", "medalhão", "códice", "anel"
    };
    private static final String[] TREASURE_MATERIALS = {
            "bronze lunar", "vidro de bruma", "ferro azulado", "madeira fóssil", "prata fosca", "âmbar negro"
    };
    private static final String[] TREASURE_EFFECTS = {
            "revela pegadas recentes",
            "aquece perto de passagens ocultas",
            "reduz o cansaço de uma viagem",
            "protege contra uma aplicação de veneno",
            "emite luz quando há perigo próximo",
            "preserva uma lembrança pronunciada sobre ele"
    };
    private static final String[] EVENT_SIGNS = {
            "sinos distantes tocam sem vento",
            "pegadas surgem na direção oposta à marcha",
            "uma chuva breve deixa símbolos no solo",
            "um animal ferido carrega uma fita selada",
            "uma fogueira abandonada ainda está quente",
            "sombras apontam para um abrigo esquecido"
    };
    private static final String[] EVENT_CHOICES = {
            "investigar antes que o sinal desapareça",
            "seguir adiante e preservar suprimentos",
            "marcar o local para retornar em segurança",
            "oferecer ajuda e aceitar o atraso"
    };
    private static final String[] QUEST_OBJECTIVES = {
            "recuperar", "escoltar", "investigar", "purificar", "negociar a devolução de", "mapear"
    };
    private static final String[] QUEST_TARGETS = {
            "um astrolábio roubado", "três marcos desaparecidos", "uma curandeira isolada",
            "a nascente de água escura", "cartas de um mensageiro", "um santuário sem nome"
    };
    private static final String[] QUEST_COMPLICATIONS = {
            "outra parte afirma ter direito ao alvo",
            "o caminho seguro fecha ao anoitecer",
            "o contratante omitiu uma dívida antiga",
            "a ameaça pode ser resolvida sem combate",
            "um mapa confiável contém uma única mentira",
            "o alvo não deseja ser encontrado"
    };
    private static final String[] ENCOUNTER_KINDS = {
            "Confronto", "Descoberta", "Perigo ambiental", "Negociação", "Pedido de ajuda"
    };
    private static final String[] ENCOUNTER_PARTICIPANTS = {
            "dois peregrinos desconfiados", "uma patrulha sem estandarte", "feras atraídas por magia",
            "coletores de relíquias", "refugiados com uma carroça quebrada", "um espírito preso ao caminho"
    };
    private static final String[] ENCOUNTER_OUTCOMES = {
            "atalho revelado", "suprimentos recuperados", "rumor confiável", "ferimento evitável",
            "novo rival", "favor devido por um viajante"
    };

    public GeneratedContent generate(
            ProceduralContentType type,
            long contentSeed,
            GenerationContext context
    ) {
        Objects.requireNonNull(type, "O tipo de conteúdo é obrigatório.");
        Objects.requireNonNull(context, "O contexto de geração é obrigatório.");
        DeterministicRandom random = new DeterministicRandom(contentSeed);
        return switch (type) {
            case NAME -> generateName(contentSeed, context, random);
            case ENEMY -> generateEnemy(contentSeed, context, random);
            case TREASURE -> generateTreasure(contentSeed, context, random);
            case SMALL_EVENT -> generateSmallEvent(contentSeed, context, random);
            case SIDE_QUEST -> generateSideQuest(contentSeed, context, random);
            case RANDOM_ENCOUNTER -> generateEncounter(contentSeed, context, random);
        };
    }

    private GeneratedContent generateName(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        String givenName = fantasyName(random);
        String surname = pick(random, SURNAMES);
        String fullName = givenName + " " + surname;
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Nome próprio", givenName);
        details.put("Epíteto familiar", surname);
        details.put("Uso sugerido", pick(random, NAME_USES));
        return content(
                ProceduralContentType.NAME,
                seed,
                fullName,
                "Um nome de fantasia original com cadência associada a "
                        + context.getBiome().getDisplayName() + ".",
                details
        );
    }

    private GeneratedContent generateEnemy(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        String archetype = pick(random, enemyArchetypes(context.getBiome()));
        String title = archetype + " " + pick(random, ENEMY_DESCRIPTORS);
        int level = clamp(context.getPlayerLevel() + random.nextInt(5) - 2, 1, 20);
        int health = 14 + level * 5 + random.nextInt(7);
        int defense = 9 + (level + 2) / 3 + random.nextInt(3);
        int attack = 2 + level / 2 + random.nextInt(3);
        int die = level >= 12 ? 12 : level >= 7 ? 10 : level >= 3 ? 8 : 6;
        String trait = pick(random, ENEMY_TRAITS);
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Arquétipo", archetype);
        details.put("Nível", String.valueOf(level));
        details.put("Vida", String.valueOf(health));
        details.put("Defesa", String.valueOf(defense));
        details.put("Ataque", signed(attack));
        details.put("Dano", "1d" + die + signed(Math.max(1, level / 3)));
        details.put("Comportamento", trait);
        details.put("Papel", random.nextInt(3) == 0 ? "distância" : "corpo a corpo");
        return content(
                ProceduralContentType.ENEMY,
                seed,
                title,
                "Ameaça de nível " + level + " que " + trait + ".",
                details
        );
    }

    private GeneratedContent generateTreasure(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        int rarityRoll = random.nextInt(100) + context.getPlayerLevel();
        String rarity;
        int multiplier;
        if (rarityRoll >= 105) {
            rarity = "Lendário";
            multiplier = 12;
        } else if (rarityRoll >= 86) {
            rarity = "Raro";
            multiplier = 6;
        } else if (rarityRoll >= 56) {
            rarity = "Incomum";
            multiplier = 3;
        } else {
            rarity = "Comum";
            multiplier = 1;
        }
        String form = pick(random, TREASURE_FORMS);
        String material = pick(random, TREASURE_MATERIALS);
        String effect = pick(random, TREASURE_EFFECTS);
        String title = capitalize(form) + " de " + capitalize(material);
        int value = (12 + context.getPlayerLevel() * 8 + random.nextInt(25)) * multiplier;
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Categoria", form);
        details.put("Material", material);
        details.put("Raridade", rarity);
        details.put("Valor estimado", value + " coroas");
        details.put("Propriedade", effect);
        return content(
                ProceduralContentType.TREASURE,
                seed,
                title,
                "Tesouro " + rarity.toLowerCase(Locale.ROOT) + " que " + effect + ".",
                details
        );
    }

    private GeneratedContent generateSmallEvent(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        String sign = pick(random, EVENT_SIGNS);
        String choice = pick(random, EVENT_CHOICES);
        String risk = difficulty(context.getPlayerLevel() + random.nextInt(5) - 2);
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Sinal", sign);
        details.put("Decisão imediata", choice);
        details.put("Risco", risk);
        details.put("Possível ganho", pick(random, ENCOUNTER_OUTCOMES));
        return content(
                ProceduralContentType.SMALL_EVENT,
                seed,
                "Presságio no caminho",
                capitalize(sign) + ". O grupo pode " + choice + ".",
                details
        );
    }

    private GeneratedContent generateSideQuest(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        String giver = fantasyName(random) + " " + pick(random, SURNAMES);
        String objective = pick(random, QUEST_OBJECTIVES);
        String target = pick(random, QUEST_TARGETS);
        String complication = pick(random, QUEST_COMPLICATIONS);
        int experience = 35 + context.getPlayerLevel() * 20 + random.nextInt(31);
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Contratante", giver);
        details.put("Objetivo", capitalize(objective) + " " + target);
        details.put("Local", context.getBiome().getLandmark());
        details.put("Complicação", complication);
        details.put("Recompensa", experience + " XP e " + (experience / 2) + " coroas");
        details.put("Solução alternativa", "descobrir por que " + complication);
        return content(
                ProceduralContentType.SIDE_QUEST,
                seed,
                "O chamado de " + giver,
                giver + " pede para " + objective + " " + target + ", mas " + complication + ".",
                details
        );
    }

    private GeneratedContent generateEncounter(
            long seed,
            GenerationContext context,
            DeterministicRandom random
    ) {
        String kind = pick(random, ENCOUNTER_KINDS);
        String participants = pick(random, ENCOUNTER_PARTICIPANTS);
        int threatLevel = clamp(context.getPlayerLevel() + random.nextInt(4) - 1, 1, 20);
        String outcome = pick(random, ENCOUNTER_OUTCOMES);
        LinkedHashMap<String, String> details = baseDetails(context);
        details.put("Tipo", kind);
        details.put("Participantes", participants);
        details.put("Ameaça", "nível " + threatLevel + " • " + difficulty(threatLevel));
        details.put("Terreno", context.getBiome().getAtmosphere());
        details.put("Saída possível", outcome);
        details.put("Distância inicial", (2 + random.nextInt(6)) + " células");
        return content(
                ProceduralContentType.RANDOM_ENCOUNTER,
                seed,
                kind + " na rota",
                capitalize(participants) + " surgem junto a " + context.getBiome().getLandmark() + ".",
                details
        );
    }

    private GeneratedContent content(
            ProceduralContentType type,
            long seed,
            String title,
            String summary,
            Map<String, String> details
    ) {
        String id = type.name().toLowerCase(Locale.ROOT) + "-" + Long.toUnsignedString(seed, 36);
        return new GeneratedContent(type, id, title, summary, details);
    }

    private LinkedHashMap<String, String> baseDetails(GenerationContext context) {
        LinkedHashMap<String, String> details = new LinkedHashMap<>();
        details.put("Bioma", context.getBiome().getDisplayName());
        details.put("Nível de referência", String.valueOf(context.getPlayerLevel()));
        return details;
    }

    private String fantasyName(DeterministicRandom random) {
        return pick(random, NAME_PREFIXES) + pick(random, NAME_SUFFIXES);
    }

    private String[] enemyArchetypes(ProceduralBiome biome) {
        return switch (biome) {
            case FRONTIER_ROADS -> new String[]{"Saqueador do Marco", "Cão de Cinza", "Sentinela Errante"};
            case MIST_MARSH -> new String[]{"Sanguessombra", "Rastejante de Junco", "Bruxa do Lodo"};
            case STONE_HIGHLANDS -> new String[]{"Rochedo Vivo", "Caçador do Penhasco", "Grifo Menor"};
            case ANCIENT_RUINS -> new String[]{"Eco de Armadura", "Guardião de Cal", "Oráculo Partido"};
        };
    }

    private String difficulty(int level) {
        if (level <= 3) return "Baixo";
        if (level <= 7) return "Moderado";
        if (level <= 12) return "Alto";
        if (level <= 16) return "Severo";
        return "Extremo";
    }

    private String pick(DeterministicRandom random, String[] values) {
        return values[random.nextInt(values.length)];
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static String capitalize(String value) {
        if (value.isEmpty()) return value;
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String signed(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}
