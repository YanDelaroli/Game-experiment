package com.yandelaroli.rpgsolo.feature.campaign;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.campaign.CampaignCodex;
import com.yandelaroli.rpgsolo.core.campaign.CampaignEngine;
import com.yandelaroli.rpgsolo.core.campaign.CampaignRegion;
import com.yandelaroli.rpgsolo.core.campaign.CampaignResult;
import com.yandelaroli.rpgsolo.core.campaign.OriginalCampaignFactory;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.SoundCue;
import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.QuestStatus;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeChoice;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeEnding;
import com.yandelaroli.rpgsolo.core.narrative.NarrativeScene;
import com.yandelaroli.rpgsolo.core.narrative.QuestDefinition;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.rules.RandomDiceRoller;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;
import java.util.Objects;

public final class CampaignScreen {
    public interface Listener {
        void onSaveChanged(SaveGame saveGame);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final CampaignEngine engine;
    private TextView actText;
    private TextView speakerText;
    private TextView storyText;
    private TextView feedbackText;
    private TextView questsText;
    private TextView consequencesText;
    private LinearLayout choicesContainer;
    private LinearLayout endingCard;
    private TextView endingTitle;
    private TextView endingDescription;

    private CampaignScreen(Context context, SaveGame saveGame, Listener listener) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = new CampaignEngine(
                Objects.requireNonNull(saveGame),
                new RandomDiceRoller()
        );
    }

    public static View create(Context context, SaveGame saveGame, Listener listener) {
        return new CampaignScreen(context, saveGame, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(
                UiKit.dp(context, 12), UiKit.dp(context, 12),
                UiKit.dp(context, 12), UiKit.dp(context, 24)
        );

        root.addView(UiKit.title(context, OriginalCampaignFactory.TITLE));
        root.addView(UiKit.subtitle(context, "Campanha principal • quatro atos • cinco finais"));
        addCampaignArt(root);
        addWorldCard(root);
        addLegacyCard(root);
        addCompanionPortraits(root);
        addStoryCard(root);
        addFeedbackCard(root);
        addChoicesCard(root);
        addQuestCard(root);
        addConsequencesCard(root);
        addEndingCard(root);
        addNavigation(root);

        scroll.addView(root);
        refresh();
        listener.onSaveChanged(engine.getSaveGame());
        return scroll;
    }

    private void addCampaignArt(LinearLayout root) {
        ImageView image = new ImageView(context);
        image.setImageResource(FantasyArt.campaignHeaderResource());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setContentDescription(
                "Farol de Âmbar diante da Fronteira e do Véu fraturado"
        );
        image.setBackground(UiKit.tintedBackground(
                context, UiKit.surfaceColor(context), UiKit.primaryDarkColor(context), 14
        ));
        image.setClipToOutline(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 180)
        );
        params.setMargins(0, 0, 0, UiKit.dp(context, 8));
        image.setLayoutParams(params);
        root.addView(image);
    }

