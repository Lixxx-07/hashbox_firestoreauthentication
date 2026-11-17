package com.example.hashbox;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        try {
            mAuth = FirebaseAuth.getInstance();
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
                return;
            }
        } catch (Exception e) {
            // Handled in click listeners if Firebase initialization requires valid key
        }

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        AppCompatButton btnLogin = findViewById(R.id.btn_login);
        TextView tvRegisterLink = findViewById(R.id.tv_register_link);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegisterLink.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required!");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required!");
            etPassword.requestFocus();
            return;
        }

        if (mAuth == null) {
            try {
                mAuth = FirebaseAuth.getInstance();
            } catch (Exception e) {
                showApiKeyDialog(e.getMessage());
                return;
            }
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Login successful! Welcome back", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Login failed";
                        if (errorMsg != null && (errorMsg.contains("API key") || errorMsg.contains("invalid") || errorMsg.contains("ApiKey") || errorMsg.contains("project"))) {
                            showApiKeyDialog(errorMsg);
                        } else {
                            Toast.makeText(LoginActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void showApiKeyDialog(String errorDetails) {
        String msg = "Firebase returned: " + errorDetails + "\n\n"
                + "To connect to live Firebase Auth:\n"
                + "1. Go to Firebase Console (console.firebase.google.com)\n"
                + "2. Copy your Web/Android API Key\n"
                + "3. Paste it into app/google-services.json under current_key\n\n"
                + "Would you like to proceed in Test Mode for now?";

        new AlertDialog.Builder(LoginActivity.this)
                .setTitle("Firebase API Key Required")
                .setMessage(msg)
                .setPositiveButton("Proceed to App", (dialog, which) -> {
                    Toast.makeText(LoginActivity.this, "Welcome to HashBox (Test Mode)", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}