package com.yandelaroli.rpgsolo.feature.storage;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.data.OfflineStorageReport;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.Map;

/** Inspetor somente leitura que torna o banco e a migração testáveis sem ferramentas externas. */
public final class StorageScreen {
    public interface Listener {
        void onRevalidate();
        void onBackToGame();
        void onBackToMenu();
    }

    private StorageScreen() {}

    public static View loading(Context context, Runnable onBack) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Banco offline"));
        root.addView(UiKit.subtitle(context, "Validando payload e índices locais…"));
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.body(
                context,
                "A leitura ocorre apenas no SQLite deste aparelho e não usa internet."
        ));
        root.addView(card);
        Button back = UiKit.secondaryButton(context, "Voltar ao acampamento");
        back.setOnClickListener(view -> onBack.run());
        root.addView(back);
        scroll.addView(root);
        return scroll;
    }

    public static View create(
            Context context,
            OfflineStorageReport report,
            Listener listener
    ) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Banco offline"));

        TextView status = UiKit.subtitle(
                context,
                report.isHealthy() ? "✓ Save e índices coerentes" : "✕ Revisão necessária"
        );
        status.setTextColor(
                report.isHealthy() ? UiKit.successColor(context) : UiKit.dangerColor(context)
        );
        root.addView(status);

        LinearLayout versionCard = UiKit.card(context);
        versionCard.addView(UiKit.sectionTitle(context, "Contrato de persistência"));
        versionCard.addView(UiKit.body(
                context,
                "SQLite v" + report.getDatabaseVersion() +
                        " • projeção v" + report.getProjectionVersion() +
                        "\nPayload canônico: schema 10, compatível com schemas 1 a 9" +
                        "\nSlot: " + report.getSlotId()
        ));
        root.addView(versionCard);

        LinearLayout recordsCard = UiKit.card(context);
        recordsCard.addView(UiKit.sectionTitle(context, "Registros indexados"));
        for (Map.Entry<String, Integer> entry : report.getRecordCounts().entrySet()) {
            recordsCard.addView(UiKit.body(
                    context,
                    label(entry.getKey()) + ": " + entry.getValue()
            ));
        }
        root.addView(recordsCard);

        LinearLayout migrationCard = UiKit.card(context);
        migrationCard.addView(UiKit.sectionTitle(context, "Migração segura v1 → v2"));
        migrationCard.addView(UiKit.body(
                context,
                "O save JSON não é reescrito durante a atualização. Tabelas relacionais são " +
                        "adicionadas e reconstruídas a partir do payload; cada salvamento atualiza " +
                        "payload e índices na mesma transação."
        ));
        root.addView(migrationCard);

        if (!report.getValidationIssues().isEmpty()) {
            LinearLayout issuesCard = UiKit.card(context);
            issuesCard.addView(UiKit.sectionTitle(context, "Divergências"));
            for (String issue : report.getValidationIssues()) {
                TextView text = UiKit.body(context, "• " + issue);
                text.setTextColor(UiKit.dangerColor(context));
                issuesCard.addView(text);
            }
            root.addView(issuesCard);
        }

        Button revalidate = UiKit.primaryButton(context, "Validar novamente");
        revalidate.setOnClickListener(view -> listener.onRevalidate());
        root.addView(revalidate);
        Button back = UiKit.secondaryButton(context, "Voltar ao acampamento");
        back.setOnClickListener(view -> listener.onBackToGame());
        root.addView(back);
        Button menu = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menu.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menu);

        scroll.addView(root);
        return scroll;
    }

    private static String label(String category) {
        switch (category) {
            case OfflineStorageReport.CHARACTERS: return "Personagem";
            case OfflineStorageReport.INVENTORY_ITEMS: return "Itens do inventário";
            case OfflineStorageReport.EQUIPMENT_SLOTS: return "Slots equipados";
            case OfflineStorageReport.WORLD_FACTS: return "Fatos do mundo";
            case OfflineStorageReport.NPCS: return "NPCs";
            case OfflineStorageReport.QUESTS: return "Missões";
            case OfflineStorageReport.FACTIONS: return "Facções";
            case OfflineStorageReport.HISTORY: return "Eventos e decisões";
            default: return category;
        }
    }
}
