package com.yandelaroli.rpgsolo.feature.combat;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.combat.CombatAbility;
import com.yandelaroli.rpgsolo.core.combat.CombatCommandResult;
import com.yandelaroli.rpgsolo.core.combat.CombatEngine;
import com.yandelaroli.rpgsolo.core.combat.CombatPhase;
import com.yandelaroli.rpgsolo.core.combat.CombatScenarioFactory;
import com.yandelaroli.rpgsolo.core.combat.CombatStatusType;
import com.yandelaroli.rpgsolo.core.combat.CombatTeam;
import com.yandelaroli.rpgsolo.core.combat.CombatUnit;
import com.yandelaroli.rpgsolo.core.combat.GridPosition;
import com.yandelaroli.rpgsolo.core.inventory.InventoryBonuses;
import com.yandelaroli.rpgsolo.core.media.FantasyAudio;
import com.yandelaroli.rpgsolo.core.media.SoundCue;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.progression.ProgressionBonuses;
import com.yandelaroli.rpgsolo.core.progression.ProgressionEngine;
import com.yandelaroli.rpgsolo.core.rules.RandomDiceRoller;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class CombatScreen {
    public interface Listener {
        void onBackToGame();
        void onBackToMenu();
    }

    private final Context context;
    private final CharacterProfile character;
    private final InventoryBonuses equipmentBonuses;
    private final ProgressionBonuses progressionBonuses;
    private final List<Button> turnActionButtons = new ArrayList<>();
    private final EnumMap<CombatAbility, Button> abilityButtons = new EnumMap<>(CombatAbility.class);

    private CombatEngine engine;
    private CombatCanvasView canvas;
    private TextView phaseText;
    private TextView playerText;
    private TextView targetText;
    private TextView feedbackText;
    private TextView logText;
    private Button endTurnButton;
    private String selectedEnemyId;

    public CombatScreen(Context context, CharacterProfile character) {
        this(context, character, InventoryBonuses.none());
    }

    public CombatScreen(
            Context context,
            CharacterProfile character,
            InventoryBonuses equipmentBonuses
    ) {
        this.context = context;
        this.character = character;
        this.equipmentBonuses = equipmentBonuses;
        this.progressionBonuses = new ProgressionEngine(character).getBonuses();
        resetEngine();
    }

    public View create(Listener listener) {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 12), UiKit.dp(context, 28));
        root.addView(UiKit.title(context, "Arena de treinamento"));
        root.addView(UiKit.subtitle(
                context,
                "Combate tático 2.5D isométrico • equipamento: defesa "
                        + signed(equipmentBonuses.getDefenseBonus())
                        + ", corpo a corpo " + signed(equipmentBonuses.getMeleeAttackBonus())
                        + ", distância " + signed(equipmentBonuses.getRangedAttackBonus())
                        + "\nProgressão: defesa " + signed(progressionBonuses.getDefenseBonus())
                        + ", corpo a corpo " + signed(progressionBonuses.getMeleeAttackBonus())
                        + ", distância " + signed(progressionBonuses.getRangedAttackBonus())
        ));

        addTurnStatus(root);
        addArena(root);
        addInstructions(root);
        addMovementControls(root);
        addCombatActions(root);
        addCombatLog(root);
        addNavigation(root, listener);

        scroll.addView(root);
        refresh();
        return scroll;
    }

    private void addTurnStatus(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        phaseText = UiKit.sectionTitle(context, "");
        playerText = UiKit.body(context, "");
        card.addView(phaseText);
        card.addView(playerText);
        root.addView(card);
    }

    private void addArena(LinearLayout root) {
        canvas = new CombatCanvasView(context, engine, character.getAppearance(), this::selectCell);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                UiKit.dp(context, 310)
        );
        params.setMargins(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 8));
        canvas.setLayoutParams(params);
        root.addView(canvas);

        LinearLayout targetCard = UiKit.card(context);
        targetCard.addView(UiKit.sectionTitle(context, "Alvo selecionado"));
        targetText = UiKit.body(context, "");
        targetCard.addView(targetText);
        feedbackText = UiKit.body(context, "Toque em um inimigo na arena.");
        feedbackText.setPadding(0, UiKit.dp(context, 10), 0, 0);
        targetCard.addView(feedbackText);
        root.addView(targetCard);
    }

    private void addInstructions(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.body(
                context,
                "Você possui duas ações por rodada. Cada movimento ou habilidade consome uma. "
                        + "Toque em um inimigo para escolhê-lo; depois ataque ou encerre o turno para a IA agir. "
                        + "S = sangramento, V = veneno e A = atordoamento."
        ));
        root.addView(card);
    }

    private void addMovementControls(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Movimento"));
        LinearLayout controls = new LinearLayout(context);
        controls.setOrientation(LinearLayout.VERTICAL);
        controls.setGravity(Gravity.CENTER_HORIZONTAL);

        Button up = directionButton("▲");
        up.setOnClickListener(view -> movePlayer(0, -1));
        controls.addView(up);

        LinearLayout middle = new LinearLayout(context);
        middle.setGravity(Gravity.CENTER);
        Button left = directionButton("◀");
        Button down = directionButton("▼");
        Button right = directionButton("▶");
        left.setOnClickListener(view -> movePlayer(-1, 0));
        down.setOnClickListener(view -> movePlayer(0, 1));
        right.setOnClickListener(view -> movePlayer(1, 0));
        middle.addView(left);
        middle.addView(down);
        middle.addView(right);
        controls.addView(middle);
        card.addView(controls);
        root.addView(card);
    }

    private void addCombatActions(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Ações de combate"));
        addAbilityButton(card, CombatAbility.MELEE_STRIKE, true);
        addAbilityButton(card, CombatAbility.RANGED_SHOT, false);
        addAbilityButton(card, CombatAbility.RENDING_BLOW, false);
        addAbilityButton(card, CombatAbility.CONCUSSIVE_SHOT, false);
        addAbilityButton(card, CombatAbility.FIRST_AID, false);

        endTurnButton = UiKit.primaryButton(context, "Encerrar turno e executar IA");
        endTurnButton.setOnClickListener(view -> endPlayerTurn());
        card.addView(endTurnButton);
        root.addView(card);
    }

    private void addAbilityButton(LinearLayout card, CombatAbility ability, boolean primary) {
        String energy = ability.getEnergyCost() == 0 ? "" : " • " + ability.getEnergyCost() + " energia";
        String lock = engine.isPlayerAbilityUnlocked(ability) ? "" : " • bloqueada";
        Button button = primary
                ? UiKit.primaryButton(context, ability.getDisplayName() + energy + lock)
                : UiKit.secondaryButton(context, ability.getDisplayName() + energy + lock);
        button.setContentDescription(ability.getDisplayName() + ". " + ability.getDescription());
        button.setOnClickListener(view -> performAbility(ability));
        turnActionButtons.add(button);
        abilityButtons.put(ability, button);
        card.addView(button);
    }

    private void addCombatLog(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Registro do combate"));
        logText = UiKit.body(context, "");
        card.addView(logText);
        root.addView(card);
    }

    private void addNavigation(LinearLayout root, Listener listener) {
        Button restart = UiKit.secondaryButton(context, "Reiniciar treinamento");
        restart.setOnClickListener(view -> {
            resetEngine();
            canvas.setEngine(engine);
            feedbackText.setText("Treinamento reiniciado.");
            feedbackText.setTextColor(UiKit.textColor(context));
            refresh();
        });
        root.addView(restart);

        Button gameButton = UiKit.primaryButton(context, "Voltar à cena");
        gameButton.setOnClickListener(view -> listener.onBackToGame());
        root.addView(gameButton);

        Button menuButton = UiKit.secondaryButton(context, "Salvar e voltar ao menu");
        menuButton.setOnClickListener(view -> listener.onBackToMenu());
        root.addView(menuButton);
    }

    private void selectCell(GridPosition position) {
        CombatUnit selected = engine.findLivingUnitAt(position).orElse(null);
        if (selected != null && selected.getTeam() == CombatTeam.ENEMY) {
            selectedEnemyId = selected.getId();
            feedbackText.setText(selected.getName() + " selecionado.");
            feedbackText.setTextColor(UiKit.textColor(context));
        } else {
            feedbackText.setText("Nenhum inimigo vivo nesse espaço.");
            feedbackText.setTextColor(UiKit.mutedColor(context));
        }
        refresh();
    }

    private void movePlayer(int deltaX, int deltaY) {
        CombatCommandResult result = engine.movePlayer(deltaX, deltaY);
        canvas.animateMovement(deltaX, deltaY, result.isAccepted());
        apply(result, SoundCue.STEP);
    }

    private void performAbility(CombatAbility ability) {
        CombatCommandResult result = engine.performPlayerAbility(ability, selectedEnemyId);
        canvas.animateAttack(result.isAccepted());
        apply(result, cueFor(ability));
    }

    private void endPlayerTurn() {
        int healthBefore = engine.getPlayer().getHealth();
        CombatCommandResult result = engine.endPlayerTurn();
        if (result.isAccepted() && engine.getPlayer().getHealth() < healthBefore) {
            canvas.animateDamage();
        }
        apply(result, SoundCue.DECISION);
    }

    private void apply(CombatCommandResult result, SoundCue cue) {
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(
                result.isAccepted() ? UiKit.textColor(context) : UiKit.dangerColor(context)
        );
        FantasyAudio.play(context, result.isAccepted() ? cue : SoundCue.FAILURE);
        canvas.showActionFeedback(result.isAccepted());
        refresh();
    }

    private SoundCue cueFor(CombatAbility ability) {
        switch (ability) {
            case MELEE_STRIKE:
            case RENDING_BLOW:
                return SoundCue.MELEE;
            case RANGED_SHOT:
            case CONCUSSIVE_SHOT:
                return SoundCue.RANGED;
            case FIRST_AID:
            default:
                return SoundCue.MAGIC;
        }
    }

    private void refresh() {
        chooseLivingTargetIfNecessary();
        CombatUnit player = engine.getPlayer();
        phaseText.setText(
                "Rodada " + engine.getRound() + " • " + engine.getPhase().getDisplayName()
                        + " • Ações " + engine.getPlayerActions() + "/" + CombatEngine.PLAYER_ACTIONS_PER_TURN
        );
        phaseText.setTextColor(phaseColor(engine.getPhase()));
        playerText.setText(
                player.getName()
                        + "\nVida " + player.getHealth() + "/" + player.getMaxHealth()
                        + " • Energia " + player.getEnergy() + "/" + player.getMaxEnergy()
                        + " • Defesa " + player.getDefense()
                        + "\nEstados: " + statusSummary(player)
        );

        CombatUnit target = selectedEnemyId == null ? null : engine.findUnit(selectedEnemyId).orElse(null);
        if (target == null) {
            targetText.setText("Nenhum inimigo disponível.");
        } else {
            int distance = player.getPosition().distanceTo(target.getPosition());
            targetText.setText(
                    target.getName() + " • distância " + distance
                            + "\nVida " + target.getHealth() + "/" + target.getMaxHealth()
                            + " • Defesa " + target.getDefense()
                            + "\nEstados: " + statusSummary(target)
            );
        }

        List<String> entries = engine.getLog();
        StringBuilder visibleLog = new StringBuilder();
        int first = Math.max(0, entries.size() - 9);
        for (int index = entries.size() - 1; index >= first; index--) {
            if (visibleLog.length() > 0) visibleLog.append('\n');
            visibleLog.append("• ").append(entries.get(index));
        }
        logText.setText(visibleLog.toString());

        boolean canAct = engine.getPhase() == CombatPhase.PLAYER_TURN && engine.getPlayerActions() > 0;
        for (Button button : turnActionButtons) setEnabled(button, canAct);
        for (Map.Entry<CombatAbility, Button> entry : abilityButtons.entrySet()) {
            setEnabled(entry.getValue(), canAct && engine.isPlayerAbilityUnlocked(entry.getKey()));
        }
        setEnabled(endTurnButton, engine.getPhase() == CombatPhase.PLAYER_TURN && !engine.getPhase().isFinished());
        canvas.setSelectedUnitId(selectedEnemyId);
        canvas.invalidate();
    }

    private void chooseLivingTargetIfNecessary() {
        CombatUnit selected = selectedEnemyId == null ? null : engine.findUnit(selectedEnemyId).orElse(null);
        if (selected != null && selected.isAlive()) return;
        List<CombatUnit> livingEnemies = engine.getLivingEnemies();
        selectedEnemyId = livingEnemies.isEmpty() ? null : livingEnemies.get(0).getId();
    }

    private void resetEngine() {
        engine = CombatScenarioFactory.createTraining(
                character,
                equipmentBonuses,
                new RandomDiceRoller()
        );
        selectedEnemyId = CombatScenarioFactory.RAIDER_ID;
    }

    private static String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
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
        turnActionButtons.add(button);
        return button;
    }

    private String statusSummary(CombatUnit unit) {
        if (unit.getStatuses().isEmpty()) return "nenhum";
        StringBuilder summary = new StringBuilder();
        for (Map.Entry<CombatStatusType, Integer> status : unit.getStatuses().entrySet()) {
            if (summary.length() > 0) summary.append(", ");
            summary.append(status.getKey().getDisplayName()).append(" (").append(status.getValue()).append(")");
        }
        return summary.toString();
    }

    private int phaseColor(CombatPhase phase) {
        switch (phase) {
            case VICTORY: return UiKit.successColor(context);
            case DEFEAT: return UiKit.dangerColor(context);
            case ENEMY_TURN: return UiKit.mutedColor(context);
            case PLAYER_TURN:
            default: return UiKit.primaryColor(context);
        }
    }

    private String directionDescription(String arrow) {
        switch (arrow) {
            case "▲": return "Mover para cima";
            case "▼": return "Mover para baixo";
            case "◀": return "Mover para a esquerda";
            case "▶": return "Mover para a direita";
            default: return "Mover";
        }
    }

    private void setEnabled(Button button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.45f);
    }
}
