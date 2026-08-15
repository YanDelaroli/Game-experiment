package com.yandelaroli.rpgsolo.core.inventory;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.InventoryEvent;
import com.yandelaroli.rpgsolo.core.model.InventoryEventType;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class InventoryEngine {
    private final ArrayList<ItemDefinition> definitions;
    private final LinkedHashMap<String, ItemDefinition> definitionsById;
    private final InventoryLimits limits;
    private InventoryProgress progress;
    private CharacterProfile character;
    private final boolean progressReconciled;

    public InventoryEngine(
            List<ItemDefinition> definitions,
            InventoryProgress progress,
            CharacterProfile character,
            InventoryLimits limits
    ) {
        Objects.requireNonNull(definitions, "O catálogo de itens é obrigatório.");
        this.definitions = new ArrayList<>();
        this.definitionsById = new LinkedHashMap<>();
        for (ItemDefinition definition : definitions) {
            ItemDefinition checked = Objects.requireNonNull(definition);
            if (definitionsById.put(checked.getId(), checked) != null) {
                throw new IllegalArgumentException("Item duplicado no catálogo: " + checked.getId());
            }
            this.definitions.add(checked);
        }
        this.character = Objects.requireNonNull(character, "O personagem é obrigatório.");
        this.limits = Objects.requireNonNull(limits, "Os limites do inventário são obrigatórios.");
        InventoryProgress original = Objects.requireNonNull(progress, "O inventário é obrigatório.");
        this.progress = reconcile(original);
        this.progressReconciled = this.progress != original;
        validateEquipment(this.progress.getEquippedItems(), this.progress.getQuantities());
    }

    public InventoryResult addItem(String itemId, int quantity, String sourceId) {
        ItemDefinition definition = requireDefinition(itemId);
        String source = requireText(sourceId, "A origem do item é obrigatória.");
        if (quantity < 1) return rejected("A quantidade recebida precisa ser positiva.");
        int before = progress.getQuantity(definition.getId());
        long afterLong = (long) before + quantity;
        if (afterLong > definition.getMaxStack()) {
            return rejected(
                    definition.getName() + " aceita no máximo " + definition.getMaxStack() + " unidade(s)."
            );
        }
        if (before == 0 && progress.getDistinctItemCount() >= limits.getMaxDistinctItems()) {
            return rejected("Não há espaço para outro tipo de item.");
        }
        long projectedWeight = (long) getTotalWeightGrams()
                + (long) definition.getWeightGrams() * quantity;
        if (projectedWeight > getMaximumCarryWeightGrams()) {
            return rejected("O peso excederia a capacidade de carga atual.");
        }

        LinkedHashMap<String, Integer> quantities = quantitiesCopy();
        int after = (int) afterLong;
        quantities.put(definition.getId(), after);
        LinkedHashSet<String> discoveries = discoveriesCopy();
        discoveries.add(definition.getId());
        InventoryEvent event = event(
                InventoryEventType.ITEM_ADDED,
                definition.getId(),
                source,
                null,
                before,
                after,
                definition.getName() + " foi adicionado ao inventário."
        );
        commit(quantities, equipmentCopy(), discoveries, Collections.singletonList(event));
        return changed(definition.getName() + " recebido: +" + quantity + ".", event);
    }

    public InventoryResult discardItem(String itemId, int quantity, String sourceId) {
        ItemDefinition definition = requireDefinition(itemId);
        String source = requireText(sourceId, "A origem da remoção é obrigatória.");
        if (quantity < 1) return rejected("A quantidade removida precisa ser positiva.");
        if (!definition.canDiscard()) {
            return rejected("Itens de missão não podem ser descartados.");
        }
        int before = progress.getQuantity(definition.getId());
        if (before < quantity) return rejected("Quantidade insuficiente para descartar esse item.");
        int after = before - quantity;
        LinkedHashMap<String, Integer> quantities = quantitiesCopy();
        if (after == 0) quantities.remove(definition.getId());
        else quantities.put(definition.getId(), after);
        try {
            validateEquipment(progress.getEquippedItems(), quantities);
        } catch (IllegalArgumentException error) {
            return rejected("Desequipe o item antes de remover a última unidade.");
        }
        InventoryEvent event = event(
                InventoryEventType.ITEM_REMOVED,
                definition.getId(),
                source,
                null,
                before,
                after,
                definition.getName() + " foi removido do inventário."
        );
        commit(quantities, equipmentCopy(), discoveriesCopy(), Collections.singletonList(event));
        return changed(definition.getName() + " descartado: -" + quantity + ".", event);
    }

    public InventoryResult equip(String itemId, String sourceId) {
        ItemDefinition definition = requireDefinition(itemId);
        String source = requireText(sourceId, "A origem da troca de equipamento é obrigatória.");
        if (!definition.isEquippable()) return rejected(definition.getName() + " não pode ser equipado.");
        if (!progress.hasItem(definition.getId())) return rejected("O item precisa estar no inventário.");

        EquipmentSlot target = definition.getEquipmentSlot().orElseThrow();
        EnumMap<EquipmentSlot, String> equipment = equipmentCopy();
        if (definition.isTwoHanded()
                && definition.getId().equals(equipment.get(EquipmentSlot.MAIN_HAND))
                && definition.getId().equals(equipment.get(EquipmentSlot.OFF_HAND))) {
            return unchanged(definition.getName() + " já está equipado nas duas mãos.");
        }
        if (!definition.isTwoHanded() && definition.getId().equals(equipment.get(target))) {
            return unchanged(definition.getName() + " já está equipado.");
        }

        ArrayList<InventoryEvent> pending = new ArrayList<>();
        if (definition.isTwoHanded()) {
            removeEquippedAt(equipment, EquipmentSlot.MAIN_HAND, source, pending);
            removeEquippedAt(equipment, EquipmentSlot.OFF_HAND, source, pending);
            equipment.put(EquipmentSlot.MAIN_HAND, definition.getId());
            equipment.put(EquipmentSlot.OFF_HAND, definition.getId());
        } else {
            removeEquippedAt(equipment, target, source, pending);
            equipment.put(target, definition.getId());
        }
        validateEquipment(equipment, progress.getQuantities());
        if (getTotalWeightGrams() > maximumCarryWeightFor(equipment)) {
            return rejected("Essa troca deixaria o inventário acima da capacidade de carga.");
        }
        pending.add(event(
                pending,
                InventoryEventType.EQUIPPED,
                definition.getId(),
                source,
                target,
                progress.getQuantity(definition.getId()),
                progress.getQuantity(definition.getId()),
                definition.getName() + " foi equipado em " + target.getDisplayName() + "."
        ));
        commit(quantitiesCopy(), equipment, discoveriesCopy(), pending);
        return changed(definition.getName() + " equipado.", pending);
    }

    public InventoryResult unequip(EquipmentSlot slot, String sourceId) {
        EquipmentSlot checkedSlot = Objects.requireNonNull(slot, "O slot é obrigatório.");
        String source = requireText(sourceId, "A origem da troca de equipamento é obrigatória.");
        String itemId = progress.findEquippedItem(checkedSlot).orElse(null);
        if (itemId == null) return unchanged(checkedSlot.getDisplayName() + " já está vazio.");
        EnumMap<EquipmentSlot, String> equipment = equipmentCopy();
        ArrayList<InventoryEvent> pending = new ArrayList<>();
        removeEquippedItem(equipment, itemId, checkedSlot, source, pending);
        if (getTotalWeightGrams() > maximumCarryWeightFor(equipment)) {
            return rejected("Esse item mantém a capacidade necessária para carregar o inventário.");
        }
        commit(quantitiesCopy(), equipment, discoveriesCopy(), pending);
        return changed(label(itemId) + " desequipado.", pending);
    }

    public InventoryResult consume(String itemId, String sourceId) {
        ItemDefinition definition = requireDefinition(itemId);
        String source = requireText(sourceId, "A origem do consumo é obrigatória.");
        ConsumableEffect effect = definition.getConsumableEffect().orElse(null);
        if (effect == null) return rejected(definition.getName() + " não é um consumível.");
        int before = progress.getQuantity(definition.getId());
        if (before < 1) return rejected("O consumível não está no inventário.");
        int nextHealth = Math.min(
                character.getMaxHealth(),
                character.getCurrentHealth() + effect.getHealthRestored()
        );
        int nextEnergy = Math.min(
                character.getMaxEnergy(),
                character.getCurrentEnergy() + effect.getEnergyRestored()
        );
        if (nextHealth == character.getCurrentHealth()
                && nextEnergy == character.getCurrentEnergy()) {
            return unchanged("Vida e energia já estão cheias; o item não foi gasto.");
        }

        int after = before - 1;
        LinkedHashMap<String, Integer> quantities = quantitiesCopy();
        if (after == 0) quantities.remove(definition.getId());
        else quantities.put(definition.getId(), after);
        int healthGain = nextHealth - character.getCurrentHealth();
        int energyGain = nextEnergy - character.getCurrentEnergy();
        character = character.withResources(nextHealth, nextEnergy);
        InventoryEvent event = event(
                InventoryEventType.CONSUMED,
                definition.getId(),
                source,
                null,
                before,
                after,
                definition.getName() + " restaurou " + healthGain + " de vida e "
                        + energyGain + " de energia."
        );
        commit(quantities, equipmentCopy(), discoveriesCopy(), Collections.singletonList(event));
        return changed(definition.getName() + " consumido.", event);
    }

    public InventoryProgress getProgress() { return progress; }
    public CharacterProfile getCharacter() { return character; }
    public InventoryLimits getLimits() { return limits; }
    public boolean wasProgressReconciled() { return progressReconciled; }
    public List<ItemDefinition> getDefinitions() { return Collections.unmodifiableList(definitions); }
    public Optional<ItemDefinition> findDefinition(String itemId) {
        return Optional.ofNullable(definitionsById.get(normalize(itemId)));
    }
    public InventoryBonuses getBonuses() { return bonusesFor(progress.getEquippedItems()); }
    public int getTotalWeightGrams() { return totalWeightFor(progress.getQuantities()); }
    public int getMaximumCarryWeightGrams() {
        return maximumCarryWeightFor(progress.getEquippedItems());
    }
    public int getRemainingCarryWeightGrams() {
        return Math.max(0, getMaximumCarryWeightGrams() - getTotalWeightGrams());
    }
    public boolean isOverCapacity() { return getTotalWeightGrams() > getMaximumCarryWeightGrams(); }
    public Set<String> getUnknownItemIds() {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        for (String itemId : progress.getQuantities().keySet()) {
            if (!definitionsById.containsKey(itemId)) ids.add(itemId);
        }
        return Collections.unmodifiableSet(ids);
    }

    private InventoryProgress reconcile(InventoryProgress source) {
        EnumMap<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
        equipment.putAll(source.getEquippedItems());
        boolean changed = false;
        for (Map.Entry<EquipmentSlot, String> entry
                : new ArrayList<>(equipment.entrySet())) {
            ItemDefinition definition = definitionsById.get(entry.getValue());
            if (definition == null || !definition.isTwoHanded()) continue;
            String main = equipment.get(EquipmentSlot.MAIN_HAND);
            String off = equipment.get(EquipmentSlot.OFF_HAND);
            if (definition.getId().equals(main) && off == null) {
                equipment.put(EquipmentSlot.OFF_HAND, definition.getId());
                changed = true;
            } else if (definition.getId().equals(off) && main == null) {
                equipment.put(EquipmentSlot.MAIN_HAND, definition.getId());
                changed = true;
            }
        }
        if (!changed) return source;
        return InventoryProgress.restore(
                source.getQuantities(),
                equipment,
                source.getDiscoveredItemIds(),
                source.getHistory()
        );
    }

    private void removeEquippedAt(
            EnumMap<EquipmentSlot, String> equipment,
            EquipmentSlot slot,
            String source,
            List<InventoryEvent> pending
    ) {
        String current = equipment.get(slot);
        if (current != null) removeEquippedItem(equipment, current, slot, source, pending);
    }

    private void removeEquippedItem(
            EnumMap<EquipmentSlot, String> equipment,
            String itemId,
            EquipmentSlot requestedSlot,
            String source,
            List<InventoryEvent> pending
    ) {
        EquipmentSlot eventSlot = requestedSlot;
        if (equipment.containsKey(EquipmentSlot.MAIN_HAND)
                && itemId.equals(equipment.get(EquipmentSlot.MAIN_HAND))) {
            eventSlot = EquipmentSlot.MAIN_HAND;
        }
        boolean removed = false;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (itemId.equals(equipment.get(slot))) {
                equipment.remove(slot);
                removed = true;
            }
        }
        if (removed) {
            pending.add(event(
                    pending,
                    InventoryEventType.UNEQUIPPED,
                    itemId,
                    source,
                    eventSlot,
                    progress.getQuantity(itemId),
                    progress.getQuantity(itemId),
                    label(itemId) + " foi desequipado de " + eventSlot.getDisplayName() + "."
            ));
        }
    }

    private InventoryBonuses bonusesFor(Map<EquipmentSlot, String> equipment) {
        EnumMap<ItemModifierType, Integer> bonuses = new EnumMap<>(ItemModifierType.class);
        LinkedHashSet<String> countedItems = new LinkedHashSet<>(equipment.values());
        for (String itemId : countedItems) {
            ItemDefinition definition = definitionsById.get(itemId);
            if (definition == null) continue;
            for (ItemModifier modifier : definition.getModifiers()) {
                bonuses.merge(modifier.getType(), modifier.getValue(), Integer::sum);
            }
        }
        return new InventoryBonuses(bonuses);
    }

    private int maximumCarryWeightFor(Map<EquipmentSlot, String> equipment) {
        long value = (long) limits.getBaseCarryWeightGrams()
                + bonusesFor(equipment).getCarryCapacityBonusGrams();
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, value));
    }

    private int totalWeightFor(Map<String, Integer> quantities) {
        long total = 0;
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            ItemDefinition definition = definitionsById.get(entry.getKey());
            if (definition != null) total += (long) definition.getWeightGrams() * entry.getValue();
        }
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    private void validateEquipment(
            Map<EquipmentSlot, String> equipment,
            Map<String, Integer> quantities
    ) {
        LinkedHashMap<String, Integer> requiredCopies = new LinkedHashMap<>();
        for (Map.Entry<EquipmentSlot, String> entry : equipment.entrySet()) {
            String itemId = entry.getValue();
            Integer owned = quantities.get(itemId);
            if (owned == null || owned < 1) {
                throw new IllegalArgumentException("Um item equipado precisa existir no inventário.");
            }
            ItemDefinition definition = definitionsById.get(itemId);
            if (definition == null) continue;
            if (!definition.isEquippable()) {
                throw new IllegalArgumentException("Um item não equipável aparece em um slot.");
            }
            if (definition.isTwoHanded()) {
                if (!itemId.equals(equipment.get(EquipmentSlot.MAIN_HAND))
                        || !itemId.equals(equipment.get(EquipmentSlot.OFF_HAND))) {
                    throw new IllegalArgumentException("Uma arma de duas mãos precisa ocupar as duas mãos.");
                }
                requiredCopies.put(itemId, 1);
            } else {
                EquipmentSlot expected = definition.getEquipmentSlot().orElseThrow();
                if (entry.getKey() != expected) {
                    throw new IllegalArgumentException("O item está armazenado no slot incorreto.");
                }
                requiredCopies.merge(itemId, 1, Integer::sum);
            }
        }
        for (Map.Entry<String, Integer> entry : requiredCopies.entrySet()) {
            if (entry.getValue() > quantities.getOrDefault(entry.getKey(), 0)) {
                throw new IllegalArgumentException("Não há cópias suficientes do item equipado.");
            }
        }
    }

    private void commit(
            Map<String, Integer> quantities,
            Map<EquipmentSlot, String> equipment,
            Set<String> discoveries,
            List<InventoryEvent> events
    ) {
        ArrayList<InventoryEvent> history = new ArrayList<>(progress.getHistory());
        history.addAll(events);
        progress = InventoryProgress.restore(quantities, equipment, discoveries, history);
    }

    private InventoryEvent event(
            InventoryEventType type,
            String itemId,
            String source,
            EquipmentSlot slot,
            int before,
            int after,
            String summary
    ) {
        return new InventoryEvent(
                progress.getHistory().size() + 1,
                type,
                itemId,
                source,
                slot,
                before,
                after,
                summary
        );
    }

    private InventoryEvent event(
            List<InventoryEvent> pending,
            InventoryEventType type,
            String itemId,
            String source,
            EquipmentSlot slot,
            int before,
            int after,
            String summary
    ) {
        return new InventoryEvent(
                progress.getHistory().size() + pending.size() + 1,
                type,
                itemId,
                source,
                slot,
                before,
                after,
                summary
        );
    }

    private InventoryResult rejected(String message) {
        return new InventoryResult(
                false, false, message, progress, character, Collections.emptyList()
        );
    }

    private InventoryResult unchanged(String message) {
        return new InventoryResult(
                true, false, message, progress, character, Collections.emptyList()
        );
    }

    private InventoryResult changed(String message, InventoryEvent event) {
        return changed(message, Collections.singletonList(event));
    }

    private InventoryResult changed(String message, List<InventoryEvent> events) {
        return new InventoryResult(true, true, message, progress, character, events);
    }

    private LinkedHashMap<String, Integer> quantitiesCopy() {
        return new LinkedHashMap<>(progress.getQuantities());
    }

    private EnumMap<EquipmentSlot, String> equipmentCopy() {
        EnumMap<EquipmentSlot, String> result = new EnumMap<>(EquipmentSlot.class);
        result.putAll(progress.getEquippedItems());
        return result;
    }

    private LinkedHashSet<String> discoveriesCopy() {
        return new LinkedHashSet<>(progress.getDiscoveredItemIds());
    }

    private ItemDefinition requireDefinition(String itemId) {
        String id = normalize(itemId);
        ItemDefinition definition = definitionsById.get(id);
        if (definition == null) throw new IllegalArgumentException("Item desconhecido: " + id);
        return definition;
    }

    private String label(String itemId) {
        ItemDefinition definition = definitionsById.get(itemId);
        return definition == null ? itemId : definition.getName();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireText(String value, String message) {
        String result = normalize(value);
        if (result.isEmpty()) throw new IllegalArgumentException(message);
        return result;
    }
}
