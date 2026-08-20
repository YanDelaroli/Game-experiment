package com.yandelaroli.rpgsolo.core.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.SaveGameRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositório local transacional. O JSON schema 10 é canônico e as tabelas v2 são índices
 * reconstruíveis, de modo que a migração nunca precisa reescrever nem descartar um save antigo.
 */
public final class SQLiteSaveGameRepository implements SaveGameRepository, AutoCloseable {
    private final DatabaseHelper databaseHelper;
    private final SaveGameJsonCodec codec = new SaveGameJsonCodec();
    private final SaveProjectionFactory projectionFactory = new SaveProjectionFactory();

    public SQLiteSaveGameRepository(Context context) {
        databaseHelper = new DatabaseHelper(context.getApplicationContext());
    }

    @Override
    public Optional<SaveGame> findById(String slotId) {
        SQLiteDatabase database = writableDatabaseWithCurrentProjections();
        try (Cursor cursor = database.query(
                SaveDatabaseSchema.TABLE_SAVES,
                new String[]{"payload"},
                "slot_id = ?",
                new String[]{slotId},
                null,
                null,
                null,
                "1"
        )) {
            if (!cursor.moveToFirst()) return Optional.empty();
            return Optional.of(codec.decode(cursor.getString(0)));
        }
    }

    @Override
    public List<SaveGame> listAll() {
        SQLiteDatabase database = writableDatabaseWithCurrentProjections();
        List<SaveGame> saves = new ArrayList<>();
        try (Cursor cursor = database.query(
                SaveDatabaseSchema.TABLE_SAVES,
                new String[]{"payload"},
                null,
                null,
                null,
                null,
                "updated_at DESC"
        )) {
            while (cursor.moveToNext()) saves.add(codec.decode(cursor.getString(0)));
        }
        return saves;
    }

