package com.yandelaroli.rpgsolo.core.npc;

import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NpcDemoFactory {
    public static final String BRANN_ID = "brann-varo";
    public static final String MAELIS_ID = "maelis-venn";
    public static final String VESPER_ID = "vesper-tal";
    public static final String IARA_ID = "watcher-iara";

    public static final String BRANN_OBJECTIVE_ID = "protect-refugees";
    public static final String MAELIS_OBJECTIVE_ID = "preserve-atlas";
    public static final String VESPER_OBJECTIVE_ID = "recover-ledger";
    public static final String IARA_OBJECTIVE_ID = "secure-bridge";

    public static final String BRANN_HELP_ID = "brann-defend-refugees";
    public static final String BRANN_LEAVE_ID = "brann-sell-refugee-route";
    public static final String MAELIS_HELP_ID = "maelis-share-safe-map";
    public static final String MAELIS_LEAVE_ID = "maelis-burn-atlas";
    public static final String VESPER_HELP_ID = "vesper-recover-ledger";
    public static final String VESPER_BETRAY_ID = "vesper-hand-to-hunters";
    public static final String IARA_APPROVE_ID = "iara-show-proof";
    public static final String IARA_DISAPPROVE_ID = "iara-offer-bribe";

    private NpcDemoFactory() {}

    public static NpcRelationshipEngine createEngine(NpcRosterProgress progress) {
        return new NpcRelationshipEngine(createDefinitions(), progress);
    }

    public static List<NpcDefinition> createDefinitions() {
        return Arrays.asList(brann(), maelis(), vesper(), iara());
    }

    public static List<NpcInteraction> interactionsFor(String npcId) {
        List<NpcInteraction> interactions = interactions().get(npcId);
        return interactions == null ? Collections.emptyList() : Collections.unmodifiableList(interactions);
    }

    public static NpcInteraction requireInteraction(String npcId, String interactionId) {
        return interactionsFor(npcId).stream()
                .filter(interaction -> interaction.getId().equals(interactionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Interação de prova desconhecida."));
    }

    private static NpcDefinition brann() {
        return new NpcDefinition(
                BRANN_ID,
                "Brann Varo",
                NpcRole.COMPANION,
                "Sentinela sem estandarte",
                "Brann abandonou uma ordem militar quando seus comandantes usaram aldeões como escudos. Desde então protege caravanas sem jurar lealdade a novos senhores.",
                "Honrado e compassivo; respeita coragem, dever e promessas cumpridas.",
                EnumSet.of(PersonalityTrait.HONORABLE, PersonalityTrait.COMPASSIONATE, PersonalityTrait.DUTIFUL),
                Collections.singletonList(new NpcObjectiveDefinition(
                        BRANN_OBJECTIVE_ID,
                        "Proteger os refugiados",
                        "Conduzir as famílias cercadas até um abrigo seguro."
                )),
                EnumSet.of(BehaviorTag.MERCY, BehaviorTag.LOYALTY, BehaviorTag.COURAGE, BehaviorTag.DUTY),
                EnumSet.of(BehaviorTag.BETRAYAL, BehaviorTag.GREED, BehaviorTag.DECEPTION, BehaviorTag.CRUELTY)
        );
    }

    private static NpcDefinition maelis() {
        return new NpcDefinition(
                MAELIS_ID,
                "Maelis Venn",
                NpcRole.COMPANION,
                "Cartógrafa exilada",
                "Maelis foi expulsa do Colégio dos Meridianos por publicar rotas que a elite mantinha em segredo. Carrega o último atlas sem censura da fronteira.",
                "Curiosa e independente; valoriza verdade, liberdade e conhecimento compartilhado.",
                EnumSet.of(PersonalityTrait.CURIOUS, PersonalityTrait.INDEPENDENT, PersonalityTrait.COMPASSIONATE),
                Collections.singletonList(new NpcObjectiveDefinition(
                        MAELIS_OBJECTIVE_ID,
                        "Preservar o atlas livre",
                        "Copiar e distribuir as rotas antes que o Colégio destrua o original."
                )),
                EnumSet.of(BehaviorTag.TRUTH, BehaviorTag.FREEDOM, BehaviorTag.COURAGE),
                EnumSet.of(BehaviorTag.AUTHORITY, BehaviorTag.CRUELTY, BehaviorTag.GREED)
        );
    }

    private static NpcDefinition vesper() {
        return new NpcDefinition(
                VESPER_ID,
                "Vesper Tal",
                NpcRole.COMPANION,
                "Batedora das cinzas",
                "Vesper sobreviveu a três patrões que venderam seus próprios agentes. Guarda nomes e dívidas em um livro roubado que desapareceu nas ruínas.",
                "Pragmática e desconfiada; aceita riscos, mas reage com violência a controle e traição.",
                EnumSet.of(PersonalityTrait.PRAGMATIC, PersonalityTrait.SUSPICIOUS, PersonalityTrait.INDEPENDENT),
                Collections.singletonList(new NpcObjectiveDefinition(
                        VESPER_OBJECTIVE_ID,
                        "Recuperar o livro de dívidas",
                        "Encontrar o registro que pode libertá-la dos antigos caçadores."
                )),
                EnumSet.of(BehaviorTag.PRAGMATISM, BehaviorTag.COURAGE, BehaviorTag.LOYALTY),
                EnumSet.of(
                        BehaviorTag.BETRAYAL,
                        BehaviorTag.CRUELTY,
                        BehaviorTag.AUTHORITY,
                        BehaviorTag.DECEPTION,
                        BehaviorTag.GREED
                )
        );
    }

    private static NpcDefinition iara() {
        return new NpcDefinition(
                IARA_ID,
                "Vigia Iara",
                NpcRole.NPC,
                "Comandante da Travessia",
                "Iara herdou um posto dividido entre mercadores, guardas e viajantes. Ela não acompanha aventureiros, mas suas decisões abrem ou fecham rotas.",
                "Disciplinada e desconfiada; aprova provas e dever, rejeita suborno e mentira.",
                EnumSet.of(PersonalityTrait.DUTIFUL, PersonalityTrait.SUSPICIOUS, PersonalityTrait.HONORABLE),
                Collections.singletonList(new NpcObjectiveDefinition(
                        IARA_OBJECTIVE_ID,
                        "Manter a ponte segura",
                        "Impedir outra falsificação sem transformar o posto em tirania."
                )),
                EnumSet.of(BehaviorTag.TRUTH, BehaviorTag.DUTY),
                EnumSet.of(BehaviorTag.GREED, BehaviorTag.DECEPTION, BehaviorTag.BETRAYAL)
        );
    }

    private static Map<String, List<NpcInteraction>> interactions() {
        LinkedHashMap<String, List<NpcInteraction>> values = new LinkedHashMap<>();
        values.put(BRANN_ID, Arrays.asList(
                new NpcInteraction.Builder(
                        BRANN_HELP_ID,
                        "Defender os refugiados mesmo sob risco",
                        "O jogador manteve a passagem aberta até a última família atravessar."
                )
                        .behavior(BehaviorTag.MERCY)
                        .behavior(BehaviorTag.LOYALTY)
                        .behavior(BehaviorTag.COURAGE)
                        .affectsObjective(BRANN_OBJECTIVE_ID, NpcObjectiveStatus.FULFILLED)
                        .build(),
                new NpcInteraction.Builder(
                        BRANN_LEAVE_ID,
                        "Vender a rota dos refugiados",
                        "O jogador entregou a rota secreta em troca de moedas."
                )
                        .behavior(BehaviorTag.BETRAYAL)
                        .behavior(BehaviorTag.GREED)
                        .behavior(BehaviorTag.DECEPTION)
                        .affectsObjective(BRANN_OBJECTIVE_ID, NpcObjectiveStatus.FAILED)
                        .build()
        ));
        values.put(MAELIS_ID, Arrays.asList(
                new NpcInteraction.Builder(
                        MAELIS_HELP_ID,
                        "Copiar e compartilhar o mapa seguro",
                        "As rotas foram copiadas e entregues gratuitamente aos viajantes."
                )
                        .behavior(BehaviorTag.TRUTH)
                        .behavior(BehaviorTag.FREEDOM)
                        .behavior(BehaviorTag.COURAGE)
                        .affectsObjective(MAELIS_OBJECTIVE_ID, NpcObjectiveStatus.FULFILLED)
                        .build(),
                new NpcInteraction.Builder(
                        MAELIS_LEAVE_ID,
                        "Queimar o atlas por recompensa",
                        "O atlas foi destruído para satisfazer os censores do Colégio."
                )
                        .behavior(BehaviorTag.AUTHORITY)
                        .behavior(BehaviorTag.CRUELTY)
                        .behavior(BehaviorTag.GREED)
                        .affectsObjective(MAELIS_OBJECTIVE_ID, NpcObjectiveStatus.FAILED)
                        .build()
        ));
        values.put(VESPER_ID, Arrays.asList(
                new NpcInteraction.Builder(
                        VESPER_HELP_ID,
                        "Invadir as ruínas e recuperar o livro",
                        "O jogador arriscou-se ao lado de Vesper e recuperou o registro."
                )
                        .behavior(BehaviorTag.PRAGMATISM)
                        .behavior(BehaviorTag.COURAGE)
                        .behavior(BehaviorTag.LOYALTY)
                        .affectsObjective(VESPER_OBJECTIVE_ID, NpcObjectiveStatus.FULFILLED)
                        .build(),
                new NpcInteraction.Builder(
                        VESPER_BETRAY_ID,
                        "Entregar Vesper aos antigos caçadores",
                        "O jogador vendeu Vesper; ela escapou e entregou os segredos do grupo aos inimigos."
                )
                        .behavior(BehaviorTag.BETRAYAL)
                        .behavior(BehaviorTag.CRUELTY)
                        .behavior(BehaviorTag.AUTHORITY)
                        .behavior(BehaviorTag.DECEPTION)
                        .behavior(BehaviorTag.GREED)
                        .affectsObjective(VESPER_OBJECTIVE_ID, NpcObjectiveStatus.FAILED)
                        .build()
        ));
        values.put(IARA_ID, Arrays.asList(
                new NpcInteraction.Builder(
                        IARA_APPROVE_ID,
                        "Apresentar provas e reforçar a guarda",
                        "Iara recebeu provas verificáveis e reorganizou a segurança da ponte."
                )
                        .behavior(BehaviorTag.TRUTH)
                        .behavior(BehaviorTag.DUTY)
                        .affectsObjective(IARA_OBJECTIVE_ID, NpcObjectiveStatus.FULFILLED)
                        .build(),
                new NpcInteraction.Builder(
                        IARA_DISAPPROVE_ID,
                        "Oferecer suborno e esconder a origem",
                        "O jogador tentou comprar o silêncio da comandante com uma história falsa."
                )
                        .behavior(BehaviorTag.GREED)
                        .behavior(BehaviorTag.DECEPTION)
                        .build()
        ));
        return values;
    }
}
