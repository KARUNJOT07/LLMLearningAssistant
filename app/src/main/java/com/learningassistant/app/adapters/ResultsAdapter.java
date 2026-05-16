package com.learningassistant.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.learningassistant.app.R;
import com.learningassistant.app.helpers.ClaudeApiHelper;
import com.learningassistant.app.models.Question;
import com.learningassistant.app.models.QuizResult;
import java.util.List;

public class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ViewHolder> {

    private final Context         context;
    private final List<QuizResult> results;

    public ResultsAdapter(Context context, List<QuizResult> results) {
        this.context = context;
        this.results  = results;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        QuizResult qr = results.get(position);
        Question   q  = qr.getQuestion();
        List<String> opts = q.getOptions();

        h.tvQNumber.setText("Q" + (position + 1) + ".");
        h.tvQText.setText(q.getText());

        // Show user's answer
        String userAns = (qr.getUserAnswerIndex() >= 0 && qr.getUserAnswerIndex() < opts.size())
                ? opts.get(qr.getUserAnswerIndex()) : "Not answered";
        h.tvUserAnswer.setText("Your answer: " + userAns);
        h.tvUserAnswer.setTextColor(context.getResources().getColor(
                qr.isCorrect() ? R.color.colorCorrect : R.color.colorIncorrect));

        // Correct answer (always shown)
        h.tvCorrectAnswer.setText("✓ Correct: " + q.getCorrectAnswer());
        h.tvCorrectAnswer.setTextColor(
                context.getResources().getColor(R.color.colorCorrect));

        // Result icon
        h.tvResultIcon.setText(qr.isCorrect() ? "✅" : "❌");

        // Restore explanation if already loaded
        if (qr.hasExplanation()) {
            h.cardExplain.setVisibility(View.VISIBLE);
            h.tvExplainResponse.setText("🤖 AI Response:\n" + qr.getAiExplanation());
            h.tvExplainPrompt.setVisibility(View.GONE); // Hide prompt section
        } else {
            h.cardExplain.setVisibility(View.GONE);
        }

        h.tvExplainError.setVisibility(View.GONE);

        // ── LLM Feature 2: Explain Answer ────────────────────────────────────
        h.btnExplain.setOnClickListener(v -> {
            if (qr.isLoadingExplanation()) return;

            qr.setLoadingExplanation(true);
            h.btnExplain.setEnabled(false);
            h.btnExplain.setText("Loading…");
            h.cardExplain.setVisibility(View.VISIBLE);
            h.pbExplainLoading.setVisibility(View.VISIBLE);
            h.tvExplainResponse.setVisibility(View.GONE);
            h.tvExplainPrompt.setVisibility(View.GONE);
            h.tvExplainError.setVisibility(View.GONE);
            h.cardExplain.startAnimation(
                    AnimationUtils.loadAnimation(context, R.anim.slide_up));

            int userIdx    = qr.getUserAnswerIndex();
            String userAns2= (userIdx >= 0 && userIdx < opts.size())
                    ? opts.get(userIdx) : "Not answered";

            // Build explanation prompt
            String prompt = "Explain why the answer to this question is '" + q.getCorrectAnswer() + "'.\n\n" +
                    "Question: " + q.getText() + "\n" +
                    "User answered: " + userAns2 + "\n" +
                    "Correct answer: " + q.getCorrectAnswer() + "\n" +
                    "Result: " + (qr.isCorrect() ? "Correct" : "Incorrect");

            // Create ClaudeApiHelper instance and call with simplified callback
            ClaudeApiHelper helper = new ClaudeApiHelper();

            // For now, we'll just use a simple prompt without the explain method
            // You can add explainAnswer method to ClaudeApiHelper later
            helper.generateQuestions(prompt, 1, new ClaudeApiHelper.ClaudeCallback() {
                @Override
                public void onSuccess(String response) {
                    qr.setLoadingExplanation(false);
                    qr.setHasExplanation(true);
                    qr.setAiExplanation(response);
                    h.pbExplainLoading.setVisibility(View.GONE);
                    h.tvExplainResponse.setVisibility(View.VISIBLE);
                    h.tvExplainResponse.setText("🤖 AI Response:\n" + response);
                    h.btnExplain.setEnabled(true);
                    h.btnExplain.setText("🤖 Explain Answer");
                }

                @Override
                public void onError(String errorMessage) {
                    qr.setLoadingExplanation(false);
                    h.pbExplainLoading.setVisibility(View.GONE);
                    h.tvExplainError.setVisibility(View.VISIBLE);
                    h.tvExplainError.setText("⚠ " + errorMessage);
                    h.btnExplain.setEnabled(true);
                    h.btnExplain.setText("🤖 Explain Answer");
                }
            });
        });
    }

    @Override
    public int getItemCount() { return results.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView    tvQNumber, tvQText, tvUserAnswer, tvCorrectAnswer, tvResultIcon;
        Button      btnExplain;
        LinearLayout cardExplain;
        TextView    tvExplainPrompt, tvExplainResponse, tvExplainError;
        ProgressBar pbExplainLoading;

        ViewHolder(@NonNull View v) {
            super(v);
            tvQNumber       = v.findViewById(R.id.tv_result_q_number);
            tvQText         = v.findViewById(R.id.tv_result_q_text);
            tvUserAnswer    = v.findViewById(R.id.tv_user_answer);
            tvCorrectAnswer = v.findViewById(R.id.tv_correct_answer);
            tvResultIcon    = v.findViewById(R.id.tv_result_icon);
            btnExplain      = v.findViewById(R.id.btn_explain);
            cardExplain     = v.findViewById(R.id.card_explain);
            tvExplainPrompt = v.findViewById(R.id.tv_explain_prompt);
            tvExplainResponse=v.findViewById(R.id.tv_explain_response);
            tvExplainError  = v.findViewById(R.id.tv_explain_error);
            pbExplainLoading= v.findViewById(R.id.pb_explain_loading);
        }
    }
}