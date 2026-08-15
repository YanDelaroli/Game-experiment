package com.yandelaroli.rpgsolo.core.model;

import java.util.Objects;
import java.util.Optional;

public final class InventoryEvent {
    private final int sequence;
    private final InventoryEventType type;
    private final String itemId;
    private final String sourceId;
    private final EquipmentSlot slot;
    private final int quantityBefore;
    private final int quantityAfter;
    private final String summary;

    public InventoryEvent(
            int sequence,
            InventoryEventType type,
            String itemId,
            String sourceId,
            EquipmentSlot slot,
            int quantityBefore,
            int quantityAfter,
            String summary
    ) {
        if (sequence < 1) throw new IllegalArgumentException("A sequência do inventário deve ser positiva.");
        this.sequence = sequence;
        this.type = Objects.requireNonNull(type, "O tipo do evento de inventário é obrigatório.");
        this.itemId = requireText(itemId, "O item do evento é obrigatório.");
        this.sourceId = requireText(sourceId, "A origem do evento é obrigatória.");
        if (quantityBefore < 0 || quantityAfter < 0) {
            throw new IllegalArgumentException("As quantidades do evento não podem ser negativas.");
        }
        boolean equipmentEvent = type == InventoryEventType.EQUIPPED
                || type == InventoryEventType.UNEQUIPPED;
        if (equipmentEvent && slot == null) {
            throw new IllegalArgumentException("Eventos de equipamento precisam informar o slot.");
        }
        if (!equipmentEvent && slot != null) {
            throw new IllegalArgumentException("Somente eventos de equipamento podem informar um slot.");
        }
        this.slot = slot;
        this.quantityBefore = quantityBefore;
        this.quantityAfter = quantityAfter;
        this.summary = requireText(summary, "O resumo do evento é obrigatório.");
    }

    public int getSequence() { return sequence; }
    public InventoryEventType getType() { return type; }
    public String getItemId() { return itemId; }
    public String getSourceId() { return sourceId; }
    public Optional<EquipmentSlot> getSlot() { return Optional.ofNullable(slot); }
    public int getQuantityBefore() { return quantityBefore; }
    public int getQuantityAfter() { return quantityAfter; }
    public String getSummary() { return summary; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof InventoryEvent)) return false;
        InventoryEvent that = (InventoryEvent) other;
        return sequence == that.sequence
                && quantityBefore == that.quantityBefore
                && quantityAfter == that.quantityAfter
                && type == that.type
                && itemId.equals(that.itemId)
                && sourceId.equals(that.sourceId)
                && slot == that.slot
                && summary.equals(that.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                sequence, type, itemId, sourceId, slot, quantityBefore, quantityAfter, summary
        );
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
