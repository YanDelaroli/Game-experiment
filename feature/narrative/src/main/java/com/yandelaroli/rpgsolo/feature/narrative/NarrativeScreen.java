package com.yandelaroli.rpgsolo.feature.narrative;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeChoice;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeDemoFactory;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEnding;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEngine;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeResult;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeScene;
import com.yandelaroli.rpgsolo.core.narrative.QuestDefinition;
import com.yandelaroli.rpgsolo.core.rules.RandomDiceRoller;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;
import java.util.Objects;

public final class NarrativeScreen {
    public interface Listener {
        void onProgressChanged(NarrativeProgress progress);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final NarrativeEngine engine;
    private final boolean savedProgressStarted;
    private TextView actText;
    private TextView speakerText;
    private TextView dialogueText;
    private TextView feedbackText;
    private TextView questText;
    private TextView consequencesText;
    private LinearLayout choicesContainer;
    private LinearLayout endingCard;
    private TextView endingTitle;
    private TextView endingDescription;

    private NarrativeScreen(
            Context context,
            CharacterProfile character,
            NarrativeProgress savedProgress,
            Listener listener
    ) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.savedProgressStarted = Objects.requireNonNull(savedProgress).isStarted();
        this.engine = NarrativeDemoFactory.createEngine(
                Objects.requireNonNull(character),
                savedProgress,
                new RandomDiceRoller()
        );
    }

    public static View create(
            Context context,
            CharacterProfile character,
            NarrativeProgress savedProgress,
            Listener listener
    ) {
        return new NarrativeScreen(context, character, savedProgress, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 24));

        root.addView(UiKit.title(context, "Ensaio narrativo"));
        root.addView(UiKit.subtitle(
                context,
                "Motor genérico • cenário de teste, não a campanha definitiva"
        ));

        addDialogueCard(root);
        addFeedbackCard(root);
        addChoicesCard(root);
        addQuestCard(root);
        addConsequencesCard(root);
        addEndingCard(root);
        addNavigation(root);

