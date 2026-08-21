package com.yandelaroli.rpgsolo.feature.exploration;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.exploration.ExplorationEngine;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationLocation;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationMap;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationTile;
import com.yandelaroli.rpgsolo.core.exploration.ExplorationWorldFactory;
import com.yandelaroli.rpgsolo.core.exploration.RegionDefinition;
import com.yandelaroli.rpgsolo.core.exploration.TravelEvent;
import com.yandelaroli.rpgsolo.core.exploration.TravelResult;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.SoundCue;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.rules.RandomDiceRoller;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;
import java.util.Optional;

public final class ExplorationScreen {
    public interface Listener {
        void onProgressChanged(ExplorationProgress progress);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final CharacterProfile character;
    private final ExplorationProgress initialProgress;
    private final ExplorationEngine engine;

    private Listener listener;
    private ExplorationMapView mapView;
    private TextView statusText;
    private TextView inspectionText;
    private TextView feedbackText;
    private TextView eventText;
    private TextView discoveriesText;
    private TextView logText;
    private Button inspectCurrentButton;
    private WorldPosition selectedPosition;

    public ExplorationScreen(
            Context context,
            CharacterProfile character,
            ExplorationProgress progress
    ) {
        this.context = context;
        this.character = character;
        this.initialProgress = progress;
        this.engine = ExplorationWorldFactory.createEngine(progress, new RandomDiceRoller());
        this.selectedPosition = engine.getProgress().getCurrentPosition();
    }

    public View create(Listener listener) {
        this.listener = listener;
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 28));
        root.addView(UiKit.title(context, "Mapa da Fronteira"));
        root.addView(UiKit.subtitle(context, character.getName() + " • Exploração 2.5D isométrica"));

        addStatus(root);
        addMap(root);
        addInspection(root);
        addMovement(root);
        addTravelFeedback(root);
        addDiscoveries(root);
        addLegend(root);
        addLog(root);
        addNavigation(root);

