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
        void onOpenNarrative();
        void onOpenWorldMemory();
        void onOpenNpcs();
        void onOpenFactions();
        void onOpenInventory();
        void onOpenProgression();
        void onOpenProcedural();
        void onOpenStorage();
        void onSaveRequested();
        void onBackToMenu();
    }

    private GameScreen() {}

    public static View create(Context context, SaveGame saveGame, Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 24));

        root.addView(UiKit.title(context, "Acampamento de teste"));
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
        root.addView(positionText);

        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER_HORIZONTAL);
        Button up = directionButton(context, "▲");
        up.setOnClickListener(view -> {
            world.move(0, -1);
            updatePositionLabel(positionText, world, saveGame, 0, -1);
        });
        controls.addView(up);

        LinearLayout middle = new LinearLayout(context);
        middle.setGravity(Gravity.CENTER);
        Button left = directionButton(context, "◀");
        Button down = directionButton(context, "▼");
        Button right = directionButton(context, "▶");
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
        noteCard.addView(UiKit.body(context, "Este acampamento preserva a cena 2D dos primeiros módulos. O mapa regional, os locais e os eventos de viagem agora ficam na tela de exploração."));
        root.addView(noteCard);

        Button explorationButton = UiKit.primaryButton(context, "Explorar o mapa da Fronteira");
        explorationButton.setOnClickListener(view -> listener.onOpenExploration());
        root.addView(explorationButton);

        Button narrativeButton = UiKit.primaryButton(context, "Iniciar o ensaio narrativo");
        narrativeButton.setOnClickListener(view -> listener.onOpenNarrative());
        root.addView(narrativeButton);

        Button worldMemoryButton = UiKit.primaryButton(context, "Abrir a memória do mundo");
        worldMemoryButton.setOnClickListener(view -> listener.onOpenWorldMemory());
        root.addView(worldMemoryButton);

        Button npcButton = UiKit.primaryButton(context, "Conhecer NPCs e companheiros");
        npcButton.setOnClickListener(view -> listener.onOpenNpcs());
        root.addView(npcButton);

        Button factionButton = UiKit.primaryButton(context, "Abrir facções e política");
        factionButton.setOnClickListener(view -> listener.onOpenFactions());
        root.addView(factionButton);

        Button inventoryButton = UiKit.primaryButton(context, "Abrir inventário e equipamentos");
        inventoryButton.setOnClickListener(view -> listener.onOpenInventory());
        root.addView(inventoryButton);

        Button progressionButton = UiKit.primaryButton(context, "Evoluir personagem");
        progressionButton.setOnClickListener(view -> listener.onOpenProgression());
        root.addView(progressionButton);

        Button proceduralButton = UiKit.primaryButton(context, "Abrir oficina procedural");
        proceduralButton.setOnClickListener(view -> listener.onOpenProcedural());
        root.addView(proceduralButton);

        Button storageButton = UiKit.primaryButton(context, "Inspecionar banco offline");
        storageButton.setOnClickListener(view -> listener.onOpenStorage());
        root.addView(storageButton);

        Button combatButton = UiKit.secondaryButton(context, "Entrar na arena de combate");
        combatButton.setOnClickListener(view -> listener.onOpenCombat());
        root.addView(combatButton);

        Button rulesButton = UiKit.secondaryButton(context, "Testar ações e dados");
        rulesButton.setOnClickListener(view -> listener.onOpenRules());
        root.addView(rulesButton);

        Button sheetButton = UiKit.secondaryButton(context, "Abrir ficha");
        sheetButton.setOnClickListener(view -> listener.onOpenCharacterSheet());
        root.addView(sheetButton);

        Button saveButton = UiKit.secondaryButton(context, "Salvar agora");
        saveButton.setOnClickListener(view -> listener.onSaveRequested());
        root.addView(saveButton);

        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menuButton);

        scroll.addView(root);
        return scroll;
    }

    private static Button directionButton(Context context, String text) {
        Button button = UiKit.secondaryButton(context, text);
        button.setTextSize(20);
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
