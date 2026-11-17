package com.example.hashbox;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileEmail;
    private AppCompatButton btnLogout;
    private BottomNavigationView bottomNavigationView;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        try {
            mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            // Handled safely
        }

        tvProfileEmail = findViewById(R.id.tv_profile_email);
        btnLogout = findViewById(R.id.btn_logout);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        btnLogout.setOnClickListener(v -> showLogoutDialog());

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_wallet) {
                    startActivity(new Intent(ProfileActivity.this, WalletActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    startActivity(new Intent(ProfileActivity.this, ExpensesActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    return true;
                }
                return false;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        }
        updateProfileDisplay();
    }

    @Override
    protected void onStart() {
        super.onStart();
        updateProfileDisplay();
    }

    private void updateProfileDisplay() {
        if (mAuth != null) {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null && tvProfileEmail != null) {
                double balance = DataManager.getTotalBalance(this);
                double savings = DataManager.getDailySavings(this);
                String info = currentUser.getEmail() + "\nWallet: ₱" + String.format(Locale.getDefault(), "%.2f", balance) + " | Savings: ₱" + String.format(Locale.getDefault(), "%.2f", savings);
                tvProfileEmail.setText(info);
            }
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out from HashBox?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    if (mAuth != null) {
                        mAuth.signOut();
                    }
                    Toast.makeText(ProfileActivity.this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}