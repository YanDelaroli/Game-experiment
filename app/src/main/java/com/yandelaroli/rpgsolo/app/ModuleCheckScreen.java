package com.yandelaroli.rpgsolo.app;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;

final class ModuleCheckScreen {
    static final class Result {
        final String name;
        final boolean passed;
        final String detail;

        Result(String name, boolean passed, String detail) {
            this.name = name;
            this.passed = passed;
            this.detail = detail;
        }
    }

    private ModuleCheckScreen() {}

    static View loading(Context context, Runnable onBack) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Verificação dos Módulos 1 a 19"));
        root.addView(UiKit.subtitle(context, "Executando testes locais…"));
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.body(context, "Validando personagem, cabelo adaptativo, avatar animado, árvores opacas, terreno texturizado, fogueira detalhada, marcos isométricos, colisões do cenário, progressão, regras, combate, exploração, cinco finais, migração de saves, decisões irreversíveis, arte, áudio, memória, NPCs, facções, inventário, geração procedural, diário, acessibilidade, SQLite v2 e modo offline."));
        root.addView(card);
        addBackButton(context, root, onBack);
        scroll.addView(root);
        return scroll;
    }

    static View results(Context context, List<Result> results, Runnable onRetry, Runnable onBack) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Verificação dos Módulos 1 a 19"));

        long passedCount = results.stream().filter(result -> result.passed).count();
        TextView summary = UiKit.subtitle(context, passedCount + " de " + results.size() + " verificações aprovadas");
        summary.setTextColor(
                passedCount == results.size()
                        ? UiKit.successColor(context)
                        : UiKit.dangerColor(context)
        );
        root.addView(summary);

        for (Result result : results) {
            LinearLayout card = UiKit.card(context);
            TextView title = UiKit.sectionTitle(context, (result.passed ? "✓  " : "✕  ") + result.name);
            title.setTextColor(
                    result.passed ? UiKit.successColor(context) : UiKit.dangerColor(context)
            );
            card.addView(title);
            card.addView(UiKit.body(context, result.detail));
            root.addView(card);
        }

        Button retry = UiKit.secondaryButton(context, "Executar novamente");
        retry.setOnClickListener(view -> onRetry.run());
        root.addView(retry);
        addBackButton(context, root, onBack);
        scroll.addView(root);
        return scroll;
    }

    private static void addBackButton(Context context, LinearLayout root, Runnable onBack) {
        Button back = UiKit.primaryButton(context, "Voltar ao menu");
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(view -> onBack.run());
        root.addView(back);
    }
}