        scroll.addView(root);
        refresh();
        if (!initialProgress.equals(engine.getProgress())) {
            listener.onProgressChanged(engine.getProgress());
        }
        return scroll;
    }

    private void addStatus(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Jornada atual"));
        statusText = UiKit.body(context, "");
        card.addView(statusText);
        root.addView(card);
    }

    private void addMap(LinearLayout root) {
        mapView = new ExplorationMapView(
                context,
                engine.getMap(),
                engine.getProgress(),
                character.getAppearance(),
                this::selectCell
        );
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 360)
        );
        params.setMargins(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 8));
        mapView.setLayoutParams(params);
        root.addView(mapView);
    }

    private void addInspection(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Célula selecionada"));
        inspectionText = UiKit.body(context, "");
        card.addView(inspectionText);
        root.addView(card);
    }

    private void addMovement(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Viajar"));
        card.addView(UiKit.body(
                context,
                "Cada movimento avança uma célula e soma o tempo do terreno. Água profunda bloqueia a passagem."
        ));

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER_HORIZONTAL);
        Button up = directionButton("▲");
        up.setOnClickListener(view -> travel(0, -1));
        controls.addView(up);

        LinearLayout middle = new LinearLayout(context);
        middle.setGravity(Gravity.CENTER);
        Button left = directionButton("◀");
        Button down = directionButton("▼");
        Button right = directionButton("▶");
        left.setOnClickListener(view -> travel(-1, 0));
        down.setOnClickListener(view -> travel(0, 1));
        right.setOnClickListener(view -> travel(1, 0));
        middle.addView(left);
        middle.addView(down);
        middle.addView(right);
        controls.addView(middle);
        card.addView(controls);

        inspectCurrentButton = UiKit.secondaryButton(context, "Examinar local atual");
        inspectCurrentButton.setOnClickListener(view -> inspectCurrentLocation());
        card.addView(inspectCurrentButton);
        root.addView(card);
    }

    private void addTravelFeedback(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Última viagem"));
        feedbackText = UiKit.body(context, "Use as setas para viajar pelo mapa.");
        card.addView(feedbackText);
        eventText = UiKit.muted(context, "Nenhum evento ocorreu nesta etapa.");
        eventText.setPadding(0, UiKit.dp(context, 10), 0, 0);
        card.addView(eventText);
        root.addView(card);
    }

    private void addDiscoveries(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Locais descobertos"));
        discoveriesText = UiKit.body(context, "");
        card.addView(discoveriesText);
        root.addView(card);
    }

    private void addLegend(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Legenda"));
        card.addView(UiKit.body(
                context,
                "Fortaleza iluminada = cidade • portal vermelho = masmorra • observatório partido = ruína"
                        + " • ponte das lanternas = ponto de interesse.\n"
                        + "Carvalhos, pinheiros, salgueiros e rochas representam os biomas em relevo."
                        + " Locais ainda não descobertos aparecem com luz reduzida.\n"
                        + "As linhas douradas separam Campos de Âmbar, Mata dos Sussurros,"
                        + " Brejo de Ferro e Altos Partidos."
        ));
        root.addView(card);
    }

    private void addLog(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Registro da viagem"));
        logText = UiKit.body(context, "");
        card.addView(logText);
        root.addView(card);
    }

    private void addNavigation(LinearLayout root) {
        Button gameButton = UiKit.primaryButton(context, "Voltar ao acampamento");
        gameButton.setOnClickListener(view -> listener.onBackToGame());
        root.addView(gameButton);

        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menuButton);
    }

    private void travel(int deltaX, int deltaY) {
        TravelResult result = engine.move(deltaX, deltaY);
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(
                result.isAccepted() ? UiKit.textColor(context) : UiKit.dangerColor(context)
        );
        if (result.isAccepted()) {
            selectedPosition = engine.getProgress().getCurrentPosition();
            listener.onProgressChanged(engine.getProgress());
        } else {
            mapView.showBlockedMovement(deltaX, deltaY);
        }

        Optional<TravelEvent> event = result.getEvent();
        if (event.isPresent()) {
            eventText.setText(
                    event.get().getType().getDisplayName() + " — " + event.get().getTitle()
                            + "\n" + event.get().getDescription()
            );
            eventText.setTextColor(eventColor(event.get()));
        } else if (result.isAccepted()) {
            eventText.setText("Nenhum evento ocorreu nesta etapa.");
            eventText.setTextColor(UiKit.mutedColor(context));
        }
        FantasyAudio.play(
                context,
                !result.isAccepted()
                        ? SoundCue.FAILURE
                        : event.isPresent() ? SoundCue.DECISION : SoundCue.STEP
        );
        refresh();
    }

    private void selectCell(WorldPosition position) {
        selectedPosition = position;
        mapView.setSelectedPosition(position);
        refreshInspection();
    }

    private void inspectCurrentLocation() {
        Optional<ExplorationLocation> location = engine.getMap().findLocationAt(
                engine.getProgress().getCurrentPosition()
        );
        if (!location.isPresent()) {
            feedbackText.setText("Não há um local para examinar nesta célula.");
            feedbackText.setTextColor(UiKit.mutedColor(context));
            return;
        }
        feedbackText.setText(
                location.get().getType().getDisplayName() + " — " + location.get().getName()
                        + "\n" + location.get().getDescription()
        );
        feedbackText.setTextColor(UiKit.textColor(context));
    }

    private void refresh() {
        ExplorationProgress progress = engine.getProgress();
        WorldPosition position = progress.getCurrentPosition();
        ExplorationTile tile = engine.getMap().getTile(position);
        RegionDefinition region = engine.getMap().getRegionAt(position);
        Optional<ExplorationLocation> location = engine.getMap().findLocationAt(position);
        String place = location.map(value -> "\nLocal: " + value.getType().getDisplayName() + " — " + value.getName())
                .orElse("");
        statusText.setText(
                "Posição " + (position.getX() + 1) + ", " + (position.getY() + 1)
                        + " • " + region.getName()
                        + "\nTerreno: " + tile.getTerrain().getDisplayName()
                        + " • Tempo viajado: " + progress.getTraveledHours() + " h"
                        + "\nCélulas visitadas: " + progress.getVisitedCellKeys().size()
                        + " • Eventos: " + progress.getEventCount()
                        + place
        );
        setEnabled(inspectCurrentButton, location.isPresent());
        refreshInspection();
        refreshDiscoveries();
        refreshLog();
        mapView.setProgress(progress);
        mapView.setSelectedPosition(selectedPosition);
    }

    private void refreshInspection() {
        if (selectedPosition == null) return;
        ExplorationMap map = engine.getMap();
        ExplorationTile tile = map.getTile(selectedPosition);
        RegionDefinition region = map.getRegionAt(selectedPosition);
        Optional<ExplorationLocation> location = map.findLocationAt(selectedPosition);
        String locationDescription = "Nenhum local marcado.";
        if (location.isPresent()) {
            locationDescription = engine.getProgress().hasDiscoveredLocation(location.get().getId())
                    ? location.get().getType().getDisplayName() + " — " + location.get().getName()
                        + "\n" + location.get().getDescription()
                    : "Sinal não identificado. Alcance esta célula para descobrir o local.";
        }
        inspectionText.setText(
                "Posição " + (selectedPosition.getX() + 1) + ", " + (selectedPosition.getY() + 1)
                        + " • " + region.getName()
                        + "\n" + tile.getTerrain().getDisplayName()
                        + (tile.getTerrain().isTraversable()
                            ? " • " + tile.getTerrain().getTravelHours() + " h por entrada"
                            : " • intransponível")
                        + "\n" + locationDescription
        );
    }

    private void refreshDiscoveries() {
        StringBuilder text = new StringBuilder();
        int count = 0;
        for (ExplorationLocation location : engine.getMap().getLocations()) {
            if (!engine.getProgress().hasDiscoveredLocation(location.getId())) continue;
            if (text.length() > 0) text.append('\n');
            text.append("• ").append(location.getType().getDisplayName())
                    .append(": ").append(location.getName());
            count++;
        }
        if (text.length() == 0) text.append("Nenhum local descoberto.");
        discoveriesText.setText(count + " de " + engine.getMap().getLocations().size() + "\n" + text);
    }

    private void refreshLog() {
        List<String> entries = engine.getLog();
        StringBuilder text = new StringBuilder();
        int first = Math.max(0, entries.size() - 8);
        for (int index = entries.size() - 1; index >= first; index--) {
            if (text.length() > 0) text.append('\n');
            text.append("• ").append(entries.get(index));
        }
        logText.setText(text.toString());
    }

    private Button directionButton(String text) {
        Button button = UiKit.secondaryButton(context, text);
        button.setTextSize(UiKit.scaledSp(context, 20));
        button.setContentDescription(directionDescription(text));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                UiKit.dp(context, 62),
                UiKit.dp(context, 54)
        );
        params.setMargins(UiKit.dp(context, 3), UiKit.dp(context, 2), UiKit.dp(context, 3), UiKit.dp(context, 2));
        button.setLayoutParams(params);
        return button;
    }

    private int eventColor(TravelEvent event) {
        switch (event.getType()) {
            case HAZARD: return UiKit.dangerColor(context);
            case OPPORTUNITY: return UiKit.successColor(context);
            case DISCOVERY: return UiKit.primaryColor(context);
            case ENCOUNTER:
            default: return UiKit.textColor(context);
        }
    }

    private String directionDescription(String arrow) {
        switch (arrow) {
            case "▲": return "Viajar para cima";
            case "▼": return "Viajar para baixo";
            case "◀": return "Viajar para a esquerda";
            case "▶": return "Viajar para a direita";
            default: return "Viajar";
        }
    }

    private void setEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.45f);
    }
}
