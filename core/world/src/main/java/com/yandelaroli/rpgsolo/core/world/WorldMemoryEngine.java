package com.yandelaroli.rpgsolo.core.world;

import com.yandelaroli.rpgsolo.core.model.CityStatus;
import com.yandelaroli.rpgsolo.core.model.ImportantDecision;
import com.yandelaroli.rpgsolo.core.model.NpcStatus;
import com.yandelaroli.rpgsolo.core.model.QuestProgress;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEvent;
import com.yandelaroli.rpgsolo.core.model.WorldMemoryEventType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class WorldMemoryEngine {
    private WorldMemory memory;

    public WorldMemoryEngine(WorldMemory initialMemory) {
        this.memory = Objects.requireNonNull(initialMemory, "A memória inicial do mundo é obrigatória.");
    }

    public WorldMemory getMemory() {
        return memory;
    }

    public WorldMemoryUpdate recordNpcStatus(
            String npcId,
            NpcStatus newStatus,
            String sourceId,
            String summary
    ) {
        String id = requireIdentifier(npcId);
        Objects.requireNonNull(newStatus, "O estado do NPC é obrigatório.");
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        NpcStatus previous = memory.findNpcStatus(id).orElse(null);
        if (previous == newStatus) {
            return WorldMemoryUpdate.unchanged("O estado desse NPC já estava registrado.", memory);
        }
        if (previous == NpcStatus.DEAD && newStatus == NpcStatus.ALIVE) {
            return WorldMemoryUpdate.rejected(
                    "Conflito recusado: um NPC morto não pode voltar a vivo sem uma regra de ressurreição.",
                    memory
            );
        }

        LinkedHashMap<String, NpcStatus> values = new LinkedHashMap<>(memory.getNpcStatuses());
        values.put(id, newStatus);
        return commit(
                WorldMemoryEventType.NPC_STATUS,
                id,
                enumName(previous),
                newStatus.name(),
                source,
                description,
                values,
                memory.getCityStatuses(),
                memory.getQuests(),
                memory.getEnemyFactionIds(),
                memory.getBetrayedCharacterIds(),
                memory.getFoundItemIds(),
                memory.getImportantDecisions()
        );
    }

    public WorldMemoryUpdate recordCityStatus(
            String cityId,
            CityStatus newStatus,
            String sourceId,
            String summary
    ) {
        String id = requireIdentifier(cityId);
        Objects.requireNonNull(newStatus, "O estado da cidade é obrigatório.");
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        CityStatus previous = memory.findCityStatus(id).orElse(null);
        if (previous == newStatus) {
            return WorldMemoryUpdate.unchanged("O destino dessa cidade já estava registrado.", memory);
        }
        if (previous == CityStatus.DESTROYED) {
            return WorldMemoryUpdate.rejected(
                    "Conflito recusado: uma cidade destruída não pode mudar sem uma regra de reconstrução.",
                    memory
            );
        }
        if (previous == CityStatus.SAVED && newStatus == CityStatus.STANDING) {
            return WorldMemoryUpdate.rejected(
                    "Conflito recusado: o fato de a cidade ter sido salva não pode ser apagado.",
                    memory
            );
        }

        LinkedHashMap<String, CityStatus> values = new LinkedHashMap<>(memory.getCityStatuses());
        values.put(id, newStatus);
        return commit(
                WorldMemoryEventType.CITY_STATUS,
                id,
                enumName(previous),
                newStatus.name(),
                source,
                description,
                memory.getNpcStatuses(),
                values,
                memory.getQuests(),
                memory.getEnemyFactionIds(),
                memory.getBetrayedCharacterIds(),
                memory.getFoundItemIds(),
                memory.getImportantDecisions()
        );
    }

    public WorldMemoryUpdate startQuest(String questId, String sourceId, String summary) {
        return recordQuest(questId, QuestProgress.active(), sourceId, summary);
    }

    public WorldMemoryUpdate completeQuest(
            String questId,
            String outcomeId,
            String sourceId,
            String summary
    ) {
        return recordQuest(questId, QuestProgress.completed(outcomeId), sourceId, summary);
    }

    public WorldMemoryUpdate failQuest(
            String questId,
            String outcomeId,
            String sourceId,
            String summary
    ) {
        return recordQuest(questId, QuestProgress.failed(outcomeId), sourceId, summary);
    }

    public WorldMemoryUpdate markFactionEnemy(String factionId, String sourceId, String summary) {
        String id = requireIdentifier(factionId);
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        if (memory.isFactionEnemy(id)) {
            return WorldMemoryUpdate.unchanged("Essa facção já era considerada inimiga.", memory);
        }
        LinkedHashSet<String> values = new LinkedHashSet<>(memory.getEnemyFactionIds());
        values.add(id);
        return commit(
                WorldMemoryEventType.FACTION_ENEMY,
                id,
                "",
                "ENEMY",
                source,
                description,
                memory.getNpcStatuses(),
                memory.getCityStatuses(),
                memory.getQuests(),
                values,
                memory.getBetrayedCharacterIds(),
                memory.getFoundItemIds(),
                memory.getImportantDecisions()
        );
    }

    public WorldMemoryUpdate recordBetrayal(String characterId, String sourceId, String summary) {
        String id = requireIdentifier(characterId);
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        if (memory.hasBetrayedCharacter(id)) {
            return WorldMemoryUpdate.unchanged("Essa traição já estava registrada.", memory);
        }
        LinkedHashSet<String> values = new LinkedHashSet<>(memory.getBetrayedCharacterIds());
        values.add(id);
        return commit(
                WorldMemoryEventType.CHARACTER_BETRAYED,
                id,
                "",
                "BETRAYED",
                source,
                description,
                memory.getNpcStatuses(),
                memory.getCityStatuses(),
                memory.getQuests(),
                memory.getEnemyFactionIds(),
                values,
                memory.getFoundItemIds(),
                memory.getImportantDecisions()
        );
    }

    public WorldMemoryUpdate recordItemFound(String itemId, String sourceId, String summary) {
        String id = requireIdentifier(itemId);
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        if (memory.hasFoundItem(id)) {
            return WorldMemoryUpdate.unchanged("Esse item já constava como encontrado.", memory);
        }
        LinkedHashSet<String> values = new LinkedHashSet<>(memory.getFoundItemIds());
        values.add(id);
        return commit(
                WorldMemoryEventType.ITEM_FOUND,
                id,
                "",
                "FOUND",
                source,
                description,
                memory.getNpcStatuses(),
                memory.getCityStatuses(),
                memory.getQuests(),
                memory.getEnemyFactionIds(),
                memory.getBetrayedCharacterIds(),
                values,
                memory.getImportantDecisions()
        );
    }

    public WorldMemoryUpdate recordImportantDecision(
            String decisionId,
            String outcomeId,
            String sourceId,
            String summary
    ) {
        String id = requireIdentifier(decisionId);
        ImportantDecision decision = new ImportantDecision(outcomeId, summary);
        String source = requireIdentifier(sourceId);
        ImportantDecision previous = memory.findImportantDecision(id).orElse(null);
        if (previous != null && previous.getOutcomeId().equals(decision.getOutcomeId())) {
            return WorldMemoryUpdate.unchanged("Essa decisão e seu desfecho já estavam registrados.", memory);
        }
        if (previous != null) {
            return WorldMemoryUpdate.rejected(
                    "Conflito recusado: uma decisão importante não pode receber dois desfechos.",
                    memory
            );
        }
        LinkedHashMap<String, ImportantDecision> values = new LinkedHashMap<>(memory.getImportantDecisions());
        values.put(id, decision);
        return commit(
                WorldMemoryEventType.IMPORTANT_DECISION,
                id,
                "",
                decision.getOutcomeId(),
                source,
                decision.getSummary(),
                memory.getNpcStatuses(),
                memory.getCityStatuses(),
                memory.getQuests(),
                memory.getEnemyFactionIds(),
                memory.getBetrayedCharacterIds(),
                memory.getFoundItemIds(),
                values
        );
    }

    private WorldMemoryUpdate recordQuest(
            String questId,
            QuestProgress newProgress,
            String sourceId,
            String summary
    ) {
        String id = requireIdentifier(questId);
        String source = requireIdentifier(sourceId);
        String description = requireText(summary);
        QuestProgress previous = memory.getQuests().get(id);
        if (newProgress.equals(previous)) {
            return WorldMemoryUpdate.unchanged("O estado dessa missão já estava registrado.", memory);
        }
        if (previous != null && previous.isResolved()) {
            return WorldMemoryUpdate.rejected(
                    "Conflito recusado: uma missão resolvida não pode receber outro desfecho.",
                    memory
            );
        }
        if (previous != null
                && previous.getStatus() == com.yandelaroli.rpgsolo.core.model.QuestStatus.ACTIVE
                && newProgress.getStatus() == com.yandelaroli.rpgsolo.core.model.QuestStatus.ACTIVE) {
            return WorldMemoryUpdate.unchanged("Essa missão já estava em andamento.", memory);
        }

        LinkedHashMap<String, QuestProgress> values = new LinkedHashMap<>(memory.getQuests());
        values.put(id, newProgress);
        return commit(
                WorldMemoryEventType.QUEST_STATUS,
                id,
                questValue(previous),
                questValue(newProgress),
                source,
                description,
                memory.getNpcStatuses(),
                memory.getCityStatuses(),
                values,
                memory.getEnemyFactionIds(),
                memory.getBetrayedCharacterIds(),
                memory.getFoundItemIds(),
                memory.getImportantDecisions()
        );
    }

    private WorldMemoryUpdate commit(
            WorldMemoryEventType type,
            String subjectId,
            String previousValue,
            String newValue,
            String sourceId,
            String summary,
            Map<String, NpcStatus> npcStatuses,
            Map<String, CityStatus> cityStatuses,
            Map<String, QuestProgress> quests,
            Set<String> enemyFactions,
            Set<String> betrayedCharacters,
            Set<String> foundItems,
            Map<String, ImportantDecision> decisions
    ) {
        WorldMemoryEvent event = new WorldMemoryEvent(
                memory.getNextSequence(),
                type,
                subjectId,
                previousValue,
                newValue,
                sourceId,
                summary
        );
        ArrayList<WorldMemoryEvent> history = new ArrayList<>(memory.getHistory());
        history.add(event);
        memory = WorldMemory.restore(
                npcStatuses,
                cityStatuses,
                quests,
                enemyFactions,
                betrayedCharacters,
                foundItems,
                decisions,
                history
        );
        return WorldMemoryUpdate.changed(summary, memory, event);
    }

    private static String enumName(Enum<?> value) {
        return value == null ? "" : value.name();
    }

    private static String questValue(QuestProgress progress) {
        if (progress == null) return "";
        return progress.getOutcomeId().isEmpty()
                ? progress.getStatus().name()
                : progress.getStatus().name() + ":" + progress.getOutcomeId();
    }

    private static String requireIdentifier(String value) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O identificador da memória do mundo não pode estar vazio.");
        }
        return result;
    }

    private static String requireText(String value) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O resumo do acontecimento não pode estar vazio.");
        }
        return result;
    }
}
