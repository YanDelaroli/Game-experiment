package com.yandelaroli.rpgsolo.core.narrative;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.Skill;
import com.yandelaroli.rpgsolo.core.rules.DiceRoller;
import com.yandelaroli.rpgsolo.core.rules.Difficulty;
import com.yandelaroli.rpgsolo.core.rules.RuleEngine;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;

public final class NarrativeDemoFactory {
    public static final String STORY_ID = "bridge-bell-demo";
    public static final String QUEST_ID = "bridge-crisis";

    public static final String CLOSED_GATE_SCENE_ID = "closed-gate";
    public static final String WITNESS_SCENE_ID = "witness";
    public static final String COUNCIL_SCENE_ID = "council";
    public static final String ACCORD_SCENE_ID = "ending-accord";
    public static final String RULE_SCENE_ID = "ending-rule";
    public static final String SHADOW_SCENE_ID = "ending-shadow";
    public static final String EXILE_SCENE_ID = "ending-exile";

    public static final String INSPECT_CHOICE_ID = "inspect-seal";
    public static final String PERSUADE_CHOICE_ID = "persuade-guard";
    public static final String INTIMIDATE_CHOICE_ID = "intimidate-guard";
    public static final String DECEIVE_CHOICE_ID = "assume-false-name";
    public static final String HEAR_WITNESS_CHOICE_ID = "hear-witness";
    public static final String TRACK_CHOICE_ID = "track-messenger";
    public static final String LEAVE_WITNESS_CHOICE_ID = "leave-witness";
    public static final String PRESENT_PROOF_CHOICE_ID = "present-proof";
    public static final String FORGE_ACCORD_CHOICE_ID = "forge-accord";
    public static final String COMMAND_GATE_CHOICE_ID = "command-gate";
    public static final String KEEP_MASK_CHOICE_ID = "keep-mask";
    public static final String CONFESS_CHOICE_ID = "confess-lie";
    public static final String WITHDRAW_CHOICE_ID = "withdraw";

    public static final String PROOF_FLAG = "proof-found";
    public static final String TRUST_FLAG = "guard-trust";
    public static final String FEAR_FLAG = "guard-fear";
    public static final String FALSE_IDENTITY_FLAG = "false-identity";
    public static final String LIE_EXPOSED_FLAG = "lie-exposed";
    public static final String WARY_FLAG = "guard-wary";

    public static final String EVIDENCE_OUTCOME_ID = "evidence";
    public static final String ACCORD_OUTCOME_ID = "accord";
    public static final String DOMINATION_OUTCOME_ID = "domination";
    public static final String DECEPTION_OUTCOME_ID = "deception";
    public static final String UNRESOLVED_OUTCOME_ID = "unresolved";

    public static final String ACCORD_ENDING_ID = "accord";
    public static final String RULE_ENDING_ID = "iron-rule";
    public static final String SHADOW_ENDING_ID = "shadow-pact";
    public static final String EXILE_ENDING_ID = "exile";

    private NarrativeDemoFactory() {}

    public static NarrativeEngine createEngine(
            CharacterProfile character,
            NarrativeProgress progress,
            DiceRoller diceRoller
    ) {
        return new NarrativeEngine(createStory(), character, new RuleEngine(diceRoller), progress);
    }

