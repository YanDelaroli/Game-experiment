package com.yandelaroli.rpgsolo.feature.world;

import android.content.Context;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.ImportantDecision;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.ui.UiKit;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryDemoFactory;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryEngine;
import com.yandelaroli.rpgsolo.core.world.WorldMemoryUpdate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class WorldMemoryScreen {
    public interface Listener {
        void onMemoryChanged(WorldMemory memory);
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final Listener listener;
    private final WorldMemoryEngine engine;
    private TextView summaryText;
    private TextView currentFactsText;
    private TextView historyText;
    private TextView feedbackText;

    private WorldMemoryScreen(Context context, WorldMemory savedMemory, Listener listener) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = new WorldMemoryEngine(Objects.requireNonNull(savedMemory));
    }

    public static android.view.View create(
            Context context,
            WorldMemory savedMemory,
            Listener listener
    ) {
        return new WorldMemoryScreen(context, savedMemory, listener).create();
    }

    private android.view.View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 24));

        root.addView(UiKit.title(context, "Memória do mundo"));
        root.addView(UiKit.subtitle(
                context,
                "Registro persistente • laboratório do Módulo 6"
        ));

        addSummaryCard(root);
        addFeedbackCard(root);
        addActions(root);
        addFactsCard(root);
        addHistoryCard(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        return scroll;
    }

    private void addSummaryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Estado persistido"));
        summaryText = UiKit.body(context, "");
        card.addView(summaryText);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Última operação"));
        feedbackText = UiKit.body(
                context,
                "Registre um acontecimento. Repetições idênticas não criam entradas duplicadas."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addActions(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Acontecimentos de prova"));
        card.addView(UiKit.muted(
                context,
                "Estes fatos validam o motor; não são a campanha definitiva. Cada botão grava no save local."
        ));
        addActionButton(card, "NPC • confirmar Iara viva", () -> engine.recordNpcStatus(
                WorldMemoryDemoFactory.ALIVE_NPC_ID,
                NpcStatus.ALIVE,
                WorldMemoryDemoFactory.SOURCE_ID,
                "A vigia Iara sobreviveu à crise da ponte."
        ));
        addActionButton(card, "NPC • registrar Orrin morto", () -> engine.recordNpcStatus(
                WorldMemoryDemoFactory.DEAD_NPC_ID,
                NpcStatus.DEAD,
                WorldMemoryDemoFactory.SOURCE_ID,
                "O mensageiro Orrin morreu antes de revelar seu contratante."
        ));
        addActionButton(card, "Cidade • salvar Travessia da Lanterna", () -> engine.recordCityStatus(
                WorldMemoryDemoFactory.SAVED_CITY_ID,
                CityStatus.SAVED,
                WorldMemoryDemoFactory.SOURCE_ID,
                "A Travessia da Lanterna foi salva e voltou a receber viajantes."
        ));
        addActionButton(card, "Cidade • registrar Cinzavela destruída", () -> engine.recordCityStatus(
                WorldMemoryDemoFactory.DESTROYED_CITY_ID,
                CityStatus.DESTROYED,
                WorldMemoryDemoFactory.SOURCE_ID,
                "Cinzavela foi destruída durante a retirada dos conspiradores."
        ));
        addActionButton(card, "Missão • concluir a crise da ponte", () -> engine.completeQuest(
                WorldMemoryDemoFactory.QUEST_ID,
                "evidence",
                WorldMemoryDemoFactory.SOURCE_ID,
                "A crise da ponte foi concluída com provas da falsificação."
        ));
        addActionButton(card, "Facção • marcar a Conspiração como inimiga", () -> engine.markFactionEnemy(
                WorldMemoryDemoFactory.ENEMY_FACTION_ID,
                WorldMemoryDemoFactory.SOURCE_ID,
                "A Conspiração do Selo Partido passou a tratar o personagem como inimigo."
        ));
        addActionButton(card, "Relação • registrar a traição de Sera", () -> engine.recordBetrayal(
                WorldMemoryDemoFactory.BETRAYED_CHARACTER_ID,
                WorldMemoryDemoFactory.SOURCE_ID,
                "A confiança da mercadora Sera foi traída diante do conselho."
        ));
        addActionButton(card, "Item • encontrar o molde do selo", () -> engine.recordItemFound(
                WorldMemoryDemoFactory.FOUND_ITEM_ID,
                WorldMemoryDemoFactory.SOURCE_ID,
                "O molde usado para forjar o selo foi encontrado."
        ));
        addActionButton(card, "Decisão • reabrir a ponte com provas", () -> engine.recordImportantDecision(
                WorldMemoryDemoFactory.DECISION_ID,
                "reopen-with-evidence",
                WorldMemoryDemoFactory.SOURCE_ID,
                "O personagem decidiu reabrir a ponte apresentando as provas."
        ));

        Button all = UiKit.primaryButton(context, "Registrar todo o conjunto de prova");
        all.setOnClickListener(view -> populateAll());
        card.addView(all);

        Button conflict = UiKit.dangerButton(context, "Testar proteção contra contradição");
        conflict.setOnClickListener(view -> testContradiction());
        card.addView(conflict);
        root.addView(card);
    }

    private void addFactsCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Fatos atuais consultáveis"));
        currentFactsText = UiKit.body(context, "");
        card.addView(currentFactsText);
        root.addView(card);
    }

    private void addHistoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Histórico imutável"));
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

    private void addActionButton(
            LinearLayout container,
            String label,
            Supplier<WorldMemoryUpdate> operation
    ) {
        Button button = UiKit.secondaryButton(context, label);
        button.setOnClickListener(view -> apply(operation.get()));
        container.addView(button);
    }

    private void apply(WorldMemoryUpdate update) {
        feedbackText.setText(update.getMessage());
        feedbackText.setTextColor(update.isAccepted()
                ? update.isChanged() ? UiKit.successColor(context) : UiKit.primaryColor(context)
                : UiKit.dangerColor(context));
        if (update.isChanged()) listener.onMemoryChanged(update.getMemory());
        refresh();
    }

    private void populateAll() {
        List<WorldMemoryUpdate> updates = WorldMemoryDemoFactory.populate(engine);
        long changed = updates.stream().filter(WorldMemoryUpdate::isChanged).count();
        long rejected = updates.stream().filter(update -> !update.isAccepted()).count();
        if (changed > 0) listener.onMemoryChanged(engine.getMemory());
        feedbackText.setText(
                changed + " novo(s) acontecimento(s); "
                        + (updates.size() - changed - rejected) + " já registrado(s); "
                        + rejected + " conflito(s)."
        );
        feedbackText.setTextColor(
                rejected > 0 ? UiKit.dangerColor(context) : UiKit.successColor(context)
        );
        refresh();
    }

    private void testContradiction() {
        WorldMemoryUpdate death = engine.recordNpcStatus(
                WorldMemoryDemoFactory.DEAD_NPC_ID,
                NpcStatus.DEAD,
                WorldMemoryDemoFactory.SOURCE_ID,
                "O mensageiro Orrin morreu antes de revelar seu contratante."
        );
        if (death.isChanged()) listener.onMemoryChanged(death.getMemory());
        WorldMemoryUpdate conflict = engine.recordNpcStatus(
                WorldMemoryDemoFactory.DEAD_NPC_ID,
                NpcStatus.ALIVE,
                "module-6-conflict-check",
                "Uma fonte contraditória alegou que Orrin estava vivo."
        );
        apply(conflict);
    }

    private void refresh() {
        WorldMemory memory = engine.getMemory();
        summaryText.setText(
                memory.getFactCount() + " fato(s) atual(is) • "
                        + memory.getHistory().size() + " acontecimento(s) no histórico\n"
                        + "Próxima sequência: #" + memory.getNextSequence()
        );
        currentFactsText.setText(formatFacts(memory));
        historyText.setText(formatHistory(memory));
    }

    private String formatFacts(WorldMemory memory) {
        if (memory.getFactCount() == 0) {
            return "Nenhum fato foi registrado. O mundo começa sem pressupor destinos.";
        }
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, NpcStatus> entry : memory.getNpcStatuses().entrySet()) {
            lines.add("NPC • " + label(entry.getKey()) + ": " + entry.getValue().getDisplayName());
        }
        for (Map.Entry<String, CityStatus> entry : memory.getCityStatuses().entrySet()) {
            lines.add("Cidade • " + label(entry.getKey()) + ": " + entry.getValue().getDisplayName());
        }
        for (Map.Entry<String, QuestProgress> entry : memory.getQuests().entrySet()) {
            String outcome = entry.getValue().getOutcomeId().isEmpty()
                    ? ""
                    : " — " + entry.getValue().getOutcomeId();
            lines.add("Missão • " + label(entry.getKey()) + ": "
                    + entry.getValue().getStatus().getDisplayName() + outcome);
        }
        for (String id : memory.getEnemyFactionIds()) lines.add("Facção inimiga • " + label(id));
        for (String id : memory.getBetrayedCharacterIds()) lines.add("Traição • " + label(id));
        for (String id : memory.getFoundItemIds()) lines.add("Item encontrado • " + label(id));
        for (Map.Entry<String, ImportantDecision> entry : memory.getImportantDecisions().entrySet()) {
            lines.add("Decisão • " + label(entry.getKey()) + ": " + entry.getValue().getSummary());
        }
        return String.join("\n", lines);
    }

    private String formatHistory(WorldMemory memory) {
        if (memory.getHistory().isEmpty()) {
            return "O histórico ainda está vazio.";
        }
        StringBuilder text = new StringBuilder();
        List<WorldMemoryEvent> history = memory.getHistory();
        for (int index = history.size() - 1; index >= 0; index--) {
            WorldMemoryEvent event = history.get(index);
            if (text.length() > 0) text.append("\n\n");
            text.append('#').append(event.getSequence())
                    .append(" • ").append(event.getType().getDisplayName())
                    .append(" • ").append(label(event.getSubjectId()))
                    .append('\n').append(event.getSummary())
                    .append("\nEstado: ")
                    .append(event.getPreviousValue().isEmpty() ? "não registrado" : event.getPreviousValue())
                    .append(" → ").append(event.getNewValue());
        }
        return text.toString();
    }

    private String label(String id) {
        if (WorldMemoryDemoFactory.ALIVE_NPC_ID.equals(id)) return "Vigia Iara";
        if (WorldMemoryDemoFactory.DEAD_NPC_ID.equals(id)) return "Mensageiro Orrin";
        if (WorldMemoryDemoFactory.SAVED_CITY_ID.equals(id)) return "Travessia da Lanterna";
        if (WorldMemoryDemoFactory.DESTROYED_CITY_ID.equals(id)) return "Cinzavela";
        if (WorldMemoryDemoFactory.QUEST_ID.equals(id)) return "Crise da Ponte";
        if (WorldMemoryDemoFactory.ENEMY_FACTION_ID.equals(id)) return "Conspiração do Selo Partido";
        if (WorldMemoryDemoFactory.BETRAYED_CHARACTER_ID.equals(id)) return "Mercadora Sera";
        if (WorldMemoryDemoFactory.FOUND_ITEM_ID.equals(id)) return "Molde do Selo Falso";
        if (WorldMemoryDemoFactory.DECISION_ID.equals(id)) return "Veredito da Ponte";
        return id;
    }
}
