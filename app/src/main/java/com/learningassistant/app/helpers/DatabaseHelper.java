package com.learningassistant.app.helpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.learningassistant.app.models.User;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "learning_assistant.db";
    private static final int    DB_VERSION = 1;

    // Tables
    private static final String TABLE_USERS     = "users";
    private static final String TABLE_INTERESTS = "interests";

    // Users columns
    private static final String COL_ID       = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_EMAIL    = "email";
    private static final String COL_PASSWORD = "password";
    private static final String COL_PHONE    = "phone";

    // Interests columns
    private static final String COL_USER_ID = "user_id";
    private static final String COL_TOPIC   = "topic";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_EMAIL    + " TEXT NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_PHONE    + " TEXT" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_INTERESTS + " (" +
                COL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                COL_TOPIC   + " TEXT NOT NULL" +
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INTERESTS);
        onCreate(db);
    }

    // ── User operations ────────────────────────────────────────────────────

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME, user.getUsername());
        cv.put(COL_EMAIL,    user.getEmail());
        cv.put(COL_PASSWORD, user.getPassword());
        cv.put(COL_PHONE,    user.getPhone());
        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    public User getUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USERNAME + "=? AND " + COL_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE))
            );
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean usernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ID},
                COL_USERNAME + "=?", new String[]{username},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    // ── Interests operations ───────────────────────────────────────────────

    public void saveInterests(int userId, List<String> topics) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_INTERESTS, COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        for (String topic : topics) {
            ContentValues cv = new ContentValues();
            cv.put(COL_USER_ID, userId);
            cv.put(COL_TOPIC, topic);
            db.insert(TABLE_INTERESTS, null, cv);
        }
        db.close();
    }

    public List<String> getInterests(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<String> topics = new ArrayList<>();
        Cursor cursor = db.query(TABLE_INTERESTS,
                new String[]{COL_TOPIC},
                COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                topics.add(cursor.getString(
                        cursor.getColumnIndexOrThrow(COL_TOPIC)));
            }
            cursor.close();
        }
        db.close();
        return topics;
    }
}