    public static NarrativeStory createStory() {
        QuestDefinition quest = new QuestDefinition(
                QUEST_ID,
                "O Sino da Ponte",
                "Descubra por que a ponte foi fechada e decida o destino do posto de vigia.",
                outcomes()
        );

        NarrativeScene gate = new NarrativeScene.Builder(
                CLOSED_GATE_SCENE_ID,
                1,
                "O portão fechado",
                "Vigia Iara",
                "O sino da ponte toca sem vento. Iara bloqueia a passagem enquanto um selo partido brilha entre as pedras."
        )
                .onEnter(new NarrativeEffect.Builder()
                        .summary("A crise da ponte começou.")
                        .addFlag("crisis-started")
                        .updateQuest(QUEST_ID, QuestProgress.active())
                        .build())
                .choice(checkedChoice(
                        INSPECT_CHOICE_ID,
                        "Examinar o selo quebrado",
                        Skill.INVESTIGATION,
                        Difficulty.STANDARD,
                        false,
                        COUNCIL_SCENE_ID,
                        proofEffect("Você reconheceu a falsificação e conquistou o respeito de Iara."),
                        waryEffect("As marcas não revelaram nada; Iara passou a desconfiar de você.")
                ))
                .choice(checkedChoice(
                        PERSUADE_CHOICE_ID,
                        "Pedir entrada e oferecer ajuda",
                        Skill.INFLUENCE,
                        Difficulty.DEMANDING,
                        true,
                        COUNCIL_SCENE_ID,
                        flagEffect(TRUST_FLAG, "Iara aceitou sua palavra e ofereceu confiança."),
                        waryEffect("Seu apelo não convenceu a vigia.")
                ))
                .choice(checkedChoice(
                        INTIMIDATE_CHOICE_ID,
                        "Exigir passagem em nome da urgência",
                        Skill.INTIMIDATION,
                        Difficulty.DEMANDING,
                        true,
                        COUNCIL_SCENE_ID,
                        flagEffect(FEAR_FLAG, "A ameaça abriu o portão, mas Iara não esquecerá o medo."),
                        waryEffect("Iara não cedeu à ameaça e chamou reforços para o conselho.")
                ))
                .choice(checkedChoice(
                        DECEIVE_CHOICE_ID,
                        "Apresentar-se com um nome de autoridade",
                        Skill.DECEPTION,
                        Difficulty.DEMANDING,
                        true,
                        COUNCIL_SCENE_ID,
                        flagEffect(FALSE_IDENTITY_FLAG, "O nome falso foi aceito por enquanto."),
                        flagEffect(LIE_EXPOSED_FLAG, "Iara reconheceu a mentira e registrou sua fraude.")
                ))
                .choice(new NarrativeChoice.Builder(
                        HEAR_WITNESS_CHOICE_ID,
                        "Ouvir a mercadora que espera junto ao portão"
                )
                        .leadsTo(WITNESS_SCENE_ID)
                        .onSuccess(flagEffect("witness-heard", "Você decidiu procurar outra versão dos fatos."))
                        .build())
                .build();

        NarrativeScene witness = new NarrativeScene.Builder(
                WITNESS_SCENE_ID,
                1,
                "A testemunha esquecida",
                "Mercadora Sera",
                "Sera viu um mensageiro trocar o selo verdadeiro antes do amanhecer. Pegadas ainda seguem para o barranco."
        )
                .choice(checkedChoice(
                        TRACK_CHOICE_ID,
                        "Seguir as pegadas do mensageiro",
                        Skill.SURVIVAL,
                        Difficulty.STANDARD,
                        false,
                        COUNCIL_SCENE_ID,
                        proofEffect("As pegadas levaram ao molde usado para falsificar o selo."),
                        waryEffect("A trilha se perdeu e o conselho começou sem provas.")
                ))
                .choice(new NarrativeChoice.Builder(
                        LEAVE_WITNESS_CHOICE_ID,
                        "Agradecer e seguir ao conselho sem investigar"
                )
                        .leadsTo(COUNCIL_SCENE_ID)
                        .onSuccess(waryEffect("Você chegou ao conselho apenas com o relato de Sera."))
                        .build())
                .build();

        NarrativeScene council = new NarrativeScene.Builder(
                COUNCIL_SCENE_ID,
                2,
                "O conselho da ponte",
                "Vigia Iara",
                "Iara reúne os guardas. Sem uma vantagem clara, toda proposta será recebida com cautela."
        )
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(LIE_EXPOSED_FLAG),
                        "Iara interrompe a reunião e repete sua mentira diante dos guardas. Qualquer saída agora terá um preço."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(PROOF_FLAG),
                        "Iara coloca o molde falsificado sobre a mesa. Os guardas aguardam sua decisão sobre os conspiradores."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(FALSE_IDENTITY_FLAG),
                        "Iara usa o nome falso que você forneceu e oferece a palavra à suposta autoridade."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(FEAR_FLAG),
                        "Iara mantém distância e os guardas evitam seu olhar. O medo já mudou o equilíbrio do conselho."
                ))
                .variant(new NarrativeTextVariant(
                        NarrativeCondition.requires(TRUST_FLAG),
                        "Iara pede silêncio aos guardas e declara que sua palavra merece ser ouvida."
                ))
                .choice(new NarrativeChoice.Builder(
                        PRESENT_PROOF_CHOICE_ID,
                        "Apresentar o molde e revelar a conspiração"
                )
                        .leadsTo(ACCORD_SCENE_ID)
                        .when(NarrativeCondition.requires(PROOF_FLAG))
                        .onSuccess(resolveEffect(
                                EVIDENCE_OUTCOME_ID,
                                "As provas encerraram a crise sem violência.",
                                "bridge-saved"
                        ))
                        .build())
                .choice(new NarrativeChoice.Builder(
                        FORGE_ACCORD_CHOICE_ID,
                        "Usar a confiança de Iara para propor um acordo"
                )
                        .leadsTo(ACCORD_SCENE_ID)
                        .test(Skill.INFLUENCE, Difficulty.DEMANDING, EXILE_SCENE_ID)
                        .requireTraining()
                        .when(NarrativeCondition.requires(TRUST_FLAG))
                        .onSuccess(resolveEffect(
                                ACCORD_OUTCOME_ID,
                                "Sua proposta uniu vigias e mercadores.",
                                "bridge-saved"
                        ))
                        .onFailure(failedEffect("O conselho recusou o acordo e expulsou você do posto."))
                        .build())
                .choice(new NarrativeChoice.Builder(
                        COMMAND_GATE_CHOICE_ID,
                        "Transformar o medo em obediência"
                )
                        .leadsTo(RULE_SCENE_ID)
                        .test(Skill.INTIMIDATION, Difficulty.STANDARD, EXILE_SCENE_ID)
                        .requireTraining()
                        .when(NarrativeCondition.requires(FEAR_FLAG))
                        .onSuccess(resolveEffect(
                                DOMINATION_OUTCOME_ID,
                                "O posto obedeceu, mas passou a temer seu retorno.",
                                "bridge-subjugated"
                        ))
                        .onFailure(failedEffect("Os guardas reagiram juntos e forçaram sua retirada."))
                        .build())
                .choice(new NarrativeChoice.Builder(
                        KEEP_MASK_CHOICE_ID,
                        "Manter o disfarce e tomar o controle em segredo"
                )
                        .leadsTo(SHADOW_SCENE_ID)
                        .test(Skill.DECEPTION, Difficulty.EXTREME, EXILE_SCENE_ID)
                        .requireTraining()
                        .when(NarrativeCondition.requires(FALSE_IDENTITY_FLAG))
                        .onSuccess(resolveEffect(
                                DECEPTION_OUTCOME_ID,
                                "A identidade falsa transformou o posto em uma dívida secreta.",
                                "bridge-compromised"
                        ))
                        .onFailure(failedEffect("O disfarce desmoronou diante de todo o conselho."))
                        .build())
                .choice(new NarrativeChoice.Builder(
                        CONFESS_CHOICE_ID,
                        "Confessar a mentira e aceitar o julgamento"
                )
                        .leadsTo(EXILE_SCENE_ID)
                        .when(NarrativeCondition.requires(LIE_EXPOSED_FLAG))
                        .onSuccess(failedEffect("A confissão evitou violência, mas não o exílio."))
                        .build())
                .choice(new NarrativeChoice.Builder(
                        WITHDRAW_CHOICE_ID,
                        "Retirar-se antes que a crise piore"
                )
                        .leadsTo(EXILE_SCENE_ID)
                        .onSuccess(failedEffect("A crise permaneceu sem solução depois de sua retirada."))
                        .build())
                .build();

        NarrativeScene accord = endingScene(
                ACCORD_SCENE_ID,
                ACCORD_ENDING_ID,
                "A ponte reaberta",
                "Iara baixa a lança. O sino finalmente silencia enquanto vigias e viajantes reabrem a passagem."
        );
        NarrativeScene rule = endingScene(
                RULE_SCENE_ID,
                RULE_ENDING_ID,
                "Ordem de ferro",
                "O portão abre ao seu comando. A rota funciona, mas toda conversa cessa quando seu nome é mencionado."
        );
        NarrativeScene shadow = endingScene(
                SHADOW_SCENE_ID,
                SHADOW_ENDING_ID,
                "Um pacto nas sombras",
                "A ponte reabre sob documentos falsos. Ninguém conhece seu papel, mas a mentira agora exige novos favores."
        );
        NarrativeScene exile = endingScene(
                EXILE_SCENE_ID,
                EXILE_ENDING_ID,
                "Estrada sem retorno",
                "Os portões permanecem fechados atrás de você. A crise continua e Iara ordena que seu nome seja vigiado."
        );

        return new NarrativeStory(
                STORY_ID,
                "Prova narrativa: O Sino da Ponte",
                CLOSED_GATE_SCENE_ID,
                Arrays.asList(gate, witness, council, accord, rule, shadow, exile),
                Arrays.asList(
                        new NarrativeEnding(
                                ACCORD_ENDING_ID,
                                "A ponte reaberta",
                                "A crise terminou por provas ou cooperação."
                        ),
                        new NarrativeEnding(
                                RULE_ENDING_ID,
                                "Ordem de ferro",
                                "A ponte foi controlada pela intimidação."
                        ),
                        new NarrativeEnding(
                                SHADOW_ENDING_ID,
                                "Um pacto nas sombras",
                                "A mentira resolveu a crise e criou uma dívida futura."
                        ),
                        new NarrativeEnding(
                                EXILE_ENDING_ID,
                                "Estrada sem retorno",
                                "A missão fracassou e o posto expulsou o personagem."
                        )
                ),
                Collections.singletonList(quest)
        );
    }

    private static NarrativeChoice checkedChoice(
            String id,
            String label,
            Skill skill,
            Difficulty difficulty,
            boolean requireTraining,
            String target,
            NarrativeEffect success,
            NarrativeEffect failure
    ) {
        NarrativeChoice.Builder builder = new NarrativeChoice.Builder(id, label)
                .leadsTo(target)
                .test(skill, difficulty, target)
                .onSuccess(success)
                .onFailure(failure);
        if (requireTraining) builder.requireTraining();
        return builder.build();
    }

    private static NarrativeScene endingScene(String sceneId, String endingId, String title, String text) {
        return new NarrativeScene.Builder(sceneId, 2, "O conselho da ponte", title, text)
                .ending(endingId)
                .build();
    }

    private static NarrativeEffect proofEffect(String summary) {
        return new NarrativeEffect.Builder()
                .summary(summary)
                .addFlag(PROOF_FLAG)
                .addFlag(TRUST_FLAG)
                .build();
    }

    private static NarrativeEffect waryEffect(String summary) {
        return flagEffect(WARY_FLAG, summary);
    }

    private static NarrativeEffect flagEffect(String flag, String summary) {
        return new NarrativeEffect.Builder().summary(summary).addFlag(flag).build();
    }

    private static NarrativeEffect resolveEffect(String outcomeId, String summary, String flag) {
        return new NarrativeEffect.Builder()
                .summary(summary)
                .addFlag(flag)
                .updateQuest(QUEST_ID, QuestProgress.completed(outcomeId))
                .build();
    }

    private static NarrativeEffect failedEffect(String summary) {
        return new NarrativeEffect.Builder()
                .summary(summary)
                .addFlag("bridge-unresolved")
                .updateQuest(QUEST_ID, QuestProgress.failed(UNRESOLVED_OUTCOME_ID))
                .build();
    }

    private static LinkedHashMap<String, String> outcomes() {
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        values.put(EVIDENCE_OUTCOME_ID, "Conspiração provada sem violência");
        values.put(ACCORD_OUTCOME_ID, "Acordo firmado com a vigia");
        values.put(DOMINATION_OUTCOME_ID, "Posto submetido pelo medo");
        values.put(DECEPTION_OUTCOME_ID, "Controle obtido sob identidade falsa");
        values.put(UNRESOLVED_OUTCOME_ID, "Crise deixada sem solução");
        return values;
    }
}
