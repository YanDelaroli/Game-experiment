package com.yandelaroli.rpgsolo.feature.settings;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import com.yandelaroli.rpgsolo.core.ui.UiAccessibilitySettings;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class InterfaceSettingsScreen {
    public interface Listener {
        void onSettingsChanged(UiAccessibilitySettings settings);
        void onBack();
    }

    private InterfaceSettingsScreen() {}

    public static View create(
            Context context,
            UiAccessibilitySettings settings,
            Listener listener
    ) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.addView(UiKit.title(context, "Interface e acessibilidade"));
        root.addView(UiKit.subtitle(context, "Preferências locais aplicadas a todas as telas"));

        LinearLayout sizeCard = UiKit.card(context);
        sizeCard.addView(UiKit.sectionTitle(context, "Tamanho do texto"));
        sizeCard.addView(UiKit.muted(
                context,
                "A alteração também amplia botões, rótulos, diálogos e o diário."
        ));
        for (UiAccessibilitySettings.TextScale scale :
                UiAccessibilitySettings.TextScale.values()) {
            boolean selected = settings.getTextScale() == scale;
            Button button = selected
                    ? UiKit.primaryButton(context, scale.getDisplayName() + " • selecionado")
                    : UiKit.secondaryButton(context, scale.getDisplayName());
            button.setContentDescription(
                    "Texto " + scale.getDisplayName() + (selected ? ", selecionado" : "")
            );
            button.setOnClickListener(view -> listener.onSettingsChanged(
                    settings.withTextScale(scale)
            ));
            sizeCard.addView(button);
        }
        root.addView(sizeCard);

        LinearLayout contrastCard = UiKit.card(context);
        contrastCard.addView(UiKit.sectionTitle(context, "Contraste"));
        contrastCard.addView(UiKit.body(
                context,
                settings.isHighContrast()
                        ? "Alto contraste está ativado."
                        : "A paleta padrão está ativada."
        ));
        Button contrast = UiKit.primaryButton(
                context,
                settings.isHighContrast() ? "Desativar alto contraste" : "Ativar alto contraste"
        );
        contrast.setOnClickListener(view -> listener.onSettingsChanged(
                settings.withHighContrast(!settings.isHighContrast())
        ));
        contrastCard.addView(contrast);
        root.addView(contrastCard);

        LinearLayout preview = UiKit.card(context);
        preview.addView(UiKit.sectionTitle(context, "Prévia"));
        preview.addView(UiKit.body(
                context,
                "Texto principal para decisões, descrições de missão e resultados de ações."
        ));
        preview.addView(UiKit.muted(
                context,
                "Texto secundário continua legível sem esconder informações essenciais."
        ));
        root.addView(preview);

        LinearLayout accessibility = UiKit.card(context);
        accessibility.addView(UiKit.sectionTitle(context, "Leitores de tela e toque"));
        accessibility.addView(UiKit.body(
                context,
                "Títulos são marcados como cabeçalhos, botões possuem descrição textual e " +
                        "alvos interativos respeitam o mínimo de 48 dp. Mapas e arenas mantêm " +
                        "alternativas em texto e controles por botões."
        ));
        root.addView(accessibility);

        Button back = UiKit.primaryButton(context, "Voltar");
        back.setOnClickListener(view -> listener.onBack());
        root.addView(back);

        scroll.addView(root);
        return scroll;
    }
}
