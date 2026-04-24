package com.learningassistant.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.learningassistant.app.helpers.DatabaseHelper;
import com.learningassistant.app.models.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText       etUsername, etEmail, etConfirmEmail,
                           etPassword, etConfirmPassword, etPhone;
    private Button         btnRegister;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        dbHelper         = new DatabaseHelper(this);
        etUsername       = findViewById(R.id.et_reg_username);
        etEmail          = findViewById(R.id.et_reg_email);
        etConfirmEmail   = findViewById(R.id.et_reg_confirm_email);
        etPassword       = findViewById(R.id.et_reg_password);
        etConfirmPassword= findViewById(R.id.et_reg_confirm_password);
        etPhone          = findViewById(R.id.et_reg_phone);
        btnRegister      = findViewById(R.id.btn_register);

        findViewById(R.id.scroll_register)
                .startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_in_right));

        btnRegister.setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String username        = etUsername.getText().toString().trim();
        String email           = etEmail.getText().toString().trim();
        String confirmEmail    = etConfirmEmail.getText().toString().trim();
        String password        = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String phone           = etPhone.getText().toString().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!email.equals(confirmEmail)) {
            Toast.makeText(this, "Emails do not match", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }
        if (dbHelper.usernameExists(username)) {
            Toast.makeText(this, "Username already taken", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(username, email, password, phone);
        boolean success = dbHelper.registerUser(user);

        if (success) {
            // Auto-login after registration
            User savedUser = dbHelper.getUser(username, password);
            SharedPreferences.Editor editor =
                    getSharedPreferences("UserPrefs", MODE_PRIVATE).edit();
            editor.putBoolean("isLoggedIn", true);
            editor.putString("username", username);
            editor.putInt("userId", savedUser != null ? savedUser.getId() : 0);
            editor.apply();

            Toast.makeText(this, "Account created! Let's set up your interests.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, InterestsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
