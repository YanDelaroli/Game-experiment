package com.yandelaroli.rpgsolo.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class WorldMemory {
    private final LinkedHashMap<String, NpcStatus> npcStatuses;
    private final LinkedHashMap<String, CityStatus> cityStatuses;
    private final LinkedHashMap<String, QuestProgress> quests;
    private final LinkedHashSet<String> enemyFactionIds;
    private final LinkedHashSet<String> betrayedCharacterIds;
    private final LinkedHashSet<String> foundItemIds;
    private final LinkedHashMap<String, ImportantDecision> importantDecisions;
    private final ArrayList<WorldMemoryEvent> history;

    private WorldMemory(
            Map<String, NpcStatus> npcStatuses,
            Map<String, CityStatus> cityStatuses,
            Map<String, QuestProgress> quests,
            Set<String> enemyFactionIds,
            Set<String> betrayedCharacterIds,
            Set<String> foundItemIds,
            Map<String, ImportantDecision> importantDecisions,
            List<WorldMemoryEvent> history
    ) {
        this.npcStatuses = copyMap(npcStatuses, "Os estados de NPC são obrigatórios.");
        this.cityStatuses = copyMap(cityStatuses, "Os estados de cidade são obrigatórios.");
        this.quests = copyMap(quests, "Os estados de missão são obrigatórios.");
        this.enemyFactionIds = copyIdentifiers(enemyFactionIds, "As facções inimigas são obrigatórias.");
        this.betrayedCharacterIds = copyIdentifiers(
                betrayedCharacterIds,
                "Os personagens traídos são obrigatórios."
        );
        this.foundItemIds = copyIdentifiers(foundItemIds, "Os itens encontrados são obrigatórios.");
        this.importantDecisions = copyMap(
                importantDecisions,
                "As decisões importantes são obrigatórias."
        );
        this.history = copyHistory(history);
    }

    public static WorldMemory empty() {
        return restore(
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList()
        );
    }

    public static WorldMemory restore(
            Map<String, NpcStatus> npcStatuses,
            Map<String, CityStatus> cityStatuses,
            Map<String, QuestProgress> quests,
            Set<String> enemyFactionIds,
            Set<String> betrayedCharacterIds,
            Set<String> foundItemIds,
            Map<String, ImportantDecision> importantDecisions,
            List<WorldMemoryEvent> history
    ) {
        return new WorldMemory(
                npcStatuses,
                cityStatuses,
                quests,
                enemyFactionIds,
                betrayedCharacterIds,
                foundItemIds,
                importantDecisions,
                history
        );
    }

    public Optional<NpcStatus> findNpcStatus(String npcId) {
        return Optional.ofNullable(npcStatuses.get(normalize(npcId)));
    }

    public Optional<CityStatus> findCityStatus(String cityId) {
        return Optional.ofNullable(cityStatuses.get(normalize(cityId)));
    }

    public QuestProgress getQuestProgress(String questId) {
        QuestProgress progress = quests.get(normalize(questId));
        return progress == null ? QuestProgress.notStarted() : progress;
    }

    public boolean isFactionEnemy(String factionId) {
        return enemyFactionIds.contains(normalize(factionId));
    }

    public boolean hasBetrayedCharacter(String characterId) {
        return betrayedCharacterIds.contains(normalize(characterId));
    }

    public boolean hasFoundItem(String itemId) {
        return foundItemIds.contains(normalize(itemId));
    }

    public Optional<ImportantDecision> findImportantDecision(String decisionId) {
        return Optional.ofNullable(importantDecisions.get(normalize(decisionId)));
    }

    public int getFactCount() {
        return npcStatuses.size()
                + cityStatuses.size()
                + quests.size()
                + enemyFactionIds.size()
                + betrayedCharacterIds.size()
                + foundItemIds.size()
                + importantDecisions.size();
    }

    public int getNextSequence() {
        return history.size() + 1;
    }

    public Map<String, NpcStatus> getNpcStatuses() {
        return Collections.unmodifiableMap(npcStatuses);
    }

    public Map<String, CityStatus> getCityStatuses() {
        return Collections.unmodifiableMap(cityStatuses);
    }

    public Map<String, QuestProgress> getQuests() {
        return Collections.unmodifiableMap(quests);
    }

    public Set<String> getEnemyFactionIds() {
        return Collections.unmodifiableSet(enemyFactionIds);
    }

    public Set<String> getBetrayedCharacterIds() {
        return Collections.unmodifiableSet(betrayedCharacterIds);
    }

    public Set<String> getFoundItemIds() {
        return Collections.unmodifiableSet(foundItemIds);
    }

    public Map<String, ImportantDecision> getImportantDecisions() {
        return Collections.unmodifiableMap(importantDecisions);
    }

    public List<WorldMemoryEvent> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof WorldMemory)) return false;
        WorldMemory that = (WorldMemory) other;
        return npcStatuses.equals(that.npcStatuses)
                && cityStatuses.equals(that.cityStatuses)
                && quests.equals(that.quests)
                && enemyFactionIds.equals(that.enemyFactionIds)
                && betrayedCharacterIds.equals(that.betrayedCharacterIds)
                && foundItemIds.equals(that.foundItemIds)
                && importantDecisions.equals(that.importantDecisions)
                && history.equals(that.history);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                npcStatuses,
                cityStatuses,
                quests,
                enemyFactionIds,
                betrayedCharacterIds,
                foundItemIds,
                importantDecisions,
                history
        );
    }

    private static <T> LinkedHashMap<String, T> copyMap(Map<String, T> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashMap<String, T> copy = new LinkedHashMap<>();
        for (Map.Entry<String, T> entry : source.entrySet()) {
            copy.put(requireIdentifier(entry.getKey()), Objects.requireNonNull(entry.getValue(), message));
        }
        return copy;
    }

    private static LinkedHashSet<String> copyIdentifiers(Set<String> source, String message) {
        Objects.requireNonNull(source, message);
        LinkedHashSet<String> copy = new LinkedHashSet<>();
        for (String value : source) copy.add(requireIdentifier(value));
        return copy;
    }

    private static ArrayList<WorldMemoryEvent> copyHistory(List<WorldMemoryEvent> source) {
        Objects.requireNonNull(source, "O histórico do mundo é obrigatório.");
        ArrayList<WorldMemoryEvent> copy = new ArrayList<>();
        for (int index = 0; index < source.size(); index++) {
            WorldMemoryEvent event = Objects.requireNonNull(source.get(index));
            if (event.getSequence() != index + 1) {
                throw new IllegalArgumentException("O histórico do mundo precisa ter sequência contínua.");
            }
            copy.add(event);
        }
        return copy;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String requireIdentifier(String value) {
        String result = normalize(value);
        if (result.isEmpty()) {
            throw new IllegalArgumentException("O identificador da memória do mundo não pode estar vazio.");
        }
        return result;
    }
}
