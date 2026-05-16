package com.learningassistant.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.learningassistant.app.adapters.DashboardAdapter;
import com.learningassistant.app.models.Question;
import com.learningassistant.app.models.Quiz;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView  rvQuizzes;
    private TextView      tvGreeting, tvTasksDue;
    private List<Quiz>    quizList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar_dashboard);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("");

        tvGreeting  = findViewById(R.id.tv_greeting);
        tvTasksDue  = findViewById(R.id.tv_tasks_due);
        rvQuizzes   = findViewById(R.id.rv_quizzes);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String username = prefs.getString("username", "Student");
        tvGreeting.setText("Hello,\n" + username + "!");

        quizList = buildDummyQuizzes();
        tvTasksDue.setText("● You have " + quizList.size() + " tasks due");

        DashboardAdapter adapter = new DashboardAdapter(quizList, quiz -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("quiz", quiz);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        rvQuizzes.setLayoutManager(new LinearLayoutManager(this));
        rvQuizzes.setAdapter(adapter);
        rvQuizzes.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up));

        // FABs
        findViewById(R.id.btn_flashcards).setOnClickListener(v -> {
            startActivity(new Intent(this, FlashcardsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        findViewById(R.id.btn_study_plan).setOnClickListener(v -> {
            startActivity(new Intent(this, StudyPlanActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            return true;
        }
        else if (id == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            return true;
        }
        else if (id == R.id.action_upgrade) {
            startActivity(new Intent(this, UpgradeActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            return true;
        }
        else if (id == R.id.action_logout) {
            getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        // Stay on dashboard; back = move to background
        moveTaskToBack(true);
    }

    // ── Dummy quiz data ───────────────────────────────────────────────────────

    private List<Quiz> buildDummyQuizzes() {
        List<Quiz> list = new ArrayList<>();

        // Quiz 1 — Algorithms
        list.add(new Quiz(1, "Introduction to Algorithms",
                "Test your knowledge of fundamental algorithms and complexity.",
                "Algorithms",
                Arrays.asList(
                        new Question(1, "What is the time complexity of Binary Search?",
                                Arrays.asList("O(n)", "O(log n)", "O(n²)", "O(1)"), 1),
                        new Question(2, "Which data structure follows LIFO order?",
                                Arrays.asList("Queue", "Stack", "Heap", "Linked List"), 1),
                        new Question(3, "What does BFS stand for?",
                                Arrays.asList("Best First Search", "Breadth First Search",
                                        "Binary Fast Search", "Back Forward Search"), 1)
                )));

        // Quiz 2 — Web Development
        list.add(new Quiz(2, "Web Development Basics",
                "Core HTML, CSS and JavaScript fundamentals.",
                "Web Development",
                Arrays.asList(
                        new Question(4, "What does HTML stand for?",
                                Arrays.asList("HyperText Markup Language",
                                        "High Text Markup Language",
                                        "HyperText Markdown Language",
                                        "HyperText Module Language"), 0),
                        new Question(5, "Which CSS property changes text colour?",
                                Arrays.asList("background-color", "font-color",
                                        "color", "text-color"), 2),
                        new Question(6, "What does DOM stand for?",
                                Arrays.asList("Document Object Model", "Data Object Method",
                                        "Document Order Model", "Dynamic Object Management"), 0)
                )));

        // Quiz 3 — Data Structures
        list.add(new Quiz(3, "Data Structures Essentials",
                "Arrays, linked lists, trees and more.",
                "Data Structures",
                Arrays.asList(
                        new Question(7, "What is a Linked List?",
                                Arrays.asList("Array with fixed size",
                                        "Linear structure with nodes",
                                        "Tree with two children",
                                        "Hash table"), 1),
                        new Question(8, "Time complexity of accessing an array element by index?",
                                Arrays.asList("O(n)", "O(log n)", "O(1)", "O(n²)"), 2),
                        new Question(9, "Which tree traversal visits the root FIRST?",
                                Arrays.asList("Inorder", "Postorder",
                                        "Preorder", "Level-order"), 2)
                )));

        return list;
    }
}
