package com.yandelaroli.rpgsolo.feature.journal;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.journal.QuestJournal;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalAssembler;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalEntry;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalFilter;
import com.yandelaroli.rpgsolo.core.journal.QuestJournalState;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;

public final class QuestJournalScreen {
    public interface Listener {
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final QuestJournal journal;
    private QuestJournalFilter filter = QuestJournalFilter.ALL;
    private LinearLayout filterContainer;
    private LinearLayout entriesContainer;

    public QuestJournalScreen(Context context, QuestJournal journal) {
        this.context = context;
        this.journal = journal;
    }

    public View create(Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Diário de missões"));
        root.addView(UiKit.subtitle(
                context,
                journal.getTotalCount() + " registradas • " + journal.getActionableCount() +
                        " ativas • " + journal.getResolvedCount() + " resolvidas"
        ));

        LinearLayout explanation = UiKit.card(context);
        explanation.addView(UiKit.sectionTitle(context, "Jornada reunida"));
        explanation.addView(UiKit.body(
                context,
                "Missões narrativas, fatos do mundo e tarefas de facção aparecem juntas, " +
                        "mas conservam escopos e estados independentes."
        ));
        root.addView(explanation);

        filterContainer = UiKit.card(context);
        filterContainer.addView(UiKit.sectionTitle(context, "Filtrar"));
        root.addView(filterContainer);

        entriesContainer = new LinearLayout(context);
        entriesContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(entriesContainer);

        Button game = UiKit.primaryButton(context, "Voltar ao acampamento");
        game.setOnClickListener(view -> listener.onBackToGame());
        root.addView(game);
        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);

        refresh();
        scroll.addView(root);
        return scroll;
    }

    private void refresh() {
        refreshFilters();
        refreshEntries();
    }

    private void refreshFilters() {
        filterContainer.removeViews(1, Math.max(0, filterContainer.getChildCount() - 1));
        for (QuestJournalFilter option : QuestJournalFilter.values()) {
            String count = " (" + journal.filter(option).size() + ")";
            Button button = option == filter
                    ? UiKit.primaryButton(context, option.getDisplayName() + count)
                    : UiKit.secondaryButton(context, option.getDisplayName() + count);
            button.setContentDescription(
                    "Filtro " + option.getDisplayName() + count +
                            (option == filter ? ", selecionado" : "")
            );
            button.setOnClickListener(view -> {
                filter = option;
                refresh();
                entriesContainer.announceForAccessibility(
                        journal.filter(filter).size() + " missões exibidas"
                );
            });
            filterContainer.addView(button);
        }
    }

    private void refreshEntries() {
        entriesContainer.removeAllViews();
        List<QuestJournalEntry> entries = journal.filter(filter);
        if (entries.isEmpty()) {
            LinearLayout empty = UiKit.card(context);
            empty.addView(UiKit.sectionTitle(context, "Nenhuma missão neste filtro"));
            empty.addView(UiKit.muted(
                    context,
                    journal.getTotalCount() == 0
                            ? "Inicie a narrativa, registre acontecimentos ou conheça facções para preencher o diário."
                            : "Escolha outro filtro para consultar o restante da jornada."
            ));
            entriesContainer.addView(empty);
            return;
        }
        for (QuestJournalEntry entry : entries) entriesContainer.addView(entryCard(entry));
    }

    private View entryCard(QuestJournalEntry entry) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, entry.getTitle()));
        TextView status = UiKit.body(
                context,
                entry.getScope().getDisplayName() + " • " + entry.getState().getDisplayName()
        );
        status.setTextColor(statusColor(entry.getState()));
        card.addView(status);
        card.addView(UiKit.muted(context, entry.getContext()));
        if (!entry.getOutcomeId().isEmpty()) {
            card.addView(UiKit.body(
                    context,
                    "Desfecho: " + QuestJournalAssembler.humanize(entry.getOutcomeId())
            ));
        }
        card.setContentDescription(
                entry.getTitle() + ". " + entry.getScope().getDisplayName() + ". " +
                        entry.getState().getDisplayName() + ". " + entry.getContext()
        );
        return card;
    }

    private int statusColor(QuestJournalState state) {
        if (state == QuestJournalState.COMPLETED) return UiKit.successColor(context);
        if (state == QuestJournalState.FAILED || state == QuestJournalState.EXCLUDED) {
            return UiKit.dangerColor(context);
        }
        if (state.isActionable()) return UiKit.primaryColor(context);
        return UiKit.mutedColor(context);
    }
}
