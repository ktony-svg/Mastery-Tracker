package com.example.masterytracker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.masterytracker.models.Hobby;
import com.example.masterytracker.models.Session;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mastery_tracker.db";
    private static final int DATABASE_VERSION = 2; // Incremented version

    // Hobbies table
    public static final String TABLE_HOBBIES = "hobbies";
    public static final String COL_HOBBY_ID = "id";
    public static final String COL_HOBBY_NAME = "name";
    public static final String COL_HOBBY_DESCRIPTION = "description";
    public static final String COL_HOBBY_CATEGORY = "category";
    public static final String COL_HOBBY_TOTAL_SECONDS = "total_seconds";
    public static final String COL_HOBBY_ICON_EMOJI = "icon_emoji";
    public static final String COL_HOBBY_CREATED_AT = "created_at";
    // New Hobby columns
    public static final String COL_HOBBY_TOTAL_CALORIES = "total_calories";
    public static final String COL_HOBBY_ITEMS_LEARNED = "items_learned";

    // Sessions table
    public static final String TABLE_SESSIONS = "sessions";
    public static final String COL_SESSION_ID = "id";
    public static final String COL_SESSION_HOBBY_ID = "hobby_id";
    public static final String COL_SESSION_DURATION = "duration_seconds";
    public static final String COL_SESSION_START_TIME = "start_time";
    public static final String COL_SESSION_END_TIME = "end_time";
    public static final String COL_SESSION_NOTES = "notes";
    // New Session columns
    public static final String COL_SESSION_CALORIES = "calories";
    public static final String COL_SESSION_ITEMS_LEARNED = "items_learned";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_HOBBIES_TABLE = "CREATE TABLE " + TABLE_HOBBIES + " ("
                + COL_HOBBY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HOBBY_NAME + " TEXT NOT NULL, "
                + COL_HOBBY_DESCRIPTION + " TEXT, "
                + COL_HOBBY_CATEGORY + " TEXT, "
                + COL_HOBBY_TOTAL_SECONDS + " INTEGER DEFAULT 0, "
                + COL_HOBBY_ICON_EMOJI + " TEXT, "
                + COL_HOBBY_CREATED_AT + " INTEGER, "
                + COL_HOBBY_TOTAL_CALORIES + " REAL DEFAULT 0, "
                + COL_HOBBY_ITEMS_LEARNED + " INTEGER DEFAULT 0"
                + ")";

        String CREATE_SESSIONS_TABLE = "CREATE TABLE " + TABLE_SESSIONS + " ("
                + COL_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SESSION_HOBBY_ID + " INTEGER NOT NULL, "
                + COL_SESSION_DURATION + " INTEGER NOT NULL, "
                + COL_SESSION_START_TIME + " INTEGER, "
                + COL_SESSION_END_TIME + " INTEGER, "
                + COL_SESSION_NOTES + " TEXT, "
                + COL_SESSION_CALORIES + " REAL DEFAULT 0, "
                + COL_SESSION_ITEMS_LEARNED + " INTEGER DEFAULT 0, "
                + "FOREIGN KEY(" + COL_SESSION_HOBBY_ID + ") REFERENCES "
                + TABLE_HOBBIES + "(" + COL_HOBBY_ID + ") ON DELETE CASCADE"
                + ")";

        db.execSQL(CREATE_HOBBIES_TABLE);
        db.execSQL(CREATE_SESSIONS_TABLE);
        db.execSQL("PRAGMA foreign_keys = ON");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_HOBBIES + " ADD COLUMN " + COL_HOBBY_TOTAL_CALORIES + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_HOBBIES + " ADD COLUMN " + COL_HOBBY_ITEMS_LEARNED + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_SESSION_CALORIES + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_SESSIONS + " ADD COLUMN " + COL_SESSION_ITEMS_LEARNED + " INTEGER DEFAULT 0");
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys = ON");
    }

    // ==================== HOBBY CRUD ====================

    public long insertHobby(Hobby hobby) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HOBBY_NAME, hobby.getName());
        values.put(COL_HOBBY_DESCRIPTION, hobby.getDescription());
        values.put(COL_HOBBY_CATEGORY, hobby.getCategory());
        values.put(COL_HOBBY_TOTAL_SECONDS, hobby.getTotalSeconds());
        values.put(COL_HOBBY_ICON_EMOJI, hobby.getIconEmoji());
        values.put(COL_HOBBY_CREATED_AT, System.currentTimeMillis());
        values.put(COL_HOBBY_TOTAL_CALORIES, hobby.getTotalCalories());
        values.put(COL_HOBBY_ITEMS_LEARNED, hobby.getItemsLearned());
        return db.insert(TABLE_HOBBIES, null, values);
    }

    public boolean updateHobby(Hobby hobby) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HOBBY_NAME, hobby.getName());
        values.put(COL_HOBBY_DESCRIPTION, hobby.getDescription());
        values.put(COL_HOBBY_CATEGORY, hobby.getCategory());
        values.put(COL_HOBBY_ICON_EMOJI, hobby.getIconEmoji());
        values.put(COL_HOBBY_TOTAL_CALORIES, hobby.getTotalCalories());
        values.put(COL_HOBBY_ITEMS_LEARNED, hobby.getItemsLearned());
        int rows = db.update(TABLE_HOBBIES, values,
                COL_HOBBY_ID + "=?", new String[]{String.valueOf(hobby.getId())});
        return rows > 0;
    }

    public boolean deleteHobby(long hobbyId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_HOBBIES, COL_HOBBY_ID + "=?",
                new String[]{String.valueOf(hobbyId)});
        return rows > 0;
    }

    public List<Hobby> getAllHobbies() {
        List<Hobby> hobbies = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_HOBBIES, null, null, null, null, null,
                COL_HOBBY_NAME + " ASC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                hobbies.add(cursorToHobby(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return hobbies;
    }

    public Hobby getHobbyById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_HOBBIES, null,
                COL_HOBBY_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            Hobby hobby = cursorToHobby(cursor);
            cursor.close();
            return hobby;
        }
        return null;
    }

    private Hobby cursorToHobby(Cursor cursor) {
        Hobby hobby = new Hobby();
        hobby.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_HOBBY_ID)));
        hobby.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOBBY_NAME)));
        hobby.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOBBY_DESCRIPTION)));
        hobby.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOBBY_CATEGORY)));
        hobby.setTotalSeconds(cursor.getLong(cursor.getColumnIndexOrThrow(COL_HOBBY_TOTAL_SECONDS)));
        hobby.setIconEmoji(cursor.getString(cursor.getColumnIndexOrThrow(COL_HOBBY_ICON_EMOJI)));
        hobby.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_HOBBY_CREATED_AT)));
        hobby.setTotalCalories(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HOBBY_TOTAL_CALORIES)));
        hobby.setItemsLearned(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HOBBY_ITEMS_LEARNED)));
        return hobby;
    }

    // ==================== SESSION CRUD ====================

    public long insertSession(Session session) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_SESSION_HOBBY_ID, session.getHobbyId());
            values.put(COL_SESSION_DURATION, session.getDurationSeconds());
            values.put(COL_SESSION_START_TIME, session.getStartTime());
            values.put(COL_SESSION_END_TIME, session.getEndTime());
            values.put(COL_SESSION_NOTES, session.getNotes());
            values.put(COL_SESSION_CALORIES, session.getCalories());
            values.put(COL_SESSION_ITEMS_LEARNED, session.getItemsLearned());
            long sessionId = db.insert(TABLE_SESSIONS, null, values);

            // Update hobby stats
            Hobby hobby = getHobbyById(session.getHobbyId());
            if (hobby != null) {
                ContentValues hobbyUpdate = new ContentValues();
                hobbyUpdate.put(COL_HOBBY_TOTAL_SECONDS, hobby.getTotalSeconds() + session.getDurationSeconds());
                hobbyUpdate.put(COL_HOBBY_TOTAL_CALORIES, hobby.getTotalCalories() + session.getCalories());
                hobbyUpdate.put(COL_HOBBY_ITEMS_LEARNED, hobby.getItemsLearned() + session.getItemsLearned());
                db.update(TABLE_HOBBIES, hobbyUpdate,
                        COL_HOBBY_ID + "=?", new String[]{String.valueOf(session.getHobbyId())});
            }

            db.setTransactionSuccessful();
            return sessionId;
        } finally {
            db.endTransaction();
        }
    }

    public boolean deleteSession(long sessionId, long hobbyId, long durationSeconds, double calories, int itemsLearned) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            int rows = db.delete(TABLE_SESSIONS, COL_SESSION_ID + "=?",
                    new String[]{String.valueOf(sessionId)});
            if (rows > 0) {
                Hobby hobby = getHobbyById(hobbyId);
                if (hobby != null) {
                    ContentValues hobbyUpdate = new ContentValues();
                    hobbyUpdate.put(COL_HOBBY_TOTAL_SECONDS, Math.max(0, hobby.getTotalSeconds() - durationSeconds));
                    hobbyUpdate.put(COL_HOBBY_TOTAL_CALORIES, Math.max(0, hobby.getTotalCalories() - calories));
                    hobbyUpdate.put(COL_HOBBY_ITEMS_LEARNED, Math.max(0, hobby.getItemsLearned() - itemsLearned));
                    db.update(TABLE_HOBBIES, hobbyUpdate,
                            COL_HOBBY_ID + "=?", new String[]{String.valueOf(hobbyId)});
                }
            }
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
        }
    }

    public List<Session> getSessionsForHobby(long hobbyId) {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_SESSIONS, null,
                COL_SESSION_HOBBY_ID + "=?", new String[]{String.valueOf(hobbyId)},
                null, null, COL_SESSION_START_TIME + " DESC");
        if (cursor != null && cursor.moveToFirst()) {
            do {
                sessions.add(cursorToSession(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return sessions;
    }

    private Session cursorToSession(Cursor cursor) {
        Session session = new Session();
        session.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_ID)));
        session.setHobbyId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_HOBBY_ID)));
        session.setDurationSeconds(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_DURATION)));
        session.setStartTime(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_START_TIME)));
        session.setEndTime(cursor.getLong(cursor.getColumnIndexOrThrow(COL_SESSION_END_TIME)));
        session.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_NOTES)));
        session.setCalories(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SESSION_CALORIES)));
        session.setItemsLearned(cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_ITEMS_LEARNED)));
        return session;
    }

    public int getTotalSessionsForHobby(long hobbyId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SESSIONS
                + " WHERE " + COL_SESSION_HOBBY_ID + "=?", new String[]{String.valueOf(hobbyId)});
        if (cursor != null && cursor.moveToFirst()) {
            int count = cursor.getInt(0);
            cursor.close();
            return count;
        }
        return 0;
    }
}
