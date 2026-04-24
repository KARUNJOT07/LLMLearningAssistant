package com.learningassistant.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import com.learningassistant.app.helpers.DatabaseHelper;
import java.util.ArrayList;
import java.util.List;

public class InterestsActivity extends AppCompatActivity {

    private static final int MAX_SELECTIONS = 10;

    private static final String[] TOPICS = {
        "Algorithms", "Data Structures", "Web Development", "Testing",
        "Machine Learning", "Databases", "Networking", "Cybersecurity",
        "Mobile Development", "Cloud Computing", "Operating Systems",
        "Software Engineering", "AI / Deep Learning", "DevOps", "Computer Graphics"
    };

    private final List<String>  selectedTopics = new ArrayList<>();
    private final List<TextView> chipViews     = new ArrayList<>();
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_interests);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        dbHelper = new DatabaseHelper(this);

        LinearLayout chipContainer = findViewById(R.id.chip_container);
        Button btnNext = findViewById(R.id.btn_next);

        // Build chip rows
        LinearLayout currentRow = null;
        for (int i = 0; i < TOPICS.length; i++) {
            if (i % 2 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.setMargins(0, 0, 0, 12);
                currentRow.setLayoutParams(rowParams);
                chipContainer.addView(currentRow);
            }

            TextView chip = makeChip(TOPICS[i]);
            chipViews.add(chip);
            if (currentRow != null) currentRow.addView(chip);
        }

        // Animate
        chipContainer.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        btnNext.setOnClickListener(v -> {
            if (selectedTopics.isEmpty()) {
                Toast.makeText(this, "Please select at least one topic", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            int userId = prefs.getInt("userId", 0);
            dbHelper.saveInterests(userId, selectedTopics);

            startActivity(new Intent(this, DashboardActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });
    }

    private TextView makeChip(String topic) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 12, 0);
        tv.setLayoutParams(lp);
        tv.setText(topic);
        tv.setPadding(28, 16, 28, 16);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(13f);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(getDrawable(R.drawable.interest_chip_unselected));
        tv.setOnClickListener(v -> toggleChip(tv, topic));
        return tv;
    }

    private void toggleChip(TextView chip, String topic) {
        if (selectedTopics.contains(topic)) {
            selectedTopics.remove(topic);
            chip.setBackground(getDrawable(R.drawable.interest_chip_unselected));
        } else {
            if (selectedTopics.size() >= MAX_SELECTIONS) {
                Toast.makeText(this,
                        "Maximum " + MAX_SELECTIONS + " topics allowed", Toast.LENGTH_SHORT).show();
                return;
            }
            selectedTopics.add(topic);
            chip.setBackground(getDrawable(R.drawable.interest_chip_selected));
        }
        // Update counter
        TextView counter = findViewById(R.id.tv_selection_count);
        counter.setText(selectedTopics.size() + " / " + MAX_SELECTIONS + " selected");
    }
}
