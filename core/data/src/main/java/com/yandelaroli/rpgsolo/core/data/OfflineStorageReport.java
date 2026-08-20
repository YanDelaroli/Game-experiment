package com.yandelaroli.rpgsolo.core.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Resultado imutável da inspeção do slot e de suas projeções relacionais. */
public final class OfflineStorageReport {
    public static final String CHARACTERS = "characters";
    public static final String INVENTORY_ITEMS = "inventory_items";
    public static final String EQUIPMENT_SLOTS = "equipment_slots";
    public static final String WORLD_FACTS = "world_facts";
    public static final String NPCS = "npcs";
    public static final String QUESTS = "quests";
    public static final String FACTIONS = "factions";
    public static final String HISTORY = "history";

    private final String slotId;
    private final int databaseVersion;
    private final int projectionVersion;
    private final boolean canonicalSaveFound;
    private final boolean projectionCurrent;
    private final long saveUpdatedAt;
    private final Map<String, Integer> recordCounts;
    private final List<String> validationIssues;

    OfflineStorageReport(
            String slotId,
            int databaseVersion,
            int projectionVersion,
            boolean canonicalSaveFound,
            boolean projectionCurrent,
            long saveUpdatedAt,
            Map<String, Integer> recordCounts,
            List<String> validationIssues
    ) {
        this.slotId = Objects.requireNonNull(slotId);
        this.databaseVersion = databaseVersion;
        this.projectionVersion = projectionVersion;
        this.canonicalSaveFound = canonicalSaveFound;
        this.projectionCurrent = projectionCurrent;
        this.saveUpdatedAt = saveUpdatedAt;
        this.recordCounts = Collections.unmodifiableMap(new LinkedHashMap<>(recordCounts));
        this.validationIssues = Collections.unmodifiableList(new ArrayList<>(validationIssues));
    }

    public String getSlotId() { return slotId; }
    public int getDatabaseVersion() { return databaseVersion; }
    public int getProjectionVersion() { return projectionVersion; }
    public boolean isCanonicalSaveFound() { return canonicalSaveFound; }
    public boolean isProjectionCurrent() { return projectionCurrent; }
    public long getSaveUpdatedAt() { return saveUpdatedAt; }
    public Map<String, Integer> getRecordCounts() { return recordCounts; }
    public int getRecordCount(String category) { return recordCounts.getOrDefault(category, 0); }
    public List<String> getValidationIssues() { return validationIssues; }
    public boolean isHealthy() {
        return canonicalSaveFound && projectionCurrent && validationIssues.isEmpty();
    }
}