        scroll.addView(root);
        refresh();
        if (!savedProgressStarted) {
            listener.onProgressChanged(engine.getProgress());
        }
        return scroll;
    }

    private void addDialogueCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        actText = UiKit.sectionTitle(context, "");
        card.addView(actText);
        speakerText = UiKit.label(context, "");
        speakerText.setTextColor(UiKit.primaryColor(context));
        card.addView(speakerText);
        dialogueText = UiKit.body(context, "");
        card.addView(dialogueText);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Último resultado"));
        feedbackText = UiKit.body(context, "Escolha uma resposta. Testes usam as regras de d20 do módulo 2.");
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addChoicesCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Suas opções"));
        card.addView(UiKit.muted(
                context,
                "★ Opções especiais só aparecem quando a habilidade indicada está treinada."
        ));
        choicesContainer = new LinearLayout(context);
        choicesContainer.setOrientation(LinearLayout.VERTICAL);
        choicesContainer.setLayoutParams(UiKit.matchWrap());
        card.addView(choicesContainer);
        root.addView(card);
    }

    private void addQuestCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Missão"));
        questText = UiKit.body(context, "");
        card.addView(questText);
        root.addView(card);
    }

    private void addConsequencesCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Decisões desta história"));
        consequencesText = UiKit.body(context, "");
        card.addView(consequencesText);
        root.addView(card);
    }

    private void addEndingCard(LinearLayout root) {
        endingCard = UiKit.card(context);
        endingTitle = UiKit.sectionTitle(context, "");
        endingDescription = UiKit.body(context, "");
        endingCard.addView(endingTitle);
        endingCard.addView(endingDescription);
        root.addView(endingCard);
    }

    private void addNavigation(LinearLayout root) {
        Button restart = UiKit.dangerButton(context, "Reiniciar apenas o ensaio narrativo");
        restart.setOnClickListener(view -> {
            NarrativeProgress restarted = engine.restart();
            feedbackText.setText("O ensaio foi reiniciado; personagem e exploração não foram alterados.");
            feedbackText.setTextColor(UiKit.textColor(context));
            listener.onProgressChanged(restarted);
            refresh();
        });
        root.addView(restart);

        Button game = UiKit.primaryButton(context, "Voltar ao acampamento");
        game.setOnClickListener(view -> listener.onBackToGame());
        root.addView(game);

        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);
    }

    private void choose(String choiceId) {
        NarrativeResult result = engine.choose(choiceId);
        String details = result.getConsequenceSummary().isEmpty()
                ? result.getMessage()
                : result.getMessage() + "\n" + result.getConsequenceSummary();
        feedbackText.setText(details);
        feedbackText.setTextColor(
                !result.isAccepted() || result.getActionCheck().isPresent() && !result.isSuccessfulPath()
                        ? UiKit.dangerColor(context)
                        : UiKit.successColor(context)
        );
        if (result.isAccepted()) listener.onProgressChanged(result.getProgress());
        refresh();
    }

    private void refresh() {
        NarrativeScene scene = engine.getCurrentScene();
        actText.setText("Ato " + scene.getActNumber() + " • " + scene.getActTitle());
        speakerText.setText(scene.getSpeaker());
        dialogueText.setText(engine.getCurrentText());
        refreshChoices();
        refreshQuest();
        refreshConsequences();
        refreshEnding();
    }

    private void refreshChoices() {
        choicesContainer.removeAllViews();
        List<NarrativeChoice> choices = engine.getAvailableChoices();
        if (choices.isEmpty()) {
            choicesContainer.addView(UiKit.muted(
                    context,
                    engine.getProgress().isComplete()
                            ? "Este caminho terminou. Reinicie o ensaio para testar outras soluções."
                            : "Nenhuma opção está disponível para este estado."
            ));
            return;
        }
        for (NarrativeChoice choice : choices) {
            Button button = UiKit.secondaryButton(context, choiceLabel(choice));
            button.setOnClickListener(view -> choose(choice.getId()));
            choicesContainer.addView(button);
        }
    }

    private String choiceLabel(NarrativeChoice choice) {
        if (!choice.requiresCheck()) return choice.getLabel();
        String prefix = choice.isTrainingRequired() ? "★ " : "";
        return prefix + "[" + choice.getSkill().orElseThrow().getDisplayName()
                + " • alvo " + choice.getDifficulty().orElseThrow().getTargetNumber() + "]\n"
                + choice.getLabel();
    }

    private void refreshQuest() {
        QuestDefinition definition = engine.getStory().requireQuest(NarrativeDemoFactory.QUEST_ID);
        QuestProgress progress = engine.getProgress().getQuestProgress(definition.getId());
        String outcome = progress.getOutcomeId().isEmpty()
                ? ""
                : "\nDesfecho: " + definition.findOutcomeLabel(progress.getOutcomeId()).orElse(progress.getOutcomeId());
        questText.setText(
                definition.getTitle() + " • " + progress.getStatus().getDisplayName()
                        + "\n" + definition.getDescription() + outcome
        );
        questText.setTextColor(progress.getStatus() == com.yandelaroli.rpgsolo.core.model.QuestStatus.FAILED
                ? UiKit.dangerColor(context)
                : UiKit.textColor(context));
    }

    private void refreshConsequences() {
        StringBuilder text = new StringBuilder();
        List<String> decisions = engine.getProgress().getDecisionIds();
        if (decisions.isEmpty()) {
            text.append("Nenhuma decisão registrada.");
        } else {
            for (int index = 0; index < decisions.size(); index++) {
                String id = decisions.get(index);
                String label = engine.getStory().findChoice(id).map(NarrativeChoice::getLabel).orElse(id);
                if (text.length() > 0) text.append('\n');
                text.append(index + 1).append(". ").append(label);
            }
        }
        text.append("\n\nMarcas condicionais: ").append(engine.getProgress().getFlags().size());
        consequencesText.setText(text.toString());
    }

    private void refreshEnding() {
        if (!engine.getProgress().isComplete()) {
            endingCard.setVisibility(View.GONE);
            return;
        }
        NarrativeEnding ending = engine.getStory().requireEnding(engine.getProgress().getEndingId());
        endingTitle.setText("Final • " + ending.getTitle());
        endingDescription.setText(ending.getDescription());
        endingCard.setVisibility(View.VISIBLE);
    }
}
