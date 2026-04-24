package com.learningassistant.app;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.learningassistant.app.helpers.ClaudeApiHelper;
import com.learningassistant.app.models.Flashcard;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class FlashcardsActivity extends AppCompatActivity {

    private EditText    etTopic;
    private Button      btnGenerate;
    private ProgressBar pbLoading;
    private TextView    tvError, tvPromptLabel, tvPromptText;
    private LinearLayout cardContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcards);

        Toolbar toolbar = findViewById(R.id.toolbar_flashcards);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Flashcard Generator");
        }

        etTopic       = findViewById(R.id.et_topic);
        btnGenerate   = findViewById(R.id.btn_generate_flashcards);
        pbLoading     = findViewById(R.id.pb_flashcard_loading);
        tvError       = findViewById(R.id.tv_flashcard_error);
        tvPromptLabel = findViewById(R.id.tv_flashcard_prompt_label);
        tvPromptText  = findViewById(R.id.tv_flashcard_prompt);
        cardContainer = findViewById(R.id.flashcard_container);

        // Hide prompt section initially
        tvPromptLabel.setVisibility(View.GONE);
        tvPromptText.setVisibility(View.GONE);

        btnGenerate.setOnClickListener(v -> generateFlashcards());
    }

    // ── LLM Feature 3: Generate Flashcards ───────────────────────────────────

    private void generateFlashcards() {
        String topic = etTopic.getText().toString().trim();
        if (topic.isEmpty()) {
            Toast.makeText(this, "Please enter a topic", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        cardContainer.removeAllViews();
        tvError.setVisibility(View.GONE);
        tvPromptLabel.setVisibility(View.GONE);
        tvPromptText.setVisibility(View.GONE);

        ClaudeApiHelper.generateFlashcards(topic, new ClaudeApiHelper.ApiCallback() {
            @Override
            public void onSuccess(String response, String promptUsed) {
                setLoading(false);
                // Show prompt
                tvPromptLabel.setVisibility(View.VISIBLE);
                tvPromptText.setVisibility(View.VISIBLE);
                tvPromptText.setText(promptUsed);

                // Parse JSON response
                try {
                    // Strip markdown fences if present
                    String clean = response.trim();
                    if (clean.startsWith("```")) {
                        int start = clean.indexOf("{");
                        int end   = clean.lastIndexOf("}");
                        if (start != -1 && end != -1) clean = clean.substring(start, end + 1);
                    }
                    JSONObject json = new JSONObject(clean);
                    JSONArray arr   = json.getJSONArray("flashcards");
                    List<Flashcard> cards = new ArrayList<>();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        cards.add(new Flashcard(obj.getString("front"), obj.getString("back")));
                    }
                    displayFlashcards(cards);
                } catch (Exception e) {
                    // Fallback: display raw response
                    displayRawResponse(response);
                }
            }

            @Override
            public void onError(String errorMessage) {
                setLoading(false);
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("⚠ " + errorMessage);
            }
        });
    }

    private void displayFlashcards(List<Flashcard> cards) {
        cardContainer.removeAllViews();
        cardContainer.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        TextView flipHint = new TextView(this);
        flipHint.setText("Tap a card to flip it 👆");
        flipHint.setTextSize(13f);
        flipHint.setPadding(0, 0, 0, 16);
        cardContainer.addView(flipHint);

        for (int i = 0; i < cards.size(); i++) {
            Flashcard card = cards.get(i);
            addFlashcardView(i + 1, card);
        }
    }

    private void addFlashcardView(int num, Flashcard card) {
        // Outer frame
        androidx.cardview.widget.CardView cv =
                new androidx.cardview.widget.CardView(this);
        LinearLayout.LayoutParams cvParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cvParams.setMargins(0, 0, 0, 20);
        cv.setLayoutParams(cvParams);
        cv.setRadius(20f);
        cv.setCardElevation(8f);
        cv.setCardBackgroundColor(getResources().getColor(R.color.colorPrimary));

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(48, 48, 48, 48);

        TextView label = new TextView(this);
        label.setText("Card " + num);
        label.setTextColor(0xAAFFFFFF);
        label.setTextSize(12f);

        final TextView tvContent = new TextView(this);
        tvContent.setText(card.getFront());
        tvContent.setTextColor(0xFFFFFFFF);
        tvContent.setTextSize(16f);
        tvContent.setTag("front");

        inner.addView(label);
        inner.addView(tvContent);
        cv.addView(inner);
        cardContainer.addView(cv);

        cv.setOnClickListener(v -> {
            card.flip();
            tvContent.setText(card.isFlipped() ? card.getBack() : card.getFront());
            label.setText(card.isFlipped() ? "Card " + num + " (Back)" : "Card " + num);
            cv.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
        });
    }

    private void displayRawResponse(String raw) {
        TextView tv = new TextView(this);
        tv.setText("AI Response:\n" + raw);
        tv.setPadding(16, 16, 16, 16);
        tv.setTextSize(14f);
        cardContainer.addView(tv);
        cardContainer.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
    }

    private void setLoading(boolean loading) {
        pbLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnGenerate.setEnabled(!loading);
        btnGenerate.setText(loading ? "Generating…" : getString(R.string.btn_generate_flashcards));
    }

    @Override
    public boolean onSupportNavigateUp() { onBackPressed(); return true; }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
