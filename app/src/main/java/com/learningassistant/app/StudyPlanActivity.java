package com.learningassistant.app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.learningassistant.app.helpers.ClaudeApiHelper;
import com.learningassistant.app.helpers.DatabaseHelper;
import java.util.List;

public class StudyPlanActivity extends AppCompatActivity {

    private TextView    tvInterestsSummary, tvPromptLabel, tvPromptText, tvPlanOutput, tvError;
    private Button      btnGenerate;
    private ProgressBar pbLoading;
    private ScrollView  scrollResult;
    private List<String> userInterests;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_plan);

        Toolbar toolbar = findViewById(R.id.toolbar_study_plan);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("7-Day Study Plan");
        }

        tvInterestsSummary = findViewById(R.id.tv_interests_summary);
        tvPromptLabel      = findViewById(R.id.tv_sp_prompt_label);
        tvPromptText       = findViewById(R.id.tv_sp_prompt);
        tvPlanOutput       = findViewById(R.id.tv_plan_output);
        tvError            = findViewById(R.id.tv_sp_error);
        btnGenerate        = findViewById(R.id.btn_generate_plan);
        pbLoading          = findViewById(R.id.pb_sp_loading);
        scrollResult       = findViewById(R.id.scroll_plan_result);

        tvPromptLabel.setVisibility(View.GONE);
        tvPromptText.setVisibility(View.GONE);
        scrollResult.setVisibility(View.GONE);

        // Load user interests
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        int userId = prefs.getInt("userId", 0);
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        userInterests = dbHelper.getInterests(userId);

        if (userInterests.isEmpty()) {
            userInterests.add("Algorithms");
            userInterests.add("Data Structures");
            userInterests.add("Web Development");
        }

        tvInterestsSummary.setText("Based on your interests: " +
                String.join(", ", userInterests));

        btnGenerate.setOnClickListener(v -> generateStudyPlan());
    }

    // ── LLM Feature 4: Generate Study Plan ───────────────────────────────────

    private void generateStudyPlan() {
        setLoading(true);
        tvError.setVisibility(View.GONE);
        tvPromptLabel.setVisibility(View.GONE);
        tvPromptText.setVisibility(View.GONE);
        scrollResult.setVisibility(View.GONE);

        // Create ClaudeApiHelper instance
        ClaudeApiHelper helper = new ClaudeApiHelper();

        // Build topic string from interests
        String topic = String.join(", ", userInterests);

        // Call generateStudyPlan with ClaudeCallback
        helper.generateStudyPlan(topic, new ClaudeApiHelper.ClaudeCallback() {
            @Override
            public void onSuccess(String response) {
                setLoading(false);

                // Show the result
                scrollResult.setVisibility(View.VISIBLE);
                tvPlanOutput.setText(response);
                scrollResult.startAnimation(AnimationUtils.loadAnimation(
                        StudyPlanActivity.this, R.anim.slide_up));
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("⚠ " + errorMessage);
            }
        });
    }

    private void setLoading(boolean loading) {
        pbLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnGenerate.setEnabled(!loading);
        btnGenerate.setText(loading ? "Generating plan…" : "Generate Study Plan");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}