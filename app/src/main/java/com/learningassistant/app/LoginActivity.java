package com.learningassistant.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.learningassistant.app.helpers.DatabaseHelper;
import com.learningassistant.app.models.User;

public class LoginActivity extends AppCompatActivity {

    private EditText       etUsername, etPassword;
    private Button         btnLogin;
    private TextView       tvNeedAccount;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Skip login if already logged in
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("isLoggedIn", false)) {
            goToDashboard();
            return;
        }

        dbHelper     = new DatabaseHelper(this);
        etUsername   = findViewById(R.id.et_username);
        etPassword   = findViewById(R.id.et_password);
        btnLogin     = findViewById(R.id.btn_login);
        tvNeedAccount= findViewById(R.id.tv_need_account);

        // Entrance animation
        View card = findViewById(R.id.card_login);
        card.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));

        btnLogin.setOnClickListener(v -> handleLogin());

        tvNeedAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void handleLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = dbHelper.getUser(username, password);
        if (user != null) {
            SharedPreferences.Editor editor =
                    getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
            editor.putBoolean("isLoggedIn", true);
            editor.putString("username", user.getUsername());
            editor.putInt("userId", user.getId());
            editor.apply();
            goToDashboard();
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
            etUsername.startAnimation(shake);
            etPassword.startAnimation(shake);
        }
    }

    private void goToDashboard() {
        startActivity(new Intent(this, DashboardActivity.class));
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        finish();
    }
}