    private void addWorldCard(LinearLayout root) {
        CampaignCodex codex = engine.getCodex();
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, codex.getWorldName()));
        card.addView(UiKit.body(
                context,
                codex.getPremise() + "\n\nConflito: " + codex.getCentralConflict()
                        + "\n\nAntagonista: " + codex.getVillainName()
                        + "\nObjetivo: " + codex.getVillainGoal()
        ));
        StringBuilder regions = new StringBuilder();
        for (CampaignRegion region : codex.getRegions()) {
            if (regions.length() > 0) regions.append('\n');
            regions.append("• ").append(region.getName()).append(" — ").append(region.getRole());
        }
        card.addView(UiKit.muted(context, regions.toString()));
        root.addView(card);
    }

    private void addLegacyCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "O mundo se lembra"));
        card.addView(UiKit.body(context, engine.getLegacyContextSummary()));
        root.addView(card);
    }

    private void addCompanionPortraits(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Companheiros da Fronteira"));
        ImageView portraits = new ImageView(context);
        portraits.setImageResource(FantasyArt.companionsAtlasResource());
        portraits.setScaleType(ImageView.ScaleType.CENTER_CROP);
        portraits.setContentDescription(
                "Retratos de Brann Varo, Maelis Venn e Vesper Tal"
        );
        portraits.setBackground(UiKit.tintedBackground(
                context, UiKit.surfaceAltColor(context), UiKit.primaryDarkColor(context), 10
        ));
        portraits.setClipToOutline(true);
        portraits.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 166)
        ));
        card.addView(portraits);
        card.addView(UiKit.muted(
                context,
                "Brann, Maelis e Vesper possuem objetivos e lealdades próprios."
        ));
        root.addView(card);
    }

    private void addStoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        actText = UiKit.sectionTitle(context, "");
        speakerText = UiKit.label(context, "");
        speakerText.setTextColor(UiKit.primaryColor(context));
        storyText = UiKit.body(context, "");
        card.addView(actText);
        card.addView(speakerText);
        card.addView(storyText);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Último resultado"));
        feedbackText = UiKit.body(
                context,
                "Escolha uma ação. Testes especiais usam o d20 e as habilidades da ficha."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addChoicesCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Sua decisão"));
        card.addView(UiKit.muted(
                context,
                "★ Opções especiais aparecem apenas quando a habilidade está treinada."
        ));
        choicesContainer = new LinearLayout(context);
        choicesContainer.setOrientation(LinearLayout.VERTICAL);
        choicesContainer.setLayoutParams(UiKit.matchWrap());
        card.addView(choicesContainer);
        root.addView(card);
    }

    private void addQuestCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Missões da campanha"));
        questsText = UiKit.body(context, "");
        card.addView(questsText);
        root.addView(card);
    }

    private void addConsequencesCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Companhia e política"));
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
        root.addView(UiKit.muted(
                context,
                "A campanha não pode ser reiniciada isoladamente: relações, política e memória do mundo têm consequências permanentes."
        ));
        Button game = UiKit.primaryButton(context, "Voltar ao acampamento");
        game.setOnClickListener(view -> listener.onBackToGame());
        root.addView(game);

        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);
    }

    private void choose(String choiceId) {
        CampaignResult result = engine.choose(choiceId);
        feedbackText.setText(result.getFeedback());
        boolean failedCheck = result.getNarrativeResult().getActionCheck().isPresent()
                && !result.getNarrativeResult().isSuccessfulPath();
        feedbackText.setTextColor(
                !result.isAccepted() || failedCheck
                        ? UiKit.dangerColor(context)
                        : UiKit.successColor(context)
        );
        FantasyAudio.play(
                context,
                !result.isAccepted() || failedCheck ? SoundCue.FAILURE : SoundCue.DECISION
        );
        if (result.isAccepted()) listener.onSaveChanged(result.getSaveGame());
        refresh();
    }

    private void refresh() {
        NarrativeScene scene = engine.getCurrentScene();
        actText.setText("Ato " + scene.getActNumber() + " • " + scene.getActTitle());
        speakerText.setText(scene.getSpeaker());
        storyText.setText(engine.getCurrentText());
        refreshChoices();
        refreshQuests();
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
                            ? "A campanha terminou. O mundo preservará este final."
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
                + choice.getLabel().replace("★ ", "");
    }

    private void refreshQuests() {
        StringBuilder text = new StringBuilder();
        for (QuestDefinition quest : engine.getStory().getQuests()) {
            QuestProgress progress = engine.getProgress().getQuestProgress(quest.getId());
            if (text.length() > 0) text.append("\n\n");
            text.append(quest.getTitle()).append(" • ")
                    .append(progress.getStatus().getDisplayName())
                    .append("\n").append(quest.getDescription());
            if (!progress.getOutcomeId().isEmpty()) {
                text.append("\nDesfecho: ")
                        .append(quest.findOutcomeLabel(progress.getOutcomeId()).orElse(progress.getOutcomeId()));
            }
        }
        questsText.setText(text.toString());
        boolean failed = engine.getProgress().getQuests().values().stream()
                .anyMatch(progress -> progress.getStatus() == QuestStatus.FAILED);
        questsText.setTextColor(failed ? UiKit.dangerColor(context) : UiKit.textColor(context));
    }

    private void refreshConsequences() {
        SaveGame save = engine.getSaveGame();
        String companion = selectedCompanionSummary(save);
        String politics = "Concordato " + signed(save.getFactionProgress().getReputation(FactionDemoFactory.CONCORD_ID))
                + " • Liga " + signed(save.getFactionProgress().getReputation(FactionDemoFactory.LEAGUE_ID))
                + " • Círculo " + signed(save.getFactionProgress().getReputation(FactionDemoFactory.CIRCLE_ID));
        consequencesText.setText(
                companion + "\n" + politics
                        + "\nDecisões da campanha: " + engine.getProgress().getDecisionIds().size()
                        + " • fatos persistentes: " + save.getWorldMemory().getFactCount()
        );
    }

    private String selectedCompanionSummary(SaveGame save) {
        String npcId;
        String name;
        if (engine.getProgress().hasFlag(OriginalCampaignFactory.ALLY_BRANN_FLAG)) {
            npcId = NpcDemoFactory.BRANN_ID;
            name = "Brann Varo";
        } else if (engine.getProgress().hasFlag(OriginalCampaignFactory.ALLY_MAELIS_FLAG)) {
            npcId = NpcDemoFactory.MAELIS_ID;
            name = "Maelis Venn";
        } else if (engine.getProgress().hasFlag(OriginalCampaignFactory.ALLY_VESPER_FLAG)) {
            npcId = NpcDemoFactory.VESPER_ID;
            name = "Vesper Tal";
        } else {
            return engine.getProgress().hasFlag(OriginalCampaignFactory.ALONE_FLAG)
                    ? "Companhia: viagem solitária"
                    : "Companhia: ainda não escolhida";
        }
        return save.getNpcRosterProgress().findRelationship(npcId)
                .map(state -> "Companhia: " + name + " • "
                        + state.getCompanionStatus().getDisplayName() + " • aprovação " + signed(state.getApproval()))
                .orElse("Companhia: " + name);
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

    private static String signed(int value) {
        return value >= 0 ? "+" + value : Integer.toString(value);
    }
}
