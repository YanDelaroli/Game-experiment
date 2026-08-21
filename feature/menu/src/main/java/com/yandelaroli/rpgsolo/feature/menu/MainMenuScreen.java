package com.yandelaroli.rpgsolo.feature.menu;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.ui.UiKit;
import com.yandelaroli.rpgsolo.core.media.FantasyArt;

public final class MainMenuScreen {
    public interface Listener {
        void onNewGame();
        void onContinueGame();
        void onDeleteSave();
        void onRunModuleChecks();
        void onOpenInterfaceSettings();
    }

    private MainMenuScreen() {}

    public static View create(Context context, boolean hasSave, String saveSummary, Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(UiKit.spacer(context, 10));

        ImageView campaignArt = new ImageView(context);
        campaignArt.setImageResource(FantasyArt.campaignHeaderResource());
        campaignArt.setScaleType(ImageView.ScaleType.CENTER_CROP);
        campaignArt.setAdjustViewBounds(false);
        campaignArt.setContentDescription(
                "A Fronteira do Véu vista do Farol de Âmbar em perspectiva isométrica"
        );
        campaignArt.setBackground(UiKit.tintedBackground(
                context, UiKit.surfaceColor(context), UiKit.primaryDarkColor(context), 14
        ));
        campaignArt.setClipToOutline(true);
        LinearLayout.LayoutParams artParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 190)
        );
        artParams.setMargins(0, 0, 0, UiKit.dp(context, 12));
        campaignArt.setLayoutParams(artParams);
        root.addView(campaignArt);

        TextView emblem = UiKit.title(context, "✦");
        emblem.setTextSize(UiKit.scaledSp(context, 52));
        emblem.setTextColor(UiKit.primaryColor(context));
        root.addView(emblem);
        root.addView(UiKit.title(context, "RPG SOLO OFFLINE"));
        root.addView(UiKit.subtitle(context, "O Véu de Cinzas • Entrega 17"));

        LinearLayout statusCard = UiKit.card(context);
        statusCard.addView(UiKit.sectionTitle(context, hasSave ? "Jornada encontrada" : "Nenhuma jornada iniciada"));
        statusCard.addView(UiKit.body(context, hasSave
                ? saveSummary
                : "Crie um personagem e explore a base 2.5D totalmente sem internet."));
        root.addView(statusCard);

        Button continueButton = UiKit.primaryButton(context, "Continuar");
        continueButton.setEnabled(hasSave);
        continueButton.setAlpha(hasSave ? 1f : 0.45f);
        continueButton.setOnClickListener(view -> listener.onContinueGame());
        root.addView(continueButton);

        Button newGameButton = UiKit.secondaryButton(context, hasSave ? "Criar novo personagem" : "Criar personagem");
        newGameButton.setOnClickListener(view -> listener.onNewGame());
        root.addView(newGameButton);

        Button settingsButton = UiKit.secondaryButton(context, "Interface e acessibilidade");
        settingsButton.setOnClickListener(view -> listener.onOpenInterfaceSettings());
        root.addView(settingsButton);

        Button checkButton = UiKit.secondaryButton(context, "Verificar os Módulos 1 a 17");
        checkButton.setOnClickListener(view -> listener.onRunModuleChecks());
        root.addView(checkButton);

        if (hasSave) {
            Button deleteButton = UiKit.dangerButton(context, "Apagar save local");
            deleteButton.setOnClickListener(view -> listener.onDeleteSave());
            root.addView(deleteButton);
        }

        root.addView(UiKit.spacer(context, 20));
        TextView offline = UiKit.muted(context, "Sem conta • Sem anúncios • Sem permissão de internet");
        offline.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(offline);

        scroll.addView(root);
        return scroll;
    }
}
