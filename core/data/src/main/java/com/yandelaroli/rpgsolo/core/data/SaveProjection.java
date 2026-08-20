package com.yandelaroli.rpgsolo.core.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Fotografia relacional derivada de um {@code SaveGame}; nunca substitui o payload canônico. */
public final class SaveProjection {
    private final String slotId;
    private final long saveUpdatedAt;
    private final CharacterRow character;
    private final List<InventoryItemRow> inventoryItems;
    private final List<EquipmentRow> equipment;
    private final List<WorldFactRow> worldFacts;
    private final List<NpcRow> npcs;
    private final List<QuestRow> quests;
    private final List<FactionRow> factions;
    private final List<HistoryRow> history;

    SaveProjection(
            String slotId,
            long saveUpdatedAt,
            CharacterRow character,
            List<InventoryItemRow> inventoryItems,
            List<EquipmentRow> equipment,
            List<WorldFactRow> worldFacts,
            List<NpcRow> npcs,
            List<QuestRow> quests,
            List<FactionRow> factions,
            List<HistoryRow> history
    ) {
        this.slotId = requireText(slotId);
        this.saveUpdatedAt = saveUpdatedAt;
        this.character = Objects.requireNonNull(character);
        this.inventoryItems = copy(inventoryItems);
        this.equipment = copy(equipment);
        this.worldFacts = copy(worldFacts);
        this.npcs = copy(npcs);
        this.quests = copy(quests);
        this.factions = copy(factions);
        this.history = copy(history);
    }

    public String getSlotId() { return slotId; }
    public long getSaveUpdatedAt() { return saveUpdatedAt; }
    public CharacterRow getCharacter() { return character; }
    public List<InventoryItemRow> getInventoryItems() { return inventoryItems; }
    public List<EquipmentRow> getEquipment() { return equipment; }
    public List<WorldFactRow> getWorldFacts() { return worldFacts; }
    public List<NpcRow> getNpcs() { return npcs; }
    public List<QuestRow> getQuests() { return quests; }
    public List<FactionRow> getFactions() { return factions; }
    public List<HistoryRow> getHistory() { return history; }

    public static final class CharacterRow {
        private final String characterId;
        private final String name;
        private final String origin;
        private final int level;
        private final int experience;
        private final int currentHealth;
        private final int maxHealth;
        private final int currentEnergy;
        private final int maxEnergy;

        CharacterRow(
                String characterId, String name, String origin, int level, int experience,
                int currentHealth, int maxHealth, int currentEnergy, int maxEnergy
        ) {
            this.characterId = requireText(characterId);
            this.name = requireText(name);
            this.origin = requireText(origin);
            this.level = level;
            this.experience = experience;
            this.currentHealth = currentHealth;
            this.maxHealth = maxHealth;
            this.currentEnergy = currentEnergy;
            this.maxEnergy = maxEnergy;
        }

        public String getCharacterId() { return characterId; }
        public String getName() { return name; }
        public String getOrigin() { return origin; }
        public int getLevel() { return level; }
        public int getExperience() { return experience; }
        public int getCurrentHealth() { return currentHealth; }
        public int getMaxHealth() { return maxHealth; }
        public int getCurrentEnergy() { return currentEnergy; }
        public int getMaxEnergy() { return maxEnergy; }
    }

    public static final class InventoryItemRow {
        private final String itemId;
        private final int quantity;
        private final boolean discovered;

        InventoryItemRow(String itemId, int quantity, boolean discovered) {
            this.itemId = requireText(itemId);
            this.quantity = quantity;
            this.discovered = discovered;
        }

        public String getItemId() { return itemId; }
        public int getQuantity() { return quantity; }
        public boolean isDiscovered() { return discovered; }
    }

    public static final class EquipmentRow {
        private final String slot;
        private final String itemId;

        EquipmentRow(String slot, String itemId) {
            this.slot = requireText(slot);
            this.itemId = requireText(itemId);
        }

        public String getSlot() { return slot; }
        public String getItemId() { return itemId; }
    }

    public static final class WorldFactRow {
        private final String type;
        private final String subjectId;
        private final String value;
        private final String summary;

        WorldFactRow(String type, String subjectId, String value, String summary) {
            this.type = requireText(type);
            this.subjectId = requireText(subjectId);
            this.value = value == null ? "" : value;
            this.summary = summary == null ? "" : summary;
        }

        public String getType() { return type; }
        public String getSubjectId() { return subjectId; }
        public String getValue() { return value; }
        public String getSummary() { return summary; }
    }

    public static final class NpcRow {
        private final String npcId;
        private final String worldStatus;
        private final boolean tracksRelationship;
        private final int approval;
        private final String relationshipTier;
        private final String companionStatus;

        NpcRow(
                String npcId, String worldStatus, boolean tracksRelationship, int approval,
                String relationshipTier, String companionStatus
        ) {
            this.npcId = requireText(npcId);
            this.worldStatus = worldStatus == null ? "" : worldStatus;
            this.tracksRelationship = tracksRelationship;
            this.approval = approval;
            this.relationshipTier = relationshipTier == null ? "" : relationshipTier;
            this.companionStatus = companionStatus == null ? "" : companionStatus;
        }

        public String getNpcId() { return npcId; }
        public String getWorldStatus() { return worldStatus; }
        public boolean isTracksRelationship() { return tracksRelationship; }
        public int getApproval() { return approval; }
        public String getRelationshipTier() { return relationshipTier; }
        public String getCompanionStatus() { return companionStatus; }
    }

    public static final class QuestRow {
        private final String scope;
        private final String questId;
        private final String status;
        private final String outcomeId;

        QuestRow(String scope, String questId, String status, String outcomeId) {
            this.scope = requireText(scope);
            this.questId = requireText(questId);
            this.status = requireText(status);
            this.outcomeId = outcomeId == null ? "" : outcomeId;
        }

        public String getScope() { return scope; }
        public String getQuestId() { return questId; }
        public String getStatus() { return status; }
        public String getOutcomeId() { return outcomeId; }
    }

    public static final class FactionRow {
        private final String factionId;
        private final int reputation;
        private final String standing;

        FactionRow(String factionId, int reputation, String standing) {
            this.factionId = requireText(factionId);
            this.reputation = reputation;
            this.standing = requireText(standing);
        }

        public String getFactionId() { return factionId; }
        public int getReputation() { return reputation; }
        public String getStanding() { return standing; }
    }

    public static final class HistoryRow {
        private final String domain;
        private final int sequence;
        private final String eventType;
        private final String subjectId;
        private final String summary;

        HistoryRow(String domain, int sequence, String eventType, String subjectId, String summary) {
            this.domain = requireText(domain);
            if (sequence < 1) throw new IllegalArgumentException("A sequência do histórico é inválida.");
            this.sequence = sequence;
            this.eventType = requireText(eventType);
            this.subjectId = requireText(subjectId);
            this.summary = summary == null ? "" : summary;
        }

        public String getDomain() { return domain; }
        public int getSequence() { return sequence; }
        public String getEventType() { return eventType; }
        public String getSubjectId() { return subjectId; }
        public String getSummary() { return summary; }
    }

    private static <T> List<T> copy(List<T> source) {
        Objects.requireNonNull(source);
        return Collections.unmodifiableList(new ArrayList<>(source));
    }

    private static String requireText(String value) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) throw new IllegalArgumentException("O valor projetado é obrigatório.");
        return result;
    }
}
