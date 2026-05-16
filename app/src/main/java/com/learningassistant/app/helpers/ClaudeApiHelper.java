package com.learningassistant.app.helpers;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ClaudeApiHelper {

    private static final String TAG = "ClaudeApiHelper";

    // IMPORTANT: Replace with your actual API key
    private static final String API_KEY = "YOUR_API_KEY_HERE";

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-haiku-4-5-20251001";

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;

    public ClaudeApiHelper() {
        client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public interface ClaudeCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public void generateQuestions(String topic, int count, ClaudeCallback callback) {
        String prompt = "Generate " + count + " multiple choice questions about " + topic +
                ". For each question, provide 4 options and indicate which one is correct. " +
                "Format as JSON array with structure: " +
                "[{\"question\":\"...\",\"options\":[\"A\",\"B\",\"C\",\"D\"],\"correct\":0}]";

        sendRequest(prompt, callback);
    }

    public void generateFlashcards(String topic, int count, ClaudeCallback callback) {
        String prompt = "Generate " + count + " flashcards about " + topic +
                ". Format as JSON array: " +
                "[{\"question\":\"...\",\"answer\":\"...\"}]";

        sendRequest(prompt, callback);
    }

    public void generateStudyPlan(String topic, ClaudeCallback callback) {
        String prompt = "Create a detailed study plan for learning " + topic +
                ". Include weekly milestones and daily tasks.";

        sendRequest(prompt, callback);
    }

    private void sendRequest(String prompt, ClaudeCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("model", MODEL);
            json.put("max_tokens", 1024);

            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);
            messages.put(message);

            json.put("messages", messages);

            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("x-api-key", API_KEY)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("content-type", "application/json")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "API call failed", e);
                    runOnMainThread(() -> callback.onError(e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        String error = "API Error: " + response.code();
                        Log.e(TAG, error);
                        runOnMainThread(() -> callback.onError(error));
                        return;
                    }

                    try {
                        String responseBody = response.body().string();
                        JSONObject jsonResponse = new JSONObject(responseBody);

                        JSONArray content = jsonResponse.getJSONArray("content");
                        String text = content.getJSONObject(0).getString("text");

                        runOnMainThread(() -> callback.onSuccess(text));
                    } catch (Exception e) {
                        Log.e(TAG, "Parse error", e);
                        runOnMainThread(() -> callback.onError("Parse error: " + e.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Request build error", e);
            callback.onError("Error: " + e.getMessage());
        }
    }

    private void runOnMainThread(Runnable runnable) {
        new Handler(Looper.getMainLooper()).post(runnable);
    }
}