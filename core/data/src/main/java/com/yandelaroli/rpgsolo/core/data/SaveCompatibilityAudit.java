package com.yandelaroli.rpgsolo.core.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.yandelaroli.rpgsolo.core.model.CharacterProfile;
import com.yandelaroli.rpgsolo.core.model.ExplorationProgress;
import com.yandelaroli.rpgsolo.core.model.FactionProgress;
import com.yandelaroli.rpgsolo.core.model.InventoryProgress;
import com.yandelaroli.rpgsolo.core.model.NarrativeProgress;
import com.yandelaroli.rpgsolo.core.model.NpcRosterProgress;
import com.yandelaroli.rpgsolo.core.model.ProceduralProgress;
import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.WorldMemory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Reconstrói os dez formatos históricos e verifica migração, reabertura e projeção local. */
public final class SaveCompatibilityAudit {
    public static final int FIRST_SCHEMA_VERSION = 1;
    public static final int CURRENT_SCHEMA_VERSION = 10;

    private final SaveGameJsonCodec codec = new SaveGameJsonCodec();
    private final SaveProjectionFactory projections = new SaveProjectionFactory();

    public Report inspect(SaveGame source) {
        Objects.requireNonNull(source, "O save de referência para a migração é obrigatório.");
        ArrayList<Integer> checkedVersions = new ArrayList<>();
        ArrayList<String> issues = new ArrayList<>();
        int successfulVersions = 0;

        for (int version = FIRST_SCHEMA_VERSION; version <= CURRENT_SCHEMA_VERSION; version++) {
            checkedVersions.add(version);
            int previousIssueCount = issues.size();
            try {
                JsonObject legacy = JsonParser.parseString(codec.encode(source)).getAsJsonObject();
                downgrade(legacy, version);
                SaveGame migrated = codec.decode(legacy.toString());
                String canonical = codec.encode(migrated);
                SaveGame reopened = codec.decode(canonical);

                validateIdentity(source, migrated, version, issues);
                validateHistoricalDomains(source, migrated, version, issues);
                validateProgression(source, migrated, version, issues);
                if (!canonical.equals(codec.encode(reopened))) {
                    issue(issues, version, "a reabertura alterou o payload canônico");
                }
                validateProjection(migrated, reopened, version, issues);
            } catch (RuntimeException error) {
                issue(issues, version, "a migração lançou erro: " + error.getMessage());
            }
            if (issues.size() == previousIssueCount) successfulVersions++;
        }
        return new Report(checkedVersions, successfulVersions, issues);
    }

    private static void downgrade(JsonObject root, int version) {
        root.addProperty("schemaVersion", version);
        if (version < 2) root.remove("exploration");
        if (version < 3) root.remove("narrative");
        if (version < 4) root.remove("worldMemory");
        if (version < 5) root.remove("npcRoster");
        if (version < 6) root.remove("factions");
        if (version < 7) root.remove("inventory");
        if (version < 8) {
            JsonObject character = root.getAsJsonObject("character");
            character.remove("talents");
            character.remove("specializations");
            character.remove("unspentSkillPoints");
            character.remove("unspentSpecializationPoints");
        }
        if (version < 9) root.remove("procedural");
        if (version < 10) root.remove("campaign");
    }

    private static void validateIdentity(
            SaveGame source,
            SaveGame migrated,
            int version,
            List<String> issues
    ) {
        compare(source.getSlotId(), migrated.getSlotId(), "slot", version, issues);
        compare(source.getCharacter().getId(), migrated.getCharacter().getId(), "personagem", version, issues);
        compare(source.getCharacter().getName(), migrated.getCharacter().getName(), "nome", version, issues);
        compare(source.getPosition(), migrated.getPosition(), "posição", version, issues);
        compare(source.getCreatedAtEpochMillis(), migrated.getCreatedAtEpochMillis(), "criação", version, issues);
        compare(source.getUpdatedAtEpochMillis(), migrated.getUpdatedAtEpochMillis(), "atualização", version, issues);
        compare(source.getCharacter().getLevel(), migrated.getCharacter().getLevel(), "nível", version, issues);
    }

