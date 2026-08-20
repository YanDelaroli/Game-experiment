package com.yandelaroli.rpgsolo.feature.game;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.WorldPosition;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

public final class GameScreen {
    public interface Listener {
        void onPositionChanged(WorldPosition position);
        void onOpenCharacterSheet();
        void onOpenRules();
        void onOpenCombat();
        void onOpenExploration();
        void onOpenCampaign();
        void onOpenNarrative();
        void onOpenWorldMemory();
        void onOpenNpcs();
        void onOpenFactions();
        void onOpenInventory();
        void onOpenProgression();
        void onOpenProcedural();
        void onOpenStorage();
        void onOpenQuestJournal();
        void onOpenInterfaceSettings();
        void onSaveRequested();
        void onBackToMenu();
    }

    private GameScreen() {}

    public static View create(Context context, SaveGame saveGame, Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 24));

        root.addView(UiKit.title(context, "Acampamento"));
        TextView status = UiKit.subtitle(
                context,
                saveGame.getCharacter().getName() + " • Vida "
                        + saveGame.getCharacter().getCurrentHealth() + "/" + saveGame.getCharacter().getMaxHealth()
                        + " • Energia " + saveGame.getCharacter().getCurrentEnergy() + "/" + saveGame.getCharacter().getMaxEnergy()
        );
        root.addView(status);

        WorldCanvasView world = new WorldCanvasView(
                context,
                saveGame.getPosition(),
                saveGame.getCharacter().getAppearance(),
                listener::onPositionChanged
        );
        LinearLayout.LayoutParams worldParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, UiKit.dp(context, 300));
        worldParams.setMargins(0, 0, 0, UiKit.dp(context, 10));
        world.setLayoutParams(worldParams);
        root.addView(world);

        TextView positionText = UiKit.muted(
                context,
                "Posição: " + (saveGame.getPosition().getX() + 1) + ", " + (saveGame.getPosition().getY() + 1)
        );
        positionText.setGravity(Gravity.CENTER_HORIZONTAL);
        positionText.setContentDescription(positionText.getText());
        root.addView(positionText);

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER_HORIZONTAL);
        Button up = directionButton(context, "▲", "Mover para cima");
        up.setOnClickListener(view -> {
            world.move(0, -1);
            updatePositionLabel(positionText, world, saveGame, 0, -1);
        });
        controls.addView(up);

        LinearLayout middle = new LinearLayout(context);
        middle.setGravity(Gravity.CENTER);
        Button left = directionButton(context, "◀", "Mover para a esquerda");
        Button down = directionButton(context, "▼", "Mover para baixo");
        Button right = directionButton(context, "▶", "Mover para a direita");
        left.setOnClickListener(view -> {
            world.move(-1, 0);
            updatePositionLabel(positionText, world, saveGame, -1, 0);
        });
        down.setOnClickListener(view -> {
            world.move(0, 1);
            updatePositionLabel(positionText, world, saveGame, 0, 1);
        });
        right.setOnClickListener(view -> {
            world.move(1, 0);
            updatePositionLabel(positionText, world, saveGame, 1, 0);
        });
        middle.addView(left);
        middle.addView(down);
        middle.addView(right);
        controls.addView(middle);
        root.addView(controls);

        LinearLayout noteCard = UiKit.card(context);
        noteCard.addView(UiKit.body(context, "Use este painel para acessar os sistemas da jornada. O mapa regional e os eventos de viagem ficam em Exploração."));
        root.addView(noteCard);

        LinearLayout journeyCard = UiKit.card(context);
        journeyCard.addView(UiKit.sectionTitle(context, "Jornada"));
        Button explorationButton = UiKit.primaryButton(context, "Explorar o mapa da Fronteira");
        explorationButton.setOnClickListener(view -> listener.onOpenExploration());
        journeyCard.addView(explorationButton);

        String campaignLabel = saveGame.getCampaignProgress().isStarted()
                ? saveGame.getCampaignProgress().isComplete()
                    ? "Rever final de O Véu de Cinzas"
                    : "Continuar campanha: O Véu de Cinzas"
                : "Iniciar campanha: O Véu de Cinzas";
        Button campaignButton = UiKit.primaryButton(context, campaignLabel);
        campaignButton.setOnClickListener(view -> listener.onOpenCampaign());
        journeyCard.addView(campaignButton);

        Button narrativeButton = UiKit.secondaryButton(context, "Abrir ensaio narrativo de teste");
        narrativeButton.setOnClickListener(view -> listener.onOpenNarrative());
        journeyCard.addView(narrativeButton);

        Button journalButton = UiKit.primaryButton(context, "Abrir diário de missões");
        journalButton.setOnClickListener(view -> listener.onOpenQuestJournal());
        journeyCard.addView(journalButton);

        Button combatButton = UiKit.secondaryButton(context, "Entrar na arena de combate");
        combatButton.setOnClickListener(view -> listener.onOpenCombat());
        journeyCard.addView(combatButton);
        root.addView(journeyCard);

        LinearLayout worldCard = UiKit.card(context);
        worldCard.addView(UiKit.sectionTitle(context, "Mundo e relações"));
        Button worldMemoryButton = UiKit.primaryButton(context, "Abrir a memória do mundo");
        worldMemoryButton.setOnClickListener(view -> listener.onOpenWorldMemory());
        worldCard.addView(worldMemoryButton);

        Button npcButton = UiKit.primaryButton(context, "Conhecer NPCs e companheiros");
        npcButton.setOnClickListener(view -> listener.onOpenNpcs());
        worldCard.addView(npcButton);

        Button factionButton = UiKit.primaryButton(context, "Abrir facções e política");
        factionButton.setOnClickListener(view -> listener.onOpenFactions());
        worldCard.addView(factionButton);

        Button proceduralButton = UiKit.secondaryButton(context, "Abrir oficina procedural");
        proceduralButton.setOnClickListener(view -> listener.onOpenProcedural());
        worldCard.addView(proceduralButton);
        root.addView(worldCard);

        LinearLayout characterCard = UiKit.card(context);
        characterCard.addView(UiKit.sectionTitle(context, "Personagem"));
        Button inventoryButton = UiKit.primaryButton(context, "Abrir inventário e equipamentos");
        inventoryButton.setOnClickListener(view -> listener.onOpenInventory());
        characterCard.addView(inventoryButton);

        Button progressionButton = UiKit.primaryButton(context, "Evoluir personagem");
        progressionButton.setOnClickListener(view -> listener.onOpenProgression());
        characterCard.addView(progressionButton);

        Button sheetButton = UiKit.secondaryButton(context, "Abrir ficha do personagem");
        sheetButton.setOnClickListener(view -> listener.onOpenCharacterSheet());
        characterCard.addView(sheetButton);
        root.addView(characterCard);

        LinearLayout systemCard = UiKit.card(context);
        systemCard.addView(UiKit.sectionTitle(context, "Sistema"));
        Button rulesButton = UiKit.secondaryButton(context, "Testar ações e dados");
        rulesButton.setOnClickListener(view -> listener.onOpenRules());
        systemCard.addView(rulesButton);

        Button storageButton = UiKit.secondaryButton(context, "Inspecionar banco offline");
        storageButton.setOnClickListener(view -> listener.onOpenStorage());
        systemCard.addView(storageButton);

        Button interfaceButton = UiKit.secondaryButton(context, "Interface e acessibilidade");
        interfaceButton.setOnClickListener(view -> listener.onOpenInterfaceSettings());
        systemCard.addView(interfaceButton);

        Button saveButton = UiKit.secondaryButton(context, "Salvar agora");
        saveButton.setOnClickListener(view -> listener.onSaveRequested());
        systemCard.addView(saveButton);

        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        systemCard.addView(menuButton);
        root.addView(systemCard);

        scroll.addView(root);
        return scroll;
    }

    private static Button directionButton(Context context, String text, String contentDescription) {
        Button button = UiKit.secondaryButton(context, text);
        button.setTextSize(UiKit.scaledSp(context, 20));
        button.setContentDescription(contentDescription);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(UiKit.dp(context, 62), UiKit.dp(context, 54));
        params.setMargins(UiKit.dp(context, 3), UiKit.dp(context, 2), UiKit.dp(context, 3), UiKit.dp(context, 2));
        button.setLayoutParams(params);
        return button;
    }

    private static void updatePositionLabel(
            TextView label,
            WorldCanvasView world,
            SaveGame initialSave,
            int deltaX,
            int deltaY
    ) {
        // A posição definitiva é mantida pela sessão; este cálculo apenas atualiza o retorno visual imediato.
        WorldPosition initial = initialSave.getPosition();
        String current = label.getText().toString();
        int[] parsed = parsePosition(current, initial);
        int x = Math.max(0, Math.min(WorldCanvasView.GRID_COLUMNS - 1, parsed[0] + deltaX));
        int y = Math.max(0, Math.min(WorldCanvasView.GRID_ROWS - 1, parsed[1] + deltaY));
        label.setText("Posição: " + (x + 1) + ", " + (y + 1));
    }

    private static int[] parsePosition(String label, WorldPosition fallback) {
        try {
            String values = label.substring(label.indexOf(':') + 1).trim();
            String[] parts = values.split(",");
            return new int[]{Integer.parseInt(parts[0].trim()) - 1, Integer.parseInt(parts[1].trim()) - 1};
        } catch (RuntimeException ignored) {
            return new int[]{fallback.getX(), fallback.getY()};
        }
    }
}
