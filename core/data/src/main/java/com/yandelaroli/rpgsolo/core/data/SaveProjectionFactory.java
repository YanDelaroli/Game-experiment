package com.yandelaroli.rpgsolo.core.data;

import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.EquipmentSlot;
import com.yandelaroli.rpgsolo.core.model.FactionConflictState;
import com.yandelaroli.rpgsolo.core.model.FactionEvent;
import com.yandelaroli.rpgsolo.core.model.FactionMissionStatus;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.ImportantDecision;
import com.yandelaroli.rpgsolo.core.model.InventoryEvent;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipEvent;
import com.yandelaroli.rpgsolo.core.model.NpcRelationshipState;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.PoliticalConsequence;
import com.yandelaroli.rpgsolo.core.model.ProceduralRecord;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Converte o estado imutável do jogo em linhas relacionais determinísticas e reconstruíveis. */
public final class SaveProjectionFactory {
    public static final String DOMAIN_NARRATIVE = "NARRATIVE";
    public static final String DOMAIN_CAMPAIGN = "CAMPAIGN";
    public static final String DOMAIN_WORLD = "WORLD";
    public static final String DOMAIN_NPC = "NPC";
    public static final String DOMAIN_FACTION = "FACTION";
    public static final String DOMAIN_INVENTORY = "INVENTORY";
    public static final String DOMAIN_PROCEDURAL = "PROCEDURAL";

    public SaveProjection create(SaveGame saveGame) {
        Objects.requireNonNull(saveGame, "O save é obrigatório.");
        return new SaveProjection(
                saveGame.getSlotId(),
                saveGame.getUpdatedAtEpochMillis(),
                character(saveGame.getCharacter()),
                inventory(saveGame.getInventoryProgress()),
                equipment(saveGame.getInventoryProgress()),
                worldFacts(saveGame),
                npcs(saveGame),
                quests(saveGame),
                factions(saveGame.getFactionProgress()),
                history(saveGame)
        );
    }

    private SaveProjection.CharacterRow character(CharacterProfile character) {
        return new SaveProjection.CharacterRow(
                character.getId(),
                character.getName(),
                character.getOrigin().name(),
                character.getLevel(),
                character.getExperience(),
                character.getCurrentHealth(),
                character.getMaxHealth(),
                character.getCurrentEnergy(),
                character.getMaxEnergy()
        );
    }

    private List<SaveProjection.InventoryItemRow> inventory(InventoryProgress inventory) {
        List<SaveProjection.InventoryItemRow> rows = new ArrayList<>();
        Set<String> itemIds = new LinkedHashSet<>(inventory.getDiscoveredItemIds());
        itemIds.addAll(inventory.getQuantities().keySet());
        for (String itemId : itemIds) {
            rows.add(new SaveProjection.InventoryItemRow(
                    itemId,
                    inventory.getQuantity(itemId),
                    inventory.hasDiscovered(itemId)
            ));
        }
        return rows;
    }

    private List<SaveProjection.EquipmentRow> equipment(InventoryProgress inventory) {
        List<SaveProjection.EquipmentRow> rows = new ArrayList<>();
        for (Map.Entry<EquipmentSlot, String> entry : inventory.getEquippedItems().entrySet()) {
            rows.add(new SaveProjection.EquipmentRow(entry.getKey().name(), entry.getValue()));
        }
        return rows;
    }

