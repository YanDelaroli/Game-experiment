package com.yandelaroli.rpgsolo.feature.procedural;

import android.content.Context;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ProceduralContentType;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;
import com.yandelaroli.rpgsolo.core.procedural.GeneratedContent;
import com.yandelaroli.rpgsolo.core.procedural.GenerationContext;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralBiome;
import com.yandelaroli.rpgsolo.core.procedural.ProceduralEngine;
import com.yandelaroli.rpgsolo.core.ui.LabelSpinnerAdapter;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ProceduralScreen {
    public interface Listener {
        void onProgressChanged(ProceduralProgress progress);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final CharacterProfile character;
    private final Listener listener;
    private final ProceduralEngine engine;
    private ProceduralBiome selectedBiome = ProceduralBiome.FRONTIER_ROADS;
    private TextView seedText;
    private TextView contextText;
    private TextView latestText;
    private TextView historyText;

    private ProceduralScreen(
            Context context,
            CharacterProfile character,
            ProceduralProgress progress,
            Listener listener
    ) {
        this.context = Objects.requireNonNull(context);
        this.character = Objects.requireNonNull(character);
        this.listener = Objects.requireNonNull(listener);
        this.engine = new ProceduralEngine(Objects.requireNonNull(progress));
    }

    public static View create(
            Context context,
            CharacterProfile character,
            ProceduralProgress progress,
            Listener listener
    ) {
        return new ProceduralScreen(context, character, progress, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(
                UiKit.dp(context, 12), UiKit.dp(context, 12),
                UiKit.dp(context, 12), UiKit.dp(context, 24)
        );
        root.addView(UiKit.title(context, "Oficina procedural"));
        root.addView(UiKit.subtitle(
                context,
                "Conteúdo secundário reproduzível e totalmente offline • Módulo 11"
        ));
        addSeedCard(root);
        addContextCard(root);
        addGenerationCard(root);
        addLatestCard(root);
        addHistoryCard(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        return scroll;
    }

    private void addSeedCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Semente e limites"));
        seedText = UiKit.body(context, "");
        card.addView(seedText);
        card.addView(UiKit.muted(
                context,
                "A sequência não é reiniciada ao fechar o jogo. Somente os 30 resultados mais recentes "
                        + "ficam no histórico, mas o contador global continua avançando."
        ));
        root.addView(card);
    }

    private void addContextCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Contexto da geração"));
        contextText = UiKit.body(context, "");
        card.addView(contextText);
        card.addView(UiKit.label(context, "Bioma"));
        Spinner biomeSpinner = new Spinner(context);
        biomeSpinner.setAdapter(new LabelSpinnerAdapter<>(
                context,
                Arrays.asList(ProceduralBiome.values())
        ));
        biomeSpinner.setSelection(0);
        biomeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedBiome = ProceduralBiome.values()[position];
                refreshContext();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedBiome = ProceduralBiome.FRONTIER_ROADS;
                refreshContext();
            }
        });
        card.addView(biomeSpinner);
        root.addView(card);
    }

    private void addGenerationCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Gerar conteúdo secundário"));
        card.addView(UiKit.muted(
                context,
                "Cada botão consome a próxima sequência da semente do mundo. Os resultados são "
                        + "conteúdo secundário e não alteram automaticamente a campanha principal."
        ));
        for (ProceduralContentType type : ProceduralContentType.values()) {
            Button button = UiKit.secondaryButton(context, buttonLabel(type));
            button.setOnClickListener(view -> generate(type));
            card.addView(button);
        }
        Button all = UiKit.primaryButton(context, "Gerar uma amostra de cada tipo");
        all.setOnClickListener(view -> generateAll());
        card.addView(all);
        root.addView(card);
    }

    private void addLatestCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Resultado mais recente"));
        latestText = UiKit.body(context, "");
        card.addView(latestText);
        root.addView(card);
    }

    private void addHistoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Histórico persistente"));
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

    private void generate(ProceduralContentType type) {
        GeneratedContent generated = engine.generate(type, generationContext());
        listener.onProgressChanged(engine.getProgress());
        latestText.setText(formatGenerated(generated));
        refreshStatusAndHistory();
    }

    private void generateAll() {
        List<GeneratedContent> generated = engine.generateAll(generationContext());
        listener.onProgressChanged(engine.getProgress());
        StringBuilder text = new StringBuilder("Foram geradas seis amostras:\n");
        for (GeneratedContent content : generated) {
            text.append("\n• ").append(content.getType().getDisplayName())
                    .append(": ").append(content.getTitle());
        }
        latestText.setText(text.toString());
        refreshStatusAndHistory();
    }

    private void refresh() {
        refreshContext();
        refreshStatusAndHistory();
        List<ProceduralRecord> history = engine.getProgress().getHistory();
        if (history.isEmpty()) {
            latestText.setText("Escolha um bioma e gere o primeiro conteúdo desta jornada.");
        } else {
            latestText.setText(formatRecord(history.get(history.size() - 1)));
        }
    }

    private void refreshContext() {
        if (contextText == null) return;
        contextText.setText(
                character.getName() + " • nível " + character.getLevel()
                        + "\n" + selectedBiome.getDisplayName()
                        + " — " + selectedBiome.getAtmosphere() + "."
        );
    }

    private void refreshStatusAndHistory() {
        ProceduralProgress progress = engine.getProgress();
        seedText.setText(
                "Semente do mundo: " + Long.toUnsignedString(progress.getWorldSeed())
                        + "\nConteúdos gerados: " + progress.getGeneratedCount()
                        + " • próxima sequência: " + progress.getNextSequence()
                        + " • histórico: " + progress.getHistory().size()
                        + "/" + ProceduralProgress.HISTORY_LIMIT
        );
        if (progress.getHistory().isEmpty()) {
            historyText.setText("Nenhum conteúdo gerado ainda.");
            return;
        }
        StringBuilder text = new StringBuilder();
        List<ProceduralRecord> history = progress.getHistory();
        int first = Math.max(0, history.size() - 10);
        if (first > 0) {
            text.append(first).append(" registro(s) anterior(es) preservado(s) no save.\n\n");
        }
        for (int index = history.size() - 1; index >= first; index--) {
            ProceduralRecord record = history.get(index);
            if (text.length() > 0) text.append("\n");
            text.append("#").append(record.getSequence())
                    .append(" • ").append(record.getType().getDisplayName())
                    .append("\n").append(record.getTitle());
        }
        historyText.setText(text.toString());
    }

    private GenerationContext generationContext() {
        return new GenerationContext(character.getLevel(), selectedBiome);
    }

    private String formatGenerated(GeneratedContent content) {
        return format(
                content.getType(), content.getTitle(), content.getSummary(), content.getDetails()
        );
    }

    private String formatRecord(ProceduralRecord record) {
        return format(record.getType(), record.getTitle(), record.getSummary(), record.getDetails());
    }

    private String format(
            ProceduralContentType type,
            String title,
            String summary,
            Map<String, String> details
    ) {
        StringBuilder text = new StringBuilder();
        text.append(type.getDisplayName()).append(" • ").append(title)
                .append("\n").append(summary);
        for (Map.Entry<String, String> entry : details.entrySet()) {
            text.append("\n\n").append(entry.getKey()).append(": ").append(entry.getValue());
        }
        return text.toString();
    }

    private String buttonLabel(ProceduralContentType type) {
        return switch (type) {
            case NAME -> "Gerar nome";
            case ENEMY -> "Gerar inimigo";
            case TREASURE -> "Gerar tesouro";
            case SMALL_EVENT -> "Gerar pequeno evento";
            case SIDE_QUEST -> "Gerar missão secundária";
            case RANDOM_ENCOUNTER -> "Gerar encontro aleatório";
        };
    }
}
