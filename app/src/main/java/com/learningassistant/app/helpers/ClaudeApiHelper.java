package com.learningassistant.app.helpers;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class ClaudeApiHelper {

    // =========================================================
    //  ↓↓↓  PASTE YOUR ANTHROPIC API KEY BELOW  ↓↓↓
    // =========================================================
    public static final String API_KEY = "Your_Api_Key";
    // =========================================================

    private static final String API_URL   = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-haiku-4-5-20251001";
    private static final int    MAX_TOKENS = 1024;

    public interface ApiCallback {
        void onSuccess(String response, String promptUsed);
        void onError(String errorMessage);
    }

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    // ── Core API call ─────────────────────────────────────────────────────────

    private static void callClaude(String prompt, ApiCallback callback) {
        try {
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);

            JSONArray messages = new JSONArray();
            messages.put(message);

            JSONObject body = new JSONObject();
            body.put("model", MODEL);
            body.put("max_tokens", MAX_TOKENS);
            body.put("messages", messages);

            RequestBody requestBody = RequestBody.create(
                    body.toString(),
                    MediaType.parse("application/json; charset=utf-8"));

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("x-api-key", API_KEY)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("content-type", "application/json")
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    final String err = "Network error: " + e.getMessage();
                    mainHandler.post(() -> callback.onError(err));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String bodyStr = response.body() != null
                            ? response.body().string() : "";
                    if (response.isSuccessful()) {
                        try {
                            JSONObject json    = new JSONObject(bodyStr);
                            JSONArray  content = json.getJSONArray("content");
                            String     text    = content.getJSONObject(0)
                                                        .getString("text");
                            final String result = text.trim();
                            mainHandler.post(() -> callback.onSuccess(result, prompt));
                        } catch (Exception e) {
                            final String err = "Parse error: " + e.getMessage();
                            mainHandler.post(() -> callback.onError(err));
                        }
                    } else {
                        final String err = "API error " + response.code()
                                + ": " + bodyStr;
                        mainHandler.post(() -> callback.onError(err));
                    }
                }
            });

        } catch (Exception e) {
            callback.onError("Request build error: " + e.getMessage());
        }
    }

    // ── LLM Feature 1: Get Hint for a question ────────────────────────────────

    public static void getHint(String questionText, List<String> options,
                               ApiCallback callback) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a supportive tutor. Give a helpful hint for this multiple-choice question ")
          .append("WITHOUT revealing the answer directly.\n\n")
          .append("Question: ").append(questionText).append("\n")
          .append("Options:\n");
        char letter = 'A';
        for (String opt : options) {
            sb.append(letter++).append(") ").append(opt).append("\n");
        }
        sb.append("\nProvide a clear, encouraging hint in 2–3 sentences that guides the student ")
          .append("toward the correct answer without giving it away.");

        callClaude(sb.toString(), callback);
    }

    // ── LLM Feature 2: Explain why answer is correct/incorrect ────────────────

    public static void explainAnswer(String questionText, List<String> options,
                                     String userAnswer, String correctAnswer,
                                     boolean isCorrect, ApiCallback callback) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a helpful tutor. Explain why the student's answer is ")
          .append(isCorrect ? "CORRECT" : "INCORRECT").append(".\n\n")
          .append("Question: ").append(questionText).append("\n")
          .append("Options:\n");
        char letter = 'A';
        for (String opt : options) {
            sb.append(letter++).append(") ").append(opt).append("\n");
        }
        sb.append("\nStudent's Answer: ").append(userAnswer).append("\n")
          .append("Correct Answer: ").append(correctAnswer).append("\n\n")
          .append("Provide a clear, educational explanation (3–4 sentences) that helps the student understand the concept. ")
          .append("If incorrect, explain what mistake was made and why the correct answer is right.");

        callClaude(sb.toString(), callback);
    }

    // ── LLM Feature 3: Generate Flashcards ───────────────────────────────────

    public static void generateFlashcards(String topic, ApiCallback callback) {
        String prompt =
                "Create exactly 3 educational flashcards about the topic: \"" + topic + "\"\n\n" +
                "Format your response as valid JSON only — no extra text, no markdown fences:\n" +
                "{\n" +
                "  \"flashcards\": [\n" +
                "    {\"front\": \"Question or term\", \"back\": \"Answer or definition\"},\n" +
                "    {\"front\": \"Question or term\", \"back\": \"Answer or definition\"},\n" +
                "    {\"front\": \"Question or term\", \"back\": \"Answer or definition\"}\n" +
                "  ]\n" +
                "}";
        callClaude(prompt, callback);
    }

    // ── LLM Feature 4: Generate 7-Day Study Plan ─────────────────────────────

    public static void generateStudyPlan(List<String> interests, ApiCallback callback) {
        String interestList = String.join(", ", interests);
        String prompt =
                "Create a practical 7-day study plan for a student whose interests are: " + interestList + ".\n\n" +
                "The student has about 1–2 hours per day to study.\n" +
                "Format the plan clearly with:\n" +
                "- Day number and name (e.g. Day 1 – Monday)\n" +
                "- A specific topic to study\n" +
                "- 2–3 concrete learning activities or tasks\n" +
                "Keep each day concise and actionable.";
        callClaude(prompt, callback);
    }
}