    private List<SaveProjection.WorldFactRow> worldFacts(SaveGame saveGame) {
        List<SaveProjection.WorldFactRow> rows = new ArrayList<>();
        WorldMemory memory = saveGame.getWorldMemory();

        rows.add(new SaveProjection.WorldFactRow(
                "EXPLORATION_POSITION",
                "current",
                saveGame.getExplorationProgress().getCurrentPosition().getX() + ":" +
                        saveGame.getExplorationProgress().getCurrentPosition().getY(),
                saveGame.getExplorationProgress().getVisitedCellKeys().size() +
                        " células visitadas e " +
                        saveGame.getExplorationProgress().getTraveledHours() + " horas de viagem."
        ));
        for (String locationId : saveGame.getExplorationProgress().getDiscoveredLocationIds()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "DISCOVERED_LOCATION", locationId, "DISCOVERED", "Local descoberto."
            ));
        }
        for (Map.Entry<String, NpcStatus> entry : memory.getNpcStatuses().entrySet()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "NPC_STATUS", entry.getKey(), entry.getValue().name(), "Estado persistente do NPC."
            ));
        }
        memory.getCityStatuses().forEach((cityId, status) -> rows.add(
                new SaveProjection.WorldFactRow(
                        "CITY_STATUS", cityId, status.name(), "Estado persistente da cidade."
                )
        ));
        memory.getQuests().forEach((questId, progress) -> rows.add(
                new SaveProjection.WorldFactRow(
                        "WORLD_QUEST", questId, questValue(progress), "Missão registrada na memória do mundo."
                )
        ));
        for (String factionId : memory.getEnemyFactionIds()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "ENEMY_FACTION", factionId, "ENEMY", "Facção declarada inimiga."
            ));
        }
        for (String characterId : memory.getBetrayedCharacterIds()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "BETRAYED_CHARACTER", characterId, "BETRAYED", "Personagem traído."
            ));
        }
        for (String itemId : memory.getFoundItemIds()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "FOUND_ITEM", itemId, "FOUND", "Item importante encontrado."
            ));
        }
        for (Map.Entry<String, ImportantDecision> entry : memory.getImportantDecisions().entrySet()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "IMPORTANT_DECISION",
                    entry.getKey(),
                    entry.getValue().getOutcomeId(),
                    entry.getValue().getSummary()
            ));
        }

        for (Map.Entry<String, FactionConflictState> entry :
                saveGame.getFactionProgress().getConflicts().entrySet()) {
            FactionConflictState conflict = entry.getValue();
            String value = conflict.getStatus().name();
            if (!conflict.getDominantFactionId().isEmpty()) {
                value += ":" + conflict.getDominantFactionId();
            }
            rows.add(new SaveProjection.WorldFactRow(
                    "FACTION_CONFLICT", entry.getKey(), value, "Estado do conflito político."
            ));
        }
        for (Map.Entry<String, PoliticalConsequence> entry :
                saveGame.getFactionProgress().getPoliticalConsequences().entrySet()) {
            rows.add(new SaveProjection.WorldFactRow(
                    "POLITICAL_CONSEQUENCE",
                    entry.getKey(),
                    entry.getValue().getOutcomeId(),
                    entry.getValue().getSummary()
            ));
        }
        rows.add(new SaveProjection.WorldFactRow(
                "PROCEDURAL_STATE",
                "world-seed",
                Long.toUnsignedString(saveGame.getProceduralProgress().getWorldSeed()),
                "Próxima sequência: " + saveGame.getProceduralProgress().getNextSequence() + "."
        ));
        return rows;
    }

    private List<SaveProjection.NpcRow> npcs(SaveGame saveGame) {
        Set<String> npcIds = new LinkedHashSet<>(saveGame.getWorldMemory().getNpcStatuses().keySet());
        npcIds.addAll(saveGame.getNpcRosterProgress().getRelationships().keySet());
        List<SaveProjection.NpcRow> rows = new ArrayList<>();
        for (String npcId : npcIds) {
            NpcRelationshipState relationship =
                    saveGame.getNpcRosterProgress().getRelationships().get(npcId);
            String worldStatus = saveGame.getWorldMemory().findNpcStatus(npcId)
                    .map(Enum::name)
                    .orElse("");
            rows.add(new SaveProjection.NpcRow(
                    npcId,
                    worldStatus,
                    relationship != null,
                    relationship == null ? 0 : relationship.getApproval(),
                    relationship == null ? "" : relationship.getRelationshipTier().name(),
                    relationship == null ? "" : relationship.getCompanionStatus().name()
            ));
        }
        return rows;
    }

    private List<SaveProjection.QuestRow> quests(SaveGame saveGame) {
        List<SaveProjection.QuestRow> rows = new ArrayList<>();
        for (Map.Entry<String, QuestProgress> entry :
                saveGame.getNarrativeProgress().getQuests().entrySet()) {
            rows.add(quest("NARRATIVE", entry.getKey(), entry.getValue()));
        }
        for (Map.Entry<String, QuestProgress> entry :
                saveGame.getCampaignProgress().getQuests().entrySet()) {
            rows.add(quest("CAMPAIGN", entry.getKey(), entry.getValue()));
        }
        for (Map.Entry<String, QuestProgress> entry : saveGame.getWorldMemory().getQuests().entrySet()) {
            rows.add(quest("WORLD", entry.getKey(), entry.getValue()));
        }
        for (Map.Entry<String, FactionMissionStatus> entry :
                saveGame.getFactionProgress().getMissions().entrySet()) {
            rows.add(new SaveProjection.QuestRow(
                    "FACTION", entry.getKey(), entry.getValue().name(), ""
            ));
        }
        return rows;
    }

    private SaveProjection.QuestRow quest(String scope, String questId, QuestProgress progress) {
        return new SaveProjection.QuestRow(
                scope, questId, progress.getStatus().name(), progress.getOutcomeId()
        );
    }

    private List<SaveProjection.FactionRow> factions(FactionProgress progress) {
        List<SaveProjection.FactionRow> rows = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : progress.getReputations().entrySet()) {
            rows.add(new SaveProjection.FactionRow(
                    entry.getKey(),
                    entry.getValue(),
                    progress.getStanding(entry.getKey()).name()
            ));
        }
        return rows;
    }

    private List<SaveProjection.HistoryRow> history(SaveGame saveGame) {
        List<SaveProjection.HistoryRow> rows = new ArrayList<>();
        List<String> decisions = saveGame.getNarrativeProgress().getDecisionIds();
        for (int index = 0; index < decisions.size(); index++) {
            String decisionId = decisions.get(index);
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_NARRATIVE,
                    index + 1,
                    "CHOICE",
                    decisionId,
                    "Escolha narrativa registrada."
            ));
        }
        List<String> campaignDecisions = saveGame.getCampaignProgress().getDecisionIds();
        for (int index = 0; index < campaignDecisions.size(); index++) {
            String decisionId = campaignDecisions.get(index);
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_CAMPAIGN,
                    index + 1,
                    "CHOICE",
                    decisionId,
                    "Escolha da campanha principal registrada."
            ));
        }
        for (WorldMemoryEvent event : saveGame.getWorldMemory().getHistory()) {
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_WORLD,
                    event.getSequence(),
                    event.getType().name(),
                    event.getSubjectId(),
                    event.getSummary()
            ));
        }
        for (NpcRelationshipEvent event : saveGame.getNpcRosterProgress().getHistory()) {
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_NPC,
                    event.getSequence(),
                    event.getType().name(),
                    event.getNpcId(),
                    event.getSummary()
            ));
        }
        for (FactionEvent event : saveGame.getFactionProgress().getHistory()) {
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_FACTION,
                    event.getSequence(),
                    event.getType().name(),
                    event.getSubjectId(),
                    event.getSummary()
            ));
        }
        for (InventoryEvent event : saveGame.getInventoryProgress().getHistory()) {
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_INVENTORY,
                    event.getSequence(),
                    event.getType().name(),
                    event.getItemId(),
                    event.getSummary()
            ));
        }
        for (ProceduralRecord record : saveGame.getProceduralProgress().getHistory()) {
            rows.add(new SaveProjection.HistoryRow(
                    DOMAIN_PROCEDURAL,
                    record.getSequence(),
                    record.getType().name(),
                    record.getContentId(),
                    record.getTitle() + " — " + record.getSummary()
            ));
        }
        return rows;
    }

    private String questValue(QuestProgress progress) {
        if (progress.getOutcomeId().isEmpty()) return progress.getStatus().name();
        return progress.getStatus().name() + ":" + progress.getOutcomeId();
    }
}
