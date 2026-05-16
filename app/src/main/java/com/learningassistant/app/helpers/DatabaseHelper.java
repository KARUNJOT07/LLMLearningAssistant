package com.learningassistant.app.helpers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.learningassistant.app.models.User;
import com.learningassistant.app.models.HistoryItem;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "learning_assistant.db";
    private static final int    DB_VERSION = 2; // IMPORTANT: Changed from 1 to 2 for database upgrade

    // Users Table
    private static final String TABLE_USERS     = "users";
    private static final String COL_ID       = "id";
    private static final String COL_USERNAME = "username";
    private static final String COL_EMAIL    = "email";
    private static final String COL_PASSWORD = "password";
    private static final String COL_PHONE    = "phone";

    // Interests Table
    private static final String TABLE_INTERESTS = "interests";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_TOPIC   = "topic";

    // History Table
    private static final String TABLE_HISTORY = "history";
    private static final String COL_HISTORY_ID = "id";
    private static final String COL_H_QUESTION = "question";
    private static final String COL_H_USER_ANSWER = "user_answer";
    private static final String COL_H_CORRECT_ANSWER = "correct_answer";
    private static final String COL_H_IS_CORRECT = "is_correct";
    private static final String COL_H_TIMESTAMP = "timestamp";
    private static final String COL_H_SUBJECT = "subject";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COL_EMAIL    + " TEXT NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_PHONE    + " TEXT" +
                ")");

        // Create Interests table
        db.execSQL("CREATE TABLE " + TABLE_INTERESTS + " (" +
                COL_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                COL_TOPIC   + " TEXT NOT NULL" +
                ")");

        // Create History table
        String CREATE_HISTORY_TABLE =
                "CREATE TABLE " + TABLE_HISTORY + " (" +
                        COL_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_H_QUESTION + " TEXT, " +
                        COL_H_USER_ANSWER + " TEXT, " +
                        COL_H_CORRECT_ANSWER + " TEXT, " +
                        COL_H_IS_CORRECT + " INTEGER, " +
                        COL_H_TIMESTAMP + " INTEGER, " +
                        COL_H_SUBJECT + " TEXT" +
                        ")";
        db.execSQL(CREATE_HISTORY_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Create History table for existing users
            String CREATE_HISTORY_TABLE =
                    "CREATE TABLE IF NOT EXISTS " + TABLE_HISTORY + " (" +
                            COL_HISTORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            COL_H_QUESTION + " TEXT, " +
                            COL_H_USER_ANSWER + " TEXT, " +
                            COL_H_CORRECT_ANSWER + " TEXT, " +
                            COL_H_IS_CORRECT + " INTEGER, " +
                            COL_H_TIMESTAMP + " INTEGER, " +
                            COL_H_SUBJECT + " TEXT" +
                            ")";
            db.execSQL(CREATE_HISTORY_TABLE);
        }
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

    // ── History operations ─────────────────────────────────────────────────

    /**
     * Insert a history item into the database
     * @param question The question text
     * @param userAnswer The user's answer
     * @param correctAnswer The correct answer
     * @param isCorrect Whether the user answered correctly
     * @param subject The subject/topic of the question
     * @return The row ID of the newly inserted row, or -1 if an error occurred
     */
    public long insertHistory(String question, String userAnswer,
                              String correctAnswer, boolean isCorrect, String subject) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_H_QUESTION, question);
        values.put(COL_H_USER_ANSWER, userAnswer);
        values.put(COL_H_CORRECT_ANSWER, correctAnswer);
        values.put(COL_H_IS_CORRECT, isCorrect ? 1 : 0);
        values.put(COL_H_TIMESTAMP, System.currentTimeMillis());
        values.put(COL_H_SUBJECT, subject);
        long result = db.insert(TABLE_HISTORY, null, values);
        db.close();
        return result;
    }

    /**
     * Get all history items from the database
     * @return List of HistoryItem objects ordered by timestamp (newest first)
     */
    public List<HistoryItem> getAllHistory() {
        List<HistoryItem> historyList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_HISTORY, null, null, null,
                null, null, COL_H_TIMESTAMP + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                HistoryItem item = new HistoryItem();
                item.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HISTORY_ID)));
                item.setQuestionText(cursor.getString(cursor.getColumnIndexOrThrow(COL_H_QUESTION)));
                item.setUserAnswer(cursor.getString(cursor.getColumnIndexOrThrow(COL_H_USER_ANSWER)));
                item.setCorrectAnswer(cursor.getString(cursor.getColumnIndexOrThrow(COL_H_CORRECT_ANSWER)));
                item.setCorrect(cursor.getInt(cursor.getColumnIndexOrThrow(COL_H_IS_CORRECT)) == 1);
                item.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(COL_H_TIMESTAMP)));
                item.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_H_SUBJECT)));
                historyList.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return historyList;
    }

    /**
     * Clear all history items from the database
     */
    public void clearHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HISTORY, null, null);
        db.close();
    }
}