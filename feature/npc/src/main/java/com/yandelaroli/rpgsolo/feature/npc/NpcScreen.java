package com.yandelaroli.rpgsolo.feature.npc;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.CompanionStatus;
import com.yandelaroli.rpgsolo.core.model.NpcObjectiveStatus;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEvent;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.npc.BehaviorTag;
import com.yandelaroli.rpgsolo.core.npc.NpcDefinition;
import com.yandelaroli.rpgsolo.core.npc.NpcDemoFactory;
import com.yandelaroli.rpgsolo.core.npc.NpcInteraction;
import com.yandelaroli.rpgsolo.core.npc.NpcObjectiveDefinition;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipEngine;
import com.yandelaroli.rpgsolo.core.npc.NpcRelationshipResult;
import com.yandelaroli.rpgsolo.core.npc.NpcRole;
import com.yandelaroli.rpgsolo.core.npc.PersonalityTrait;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class NpcScreen {
    public interface Listener {
        void onProgressChanged(NpcRosterProgress progress);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final NpcRelationshipEngine engine;
    private String selectedNpcId;
    private TextView rosterSummaryText;
    private LinearLayout rosterButtons;
    private TextView profileTitleText;
    private TextView personalityText;
    private TextView historyText;
    private TextView relationshipText;
    private TextView objectivesText;
    private LinearLayout actionsContainer;
    private TextView feedbackText;
    private TextView eventHistoryText;

    private NpcScreen(Context context, NpcRosterProgress savedProgress, Listener listener) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = NpcDemoFactory.createEngine(Objects.requireNonNull(savedProgress));
        this.selectedNpcId = engine.getDefinitions().get(0).getId();
    }

    public static View create(Context context, NpcRosterProgress savedProgress, Listener listener) {
        return new NpcScreen(context, savedProgress, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 24));

        root.addView(UiKit.title(context, "NPCs e companheiros"));
        root.addView(UiKit.subtitle(
                context,
                "Personalidade, objetivos e relações • laboratório do Módulo 7"
        ));

        addRosterCard(root);
        addFeedbackCard(root);
        addProfileCard(root);
        addActionsCard(root);
        addEventHistoryCard(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        if (engine.wasProgressReconciled()) {
            listener.onProgressChanged(engine.getProgress());
        }
        return scroll;
    }

    private void addRosterCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Elenco conhecido"));
        rosterSummaryText = UiKit.body(context, "");
        card.addView(rosterSummaryText);
        rosterButtons = new LinearLayout(context);
        rosterButtons.setOrientation(LinearLayout.VERTICAL);
        rosterButtons.setLayoutParams(UiKit.matchWrap());
        card.addView(rosterButtons);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Última reação"));
        feedbackText = UiKit.body(
                context,
                "Selecione alguém. As escolhas só podem ser resolvidas uma vez e afetam cada personalidade de forma explícita."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addProfileCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        profileTitleText = UiKit.sectionTitle(context, "");
        personalityText = UiKit.body(context, "");
        historyText = UiKit.body(context, "");
        relationshipText = UiKit.body(context, "");
        objectivesText = UiKit.body(context, "");
        card.addView(profileTitleText);
        card.addView(UiKit.label(context, "Personalidade"));
        card.addView(personalityText);
        card.addView(UiKit.label(context, "História"));
        card.addView(historyText);
        card.addView(UiKit.label(context, "Relação com o jogador"));
        card.addView(relationshipText);
        card.addView(UiKit.label(context, "Objetivo próprio"));
        card.addView(objectivesText);
        root.addView(card);
    }

    private void addActionsCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Decisões disponíveis"));
        card.addView(UiKit.muted(
                context,
                "Roteiro sugerido: ajude Brann, contrarie Maelis, traia Vesper e apresente provas a Iara."
        ));
        actionsContainer = new LinearLayout(context);
        actionsContainer.setOrientation(LinearLayout.VERTICAL);
        actionsContainer.setLayoutParams(UiKit.matchWrap());
        card.addView(actionsContainer);
        root.addView(card);
    }

    private void addEventHistoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Histórico das relações"));
        eventHistoryText = UiKit.body(context, "");
        card.addView(eventHistoryText);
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
        refreshRoster();
        refreshProfile();
        refreshActions();
        refreshHistory();
    }

    private void refreshRoster() {
        NpcRosterProgress progress = engine.getProgress();
        rosterSummaryText.setText(
                progress.getKnownNpcCount() + " conhecido(s) • "
                        + progress.getActiveCompanionCount() + " no grupo • "
                        + progress.getHelpingCompanionCount() + " ajudando • "
                        + progress.getLeftCompanionCount() + " abandono(s) • "
                        + progress.getBetrayedCompanionCount() + " traição(ões)"
        );
        rosterButtons.removeAllViews();
        for (NpcDefinition definition : engine.getDefinitions()) {
            NpcRelationshipState state = progress.requireRelationship(definition.getId());
            String label = definition.getName() + " • " + state.getCompanionStatus().getDisplayName()
                    + " • aprovação " + signed(state.getApproval());
            Button button = definition.getId().equals(selectedNpcId)
                    ? UiKit.primaryButton(context, label)
                    : UiKit.secondaryButton(context, label);
            button.setOnClickListener(view -> {
                selectedNpcId = definition.getId();
                refresh();
            });
            rosterButtons.addView(button);
        }
    }

    private void refreshProfile() {
        NpcDefinition definition = selectedDefinition();
        NpcRelationshipState state = selectedState();
        profileTitleText.setText(
                definition.getName() + " • " + definition.getRole().getDisplayName()
                        + "\n" + definition.getTitle()
        );
        String traits = definition.getPersonalityTraits().stream()
                .map(PersonalityTrait::getDisplayName)
                .collect(Collectors.joining(" • "));
        String likes = definition.getApprovedBehaviors().stream()
                .map(BehaviorTag::getDisplayName)
                .collect(Collectors.joining(", "));
        String dislikes = definition.getDisapprovedBehaviors().stream()
                .map(BehaviorTag::getDisplayName)
                .collect(Collectors.joining(", "));
        personalityText.setText(
                traits + "\n" + definition.getPersonalitySummary()
                        + "\nAprova: " + likes
                        + "\nDesaprova: " + dislikes
        );
        historyText.setText(definition.getHistory());
        relationshipText.setText(
                "Aprovação: " + signed(state.getApproval()) + "/100"
                        + " • " + state.getRelationshipTier().getDisplayName()
                        + "\nEstado: " + state.getCompanionStatus().getDisplayName()
        );
        relationshipText.setTextColor(statusColor(state.getCompanionStatus()));

        List<String> objectiveLines = new ArrayList<>();
        for (NpcObjectiveDefinition objective : definition.getObjectives()) {
            NpcObjectiveStatus status = state.getObjectiveStatus(objective.getId());
            objectiveLines.add(
                    objective.getTitle() + " • " + (status == null ? "Não registrado" : status.getDisplayName())
                            + "\n" + objective.getDescription()
            );
        }
        objectivesText.setText(String.join("\n\n", objectiveLines));
    }

    private void refreshActions() {
        actionsContainer.removeAllViews();
        NpcDefinition definition = selectedDefinition();
        NpcRelationshipState state = selectedState();
        if (definition.getRole() == NpcRole.COMPANION
                && state.getCompanionStatus() == CompanionStatus.AVAILABLE) {
            Button recruit = UiKit.primaryButton(context, "Recrutar " + definition.getName());
            recruit.setOnClickListener(view -> apply(engine.recruit(definition.getId())));
            actionsContainer.addView(recruit);
        }

        List<NpcInteraction> interactions = NpcDemoFactory.interactionsFor(definition.getId());
        for (NpcInteraction interaction : interactions) {
            boolean resolved = state.hasResolvedInteraction(interaction.getId());
            boolean enabled = !resolved
                    && state.getCompanionStatus() != CompanionStatus.AVAILABLE
                    && !state.getCompanionStatus().isTerminal();
            if (definition.getRole() == NpcRole.NPC) enabled = !resolved;
            String behaviorText = interaction.getBehaviors().stream()
                    .map(BehaviorTag::getDisplayName)
                    .collect(Collectors.joining(" • "));
            Button button = UiKit.secondaryButton(
                    context,
                    (resolved ? "✓ " : "") + interaction.getLabel() + "\n[" + behaviorText + "]"
            );
            button.setEnabled(enabled);
            button.setAlpha(enabled ? 1f : 0.45f);
            button.setOnClickListener(view -> apply(engine.interact(definition.getId(), interaction)));
            actionsContainer.addView(button);
        }

        if (state.getCompanionStatus().isTerminal()) {
            actionsContainer.addView(UiKit.muted(
                    context,
                    "Este estado é terminal nesta entrega. Reverter abandono ou traição exigirá uma regra narrativa futura."
            ));
        }
    }

    private void refreshHistory() {
        List<NpcRelationshipEvent> events = engine.getProgress().getHistory();
        if (events.isEmpty()) {
            eventHistoryText.setText("Nenhum acontecimento de relação foi registrado.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int index = events.size() - 1; index >= 0; index--) {
            NpcRelationshipEvent event = events.get(index);
            String name = engine.findDefinition(event.getNpcId())
                    .map(NpcDefinition::getName)
                    .orElse(event.getNpcId());
            if (text.length() > 0) text.append("\n\n");
            text.append('#').append(event.getSequence())
                    .append(" • ").append(event.getType().getDisplayName())
                    .append(" • ").append(name)
                    .append('\n').append(event.getSummary())
                    .append("\nAprovação: ").append(signed(event.getApprovalBefore()))
                    .append(" → ").append(signed(event.getApprovalAfter()))
                    .append(" • ").append(event.getStatusAfter().getDisplayName());
        }
        eventHistoryText.setText(text.toString());
    }

    private void apply(NpcRelationshipResult result) {
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(result.isAccepted()
                ? result.isChanged()
                    ? result.getApprovalDelta() < 0
                        ? UiKit.dangerColor(context) : UiKit.successColor(context)
                    : UiKit.primaryColor(context)
                : UiKit.dangerColor(context));
        if (result.isChanged()) listener.onProgressChanged(result.getProgress());
        refresh();
    }

    private NpcDefinition selectedDefinition() {
        return engine.findDefinition(selectedNpcId).orElseThrow();
    }

    private NpcRelationshipState selectedState() {
        return engine.getProgress().requireRelationship(selectedNpcId);
    }

    private int statusColor(CompanionStatus status) {
        if (status == CompanionStatus.LEFT || status == CompanionStatus.BETRAYED) {
            return UiKit.dangerColor(context);
        }
        if (status == CompanionStatus.HELPING) return UiKit.successColor(context);
        return UiKit.textColor(context);
    }

    private String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}
