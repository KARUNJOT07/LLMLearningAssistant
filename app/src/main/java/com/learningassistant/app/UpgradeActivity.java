package com.learningassistant.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.billingclient.api.*;

import java.util.List;

public class UpgradeActivity extends AppCompatActivity implements PurchasesUpdatedListener {

    private BillingClient billingClient;
    private Button btnPurchaseStarter, btnPurchaseIntermediate, btnPurchaseAdvanced;

    // Product IDs - These should match your Google Play Console setup
    private static final String STARTER_PRODUCT_ID = "starter_plan";
    private static final String INTERMEDIATE_PRODUCT_ID = "intermediate_plan";
    private static final String ADVANCED_PRODUCT_ID = "advanced_plan";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upgrade);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize buttons
        btnPurchaseStarter = findViewById(R.id.btnPurchaseStarter);
        btnPurchaseIntermediate = findViewById(R.id.btnPurchaseIntermediate);
        btnPurchaseAdvanced = findViewById(R.id.btnPurchaseAdvanced);

        // Initialize Billing Client
        setupBillingClient();

        // Set click listeners - For now, just show toast
        btnPurchaseStarter.setOnClickListener(v ->
                Toast.makeText(this, "Starter Plan - Feature coming soon!", Toast.LENGTH_LONG).show()
        );

        btnPurchaseIntermediate.setOnClickListener(v ->
                Toast.makeText(this, "Intermediate Plan - Feature coming soon!", Toast.LENGTH_LONG).show()
        );

        btnPurchaseAdvanced.setOnClickListener(v ->
                Toast.makeText(this, "Advanced Plan - Feature coming soon!", Toast.LENGTH_LONG).show()
        );
    }

    private void setupBillingClient() {
        billingClient = BillingClient.newBuilder(this)
                .setListener(this)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    // Billing client is ready
                    Toast.makeText(UpgradeActivity.this,
                            "Billing setup successful", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(UpgradeActivity.this,
                            "Billing setup failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                // Try to reconnect
                Toast.makeText(UpgradeActivity.this,
                        "Billing service disconnected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult,
                                   List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            Toast.makeText(this, "Purchase cancelled", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Purchase failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            Toast.makeText(this, "Purchase successful!", Toast.LENGTH_LONG).show();
            // Here you would verify and grant access to the purchased features
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }
}