    @Override
    public void save(SaveGame saveGame) {
        String payload = codec.encode(saveGame);
        SaveProjection projection = projectionFactory.create(saveGame);
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        database.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("slot_id", saveGame.getSlotId());
            values.put("payload", payload);
            values.put("created_at", saveGame.getCreatedAtEpochMillis());
            values.put("updated_at", saveGame.getUpdatedAtEpochMillis());
            long result = database.insertWithOnConflict(
                    SaveDatabaseSchema.TABLE_SAVES,
                    null,
                    values,
                    SQLiteDatabase.CONFLICT_REPLACE
            );
            if (result == -1L) throw new SaveStorageException("Falha ao gravar o save local.");
            replaceProjection(database, projection);
            database.setTransactionSuccessful();
        } catch (RuntimeException error) {
            if (error instanceof SaveStorageException) throw error;
            throw new SaveStorageException("Falha ao gravar o save e seus índices locais.", error);
        } finally {
            database.endTransaction();
        }
    }

    @Override
    public void delete(String slotId) {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        database.beginTransaction();
        try {
            database.delete(
                    SaveDatabaseSchema.TABLE_SAVES,
                    "slot_id = ?",
                    new String[]{slotId}
            );
            database.setTransactionSuccessful();
        } catch (RuntimeException error) {
            throw new SaveStorageException("Falha ao apagar o save local.", error);
        } finally {
            database.endTransaction();
        }
    }

    /** Inspeciona o payload e as projeções para tornar a migração verificável no próprio aparelho. */
    public OfflineStorageReport inspect(String slotId) {
        SQLiteDatabase database = writableDatabaseWithCurrentProjections();
        Map<String, Integer> actual = readCounts(database, slotId);
        Optional<CanonicalRow> canonical = findCanonicalRow(database, slotId);
        if (canonical.isEmpty()) {
            return new OfflineStorageReport(
                    slotId,
                    database.getVersion(),
                    SaveDatabaseSchema.PROJECTION_VERSION,
                    false,
                    false,
                    0L,
                    actual,
                    List.of("O save canônico não foi encontrado.")
            );
        }

        CanonicalRow row = canonical.get();
        SaveProjection expected = projectionFactory.create(codec.decode(row.payload));
        Map<String, Integer> expectedCounts = projectionCounts(expected);
        boolean current = isProjectionCurrent(database, slotId, row.updatedAt);
        List<String> issues = new ArrayList<>();
        if (!current) issues.add("A projeção relacional está ausente ou desatualizada.");
        for (Map.Entry<String, Integer> entry : expectedCounts.entrySet()) {
            int actualCount = actual.getOrDefault(entry.getKey(), 0);
            if (actualCount != entry.getValue()) {
                issues.add(entry.getKey() + ": esperado " + entry.getValue() +
                        ", encontrado " + actualCount + ".");
            }
        }
        return new OfflineStorageReport(
                slotId,
                database.getVersion(),
                SaveDatabaseSchema.PROJECTION_VERSION,
                true,
                current,
                row.updatedAt,
                actual,
                issues
        );
    }

    @Override
    public void close() {
        databaseHelper.close();
    }

    private SQLiteDatabase writableDatabaseWithCurrentProjections() {
        SQLiteDatabase database = databaseHelper.getWritableDatabase();
        synchronizeMissingProjections(database);
        return database;
    }

    private void synchronizeMissingProjections(SQLiteDatabase database) {
        List<SaveProjection> pending = new ArrayList<>();
        String sql = "SELECT saves.payload FROM " + SaveDatabaseSchema.TABLE_SAVES + " saves " +
                "LEFT JOIN " + SaveDatabaseSchema.TABLE_PROJECTION_INDEX + " projection " +
                "ON projection.slot_id = saves.slot_id " +
                "WHERE projection.slot_id IS NULL " +
                "OR projection.save_updated_at <> saves.updated_at " +
                "OR projection.projection_version <> ?";
        try (Cursor cursor = database.rawQuery(
                sql,
                new String[]{String.valueOf(SaveDatabaseSchema.PROJECTION_VERSION)}
        )) {
            while (cursor.moveToNext()) {
                try {
                    pending.add(projectionFactory.create(codec.decode(cursor.getString(0))));
                } catch (RuntimeException ignoredCorruptPayload) {
                    // Um slot inválido não impede a abertura dos demais; a inspeção desse slot falhará.
                }
            }
        }
        if (pending.isEmpty()) return;

        database.beginTransaction();
        try {
            for (SaveProjection projection : pending) replaceProjection(database, projection);
            database.setTransactionSuccessful();
        } catch (RuntimeException error) {
            throw new SaveStorageException("Falha ao reconstruir os índices do banco local.", error);
        } finally {
            database.endTransaction();
        }
    }

    private void replaceProjection(SQLiteDatabase database, SaveProjection projection) {
        String[] slotArgs = new String[]{projection.getSlotId()};
        for (String table : SaveDatabaseSchema.projectionTables()) {
            database.delete(table, "slot_id = ?", slotArgs);
        }

        SaveProjection.CharacterRow character = projection.getCharacter();
        ContentValues characterValues = baseValues(projection.getSlotId());
        characterValues.put("character_id", character.getCharacterId());
        characterValues.put("name", character.getName());
        characterValues.put("origin", character.getOrigin());
        characterValues.put("level", character.getLevel());
        characterValues.put("experience", character.getExperience());
        characterValues.put("current_health", character.getCurrentHealth());
        characterValues.put("max_health", character.getMaxHealth());
        characterValues.put("current_energy", character.getCurrentEnergy());
        characterValues.put("max_energy", character.getMaxEnergy());
        database.insertOrThrow(SaveDatabaseSchema.TABLE_CHARACTERS, null, characterValues);

        for (SaveProjection.InventoryItemRow item : projection.getInventoryItems()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("item_id", item.getItemId());
            values.put("quantity", item.getQuantity());
            values.put("discovered", item.isDiscovered() ? 1 : 0);
            database.insertOrThrow(SaveDatabaseSchema.TABLE_INVENTORY, null, values);
        }
        for (SaveProjection.EquipmentRow equipment : projection.getEquipment()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("equipment_slot", equipment.getSlot());
            values.put("item_id", equipment.getItemId());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_EQUIPMENT, null, values);
        }
        for (SaveProjection.WorldFactRow fact : projection.getWorldFacts()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("fact_type", fact.getType());
            values.put("subject_id", fact.getSubjectId());
            values.put("value", fact.getValue());
            values.put("summary", fact.getSummary());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_WORLD_FACTS, null, values);
        }
        for (SaveProjection.NpcRow npc : projection.getNpcs()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("npc_id", npc.getNpcId());
            values.put("world_status", npc.getWorldStatus());
            values.put("tracks_relationship", npc.isTracksRelationship() ? 1 : 0);
            values.put("approval", npc.getApproval());
            values.put("relationship_tier", npc.getRelationshipTier());
            values.put("companion_status", npc.getCompanionStatus());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_NPCS, null, values);
        }
        for (SaveProjection.QuestRow quest : projection.getQuests()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("scope", quest.getScope());
            values.put("quest_id", quest.getQuestId());
            values.put("status", quest.getStatus());
            values.put("outcome_id", quest.getOutcomeId());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_QUESTS, null, values);
        }
        for (SaveProjection.FactionRow faction : projection.getFactions()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("faction_id", faction.getFactionId());
            values.put("reputation", faction.getReputation());
            values.put("standing", faction.getStanding());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_FACTIONS, null, values);
        }
        for (SaveProjection.HistoryRow history : projection.getHistory()) {
            ContentValues values = baseValues(projection.getSlotId());
            values.put("domain", history.getDomain());
            values.put("sequence", history.getSequence());
            values.put("event_type", history.getEventType());
            values.put("subject_id", history.getSubjectId());
            values.put("summary", history.getSummary());
            database.insertOrThrow(SaveDatabaseSchema.TABLE_HISTORY, null, values);
        }

        ContentValues indexValues = baseValues(projection.getSlotId());
        indexValues.put("save_updated_at", projection.getSaveUpdatedAt());
        indexValues.put("projection_version", SaveDatabaseSchema.PROJECTION_VERSION);
        database.insertOrThrow(SaveDatabaseSchema.TABLE_PROJECTION_INDEX, null, indexValues);
    }

    private Map<String, Integer> readCounts(SQLiteDatabase database, String slotId) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put(OfflineStorageReport.CHARACTERS,
                count(database, SaveDatabaseSchema.TABLE_CHARACTERS, slotId));
        counts.put(OfflineStorageReport.INVENTORY_ITEMS,
                count(database, SaveDatabaseSchema.TABLE_INVENTORY, slotId));
        counts.put(OfflineStorageReport.EQUIPMENT_SLOTS,
                count(database, SaveDatabaseSchema.TABLE_EQUIPMENT, slotId));
        counts.put(OfflineStorageReport.WORLD_FACTS,
                count(database, SaveDatabaseSchema.TABLE_WORLD_FACTS, slotId));
        counts.put(OfflineStorageReport.NPCS,
                count(database, SaveDatabaseSchema.TABLE_NPCS, slotId));
        counts.put(OfflineStorageReport.QUESTS,
                count(database, SaveDatabaseSchema.TABLE_QUESTS, slotId));
        counts.put(OfflineStorageReport.FACTIONS,
                count(database, SaveDatabaseSchema.TABLE_FACTIONS, slotId));
        counts.put(OfflineStorageReport.HISTORY,
                count(database, SaveDatabaseSchema.TABLE_HISTORY, slotId));
        return counts;
    }

    private Map<String, Integer> projectionCounts(SaveProjection projection) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put(OfflineStorageReport.CHARACTERS, 1);
        counts.put(OfflineStorageReport.INVENTORY_ITEMS, projection.getInventoryItems().size());
        counts.put(OfflineStorageReport.EQUIPMENT_SLOTS, projection.getEquipment().size());
        counts.put(OfflineStorageReport.WORLD_FACTS, projection.getWorldFacts().size());
        counts.put(OfflineStorageReport.NPCS, projection.getNpcs().size());
        counts.put(OfflineStorageReport.QUESTS, projection.getQuests().size());
        counts.put(OfflineStorageReport.FACTIONS, projection.getFactions().size());
        counts.put(OfflineStorageReport.HISTORY, projection.getHistory().size());
        return counts;
    }

    private Optional<CanonicalRow> findCanonicalRow(SQLiteDatabase database, String slotId) {
        try (Cursor cursor = database.query(
                SaveDatabaseSchema.TABLE_SAVES,
                new String[]{"payload", "updated_at"},
                "slot_id = ?",
                new String[]{slotId},
                null,
                null,
                null,
                "1"
        )) {
            if (!cursor.moveToFirst()) return Optional.empty();
            return Optional.of(new CanonicalRow(cursor.getString(0), cursor.getLong(1)));
        }
    }

    private boolean isProjectionCurrent(SQLiteDatabase database, String slotId, long updatedAt) {
        try (Cursor cursor = database.query(
                SaveDatabaseSchema.TABLE_PROJECTION_INDEX,
                new String[]{"save_updated_at", "projection_version"},
                "slot_id = ?",
                new String[]{slotId},
                null,
                null,
                null,
                "1"
        )) {
            return cursor.moveToFirst()
                    && cursor.getLong(0) == updatedAt
                    && cursor.getInt(1) == SaveDatabaseSchema.PROJECTION_VERSION;
        }
    }

    private int count(SQLiteDatabase database, String table, String slotId) {
        try (Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + table + " WHERE slot_id = ?",
                new String[]{slotId}
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private ContentValues baseValues(String slotId) {
        ContentValues values = new ContentValues();
        values.put("slot_id", slotId);
        return values;
    }

    private static final class CanonicalRow {
        final String payload;
        final long updatedAt;

        CanonicalRow(String payload, long updatedAt) {
            this.payload = payload;
            this.updatedAt = updatedAt;
        }
    }

    private static final class DatabaseHelper extends SQLiteOpenHelper {
        DatabaseHelper(Context context) {
            super(
                    context,
                    SaveDatabaseSchema.DATABASE_NAME,
                    null,
                    SaveDatabaseSchema.DATABASE_VERSION
            );
        }

        @Override
        public void onConfigure(SQLiteDatabase database) {
            super.onConfigure(database);
            database.setForeignKeyConstraintsEnabled(true);
        }

        @Override
        public void onCreate(SQLiteDatabase database) {
            for (String statement : SaveDatabaseSchema.createStatements()) {
                database.execSQL(statement);
            }
        }

        @Override
        public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
            for (String statement : SaveDatabaseSchema.migrationStatements(oldVersion, newVersion)) {
                database.execSQL(statement);
            }
        }

        @Override
        public void onDowngrade(SQLiteDatabase database, int oldVersion, int newVersion) {
            throw new SQLiteException(
                    "Downgrade do banco local não suportado: " + oldVersion + " -> " + newVersion
            );
        }
    }
}
