package com.yandelaroli.rpgsolo.core.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Contrato explícito do banco local. O payload JSON continua sendo a fonte canônica; as tabelas
 * adicionadas na versão 2 são projeções reconstruíveis para consultas e diagnósticos offline.
 */
public final class SaveDatabaseSchema {
    public static final String DATABASE_NAME = "rpg_solo_offline.db";
    public static final int DATABASE_VERSION = 2;
    public static final int PROJECTION_VERSION = 2;

    public static final String TABLE_SAVES = "game_saves";
    public static final String TABLE_PROJECTION_INDEX = "save_projection_index";
    public static final String TABLE_CHARACTERS = "save_characters";
    public static final String TABLE_INVENTORY = "save_inventory_items";
    public static final String TABLE_EQUIPMENT = "save_equipment";
    public static final String TABLE_WORLD_FACTS = "save_world_facts";
    public static final String TABLE_NPCS = "save_npcs";
    public static final String TABLE_QUESTS = "save_quests";
    public static final String TABLE_FACTIONS = "save_factions";
    public static final String TABLE_HISTORY = "save_decision_history";

    private static final String CREATE_SAVES =
            "CREATE TABLE " + TABLE_SAVES + " (" +
                    "slot_id TEXT PRIMARY KEY NOT NULL," +
                    "payload TEXT NOT NULL," +
                    "created_at INTEGER NOT NULL," +
                    "updated_at INTEGER NOT NULL" +
                    ")";

    private static final List<String> CREATE_PROJECTIONS;

    static {
        List<String> statements = new ArrayList<>();
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_PROJECTION_INDEX + " (" +
                "slot_id TEXT PRIMARY KEY NOT NULL," +
                "save_updated_at INTEGER NOT NULL," +
                "projection_version INTEGER NOT NULL," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_CHARACTERS + " (" +
                "slot_id TEXT PRIMARY KEY NOT NULL," +
                "character_id TEXT NOT NULL," +
                "name TEXT NOT NULL," +
                "origin TEXT NOT NULL," +
                "level INTEGER NOT NULL," +
                "experience INTEGER NOT NULL," +
                "current_health INTEGER NOT NULL," +
                "max_health INTEGER NOT NULL," +
                "current_energy INTEGER NOT NULL," +
                "max_energy INTEGER NOT NULL," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_INVENTORY + " (" +
                "slot_id TEXT NOT NULL," +
                "item_id TEXT NOT NULL," +
                "quantity INTEGER NOT NULL," +
                "discovered INTEGER NOT NULL," +
                "PRIMARY KEY(slot_id, item_id)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_EQUIPMENT + " (" +
                "slot_id TEXT NOT NULL," +
                "equipment_slot TEXT NOT NULL," +
                "item_id TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, equipment_slot)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_WORLD_FACTS + " (" +
                "slot_id TEXT NOT NULL," +
                "fact_type TEXT NOT NULL," +
                "subject_id TEXT NOT NULL," +
                "value TEXT NOT NULL," +
                "summary TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, fact_type, subject_id)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_NPCS + " (" +
                "slot_id TEXT NOT NULL," +
                "npc_id TEXT NOT NULL," +
                "world_status TEXT NOT NULL," +
                "tracks_relationship INTEGER NOT NULL," +
                "approval INTEGER NOT NULL," +
                "relationship_tier TEXT NOT NULL," +
                "companion_status TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, npc_id)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_QUESTS + " (" +
                "slot_id TEXT NOT NULL," +
                "scope TEXT NOT NULL," +
                "quest_id TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "outcome_id TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, scope, quest_id)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_FACTIONS + " (" +
                "slot_id TEXT NOT NULL," +
                "faction_id TEXT NOT NULL," +
                "reputation INTEGER NOT NULL," +
                "standing TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, faction_id)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE TABLE IF NOT EXISTS " + TABLE_HISTORY + " (" +
                "slot_id TEXT NOT NULL," +
                "domain TEXT NOT NULL," +
                "sequence INTEGER NOT NULL," +
                "event_type TEXT NOT NULL," +
                "subject_id TEXT NOT NULL," +
                "summary TEXT NOT NULL," +
                "PRIMARY KEY(slot_id, domain, sequence)," +
                "FOREIGN KEY(slot_id) REFERENCES " + TABLE_SAVES + "(slot_id) ON DELETE CASCADE" +
                ")");
        statements.add("CREATE INDEX IF NOT EXISTS idx_save_inventory_item ON " +
                TABLE_INVENTORY + "(item_id)");
        statements.add("CREATE INDEX IF NOT EXISTS idx_save_world_fact_type ON " +
                TABLE_WORLD_FACTS + "(fact_type)");
        statements.add("CREATE INDEX IF NOT EXISTS idx_save_quest_status ON " +
                TABLE_QUESTS + "(scope, status)");
        statements.add("CREATE INDEX IF NOT EXISTS idx_save_history_domain ON " +
                TABLE_HISTORY + "(domain, sequence)");
        CREATE_PROJECTIONS = Collections.unmodifiableList(statements);
    }

    private SaveDatabaseSchema() {}

    public static List<String> createStatements() {
        List<String> statements = new ArrayList<>();
        statements.add(CREATE_SAVES);
        statements.addAll(CREATE_PROJECTIONS);
        return Collections.unmodifiableList(statements);
    }

    public static List<String> migrationStatements(int oldVersion, int newVersion) {
        if (oldVersion < 1 || newVersion > DATABASE_VERSION || oldVersion >= newVersion) {
            throw new IllegalArgumentException(
                    "Migração de banco inválida: " + oldVersion + " -> " + newVersion
            );
        }
        List<String> statements = new ArrayList<>();
        if (oldVersion < 2 && newVersion >= 2) statements.addAll(CREATE_PROJECTIONS);
        return Collections.unmodifiableList(statements);
    }

    public static List<String> projectionTables() {
        return List.of(
                TABLE_CHARACTERS,
                TABLE_INVENTORY,
                TABLE_EQUIPMENT,
                TABLE_WORLD_FACTS,
                TABLE_NPCS,
                TABLE_QUESTS,
                TABLE_FACTIONS,
                TABLE_HISTORY,
                TABLE_PROJECTION_INDEX
        );
    }
}