    private static void validateHistoricalDomains(
            SaveGame source,
            SaveGame migrated,
            int version,
            List<String> issues
    ) {
        ExplorationProgress expectedExploration = version >= 2
                ? source.getExplorationProgress()
                : ExplorationProgress.initial(source.getPosition());
        NarrativeProgress expectedNarrative = version >= 3
                ? source.getNarrativeProgress()
                : NarrativeProgress.empty();
        WorldMemory expectedWorld = version >= 4 ? source.getWorldMemory() : WorldMemory.empty();
        NpcRosterProgress expectedNpcs = version >= 5
                ? source.getNpcRosterProgress()
                : NpcRosterProgress.empty();
        FactionProgress expectedFactions = version >= 6
                ? source.getFactionProgress()
                : FactionProgress.empty();
        InventoryProgress expectedInventory = version >= 7
                ? source.getInventoryProgress()
                : InventoryProgress.empty();
        ProceduralProgress expectedProcedural = version >= 9
                ? source.getProceduralProgress()
                : ProceduralProgress.initial(SaveGame.deriveProceduralSeed(
                        source.getSlotId(),
                        source.getCharacter().getId(),
                        source.getCreatedAtEpochMillis()
                ));
        NarrativeProgress expectedCampaign = version >= 10
                ? source.getCampaignProgress()
                : NarrativeProgress.empty();

        compare(expectedExploration, migrated.getExplorationProgress(), "exploração", version, issues);
        compare(expectedNarrative, migrated.getNarrativeProgress(), "narrativa", version, issues);
        compare(expectedWorld, migrated.getWorldMemory(), "memória do mundo", version, issues);
        compare(expectedNpcs, migrated.getNpcRosterProgress(), "NPCs", version, issues);
        compare(expectedFactions, migrated.getFactionProgress(), "facções", version, issues);
        compare(expectedInventory, migrated.getInventoryProgress(), "inventário", version, issues);
        compare(expectedProcedural, migrated.getProceduralProgress(), "geração procedural", version, issues);
        compare(expectedCampaign, migrated.getCampaignProgress(), "campanha", version, issues);
    }

    private static void validateProgression(
            SaveGame source,
            SaveGame migrated,
            int version,
            List<String> issues
    ) {
        CharacterProfile expected = source.getCharacter();
        CharacterProfile restored = migrated.getCharacter();
        if (version >= 8) {
            compare(expected.getTalents(), restored.getTalents(), "talentos", version, issues);
            compare(expected.getSpecializations(), restored.getSpecializations(), "especializações", version, issues);
            compare(expected.getUnspentSkillPoints(), restored.getUnspentSkillPoints(),
                    "pontos de habilidade", version, issues);
            compare(expected.getUnspentSpecializationPoints(), restored.getUnspentSpecializationPoints(),
                    "pontos de especialização", version, issues);
        } else {
            compare(CharacterProfile.skillPointsEarnedThroughLevel(restored.getLevel()),
                    restored.getUnspentSkillPoints(), "migração de habilidades", version, issues);
            compare(CharacterProfile.specializationPointsEarnedThroughLevel(restored.getLevel()),
                    restored.getUnspentSpecializationPoints(), "migração de especializações", version, issues);
            if (restored.getTalents().size() != 1 || !restored.getSpecializations().isEmpty()) {
                issue(issues, version, "progressão antiga recebeu talentos ou especializações indevidos");
            }
        }
        if (restored.getCurrentHealth() < 0 || restored.getCurrentHealth() > restored.getMaxHealth()) {
            issue(issues, version, "a vida restaurada excede os limites do personagem");
        }
        if (restored.getCurrentEnergy() < 0 || restored.getCurrentEnergy() > restored.getMaxEnergy()) {
            issue(issues, version, "a energia restaurada excede os limites do personagem");
        }
    }

    private void validateProjection(
            SaveGame migrated,
            SaveGame reopened,
            int version,
            List<String> issues
    ) {
        SaveProjection first = projections.create(migrated);
        SaveProjection second = projections.create(reopened);
        compare(migrated.getSlotId(), first.getSlotId(), "slot da projeção", version, issues);
        compare(migrated.getCharacter().getId(), first.getCharacter().getCharacterId(),
                "personagem projetado", version, issues);
        compare(first.getWorldFacts().size(), second.getWorldFacts().size(),
                "fatos projetados", version, issues);
        compare(first.getQuests().size(), second.getQuests().size(),
                "missões projetadas", version, issues);
        compare(first.getHistory().size(), second.getHistory().size(),
                "histórico projetado", version, issues);
        compare(first.getInventoryItems().size(), second.getInventoryItems().size(),
                "inventário projetado", version, issues);
    }

    private static void compare(
            Object expected,
            Object actual,
            String label,
            int version,
            List<String> issues
    ) {
        if (!Objects.equals(expected, actual)) {
            issue(issues, version, label + " divergiu após a migração");
        }
    }

    private static void issue(List<String> issues, int version, String message) {
        issues.add("Schema " + version + ": " + message);
    }

    public static final class Report {
        private final List<Integer> checkedSchemaVersions;
        private final int successfulSchemaCount;
        private final List<String> issues;

        Report(List<Integer> checkedSchemaVersions, int successfulSchemaCount, List<String> issues) {
            this.checkedSchemaVersions = Collections.unmodifiableList(new ArrayList<>(checkedSchemaVersions));
            this.successfulSchemaCount = successfulSchemaCount;
            this.issues = Collections.unmodifiableList(new ArrayList<>(issues));
        }

        public boolean isSuccessful() {
            return issues.isEmpty() && successfulSchemaCount == checkedSchemaVersions.size();
        }

        public int getSuccessfulSchemaCount() { return successfulSchemaCount; }
        public List<Integer> getCheckedSchemaVersions() { return checkedSchemaVersions; }
        public List<String> getIssues() { return issues; }
    }
}
