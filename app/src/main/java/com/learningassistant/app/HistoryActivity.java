package com.learningassistant.app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.learningassistant.app.adapters.HistoryAdapter;
import com.learningassistant.app.helpers.DatabaseHelper;
import com.learningassistant.app.models.HistoryItem;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView historyRecyclerView;
    private HistoryAdapter historyAdapter;
    private List<HistoryItem> historyItems;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize RecyclerView
        historyRecyclerView = findViewById(R.id.historyRecyclerView);
        historyRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load history data
        loadHistoryData();
    }

    private void loadHistoryData() {
        dbHelper = new DatabaseHelper(this);
        historyItems = dbHelper.getAllHistory();

        if (historyItems.isEmpty()) {
            Toast.makeText(this, "No history available yet!", Toast.LENGTH_SHORT).show();
        }

        // Set adapter
        historyAdapter = new HistoryAdapter(this, historyItems);
        historyRecyclerView.setAdapter(historyAdapter);
    }
}