package com.example.hashbox;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

public class WalletActivity extends AppCompatActivity {

    private TextView tvWalletBalance, tvUserEmail, tvConvertedValues;
    private AppCompatButton btnDeposit, btnTransfer;
    private BottomNavigationView bottomNavigationView;

    private double usdRate = 0.0156;
    private double eurRate = 0.0140;
    private double jpyRate = 2.46;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);

        tvWalletBalance = findViewById(R.id.tv_wallet_balance);
        tvUserEmail = findViewById(R.id.tv_user_email);
        tvConvertedValues = findViewById(R.id.tv_converted_values);

        btnDeposit = findViewById(R.id.btn_deposit);
        btnTransfer = findViewById(R.id.btn_transfer);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        btnDeposit.setOnClickListener(v -> showDepositDialog());
        btnTransfer.setOnClickListener(v -> showTransferDialog());

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_wallet);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(WalletActivity.this, MainActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_wallet) {
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    startActivity(new Intent(WalletActivity.this, ExpensesActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(WalletActivity.this, ProfileActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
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
            bottomNavigationView.setSelectedItemId(R.id.nav_wallet);
        }
        updateBalanceDisplay();
        loadLiveConversion();
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth != null) {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null && tvUserEmail != null) {
                tvUserEmail.setText(currentUser.getEmail());
            }
        }
    }

    private void updateBalanceDisplay() {
        double balance = DataManager.getTotalBalance(this);
        if (tvWalletBalance != null) {
            tvWalletBalance.setText(String.format(Locale.getDefault(), "₱%.2f", balance));
        }
    }

    private void loadLiveConversion() {
        double balance = DataManager.getTotalBalance(this);
        CurrencyApi.fetchExchangeRates(new CurrencyApi.CurrencyCallback() {
            @Override
            public void onSuccess(double usd, double eur, double jpy) {
                usdRate = usd;
                eurRate = eur;
                jpyRate = jpy;
                if (tvConvertedValues != null) {
                    double inUsd = balance * usdRate;
                    double inEur = balance * eurRate;
                    double inJpy = balance * jpyRate;
                    tvConvertedValues.setText(String.format(Locale.getDefault(),
                            "USD: $%.2f | EUR: €%.2f | JPY: ¥%.2f", inUsd, inEur, inJpy));
                }
            }

            @Override
            public void onError(String errorMsg) {
                if (tvConvertedValues != null) {
                    double inUsd = balance * usdRate;
                    double inEur = balance * eurRate;
                    double inJpy = balance * jpyRate;
                    tvConvertedValues.setText(String.format(Locale.getDefault(),
                            "USD: $%.2f | EUR: €%.2f | JPY: ¥%.2f", inUsd, inEur, inJpy));
                }
            }
        });
    }

    private void showDepositDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Deposit Funds");

        final EditText input = new EditText(this);
        input.setHint("Enter deposit amount (e.g. 500)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Deposit", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    if (amount > 0) {
                        DataManager.depositWallet(WalletActivity.this, amount);
                        updateBalanceDisplay();
                        loadLiveConversion();
                        Toast.makeText(WalletActivity.this, String.format(Locale.getDefault(), "Successfully deposited +₱%.2f!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(WalletActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showTransferDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Transfer Money");

        final EditText input = new EditText(this);
        input.setHint("Enter amount to transfer (e.g. 200)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Transfer", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    double balance = DataManager.getTotalBalance(WalletActivity.this);
                    if (amount > 0 && amount <= balance) {
                        DataManager.transferWallet(WalletActivity.this, amount);
                        updateBalanceDisplay();
                        loadLiveConversion();
                        Toast.makeText(WalletActivity.this, String.format(Locale.getDefault(), "Transferred ₱%.2f successfully!", amount), Toast.LENGTH_SHORT).show();
                    } else if (amount > balance) {
                        Toast.makeText(WalletActivity.this, "Insufficient balance!", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(WalletActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}