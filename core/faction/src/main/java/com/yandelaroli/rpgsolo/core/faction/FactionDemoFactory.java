package com.yandelaroli.rpgsolo.core.faction;

import com.yandelaroli.rpgsolo.core.model.FactionConflictStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

public final class FactionDemoFactory {
    public static final String CONCORD_ID = "lantern-concord";
    public static final String LEAGUE_ID = "free-route-league";
    public static final String CIRCLE_ID = "ash-circle";
    public static final String CONFLICT_ID = "frontier-charter";
    public static final String CONSEQUENCE_ID = "frontier-government";
    public static final String ENDORSEMENT_GROUP_ID = "frontier-endorsement";
    public static final String MISSION_GROUP_ID = "frontier-allegiance";
    public static final String SUPPORT_CONCORD_ID = "endorse-lantern-concord";
    public static final String SUPPORT_LEAGUE_ID = "endorse-free-route-league";
    public static final String SUPPORT_CIRCLE_ID = "endorse-ash-circle";
    public static final String CONCORD_MISSION_ID = "mission-guarded-charter";
    public static final String LEAGUE_MISSION_ID = "mission-open-charter";
    public static final String CIRCLE_MISSION_ID = "mission-shadow-compact";

    private FactionDemoFactory() {}

    public static FactionEngine createEngine(FactionProgress progress) {
        return new FactionEngine(
                createFactions(),
                createConflicts(),
                createMissions(),
                createActions(),
                progress
        );
    }

    public static List<FactionDefinition> createFactions() {
        return Arrays.asList(
                new FactionDefinition(
                        CONCORD_ID,
                        "Concordato da Lanterna",
                        "Guardiões das travessias",
                        "Uma ordem civil que administra faróis, pontes e patrulhas em troca de tributos fixos.",
                        "Segurança nasce de regras públicas, autoridade responsável e dever compartilhado.",
                        "Unificar as rotas da fronteira sob uma carta de proteção e cobrança."
                ),
                new FactionDefinition(
                        LEAGUE_ID,
                        "Liga das Rotas Livres",
                        "Cartógrafos sem coroa",
                        "Guias, mensageiros e comunidades que compartilham mapas antes controlados pelas elites.",
                        "Conhecimento e circulação devem permanecer livres de monopólios políticos.",
                        "Entregar a administração das rotas a conselhos locais ligados por acordos abertos."
                ),
                new FactionDefinition(
                        CIRCLE_ID,
                        "Círculo das Cinzas",
                        "Mediadores do submundo",
                        "Uma rede de informantes e cobradores que encerra disputas usando segredos, favores e dívidas.",
                        "A estabilidade real depende de compromissos discretos e poder de barganha.",
                        "Substituir guerras abertas por um pacto de obrigações controlado pela rede."
                )
        );
    }

    public static List<FactionConflictDefinition> createConflicts() {
        return Arrays.asList(new FactionConflictDefinition(
                CONFLICT_ID,
                "A Carta da Fronteira",
                "Três projetos incompatíveis disputam quem controlará estradas, pontes e impostos.",
                new LinkedHashSet<>(Arrays.asList(CONCORD_ID, LEAGUE_ID, CIRCLE_ID)),
                FactionConflictStatus.TENSION
        ));
    }

    public static List<FactionAction> createActions() {
        return Arrays.asList(
                endorsement(
                        SUPPORT_CONCORD_ID,
                        "Reconhecer a autoridade do Concordato",
                        "O jogador apoiou patrulhas e uma carta central de proteção.",
                        CONCORD_ID,
                        LEAGUE_ID,
                        CIRCLE_ID
                ),
                endorsement(
                        SUPPORT_LEAGUE_ID,
                        "Defender as rotas livres",
                        "O jogador publicou mapas e apoiou conselhos independentes.",
                        LEAGUE_ID,
                        CONCORD_ID,
                        CIRCLE_ID
                ),
                endorsement(
                        SUPPORT_CIRCLE_ID,
                        "Negociar com o Círculo",
                        "O jogador entregou poder de mediação à rede de favores e dívidas.",
                        CIRCLE_ID,
                        CONCORD_ID,
                        LEAGUE_ID
                )
        );
    }

    public static List<FactionMissionDefinition> createMissions() {
        return Arrays.asList(
                mission(
                        CONCORD_MISSION_ID,
                        CONCORD_ID,
                        "A Carta Protegida",
                        "Instalar postos públicos, impedir extorsões e ratificar tributos transparentes.",
                        "guarded-charter",
                        "O Concordato governa as travessias: as rotas ficaram seguras, mas cada passagem agora paga tributo.",
                        LEAGUE_ID,
                        CIRCLE_ID
                ),
                mission(
                        LEAGUE_MISSION_ID,
                        LEAGUE_ID,
                        "Mapas para Todos",
                        "Distribuir o atlas, formar conselhos locais e quebrar o monopólio das rotas.",
                        "open-charter",
                        "A Liga abriu mapas e conselhos: o comércio ficou livre, mas cada comunidade precisa defender sua parte da estrada.",
                        CONCORD_ID,
                        CIRCLE_ID
                ),
                mission(
                        CIRCLE_MISSION_ID,
                        CIRCLE_ID,
                        "O Pacto das Cinzas",
                        "Recuperar registros de dívida e forçar os rivais a aceitar uma mediação secreta.",
                        "shadow-compact",
                        "O Círculo encerrou a disputa sem batalha: a paz chegou, porém acesso e proteção agora dependem de favores ocultos.",
                        CONCORD_ID,
                        LEAGUE_ID
                )
        );
    }

    private static FactionAction endorsement(
            String id,
            String label,
            String summary,
            String supportedFactionId,
            String rivalOneId,
            String rivalTwoId
    ) {
        return new FactionAction.Builder(id, label, summary)
                .exclusiveGroup(ENDORSEMENT_GROUP_ID)
                .reputation(supportedFactionId, 30)
                .reputation(rivalOneId, -15)
                .reputation(rivalTwoId, -15)
                .conflict(CONFLICT_ID, FactionConflictStatus.OPEN_CONFLICT)
                .build();
    }

    private static FactionMissionDefinition mission(
            String id,
            String factionId,
            String title,
            String description,
            String outcomeId,
            String outcomeSummary,
            String rivalOneId,
            String rivalTwoId
    ) {
        Map<String, Integer> changes = new LinkedHashMap<>();
        changes.put(factionId, 40);
        changes.put(rivalOneId, -20);
        changes.put(rivalTwoId, -20);
        return new FactionMissionDefinition(
                id,
                factionId,
                MISSION_GROUP_ID,
                title,
                description,
                30,
                changes,
                CONFLICT_ID,
                CONSEQUENCE_ID,
                outcomeId,
                outcomeSummary
        );
    }
}
