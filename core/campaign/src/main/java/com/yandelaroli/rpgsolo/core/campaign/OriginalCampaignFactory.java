package com.yandelaroli.rpgsolo.core.campaign;

import com.yandelaroli.rpgsolo.core.faction.FactionAction;
import com.yandelaroli.rpgsolo.core.faction.FactionConflictDefinition;
import com.yandelaroli.rpgsolo.core.faction.FactionDefinition;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.faction.FactionMissionDefinition;
import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeChoice;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeCondition;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEffect;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEnding;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeScene;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeStory;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeTextVariant;
import com.yandelaroli.rpgsolo.core.narrative.QuestDefinition;
import com.yandelaroli.rpgsolo.core.npc.BehaviorTag;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.npc.NpcInteraction;
import com.yandelaroli.rpgsolo.core.rules.Difficulty;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public final class OriginalCampaignFactory {
    public static final String STORY_ID = "campaign-veil-of-ashes";
    public static final String TITLE = "O Véu de Cinzas";

    public static final String QUEST_EMBERS_ID = "campaign-embers-at-border";
    public static final String QUEST_OATHS_ID = "campaign-three-oaths";
    public static final String QUEST_HEART_ID = "campaign-heart-of-the-veil";

    public static final String VILLAGE_SCENE_ID = "campaign-village-mark";
    public static final String COMPANION_SCENE_ID = "campaign-road-voices";
    public static final String COUNCIL_SCENE_ID = "campaign-three-lanterns";
    public static final String CONCORD_APPROACH_SCENE_ID = "campaign-guarded-road";
    public static final String LEAGUE_APPROACH_SCENE_ID = "campaign-open-road";
    public static final String CIRCLE_APPROACH_SCENE_ID = "campaign-ashen-road";
    public static final String INDEPENDENT_APPROACH_SCENE_ID = "campaign-lonely-road";
    public static final String HEART_SCENE_ID = "campaign-broken-heart";

    public static final String RALLY_IARA_CHOICE_ID = "campaign-rally-iara";
    public static final String RESCUE_REFUGEES_CHOICE_ID = "campaign-rescue-refugees";
    public static final String READ_CINDERS_CHOICE_ID = "campaign-read-cinders";
    public static final String FOLLOW_WHISPERS_CHOICE_ID = "campaign-follow-whispers";
    public static final String RECRUIT_BRANN_CHOICE_ID = "campaign-recruit-brann";
    public static final String RECRUIT_MAELIS_CHOICE_ID = "campaign-recruit-maelis";
    public static final String RECRUIT_VESPER_CHOICE_ID = "campaign-recruit-vesper";
    public static final String TRAVEL_ALONE_CHOICE_ID = "campaign-travel-alone";
    public static final String SUPPORT_CONCORD_CHOICE_ID = "campaign-support-concord";
    public static final String SUPPORT_LEAGUE_CHOICE_ID = "campaign-support-league";
    public static final String SUPPORT_CIRCLE_CHOICE_ID = "campaign-support-circle";
    public static final String REMAIN_INDEPENDENT_CHOICE_ID = "campaign-remain-independent";
    public static final String CONCORD_DEFEND_CHOICE_ID = "campaign-concord-defend";
    public static final String CONCORD_PARLEY_CHOICE_ID = "campaign-concord-parley";
    public static final String LEAGUE_MAP_CHOICE_ID = "campaign-league-map";
    public static final String LEAGUE_FREE_CHOICE_ID = "campaign-league-free-prisoners";
    public static final String CIRCLE_MASK_CHOICE_ID = "campaign-circle-mask";
    public static final String CIRCLE_DEBT_CHOICE_ID = "campaign-circle-call-debt";
    public static final String ALONE_WARDS_CHOICE_ID = "campaign-alone-wards";
    public static final String ALONE_FORCE_CHOICE_ID = "campaign-alone-force";
    public static final String END_GUARD_CHOICE_ID = "campaign-end-guard";
    public static final String END_FREE_CHOICE_ID = "campaign-end-free";
    public static final String END_ASH_CHOICE_ID = "campaign-end-ash";
    public static final String END_DESTROY_CHOICE_ID = "campaign-end-destroy";
    public static final String END_SURRENDER_CHOICE_ID = "campaign-end-surrender";

    public static final String ALLY_BRANN_FLAG = "campaign-ally-brann";
    public static final String ALLY_MAELIS_FLAG = "campaign-ally-maelis";
    public static final String ALLY_VESPER_FLAG = "campaign-ally-vesper";
    public static final String ALONE_FLAG = "campaign-alone";
    public static final String CONCORD_FLAG = "campaign-alliance-concord";
    public static final String LEAGUE_FLAG = "campaign-alliance-league";
    public static final String CIRCLE_FLAG = "campaign-alliance-circle";
    public static final String INDEPENDENT_FLAG = "campaign-alliance-independent";

    public static final String GUARD_ENDING_ID = "campaign-beacon-ending";
    public static final String FREE_ENDING_ID = "campaign-free-dawn-ending";
    public static final String ASH_ENDING_ID = "campaign-ash-crown-ending";
    public static final String DESTROY_ENDING_ID = "campaign-last-flame-ending";
    public static final String SURRENDER_ENDING_ID = "campaign-hollow-peace-ending";

    public static final String CONFLICT_ID = "campaign-veil-crisis";
    public static final String CONSEQUENCE_ID = "campaign-frontier-future";
    public static final String ALLIANCE_GROUP_ID = "campaign-veil-alliance";
    public static final String MISSION_GROUP_ID = "campaign-veil-operation";
    public static final String CONCORD_ACTION_ID = "campaign-pledge-concord";
    public static final String LEAGUE_ACTION_ID = "campaign-pledge-league";
    public static final String CIRCLE_ACTION_ID = "campaign-pledge-circle";
    public static final String CONCORD_MISSION_ID = "campaign-mission-beacon-line";
    public static final String LEAGUE_MISSION_ID = "campaign-mission-open-path";
    public static final String CIRCLE_MISSION_ID = "campaign-mission-silent-gate";

    public static final String BRANN_INTERACTION_ID = "campaign-brann-refugee-oath";
    public static final String MAELIS_INTERACTION_ID = "campaign-maelis-uncensored-route";
    public static final String VESPER_INTERACTION_ID = "campaign-vesper-hidden-ledger";

    public static final String VILLAGE_ID = "village-of-the-mark";
    public static final String VOSS_ID = "magistrate-edran-voss";
    public static final String HEART_ITEM_ID = "heart-of-the-veil";
    public static final String WORLD_QUEST_ID = "campaign-world-veil-crisis";
    public static final String FINAL_DECISION_ID = "fate-of-the-veil";

    private OriginalCampaignFactory() {}

    public static CampaignCodex createCodex() {
        return new CampaignCodex(
                "A Fronteira do Véu",
                "Há séculos, uma rede de faróis mágicos mantém as tempestades de cinza longe das rotas habitadas.",
                "O Coração do Véu está falhando. Três facções disputam seu controle enquanto aldeias perdem nomes, mapas e memórias.",
                "Magistrado Edran Voss",
                "Prender as lembranças de toda a fronteira ao Coração para impor uma paz perfeita, estável e sem livre-arbítrio.",
                Arrays.asList(
                        new CampaignRegion(
                                "amber-fields", "Campos de Âmbar", "Prólogo e população civil",
                                "Celeiros e vilas recebem primeiro as cinzas que apagam nomes das portas."
                        ),
                        new CampaignRegion(
                                "whispering-woods", "Mata dos Sussurros", "Segredos e rotas livres",
                                "Árvores repetem memórias roubadas e escondem uma passagem até o observatório."
                        ),
                        new CampaignRegion(
                                "iron-mire", "Brejo de Ferro", "Dívidas e poder clandestino",
                                "Ruínas afundadas guardam os registros que Voss usa para controlar aliados."
                        ),
                        new CampaignRegion(
                                "broken-heights", "Altos Partidos", "Confronto final",
                                "O Observatório Partido abriga o Coração do Véu e a máquina de Voss."
                        )
                )
        );
    }

    public static NarrativeStory createStory() {
        QuestDefinition embers = new QuestDefinition(
                QUEST_EMBERS_ID,
                "Brasas na Fronteira",
                "Descubra por que cinzas sem fogo estão apagando as lembranças da Vila do Marco.",
                outcomes("iara", "Alerta de Iara", "brann", "Juramento de Brann",
                        "maelis", "Rota de Maelis", "vesper", "Segredo de Vesper", "alone", "Caminho solitário")
        );
        QuestDefinition oaths = new QuestDefinition(
                QUEST_OATHS_ID,
                "Três Juramentos",
                "Escolha quem terá voz na marcha contra o Observatório Partido.",
                outcomes("concord", "Concordato", "league", "Liga", "circle", "Círculo", "independent", "Sem patrono")
        );
        QuestDefinition heart = new QuestDefinition(
                QUEST_HEART_ID,
                "O Coração do Véu",
                "Atravesse os Altos Partidos e decida o destino da magia que protege a fronteira.",
                outcomes("guard", "Farol protegido", "free", "Magia libertada", "ash", "Pacto de cinzas",
                        "destroy", "Coração destruído", "voss", "Vitória de Voss")
        );

        NarrativeScene village = new NarrativeScene.Builder(
                VILLAGE_SCENE_ID, 1, "Brasas na Fronteira", "Vigia Iara",
                "Cinzas frias caem sobre a Vila do Marco. Pessoas esquecem os próprios nomes, e Iara mostra um fragmento de cristal arrancado de um farol apagado."
        )
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-iara-dead"),
                        "O posto de Iara está vazio. Uma mensagem gravada por ela aponta o Observatório Partido antes que as cinzas cubram sua última assinatura."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-village-destroyed"),
                        "Da Vila do Marco restam fundações e nomes riscados na pedra. As cinzas voltam a cair sobre sobreviventes que se recusaram a esquecer o lugar."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-village-saved"),
                        "A Vila do Marco ainda celebra sua antiga salvação, mas agora cinzas frias roubam nomes. Iara confia a você um cristal de farol partido."
                ))
                .onEnter(new NarrativeEffect.Builder()
                        .summary("A campanha começou na Vila do Marco.")
                        .addFlag("campaign-started")
                        .updateQuest(QUEST_EMBERS_ID, QuestProgress.active())
                        .build())
                .choice(direct(
                        RALLY_IARA_CHOICE_ID,
                        "Organizar a evacuação com Iara",
                        COMPANION_SCENE_ID,
                        effect("Iara confiou a você a missão de alcançar o observatório.", "campaign-iara-trust"),
                        "legacy-iara-dead"
                ))
                .choice(checked(
                        RESCUE_REFUGEES_CHOICE_ID,
                        "Sustentar a ponte enquanto os refugiados atravessam",
                        Skill.ATHLETICS,
                        Difficulty.DEMANDING,
                        COMPANION_SCENE_ID,
                        "legacy-village-destroyed",
                        effect("A última família atravessou antes de a ponte ceder.", "campaign-refugees-saved"),
                        effect("A ponte cedeu cedo; sobreviventes escaparam, mas a vila sofreu perdas.", "campaign-refugees-scattered")
                ))
                .choice(checked(
                        READ_CINDERS_CHOICE_ID,
                        "★ Ler os símbolos escondidos nas cinzas",
                        Skill.LORE,
                        Difficulty.DEMANDING,
                        COMPANION_SCENE_ID,
                        true,
                        effect("Você reconheceu o selo de Voss e a frequência do Coração.", "campaign-voss-proof"),
                        effect("As cinzas marcaram sua memória antes que o padrão se revelasse.", "campaign-ash-marked")
                ))
                .choice(checked(
                        FOLLOW_WHISPERS_CHOICE_ID,
                        "Seguir a voz que mente entre as árvores",
                        Skill.SURVIVAL,
                        Difficulty.STANDARD,
                        COMPANION_SCENE_ID,
                        effect("A trilha revelou uma rota clandestina para os Altos Partidos.", "campaign-secret-route"),
                        effect("A voz levou você em círculos, mas revelou que alguém observa a estrada.", "campaign-observed")
                ))
                .build();

        NarrativeScene companions = new NarrativeScene.Builder(
                COMPANION_SCENE_ID, 1, "Brasas na Fronteira", "Narrador",
                "Três viajantes oferecem caminhos diferentes: Brann protege os evacuados, Maelis conhece mapas censurados e Vesper reconhece as dívidas gravadas no cristal."
        )
                .choice(companionChoice(RECRUIT_BRANN_CHOICE_ID, "Convidar Brann Varo", ALLY_BRANN_FLAG,
                        "brann", "legacy-brann-unavailable"))
                .choice(companionChoice(RECRUIT_MAELIS_CHOICE_ID, "Convidar Maelis Venn", ALLY_MAELIS_FLAG,
                        "maelis", "legacy-maelis-unavailable"))
                .choice(companionChoice(RECRUIT_VESPER_CHOICE_ID, "Convidar Vesper Tal", ALLY_VESPER_FLAG,
                        "vesper", "legacy-vesper-unavailable"))
                .choice(new NarrativeChoice.Builder(TRAVEL_ALONE_CHOICE_ID, "Recusar companhia e preservar sua independência")
                        .leadsTo(COUNCIL_SCENE_ID)
                        .onSuccess(new NarrativeEffect.Builder()
                                .summary("Você partiu sem companheiro e sem uma dívida pessoal.")
                                .addFlag(ALONE_FLAG)
                                .updateQuest(QUEST_EMBERS_ID, QuestProgress.completed("alone"))
                                .updateQuest(QUEST_OATHS_ID, QuestProgress.active())
                                .build())
                        .build())
                .build();

        NarrativeScene council = new NarrativeScene.Builder(
                COUNCIL_SCENE_ID, 2, "As Três Lanternas", "Magistrado Edran Voss",
                "Voss recebe as três facções diante de um farol morto. Ele promete restaurar a ordem se todos entregarem seus mapas, segredos e lembranças ao Observatório."
        )
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-concord-favored"),
                        "Os oficiais do Concordato já conhecem sua reputação. Voss tenta transformar esse respeito em obediência à sua máquina."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-league-favored"),
                        "Mensageiros da Liga levantam mapas em sua saudação. Voss chama essa liberdade de desordem."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("legacy-circle-favored"),
                        "O Círculo conhece favores antigos em seu nome. Voss insinua que também conhece o preço de cada um."
                ))
                .choice(allianceChoice(
                        SUPPORT_CONCORD_CHOICE_ID, "Firmar uma guarda pública com o Concordato",
                        CONCORD_APPROACH_SCENE_ID, CONCORD_FLAG, "concord"
                ))
                .choice(allianceChoice(
                        SUPPORT_LEAGUE_CHOICE_ID, "Abrir os mapas com a Liga das Rotas Livres",
                        LEAGUE_APPROACH_SCENE_ID, LEAGUE_FLAG, "league"
                ))
                .choice(allianceChoice(
                        SUPPORT_CIRCLE_CHOICE_ID, "Aceitar a passagem secreta do Círculo das Cinzas",
                        CIRCLE_APPROACH_SCENE_ID, CIRCLE_FLAG, "circle"
                ))
                .choice(allianceChoice(
                        REMAIN_INDEPENDENT_CHOICE_ID, "Recusar os três estandartes",
                        INDEPENDENT_APPROACH_SCENE_ID, INDEPENDENT_FLAG, "independent"
                ))
                .build();

        NarrativeScene concordRoad = approach(
                CONCORD_APPROACH_SCENE_ID,
                "Brann Varo",
                "Patrulhas de Voss fecham a subida dos Altos Partidos enquanto civis permanecem entre as duas linhas.",
                checked(CONCORD_DEFEND_CHOICE_ID, "Romper a linha e proteger os civis", Skill.MELEE,
                        Difficulty.DEMANDING, HEART_SCENE_ID,
                        effect("A guarda avançou sem abandonar os civis.", "campaign-civilians-protected"),
                        effect("A linha rompeu, mas a marcha chegou ferida ao observatório.", "campaign-party-wounded")),
                direct(CONCORD_PARLEY_CHOICE_ID, "Invocar a carta pública e oferecer rendição", HEART_SCENE_ID,
                        effect("Parte da guarnição desertou Voss diante de testemunhas.", "campaign-garrison-deserted"))
        );
        NarrativeScene leagueRoad = approach(
                LEAGUE_APPROACH_SCENE_ID,
                "Maelis Venn",
                "O caminho oficial desapareceu dos mapas. A Mata dos Sussurros repete coordenadas censuradas em vozes roubadas.",
                checked(LEAGUE_MAP_CHOICE_ID, "Reconstruir a rota pelo atlas sem censura", Skill.SURVIVAL,
                        Difficulty.DEMANDING, HEART_SCENE_ID,
                        effect("O atlas revelou um meridiano esquecido até o observatório.", "campaign-open-meridian"),
                        effect("O grupo encontrou a passagem, mas perdeu suprimentos no labirinto.", "campaign-supplies-lost")),
                direct(LEAGUE_FREE_CHOICE_ID, "Libertar os prisioneiros que mantêm os marcos", HEART_SCENE_ID,
                        effect("Cartógrafos libertos redesenharam a subida em muitas mãos.", "campaign-cartographers-free"))
        );
        NarrativeScene circleRoad = approach(
                CIRCLE_APPROACH_SCENE_ID,
                "Vesper Tal",
                "No Brejo de Ferro, cobradores de Voss guardam a passagem usando nomes retirados do antigo livro de dívidas de Vesper.",
                checked(CIRCLE_MASK_CHOICE_ID, "★ Vestir a identidade de um cobrador", Skill.DECEPTION,
                        Difficulty.EXTREME, HEART_SCENE_ID, true,
                        effect("A máscara abriu a porta e preservou o segredo do grupo.", "campaign-perfect-mask"),
                        effect("A mentira foi descoberta, mas o tumulto abriu uma brecha.", "campaign-mask-broken")),
                direct(CIRCLE_DEBT_CHOICE_ID, "Queimar as dívidas e convocar antigos devedores", HEART_SCENE_ID,
                        effect("Os nomes libertos se voltaram contra a guarnição de Voss.", "campaign-debts-burned"))
        );
        NarrativeScene lonelyRoad = approach(
                INDEPENDENT_APPROACH_SCENE_ID,
                "Narrador",
                "Sem estandarte, você alcança uma porta do Observatório Partido selada com memórias de exploradores mortos.",
                checked(ALONE_WARDS_CHOICE_ID, "Decifrar as camadas do selo", Skill.INVESTIGATION,
                        Difficulty.EXTREME, HEART_SCENE_ID,
                        effect("O selo cedeu sem consumir outra lembrança.", "campaign-ward-solved"),
                        effect("A porta abriu ao custo de uma lembrança da infância.", "campaign-memory-lost")),
                checked(ALONE_FORCE_CHOICE_ID, "Escalar a parede quebrada antes da tempestade", Skill.ATHLETICS,
                        Difficulty.DEMANDING, HEART_SCENE_ID,
                        effect("Você alcançou a câmara antes da tempestade.", "campaign-solo-ascent"),
                        effect("A tempestade alcançou você, mas lançou seu corpo dentro da câmara.", "campaign-storm-scarred"))
        );

        NarrativeScene heartScene = new NarrativeScene.Builder(
                HEART_SCENE_ID, 4, "O Coração Partido", "Magistrado Edran Voss",
                "O Coração pulsa sob anéis de metal. Em cada batida, milhares de lembranças brilham presas. Voss oferece uma paz sem guerra — porque ninguém lembrará como desobedecer."
        )
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires("campaign-voss-proof"),
                        "O padrão descoberto nas cinzas confirma tudo: Voss provocou a falha para tornar sua prisão de memórias inevitável."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(ALLY_BRANN_FLAG),
                        "Brann ergue o escudo entre Voss e o Coração: nenhuma ordem vale o preço de apagar um povo."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(ALLY_MAELIS_FLAG),
                        "Maelis abre o atlas: cada rota apagada reaparece nas paredes, esperando ser devolvida ao mundo."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(ALLY_VESPER_FLAG),
                        "Vesper encontra o nome de Voss no livro de dívidas: o magistrado também construiu sua paz sobre um segredo."
                ))
                .choice(finalChoice(END_GUARD_CHOICE_ID, "Entregar o Coração a uma guarda pública e limitada",
                        GUARD_ENDING_ID, "campaign-ending-guard", "guard", CONCORD_FLAG))
                .choice(finalChoice(END_FREE_CHOICE_ID, "Libertar as memórias e dividir a magia entre as comunidades",
                        FREE_ENDING_ID, "campaign-ending-free", "free", LEAGUE_FLAG))
                .choice(finalChoice(END_ASH_CHOICE_ID, "Vincular o Coração a um pacto de segredos fiscalizados",
                        ASH_ENDING_ID, "campaign-ending-ash", "ash", CIRCLE_FLAG))
                .choice(finalChoice(END_DESTROY_CHOICE_ID, "Destruir o Coração e encerrar o Véu para sempre",
                        DESTROY_ENDING_ID, "campaign-ending-destroy", "destroy"))
                .choice(new NarrativeChoice.Builder(END_SURRENDER_CHOICE_ID, "Aceitar a paz perfeita de Voss")
                        .leadsTo("campaign-ending-hollow-peace")
                        .onSuccess(new NarrativeEffect.Builder()
                                .summary("Voss recebeu o Coração e todas as lembranças presas nele.")
                                .addFlag("campaign-ending-voss")
                                .updateQuest(QUEST_HEART_ID, QuestProgress.failed("voss"))
                                .build())
                        .build())
                .build();

        List<NarrativeScene> scenes = Arrays.asList(
                village, companions, council, concordRoad, leagueRoad, circleRoad, lonelyRoad, heartScene,
                ending("campaign-ending-beacon", GUARD_ENDING_ID, "Farol de Âmbar",
                        "O Coração permanece aceso sob uma carta pública. A fronteira ganha tempo, vigias e o direito de contestar seus guardiões."),
                ending("campaign-ending-free-dawn", FREE_ENDING_ID, "Aurora Sem Donos",
                        "As lembranças retornam a seus donos. Cada comunidade recebe uma centelha, e nenhum mapa volta a ter uma única chave."),
                ending("campaign-ending-ash-crown", ASH_ENDING_ID, "Coroa de Cinzas",
                        "O pacto encerra a guerra sem um soberano visível. A paz dura, embora toda promessa projete uma sombra."),
                ending("campaign-ending-last-flame", DESTROY_ENDING_ID, "A Última Chama",
                        "O Véu termina em uma aurora de cinzas. A magia deixa de proteger as rotas, mas nunca mais poderá aprisionar uma lembrança."),
                ending("campaign-ending-hollow-peace", SURRENDER_ENDING_ID, "A Paz Oca",
                        "Não há mais disputas na fronteira. Também não há canções novas, mapas proibidos ou alguém capaz de recordar que o mundo poderia ser diferente.")
        );

        return new NarrativeStory(
                STORY_ID,
                TITLE,
                VILLAGE_SCENE_ID,
                scenes,
                Arrays.asList(
                        new NarrativeEnding(GUARD_ENDING_ID, "Farol de Âmbar", "O Véu sobrevive sob limites públicos."),
                        new NarrativeEnding(FREE_ENDING_ID, "Aurora Sem Donos", "A magia e as memórias são distribuídas."),
                        new NarrativeEnding(ASH_ENDING_ID, "Coroa de Cinzas", "Um pacto secreto assume o controle."),
                        new NarrativeEnding(DESTROY_ENDING_ID, "A Última Chama", "O Coração e o Véu são destruídos."),
                        new NarrativeEnding(SURRENDER_ENDING_ID, "A Paz Oca", "Voss vence e aprisiona a vontade da fronteira.")
                ),
                Arrays.asList(embers, oaths, heart)
        );
    }

    public static List<FactionDefinition> createFactions() {
        return FactionDemoFactory.createFactions();
    }

    public static List<FactionConflictDefinition> createConflicts() {
        return Collections.singletonList(new FactionConflictDefinition(
                CONFLICT_ID,
                "A Crise do Véu",
                "As três facções disputam como alcançar e controlar o Coração antes de Voss.",
                new LinkedHashSet<>(Arrays.asList(
                        FactionDemoFactory.CONCORD_ID,
                        FactionDemoFactory.LEAGUE_ID,
                        FactionDemoFactory.CIRCLE_ID
                )),
                FactionConflictStatus.TENSION
        ));
    }

    public static List<FactionAction> createFactionActions() {
        return Arrays.asList(
                allianceAction(CONCORD_ACTION_ID, "Marchar com o Concordato", FactionDemoFactory.CONCORD_ID,
                        FactionDemoFactory.LEAGUE_ID, FactionDemoFactory.CIRCLE_ID),
                allianceAction(LEAGUE_ACTION_ID, "Marchar com a Liga", FactionDemoFactory.LEAGUE_ID,
                        FactionDemoFactory.CONCORD_ID, FactionDemoFactory.CIRCLE_ID),
                allianceAction(CIRCLE_ACTION_ID, "Marchar com o Círculo", FactionDemoFactory.CIRCLE_ID,
                        FactionDemoFactory.CONCORD_ID, FactionDemoFactory.LEAGUE_ID)
        );
    }

    public static List<FactionMissionDefinition> createFactionMissions() {
        return Arrays.asList(
                factionMission(CONCORD_MISSION_ID, FactionDemoFactory.CONCORD_ID, "A Linha dos Faróis",
                        "Proteger civis e abrir uma marcha pública até o Observatório.", "beacon-line",
                        "O Concordato abriu a subida sob testemunhas.", FactionDemoFactory.LEAGUE_ID, FactionDemoFactory.CIRCLE_ID),
                factionMission(LEAGUE_MISSION_ID, FactionDemoFactory.LEAGUE_ID, "O Caminho Aberto",
                        "Recuperar mapas censurados e libertar quem mantém os marcos.", "open-path",
                        "A Liga publicou uma rota que Voss não pôde apagar.", FactionDemoFactory.CONCORD_ID, FactionDemoFactory.CIRCLE_ID),
                factionMission(CIRCLE_MISSION_ID, FactionDemoFactory.CIRCLE_ID, "O Portão Silencioso",
                        "Usar dívidas e identidades secretas para romper a retaguarda de Voss.", "silent-gate",
                        "O Círculo abriu a porta usando os segredos do inimigo.", FactionDemoFactory.CONCORD_ID, FactionDemoFactory.LEAGUE_ID)
        );
    }

    public static NpcInteraction companionInteraction(String npcId) {
        if (NpcDemoFactory.BRANN_ID.equals(npcId)) {
            return new NpcInteraction.Builder(BRANN_INTERACTION_ID, "Prometer proteção aos refugiados",
                    "Brann reconheceu uma escolha de coragem e misericórdia.")
                    .behavior(BehaviorTag.MERCY).behavior(BehaviorTag.COURAGE)
                    .behavior(BehaviorTag.LOYALTY).build();
        }
        if (NpcDemoFactory.MAELIS_ID.equals(npcId)) {
            return new NpcInteraction.Builder(MAELIS_INTERACTION_ID, "Compartilhar a rota sem censura",
                    "Maelis reconheceu uma escolha de verdade e liberdade.")
                    .behavior(BehaviorTag.TRUTH).behavior(BehaviorTag.FREEDOM)
                    .behavior(BehaviorTag.COURAGE).build();
        }
        if (NpcDemoFactory.VESPER_ID.equals(npcId)) {
            return new NpcInteraction.Builder(VESPER_INTERACTION_ID, "Dividir o segredo do cristal",
                    "Vesper reconheceu pragmatismo sem traição.")
                    .behavior(BehaviorTag.PRAGMATISM).behavior(BehaviorTag.LOYALTY)
                    .behavior(BehaviorTag.COURAGE).build();
        }
        throw new IllegalArgumentException("Companheiro da campanha desconhecido: " + npcId);
    }

    private static NarrativeScene approach(
            String id,
            String speaker,
            String text,
            NarrativeChoice first,
            NarrativeChoice second
    ) {
        return new NarrativeScene.Builder(id, 3, "O Observatório Partido", speaker, text)
                .choice(first)
                .choice(second)
                .build();
    }

    private static NarrativeScene ending(String sceneId, String endingId, String title, String text) {
        return new NarrativeScene.Builder(sceneId, 4, "O Coração Partido", title, text)
                .ending(endingId)
                .build();
    }

    private static NarrativeChoice companionChoice(
            String id,
            String label,
            String flag,
            String outcome,
            String unavailableFlag
    ) {
        return new NarrativeChoice.Builder(id, label)
                .leadsTo(COUNCIL_SCENE_ID)
                .when(new NarrativeCondition(
                        Collections.emptySet(),
                        Collections.singleton(unavailableFlag)
                ))
                .onSuccess(new NarrativeEffect.Builder()
                        .summary("Uma aliança pessoal acompanhará você até o Observatório Partido.")
                        .addFlag(flag)
                        .updateQuest(QUEST_EMBERS_ID, QuestProgress.completed(outcome))
                        .updateQuest(QUEST_OATHS_ID, QuestProgress.active())
                        .build())
                .build();
    }

    private static NarrativeChoice allianceChoice(
            String id,
            String label,
            String target,
            String flag,
            String outcome
    ) {
        return new NarrativeChoice.Builder(id, label)
                .leadsTo(target)
                .onSuccess(new NarrativeEffect.Builder()
                        .summary("Sua posição política definiu a rota até o observatório.")
                        .addFlag(flag)
                        .updateQuest(QUEST_OATHS_ID, QuestProgress.completed(outcome))
                        .updateQuest(QUEST_HEART_ID, QuestProgress.active())
                        .build())
                .build();
    }

    private static NarrativeChoice finalChoice(
            String id,
            String label,
            String ending,
            String flag,
            String outcome,
            String... requiredFlags
    ) {
        NarrativeChoice.Builder builder = new NarrativeChoice.Builder(id, label)
                .leadsTo(endingSceneId(ending))
                .onSuccess(new NarrativeEffect.Builder()
                        .summary("O destino do Véu foi decidido e não pode ser reiniciado isoladamente.")
                        .addFlag(flag)
                        .updateQuest(QUEST_HEART_ID, QuestProgress.completed(outcome))
                        .build());
        if (requiredFlags.length > 0) builder.when(NarrativeCondition.requires(requiredFlags));
        return builder.build();
    }

    private static String endingSceneId(String endingId) {
        if (GUARD_ENDING_ID.equals(endingId)) return "campaign-ending-beacon";
        if (FREE_ENDING_ID.equals(endingId)) return "campaign-ending-free-dawn";
        if (ASH_ENDING_ID.equals(endingId)) return "campaign-ending-ash-crown";
        if (DESTROY_ENDING_ID.equals(endingId)) return "campaign-ending-last-flame";
        throw new IllegalArgumentException("Final desconhecido: " + endingId);
    }

    private static NarrativeChoice direct(String id, String label, String target, NarrativeEffect effect) {
        return new NarrativeChoice.Builder(id, label).leadsTo(target).onSuccess(effect).build();
    }

    private static NarrativeChoice direct(
            String id,
            String label,
            String target,
            NarrativeEffect effect,
            String forbiddenFlag
    ) {
        return new NarrativeChoice.Builder(id, label)
                .leadsTo(target)
                .when(new NarrativeCondition(Collections.emptySet(), Collections.singleton(forbiddenFlag)))
                .onSuccess(effect)
                .build();
    }

    private static NarrativeChoice checked(
            String id,
            String label,
            Skill skill,
            Difficulty difficulty,
            String target,
            NarrativeEffect success,
            NarrativeEffect failure
    ) {
        return checked(id, label, skill, difficulty, target, false, success, failure);
    }

    private static NarrativeChoice checked(
            String id,
            String label,
            Skill skill,
            Difficulty difficulty,
            String target,
            String forbiddenFlag,
            NarrativeEffect success,
            NarrativeEffect failure
    ) {
        return checked(id, label, skill, difficulty, target, false, forbiddenFlag, success, failure);
    }

    private static NarrativeChoice checked(
            String id,
            String label,
            Skill skill,
            Difficulty difficulty,
            String target,
            boolean requireTraining,
            NarrativeEffect success,
            NarrativeEffect failure
    ) {
        return checked(id, label, skill, difficulty, target, requireTraining, "", success, failure);
    }

    private static NarrativeChoice checked(
            String id,
            String label,
            Skill skill,
            Difficulty difficulty,
            String target,
            boolean requireTraining,
            String forbiddenFlag,
            NarrativeEffect success,
            NarrativeEffect failure
    ) {
        NarrativeChoice.Builder builder = new NarrativeChoice.Builder(id, label)
                .leadsTo(target)
                .test(skill, difficulty, target)
                .onSuccess(success)
                .onFailure(failure);
        if (requireTraining) builder.requireTraining();
        if (!forbiddenFlag.isEmpty()) {
            builder.when(new NarrativeCondition(Collections.emptySet(), Collections.singleton(forbiddenFlag)));
        }
        return builder.build();
    }

    private static NarrativeEffect effect(String summary, String flag) {
        return new NarrativeEffect.Builder().summary(summary).addFlag(flag).build();
    }

    private static FactionAction allianceAction(
            String id,
            String label,
            String favored,
            String rivalOne,
            String rivalTwo
    ) {
        return new FactionAction.Builder(id, label, "A marcha contra Voss recebeu um estandarte.")
                .exclusiveGroup(ALLIANCE_GROUP_ID)
                .reputation(favored, 45)
                .reputation(rivalOne, -10)
                .reputation(rivalTwo, -10)
                .conflict(CONFLICT_ID, FactionConflictStatus.OPEN_CONFLICT)
                .build();
    }

    private static FactionMissionDefinition factionMission(
            String id,
            String factionId,
            String title,
            String description,
            String outcome,
            String summary,
            String rivalOne,
            String rivalTwo
    ) {
        LinkedHashMap<String, Integer> changes = new LinkedHashMap<>();
        changes.put(factionId, 25);
        changes.put(rivalOne, -10);
        changes.put(rivalTwo, -10);
        return new FactionMissionDefinition(
                id, factionId, MISSION_GROUP_ID, title, description, -60, changes,
                CONFLICT_ID, CONSEQUENCE_ID, outcome, summary
        );
    }

    private static Map<String, String> outcomes(String... values) {
        if (values.length % 2 != 0) throw new IllegalArgumentException("Desfechos precisam de pares.");
        LinkedHashMap<String, String> outcomes = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            outcomes.put(values[index], values[index + 1]);
        }
        return outcomes;
    }
}
