package com.learningassistant.app;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import com.learningassistant.app.utils.PreferenceManager;
import com.learningassistant.app.utils.QRCodeGenerator;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ProfileActivity extends AppCompatActivity {

    private TextView totalQuestions, correctAnswers, incorrectAnswers, userEmail, usernameText;
    private Button btnShare;
    private PreferenceManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize views
        totalQuestions = findViewById(R.id.totalQuestions);
        correctAnswers = findViewById(R.id.correctAnswers);
        incorrectAnswers = findViewById(R.id.incorrectAnswers);
        userEmail = findViewById(R.id.userEmail);
        usernameText = findViewById(R.id.usernameText);
        btnShare = findViewById(R.id.btnShare);

        // Initialize PreferenceManager
        prefManager = new PreferenceManager(this);

        // Load user profile
        loadUserProfile();

        // Share button click
        btnShare.setOnClickListener(v -> showShareDialog());
    }

    private void loadUserProfile() {
        // Get data from SharedPreferences
        String username = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("username", "User");
        String email = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                .getString("email", "user@example.com");

        int total = prefManager.getTotalQuestions();
        int correct = prefManager.getCorrectAnswers();
        int incorrect = prefManager.getIncorrectAnswers();

        // Set data to views
        usernameText.setText(username);
        userEmail.setText(email);
        totalQuestions.setText("📊 " + total);
        correctAnswers.setText("📊 " + correct);
        incorrectAnswers.setText("📊 " + incorrect);
    }

    private void showShareDialog() {
        Dialog shareDialog = new Dialog(this);
        shareDialog.setContentView(R.layout.dialog_share);
        shareDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);

        ImageView qrCodeImage = shareDialog.findViewById(R.id.qrCodeImage);
        Button shareWhatsApp = shareDialog.findViewById(R.id.shareWhatsApp);
        Button shareEmail = shareDialog.findViewById(R.id.shareEmail);
        Button shareMore = shareDialog.findViewById(R.id.shareMore);

        // Generate profile data JSON
        String profileData = generateProfileData();

        // Generate QR Code
        Bitmap qrBitmap = QRCodeGenerator.generateQRCode(profileData, 400, 400);
        if (qrBitmap != null) {
            qrCodeImage.setImageBitmap(qrBitmap);
        } else {
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show();
        }

        // Save QR code to file for sharing
        File qrFile = saveBitmapToFile(qrBitmap);
        Uri qrUri = null;
        if (qrFile != null) {
            qrUri = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".provider", qrFile);
        }

        final Uri finalQrUri = qrUri;

        shareWhatsApp.setOnClickListener(v -> {
            if (finalQrUri != null) {
                shareToApp("com.whatsapp", finalQrUri, profileData);
            }
        });

        shareEmail.setOnClickListener(v -> {
            if (finalQrUri != null) {
                shareViaEmail(finalQrUri, profileData);
            }
        });

        shareMore.setOnClickListener(v -> {
            if (finalQrUri != null) {
                shareGeneric(finalQrUri, profileData);
            }
        });

        shareDialog.show();
    }

    private String generateProfileData() {
        JSONObject profileJson = new JSONObject();
        try {
            String username = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                    .getString("username", "User");

            profileJson.put("username", username);
            profileJson.put("totalQuestions", prefManager.getTotalQuestions());
            profileJson.put("correctAnswers", prefManager.getCorrectAnswers());
            profileJson.put("incorrectAnswers", prefManager.getIncorrectAnswers());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return profileJson.toString();
    }

    private File saveBitmapToFile(Bitmap bitmap) {
        if (bitmap == null) return null;

        // Create cache directory for QR codes
        File cacheDir = new File(getCacheDir(), "qr_codes");
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }

        File file = new File(cacheDir, "profile_qr.png");
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void shareToApp(String packageName, Uri imageUri, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.setPackage(packageName);
        intent.putExtra(Intent.EXTRA_STREAM, imageUri);
        intent.putExtra(Intent.EXTRA_TEXT, "Check out my learning progress!\n\n" + text);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp not installed", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareViaEmail(Uri imageUri, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("message/rfc822");
        intent.putExtra(Intent.EXTRA_SUBJECT, "My Learning Progress");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        intent.putExtra(Intent.EXTRA_STREAM, imageUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(Intent.createChooser(intent, "Send via Email"));
    }

    private void shareGeneric(Uri imageUri, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_STREAM, imageUri);
        intent.putExtra(Intent.EXTRA_TEXT, "Check out my learning progress!\n\n" + text);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
}