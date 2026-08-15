package com.yandelaroli.rpgsolo.core.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.yandelaroli.rpgsolo.core.model.SaveGame;
import com.yandelaroli.rpgsolo.core.model.SaveGameRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SQLiteSaveGameRepository implements SaveGameRepository, AutoCloseable {
    private static final String DATABASE_NAME = "rpg_solo_offline.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_SAVES = "game_saves";

    private final DatabaseHelper databaseHelper;
    private final SaveGameJsonCodec codec = new SaveGameJsonCodec();

    public SQLiteSaveGameRepository(Context context) {
        databaseHelper = new DatabaseHelper(context.getApplicationContext());
    }

    @Override
    public Optional<SaveGame> findById(String slotId) {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        try (Cursor cursor = database.query(
                TABLE_SAVES,
                new String[]{"payload"},
                "slot_id = ?",
                new String[]{slotId},
                null,
                null,
                null,
                "1"
        )) {
            if (!cursor.moveToFirst()) {
                return Optional.empty();
            }
            return Optional.of(codec.decode(cursor.getString(0)));
        }
    }

    @Override
    public List<SaveGame> listAll() {
        SQLiteDatabase database = databaseHelper.getReadableDatabase();
        List<SaveGame> saves = new ArrayList<>();
        try (Cursor cursor = database.query(
                TABLE_SAVES,
                new String[]{"payload"},
                null,
                null,
                null,
                null,
                "updated_at DESC"
        )) {
            while (cursor.moveToNext()) {
                saves.add(codec.decode(cursor.getString(0)));
            }
        }
        return saves;
    }

    @Override
    public void save(SaveGame saveGame) {
        ContentValues values = new ContentValues();
        values.put("slot_id", saveGame.getSlotId());
        values.put("payload", codec.encode(saveGame));
        values.put("created_at", saveGame.getCreatedAtEpochMillis());
        values.put("updated_at", saveGame.getUpdatedAtEpochMillis());

        long result = databaseHelper.getWritableDatabase().insertWithOnConflict(
                TABLE_SAVES,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
        if (result == -1L) {
            throw new SaveStorageException("Falha ao gravar o save local.");
        }
    }

    @Override
    public void delete(String slotId) {
        databaseHelper.getWritableDatabase().delete(TABLE_SAVES, "slot_id = ?", new String[]{slotId});
    }

    @Override
    public void close() {
        databaseHelper.close();
    }

    private static final class DatabaseHelper extends SQLiteOpenHelper {
        DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase database) {
            database.execSQL(
                    "CREATE TABLE " + TABLE_SAVES + " (" +
                            "slot_id TEXT PRIMARY KEY NOT NULL," +
                            "payload TEXT NOT NULL," +
                            "created_at INTEGER NOT NULL," +
                            "updated_at INTEGER NOT NULL" +
                            ")"
            );
        }

        @Override
        public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
            // As migrações de schema serão adicionadas sem apagar saves existentes.
        }
    }
}
