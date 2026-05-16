package com.learningassistant.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "LLMAppPreferences";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_SUBSCRIPTION = "subscription_tier";
    private static final String KEY_TOTAL_QUESTIONS = "total_questions";
    private static final String KEY_CORRECT_ANSWERS = "correct_answers";
    private static final String KEY_INCORRECT_ANSWERS = "incorrect_answers";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save user data
    public void saveUserId(int userId) {
        editor.putInt(KEY_USER_ID, userId);
        editor.apply();
    }

    public void saveUsername(String username) {
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    public void saveEmail(String email) {
        editor.putString(KEY_EMAIL, email);
        editor.apply();
    }

    public void saveSubscription(String tier) {
        editor.putString(KEY_SUBSCRIPTION, tier);
        editor.apply();
    }

    public void saveTotalQuestions(int count) {
        editor.putInt(KEY_TOTAL_QUESTIONS, count);
        editor.apply();
    }

    public void saveCorrectAnswers(int count) {
        editor.putInt(KEY_CORRECT_ANSWERS, count);
        editor.apply();
    }

    public void saveIncorrectAnswers(int count) {
        editor.putInt(KEY_INCORRECT_ANSWERS, count);
        editor.apply();
    }

    public void incrementTotalQuestions() {
        int current = getTotalQuestions();
        saveTotalQuestions(current + 1);
    }

    public void incrementCorrectAnswers() {
        int current = getCorrectAnswers();
        saveCorrectAnswers(current + 1);
    }

    public void incrementIncorrectAnswers() {
        int current = getIncorrectAnswers();
        saveIncorrectAnswers(current + 1);
    }

    // Get user data
    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, 0);
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "User");
    }

    public String getEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "user@example.com");
    }

    public String getSubscription() {
        return sharedPreferences.getString(KEY_SUBSCRIPTION, "free");
    }

    public int getTotalQuestions() {
        return sharedPreferences.getInt(KEY_TOTAL_QUESTIONS, 0);
    }

    public int getCorrectAnswers() {
        return sharedPreferences.getInt(KEY_CORRECT_ANSWERS, 0);
    }

    public int getIncorrectAnswers() {
        return sharedPreferences.getInt(KEY_INCORRECT_ANSWERS, 0);
    }

    // Clear all data (for logout)
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}