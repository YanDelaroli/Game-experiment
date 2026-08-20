package com.yandelaroli.rpgsolo.feature.inventory;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.yandelaroli.rpgsolo.core.inventory.ConsumableEffect;
import com.yandelaroli.rpgsolo.core.inventory.InventoryBonuses;
import com.yandelaroli.rpgsolo.core.inventory.InventoryDemoFactory;
import com.yandelaroli.rpgsolo.core.inventory.InventoryEngine;
import com.yandelaroli.rpgsolo.core.inventory.InventoryResult;
import com.yandelaroli.rpgsolo.core.inventory.ItemDefinition;
import com.yandelaroli.rpgsolo.core.inventory.ItemModifier;
import com.yandelaroli.rpgsolo.core.inventory.ItemModifierType;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.InventoryEvent;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.ui.UiKit;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class InventoryScreen {
    public interface Listener {
        void onStateChanged(InventoryProgress progress, CharacterProfile character);
        void onBackToGame();
        void onBackToMenu();
    }

    private static final String SCREEN_SOURCE_ID = "inventory-screen";

    private final Context context;
    private final Listener listener;
    private InventoryEngine engine;
    private String selectedItemId;
    private TextView summaryText;
    private TextView resourceText;
    private TextView bonusText;
    private TextView equipmentText;
    private LinearLayout itemButtons;
    private TextView itemTitleText;
    private TextView itemDetailsText;
    private TextView itemDescriptionText;
    private LinearLayout actionButtons;
    private TextView feedbackText;
    private TextView historyText;

    private InventoryScreen(
            Context context,
            CharacterProfile character,
            InventoryProgress progress,
            Listener listener
    ) {
        this.context = Objects.requireNonNull(context);
        this.listener = Objects.requireNonNull(listener);
        this.engine = InventoryDemoFactory.createEngine(
                Objects.requireNonNull(progress),
                Objects.requireNonNull(character)
        );
        this.selectedItemId = engine.getDefinitions().get(0).getId();
    }

    public static View create(
            Context context,
            CharacterProfile character,
            InventoryProgress progress,
            Listener listener
    ) {
        return new InventoryScreen(context, character, progress, listener).create();
    }

    private View create() {
        ScrollView scroll = UiKit.scrollScreen(context);
        LinearLayout root = UiKit.verticalContainer(context);
        root.setPadding(
                UiKit.dp(context, 12),
                UiKit.dp(context, 12),
                UiKit.dp(context, 12),
                UiKit.dp(context, 24)
        );
        root.addView(UiKit.title(context, "Inventário e equipamentos"));
        root.addView(UiKit.subtitle(
                context,
                "Armas, armaduras, consumíveis, missão e artefatos • laboratório do Módulo 9"
        ));
        addSummaryCard(root);
        addEquipmentCard(root);
        addCatalogCard(root);
        addItemCard(root);
        addFeedbackCard(root);
        addHistoryCard(root);
        addNavigation(root);
        scroll.addView(root);
        refresh();
        if (engine.wasProgressReconciled()) notifyStateChanged();
        return scroll;
    }

    private void addSummaryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Carga e recursos"));
        summaryText = UiKit.body(context, "");
        resourceText = UiKit.body(context, "");
        bonusText = UiKit.body(context, "");
        card.addView(summaryText);
        card.addView(resourceText);
        card.addView(UiKit.label(context, "Bônus ativos"));
        card.addView(bonusText);
        Button kit = UiKit.primaryButton(context, "Receber conjunto de teste");
        kit.setOnClickListener(view -> addDemoKit());
        card.addView(kit);
        Button wear = UiKit.secondaryButton(context, "Simular desgaste para testar consumíveis");
        wear.setOnClickListener(view -> simulateWear());
        card.addView(wear);
        root.addView(card);
    }

    private void addEquipmentCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Equipamento atual"));
        equipmentText = UiKit.body(context, "");
        card.addView(equipmentText);
        root.addView(card);
    }

    private void addCatalogCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Catálogo de prova"));
        card.addView(UiKit.muted(
                context,
                "Selecione um item para receber, equipar, usar ou descartar. As definições não ficam presas ao save."
        ));
        itemButtons = new LinearLayout(context);
        itemButtons.setOrientation(LinearLayout.VERTICAL);
        itemButtons.setLayoutParams(UiKit.matchWrap());
        card.addView(itemButtons);
        root.addView(card);
    }

    private void addItemCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        itemTitleText = UiKit.sectionTitle(context, "");
        itemDetailsText = UiKit.body(context, "");
        itemDescriptionText = UiKit.body(context, "");
        actionButtons = new LinearLayout(context);
        actionButtons.setOrientation(LinearLayout.VERTICAL);
        actionButtons.setLayoutParams(UiKit.matchWrap());
        card.addView(itemTitleText);
        card.addView(itemDetailsText);
        card.addView(itemDescriptionText);
        card.addView(actionButtons);
        root.addView(card);
    }

    private void addFeedbackCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Último resultado"));
        feedbackText = UiKit.body(
                context,
                "Receba o conjunto de teste e experimente conflitos entre espada, escudo e arco de duas mãos."
        );
        card.addView(feedbackText);
        root.addView(card);
    }

    private void addHistoryCard(LinearLayout root) {
        LinearLayout card = UiKit.card(context);
        card.addView(UiKit.sectionTitle(context, "Histórico do inventário"));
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

    private void refresh() {
        InventoryProgress progress = engine.getProgress();
        summaryText.setText(
                progress.getDistinctItemCount() + "/" + engine.getLimits().getMaxDistinctItems()
                        + " tipos • " + progress.getTotalUnitCount() + " unidades"
                        + "\nPeso: " + weight(engine.getTotalWeightGrams())
                        + "/" + weight(engine.getMaximumCarryWeightGrams())
                        + (engine.isOverCapacity() ? " • SOBRECARGA" : "")
        );
        summaryText.setTextColor(
                engine.isOverCapacity() ? UiKit.dangerColor(context) : UiKit.textColor(context)
        );
        resourceText.setText(
                "Vida " + engine.getCharacter().getCurrentHealth() + "/"
                        + engine.getCharacter().getMaxHealth()
                        + " • Energia " + engine.getCharacter().getCurrentEnergy() + "/"
                        + engine.getCharacter().getMaxEnergy()
        );
        refreshBonuses();
        refreshEquipment();
        refreshCatalog();
        refreshSelectedItem();
        refreshHistory();
    }

    private void refreshBonuses() {
        InventoryBonuses bonuses = engine.getBonuses();
        if (bonuses.asMap().isEmpty()) {
            bonusText.setText("Nenhum modificador de equipamento ativo.");
            return;
        }
        bonusText.setText(bonuses.asMap().entrySet().stream()
                .map(entry -> modifier(entry.getKey(), entry.getValue()))
                .collect(Collectors.joining(" • ")));
    }

    private void refreshEquipment() {
        StringBuilder text = new StringBuilder();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (text.length() > 0) text.append('\n');
            String itemId = engine.getProgress().findEquippedItem(slot).orElse("");
            String itemName = itemId.isEmpty()
                    ? "vazio"
                    : engine.findDefinition(itemId).map(ItemDefinition::getName).orElse(itemId);
            text.append(slot.getDisplayName()).append(": ").append(itemName);
        }
        equipmentText.setText(text.toString());
    }

    private void refreshCatalog() {
        itemButtons.removeAllViews();
        for (ItemDefinition definition : engine.getDefinitions()) {
            int quantity = engine.getProgress().getQuantity(definition.getId());
            boolean selected = definition.getId().equals(selectedItemId);
            boolean equipped = engine.getProgress().isEquipped(definition.getId());
            String label = (equipped ? "◆ " : "") + definition.getName()
                    + " • " + definition.getRarity().getDisplayName()
                    + " • x" + quantity;
            Button button = selected
                    ? UiKit.primaryButton(context, label)
                    : UiKit.secondaryButton(context, label);
            button.setOnClickListener(view -> {
                selectedItemId = definition.getId();
                refresh();
            });
            itemButtons.addView(button);
        }
    }

    private void refreshSelectedItem() {
        ItemDefinition definition = selectedDefinition();
        int quantity = engine.getProgress().getQuantity(definition.getId());
        itemTitleText.setText(definition.getName());
        String equipment = definition.getEquipmentSlot()
                .map(slot -> " • " + slot.getDisplayName()
                        + (definition.isTwoHanded() ? " (duas mãos)" : ""))
                .orElse("");
        String stack = definition.getMaxStack() > 1
                ? " • pilha " + quantity + "/" + definition.getMaxStack()
                : " • quantidade " + quantity;
        itemDetailsText.setText(
                definition.getCategory().getDisplayName() + " • "
                        + definition.getRarity().getDisplayName()
                        + " • " + weight(definition.getWeightGrams())
                        + stack + equipment
                        + effectSummary(definition)
        );
        itemDescriptionText.setText(definition.getDescription());
        refreshActions(definition, quantity);
    }

    private void refreshActions(ItemDefinition definition, int quantity) {
        actionButtons.removeAllViews();
        if (quantity < definition.getMaxStack()) {
            Button add = UiKit.secondaryButton(context, "Adicionar 1 unidade de teste");
            add.setOnClickListener(view -> apply(engine.addItem(
                    definition.getId(), 1, SCREEN_SOURCE_ID
            )));
            actionButtons.addView(add);
        }
        if (definition.isEquippable() && quantity > 0) {
            if (engine.getProgress().isEquipped(definition.getId())) {
                Button unequip = UiKit.primaryButton(context, "Desequipar");
                unequip.setOnClickListener(view -> apply(engine.unequip(
                        definition.getEquipmentSlot().orElseThrow(), SCREEN_SOURCE_ID
                )));
                actionButtons.addView(unequip);
            } else {
                Button equip = UiKit.primaryButton(context, "Equipar");
                equip.setOnClickListener(view -> apply(engine.equip(
                        definition.getId(), SCREEN_SOURCE_ID
                )));
                actionButtons.addView(equip);
            }
        }
        if (definition.isConsumable() && quantity > 0) {
            Button consume = UiKit.primaryButton(context, "Usar consumível");
            consume.setOnClickListener(view -> apply(engine.consume(
                    definition.getId(), SCREEN_SOURCE_ID
            )));
            actionButtons.addView(consume);
        }
        if (quantity > 0 && definition.canDiscard()) {
            Button discard = UiKit.dangerButton(context, "Descartar 1 unidade");
            discard.setOnClickListener(view -> apply(engine.discardItem(
                    definition.getId(), 1, SCREEN_SOURCE_ID
            )));
            actionButtons.addView(discard);
        } else if (quantity > 0) {
            actionButtons.addView(UiKit.muted(
                    context,
                    "Protegido: itens de missão não podem ser descartados."
            ));
        }
    }

    private void refreshHistory() {
        List<InventoryEvent> events = engine.getProgress().getHistory();
        if (events.isEmpty()) {
            historyText.setText("Nenhuma alteração de inventário foi registrada.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int index = events.size() - 1; index >= 0; index--) {
            InventoryEvent event = events.get(index);
            if (text.length() > 0) text.append("\n\n");
            text.append('#').append(event.getSequence())
                    .append(" • ").append(event.getType().getDisplayName())
                    .append(" • ").append(itemName(event.getItemId()))
                    .append('\n').append(event.getSummary())
                    .append("\nQuantidade: ").append(event.getQuantityBefore())
                    .append(" → ").append(event.getQuantityAfter());
            event.getSlot().ifPresent(slot -> text.append(" • ").append(slot.getDisplayName()));
        }
        historyText.setText(text.toString());
    }

    private void addDemoKit() {
        List<InventoryResult> results = InventoryDemoFactory.addDemoKit(engine);
        long changed = results.stream().filter(InventoryResult::isChanged).count();
        long rejected = results.stream().filter(result -> !result.isAccepted()).count();
        if (changed > 0) notifyStateChanged();
        feedbackText.setText(
                changed == 0 && rejected == 0
                        ? "O conjunto de teste já está completo."
                        : changed + " tipo(s) recebido(s)"
                            + (rejected > 0 ? " • " + rejected + " recusado(s) por limite" : "")
                            + "."
        );
        feedbackText.setTextColor(
                rejected > 0 ? UiKit.dangerColor(context) : UiKit.successColor(context)
        );
        refresh();
    }

    private void simulateWear() {
        CharacterProfile current = engine.getCharacter();
        int nextHealth = Math.max(0, current.getCurrentHealth() - 10);
        int nextEnergy = Math.max(0, current.getCurrentEnergy() - 4);
        if (nextHealth == current.getCurrentHealth() && nextEnergy == current.getCurrentEnergy()) {
            feedbackText.setText("O personagem já está sem vida e energia para este ensaio.");
            feedbackText.setTextColor(UiKit.primaryColor(context));
            return;
        }
        CharacterProfile worn = current.withResources(nextHealth, nextEnergy);
        engine = InventoryDemoFactory.createEngine(engine.getProgress(), worn);
        notifyStateChanged();
        feedbackText.setText("Desgaste simulado: agora os dois consumíveis podem ser testados.");
        feedbackText.setTextColor(UiKit.successColor(context));
        refresh();
    }

    private void apply(InventoryResult result) {
        feedbackText.setText(result.getMessage());
        feedbackText.setTextColor(
                !result.isAccepted() ? UiKit.dangerColor(context)
                        : result.isChanged() ? UiKit.successColor(context) : UiKit.primaryColor(context)
        );
        if (result.isChanged()) notifyStateChanged();
        refresh();
    }

    private void notifyStateChanged() {
        listener.onStateChanged(engine.getProgress(), engine.getCharacter());
    }

    private ItemDefinition selectedDefinition() {
        return engine.findDefinition(selectedItemId).orElseThrow();
    }

    private String effectSummary(ItemDefinition definition) {
        StringBuilder text = new StringBuilder();
        for (ItemModifier modifier : definition.getModifiers()) {
            text.append(" • ").append(modifier(modifier.getType(), modifier.getValue()));
        }
        ConsumableEffect effect = definition.getConsumableEffect().orElse(null);
        if (effect != null) {
            if (effect.getHealthRestored() > 0) {
                text.append(" • +").append(effect.getHealthRestored()).append(" vida");
            }
            if (effect.getEnergyRestored() > 0) {
                text.append(" • +").append(effect.getEnergyRestored()).append(" energia");
            }
        }
        return text.toString();
    }

    private String modifier(ItemModifierType type, int value) {
        if (type == ItemModifierType.CARRY_CAPACITY) {
            return type.getDisplayName() + " +" + weight(value);
        }
        return type.getDisplayName() + " " + signed(value);
    }

    private String itemName(String itemId) {
        return engine.findDefinition(itemId).map(ItemDefinition::getName).orElse(itemId);
    }

    private String weight(int grams) {
        return String.format(Locale.getDefault(), "%.1f kg", grams / 1000.0);
    }

    private String signed(int value) {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}
