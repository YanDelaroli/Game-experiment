package com.yandelaroli.rpgsolo.feature.faction;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.faction.FactionAction;
import com.yandelaroli.rpgsolo.core.faction.FactionConflictDefinition;
import com.yandelaroli.rpgsolo.core.faction.FactionDefinition;
import com.yandelaroli.rpgsolo.core.faction.FactionDemoFactory;
import com.yandelaroli.rpgsolo.core.faction.FactionEngine;
import com.yandelaroli.rpgsolo.core.faction.FactionMissionDefinition;
import com.yandelaroli.rpgsolo.core.faction.FactionResult;
import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.PoliticalConsequence;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class FactionScreen {
    public interface Listener {
        void onProgressChanged(FactionProgress progress);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final FactionEngine engine;
    private String selectedFactionId;
    private TextView summaryText;
    private LinearLayout factionButtons;
    private TextView profileTitleText;
    private TextView descriptionText;
    private TextView ideologyText;
    private TextView goalText;
    private TextView reputationText;
    private TextView conflictText;
    private TextView consequenceText;
    private LinearLayout actionButtons;
    private LinearLayout missionContainer;
    private TextView feedbackText;
    private TextView historyText;

    private FactionScreen(Context context, FactionProgress progress, Listener listener) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = FactionDemoFactory.createEngine(Objects.requireNonNull(progress));
        this.selectedFactionId = engine.getFactions().get(0).getId();
    }

    public static View create(Context context, FactionProgress progress, Listener listener) {
        return new FactionScreen(context, progress, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(
                UiKit.dp(context, 12),
                UiKit.dp(context, 12),
                UiKit.dp(context, 12),
                UiKit.dp(context, 24)
        );
        root.addView(UiKit.title(context, "Facções e política"));
        root.addView(UiKit.subtitle(
                context,
                "Reputações, conflitos e missões exclusivas • laboratório do Módulo 8"
        ));
        addFactionCard(root);
        addProfileCard(root);
        addConflictCard(root);
        addDecisionCard(root);
        addMissionCard(root);
        addFeedbackCard(root);
        addHistoryCard(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        if (engine.wasProgressReconciled()) listener.onProgressChanged(engine.getProgress());
        return scroll;
    }

    private void addFactionCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Equilíbrio de poder"));
        summaryText = UiKit.body(context, "");
        card.addView(summaryText);
        factionButtons = new LinearLayout(context);
        factionButtons.setOrientation(LinearLayout.VERTICAL);
        factionButtons.setLayoutParams(UiKit.matchWrap());
        card.addView(factionButtons);
        root.addView(card);
    }

    private void addProfileCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        profileTitleText = UiKit.sectionTitle(context, "");
        descriptionText = UiKit.body(context, "");
        ideologyText = UiKit.body(context, "");
        goalText = UiKit.body(context, "");
        reputationText = UiKit.body(context, "");
        card.addView(profileTitleText);
        card.addView(descriptionText);
        card.addView(UiKit.label(context, "Ideologia"));
        card.addView(ideologyText);
        card.addView(UiKit.label(context, "Objetivo político"));
        card.addView(goalText);
        card.addView(UiKit.label(context, "Relação com o jogador"));
        card.addView(reputationText);
        root.addView(card);
    }

    private void addConflictCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Conflito entre facções"));
        conflictText = UiKit.body(context, "");
        consequenceText = UiKit.body(context, "");
        card.addView(conflictText);
        card.addView(UiKit.label(context, "Consequência no mundo"));
        card.addView(consequenceText);
        root.addView(card);
    }

    private void addDecisionCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Escolher uma aliança"));
        card.addView(UiKit.muted(
                context,
                "Apenas um apoio pode ser declarado. Ele altera as três reputações e abre uma única missão."
        ));
        actionButtons = new LinearLayout(context);
        actionButtons.setOrientation(LinearLayout.VERTICAL);
        actionButtons.setLayoutParams(UiKit.matchWrap());
        card.addView(actionButtons);
        root.addView(card);
    }

    private void addMissionCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Missão exclusiva da facção"));
        missionContainer = new LinearLayout(context);
        missionContainer.setOrientation(LinearLayout.VERTICAL);
        missionContainer.setLayoutParams(UiKit.matchWrap());
        card.addView(missionContainer);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Último resultado"));
        feedbackText = UiKit.body(
                context,
                "Analise as três propostas antes de assumir uma aliança política irreversível nesta entrega."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addHistoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Histórico político"));
        historyText = UiKit.body(context, "");
        card.addView(historyText);
        root.addView(card);
    }

    private void addNavigation(LinearLayout root) {
        Button game = UiKit.primaryButton(context, "Voltar ao acampamento");
        game.setOnClickListener(view -> listener.onBackToGame());
        root.addView(game);
        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);
    }

    private void refresh() {
        refreshFactionList();
        refreshProfile();
        refreshConflict();
        refreshActions();
        refreshMission();
        refreshHistory();
    }

    private void refreshFactionList() {
        FactionProgress progress = engine.getProgress();
        summaryText.setText(
                progress.getKnownFactionCount() + " facções • "
                        + progress.getActiveMissionCount() + " missão ativa • "
                        + progress.getCompletedMissionCount() + " concluída • "
                        + progress.getPoliticalConsequenceCount() + " consequência política"
        );
        factionButtons.removeAllViews();
        for (FactionDefinition faction : engine.getFactions()) {
            String label = faction.getName() + " • "
                    + signed(progress.getReputation(faction.getId())) + " • "
                    + progress.getStanding(faction.getId()).getDisplayName();
            Button button = faction.getId().equals(selectedFactionId)
                    ? UiKit.primaryButton(context, label)
                    : UiKit.secondaryButton(context, label);
            button.setOnClickListener(view -> {
                selectedFactionId = faction.getId();
                refresh();
            });
            factionButtons.addView(button);
        }
    }

    private void refreshProfile() {
        FactionDefinition faction = selectedFaction();
        FactionProgress progress = engine.getProgress();
        profileTitleText.setText(faction.getName() + "\n" + faction.getTitle());
        descriptionText.setText(faction.getDescription());
        ideologyText.setText(faction.getIdeology());
        goalText.setText(faction.getGoal());
        reputationText.setText(
                "Reputação: " + signed(progress.getReputation(faction.getId())) + "/100"
                        + " • " + progress.getStanding(faction.getId()).getDisplayName()
        );
        int reputation = progress.getReputation(faction.getId());
        reputationText.setTextColor(
                reputation >= 20 ? UiKit.successColor(context)
                        : reputation <= -20 ? UiKit.dangerColor(context) : UiKit.textColor(context)
        );
    }

    private void refreshConflict() {
        FactionConflictDefinition definition = engine.getConflicts().get(0);
        FactionConflictState state = engine.getProgress().requireConflict(definition.getId());
        String participants = definition.getParticipantFactionIds().stream()
                .map(id -> engine.findFaction(id).map(FactionDefinition::getName).orElse(id))
                .collect(Collectors.joining(" • "));
        String dominant = state.getDominantFactionId().isEmpty()
                ? "Nenhuma facção dominante"
                : "Dominante: " + engine.findFaction(state.getDominantFactionId())
                    .map(FactionDefinition::getName)
                    .orElse(state.getDominantFactionId());
        conflictText.setText(
                definition.getTitle() + " • " + state.getStatus().getDisplayName()
                        + "\n" + definition.getDescription()
                        + "\nParticipantes: " + participants
                        + "\n" + dominant
        );
        PoliticalConsequence consequence = engine.getProgress().findPoliticalConsequence(
                FactionDemoFactory.CONSEQUENCE_ID
        ).orElse(null);
        consequenceText.setText(
                consequence == null
                        ? "A disputa ainda não alterou o governo da fronteira."
                        : consequence.getOutcomeId() + "\n" + consequence.getSummary()
        );
    }

    private void refreshActions() {
        actionButtons.removeAllViews();
        for (FactionAction action : engine.getActions()) {
            boolean resolved = engine.getProgress().hasResolvedAction(action.getId());
            boolean enabled = engine.isActionAvailable(action);
            String impacts = action.getReputationChanges().entrySet().stream()
                    .map(this::formatImpact)
                    .collect(Collectors.joining(" • "));
            Button button = UiKit.secondaryButton(
                    context,
                    (resolved ? "✓ " : "") + action.getLabel() + "\n[" + impacts + "]"
            );
            button.setEnabled(enabled);
            button.setAlpha(enabled ? 1f : 0.45f);
            button.setOnClickListener(view -> apply(engine.resolveAction(action.getId())));
            actionButtons.addView(button);
        }
    }

    private void refreshMission() {
        missionContainer.removeAllViews();
        List<FactionMissionDefinition> missions = engine.missionsFor(selectedFactionId);
        if (missions.isEmpty()) {
            missionContainer.addView(UiKit.muted(context, "Nenhuma missão definida para esta facção."));
            return;
        }
        for (FactionMissionDefinition mission : missions) {
            FactionMissionStatus status = engine.getProgress().requireMissionStatus(mission.getId());
            missionContainer.addView(UiKit.body(
                    context,
                    mission.getTitle() + " • " + status.getDisplayName()
                            + "\nExige reputação " + signed(mission.getMinimumReputation())
                            + "\n" + mission.getDescription()
            ));
            if (status == FactionMissionStatus.AVAILABLE) {
                Button accept = UiKit.primaryButton(context, "Aceitar missão exclusiva");
                accept.setOnClickListener(view -> apply(engine.acceptMission(mission.getId())));
                missionContainer.addView(accept);
            } else if (status == FactionMissionStatus.ACTIVE) {
                Button complete = UiKit.primaryButton(context, "Concluir e definir o governo");
                complete.setOnClickListener(view -> apply(engine.completeMission(mission.getId())));
                missionContainer.addView(complete);
            } else if (status == FactionMissionStatus.EXCLUDED) {
                missionContainer.addView(UiKit.muted(
                        context,
                        "Esta missão foi excluída quando uma facção rival recebeu sua aliança."
                ));
            }
        }
    }

    private void refreshHistory() {
        List<FactionEvent> events = engine.getProgress().getHistory();
        if (events.isEmpty()) {
            historyText.setText("Nenhum acontecimento político foi registrado.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int index = events.size() - 1; index >= 0; index--) {
            FactionEvent event = events.get(index);
            if (text.length() > 0) text.append("\n\n");
            text.append('#').append(event.getSequence())
                    .append(" • ").append(event.getType().getDisplayName())
                    .append(" • ").append(label(event.getSubjectId()))
                    .append('\n').append(event.getSummary());
            if (!event.getPreviousValue().isEmpty()) {
                text.append("\n").append(event.getPreviousValue()).append(" → ")
                        .append(event.getNewValue());
            } else {
                text.append("\nNovo estado: ").append(event.getNewValue());
            }
        }
        historyText.setText(text.toString());
    }

    private void apply(FactionResult result) {
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(
                !result.isAccepted() ? UiKit.dangerColor(context)
                        : result.isChanged() ? UiKit.successColor(context) : UiKit.primaryColor(context)
        );
        if (result.isChanged()) listener.onProgressChanged(result.getProgress());
        refresh();
    }

    private FactionDefinition selectedFaction() {
        return engine.findFaction(selectedFactionId).orElseThrow();
    }

    private String formatImpact(Map.Entry<String, Integer> entry) {
        String name = engine.findFaction(entry.getKey())
                .map(FactionDefinition::getName)
                .orElse(entry.getKey());
        return name + " " + signed(entry.getValue());
    }

    private String label(String id) {
        FactionDefinition faction = engine.findFaction(id).orElse(null);
        if (faction != null) return faction.getName();
        FactionMissionDefinition mission = engine.findMission(id).orElse(null);
        if (mission != null) return mission.getTitle();
        FactionConflictDefinition conflict = engine.findConflict(id).orElse(null);
        if (conflict != null) return conflict.getTitle();
        if (FactionDemoFactory.CONSEQUENCE_ID.equals(id)) return "Governo da fronteira";
        return id;
    }

    private String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}
