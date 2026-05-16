package com.learningassistant.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.learningassistant.app.adapters.ResultsAdapter;
import com.learningassistant.app.models.Question;
import com.learningassistant.app.models.Quiz;
import com.learningassistant.app.models.QuizResult;
import com.learningassistant.app.helpers.DatabaseHelper;
import com.learningassistant.app.utils.PreferenceManager;
import java.util.ArrayList;
import java.util.List;

public class ResultsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        Quiz quiz        = (Quiz) getIntent().getSerializableExtra("quiz");
        int[] userAnswers= getIntent().getIntArrayExtra("userAnswers");

        Toolbar toolbar = findViewById(R.id.toolbar_results);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
            getSupportActionBar().setTitle("");
        }

        TextView tvBadge  = findViewById(R.id.tv_ai_badge_results);
        TextView tvScore  = findViewById(R.id.tv_score);
        RecyclerView rv   = findViewById(R.id.rv_results);
        Button btnContinue= findViewById(R.id.btn_continue);

        tvBadge.setText("✦ Answered by AI");

        if (quiz == null || userAnswers == null) { finish(); return; }

        // Build results list
        List<QuizResult> results = new ArrayList<>();
        int correct = 0;
        List<Question> questions = quiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            QuizResult qr = new QuizResult(questions.get(i),
                    i < userAnswers.length ? userAnswers[i] : -1);
            if (qr.isCorrect()) correct++;
            results.add(qr);
        }

        tvScore.setText("Score: " + correct + " / " + questions.size());
        tvScore.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        ResultsAdapter adapter = new ResultsAdapter(this, results);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        rv.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up));

        // IMPORTANT: Save results to history
        saveToHistory(quiz, userAnswers, questions);

        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });
    }

    /**
     * Save quiz results to history database and update user statistics
     */
    private void saveToHistory(Quiz quiz, int[] userAnswers, List<Question> questions) {
        DatabaseHelper db = new DatabaseHelper(this);
        PreferenceManager prefManager = new PreferenceManager(this);

        // Get subject from quiz topicTag
        String subject = quiz != null && quiz.getTopicTag() != null ? quiz.getTopicTag() : "General";

        if (quiz != null && userAnswers != null && questions != null) {
            for (int i = 0; i < questions.size(); i++) {
                Question question = questions.get(i);

                // Get user's answer index (handle out of bounds)
                int userAnswerIndex = i < userAnswers.length ? userAnswers[i] : -1;

                // Get question text - using getText() method
                String questionText = question.getText();

                // Get correct answer index - using getCorrectIndex() method
                int correctIndex = question.getCorrectIndex();

                // Check if user answer is correct
                boolean isCorrect = (userAnswerIndex == correctIndex);

                // Get answer texts
                List<String> options = question.getOptions();
                String userAnswer = "No answer";
                String correctAnswer = "";

                if (userAnswerIndex >= 0 && userAnswerIndex < options.size()) {
                    userAnswer = options.get(userAnswerIndex);
                }

                if (correctIndex >= 0 && correctIndex < options.size()) {
                    correctAnswer = options.get(correctIndex);
                }

                // Save to database
                db.insertHistory(questionText, userAnswer, correctAnswer, isCorrect, subject);

                // Update user statistics
                prefManager.incrementTotalQuestions();
                if (isCorrect) {
                    prefManager.incrementCorrectAnswers();
                } else {
                    prefManager.incrementIncorrectAnswers();
                }
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() { onBackPressed(); return true; }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}