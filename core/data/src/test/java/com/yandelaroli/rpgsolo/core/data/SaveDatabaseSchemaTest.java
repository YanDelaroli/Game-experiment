package com.yandelaroli.rpgsolo.core.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class SaveDatabaseSchemaTest {
    @Test
    public void migratesVersionOneByOnlyAddingRebuildableProjectionTables() {
        List<String> statements = SaveDatabaseSchema.migrationStatements(1, 2);
        String sql = String.join("\n", statements).toLowerCase();

        assertEquals(2, SaveDatabaseSchema.DATABASE_VERSION);
        assertEquals(1, SaveDatabaseSchema.PROJECTION_VERSION);
        assertTrue(sql.contains("create table if not exists save_projection_index"));
        assertTrue(sql.contains("create table if not exists save_characters"));
        assertTrue(sql.contains("create table if not exists save_inventory_items"));
        assertTrue(sql.contains("create table if not exists save_world_facts"));
        assertTrue(sql.contains("create table if not exists save_npcs"));
        assertTrue(sql.contains("create table if not exists save_quests"));
        assertTrue(sql.contains("create table if not exists save_decision_history"));
        assertFalse(sql.contains("drop table"));
        assertFalse(sql.contains("delete from game_saves"));
        assertFalse(sql.contains("alter table game_saves"));
    }

    @Test
    public void freshDatabaseCreatesCanonicalSaveBeforeForeignKeyProjections() {
        List<String> statements = SaveDatabaseSchema.createStatements();

        assertTrue(statements.get(0).startsWith("CREATE TABLE game_saves"));
        assertTrue(statements.stream().anyMatch(sql -> sql.contains("save_equipment")));
        assertTrue(statements.stream().anyMatch(sql -> sql.contains("save_factions")));
        assertTrue(statements.stream().anyMatch(sql -> sql.contains("ON DELETE CASCADE")));
        assertEquals(9, SaveDatabaseSchema.projectionTables().size());
    }

    @Test
    public void refusesUnknownOrDestructiveMigrationPaths() {
        assertThrows(
                IllegalArgumentException.class,
                () -> SaveDatabaseSchema.migrationStatements(2, 1)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> SaveDatabaseSchema.migrationStatements(2, 3)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> SaveDatabaseSchema.migrationStatements(0, 2)
        );
    }
}
