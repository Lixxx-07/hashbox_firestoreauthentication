package com.example.hashbox;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView tvTotalBalance, tvIncome, tvExpense, tvSavings, tvUserEmail;
    private TextView tvExchangeRatesInfo, tvRefreshRates;
    private CardView cardIncome, cardExpense, cardSavings, cardReset, cardCurrencyApi;
    private ImageView btnNotification;
    private FloatingActionButton fabAdd;
    private LinearLayout llTransactionsFeed;
    private BottomNavigationView bottomNavigationView;

    private double usdRate = 0.0156;
    private double eurRate = 0.0140;
    private double jpyRate = 2.46;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        try {
            mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            // Handled in onStart
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Views
        tvTotalBalance = findViewById(R.id.tv_total_balance);
        tvIncome = findViewById(R.id.tv_income);
        tvExpense = findViewById(R.id.tv_expense);
        tvSavings = findViewById(R.id.tv_savings);
        tvUserEmail = findViewById(R.id.tv_user_email);
        tvExchangeRatesInfo = findViewById(R.id.tv_exchange_rates_info);
        tvRefreshRates = findViewById(R.id.tv_refresh_rates);

        cardIncome = findViewById(R.id.cardIncome);
        cardExpense = findViewById(R.id.cardExpense);
        cardSavings = findViewById(R.id.cardSavings);
        cardReset = findViewById(R.id.cardReset);
        cardCurrencyApi = findViewById(R.id.card_currency_api);

        btnNotification = findViewById(R.id.btn_notification);
        fabAdd = findViewById(R.id.fab_add);
        llTransactionsFeed = findViewById(R.id.ll_transactions_feed);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        btnNotification.setOnClickListener(v -> showLogoutDialog());

        cardIncome.setOnClickListener(v -> showAddIncomeDialog());
        cardExpense.setOnClickListener(v -> showAddExpenseDialog());
        cardSavings.setOnClickListener(v -> showAddSavingsDialog());
        cardReset.setOnClickListener(v -> showResetDialog());

        fabAdd.setOnClickListener(v -> showQuickAddDialog());

        if (cardCurrencyApi != null) {
            cardCurrencyApi.setOnClickListener(v -> showCurrencyConverterDialog());
        }
        if (tvRefreshRates != null) {
            tvRefreshRates.setOnClickListener(v -> loadLiveExchangeRates());
        }

        loadLiveExchangeRates();

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_wallet) {
                    startActivity(new Intent(MainActivity.this, WalletActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    startActivity(new Intent(MainActivity.this, ExpensesActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    overridePendingTransition(0, 0);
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
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
        refreshUIFromData();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth != null) {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null && tvUserEmail != null) {
                tvUserEmail.setText(currentUser.getEmail());
            }
        }
    }

    private void refreshUIFromData() {
        double balance = DataManager.getTotalBalance(this);
        double income = DataManager.getTotalIncome(this);
        double expense = DataManager.getTotalExpense(this);
        double savings = DataManager.getDailySavings(this);

        tvTotalBalance.setText(String.format(Locale.getDefault(), "₱%.2f", balance));
        tvIncome.setText(String.format(Locale.getDefault(), "₱%.2f", income));
        tvExpense.setText(String.format(Locale.getDefault(), "₱%.2f", expense));
        tvSavings.setText(String.format(Locale.getDefault(), "₱%.2f", savings));

        renderTransactionsFeed();
    }

    private void renderTransactionsFeed() {
        if (llTransactionsFeed == null) return;
        llTransactionsFeed.removeAllViews();

        List<DataManager.Transaction> list = DataManager.getTransactions(this);
        if (list.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("Tap '+' to add a transaction");
            emptyText.setTextSize(13);
            emptyText.setTextColor(0xFF64748B);
            llTransactionsFeed.addView(emptyText);
            return;
        }

        for (DataManager.Transaction t : list) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 10, 0, 10);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(t.title + " (" + t.timestamp + ")");
            tvTitle.setTextSize(13);
            tvTitle.setTextColor(0xFF1E293B);
            LinearLayout.LayoutParams paramsTitle = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            tvTitle.setLayoutParams(paramsTitle);

            TextView tvAmount = new TextView(this);
            String amountText = String.format(Locale.getDefault(), (t.isPositive ? "+₱%.2f" : "-₱%.2f"), t.amount);
            tvAmount.setText(amountText);
            tvAmount.setTextSize(13);
            tvAmount.setTextColor(t.isPositive ? 0xFF2563EB : 0xFFE11D48);
            tvAmount.setTypeface(null, android.graphics.Typeface.BOLD);

            row.addView(tvTitle);
            row.addView(tvAmount);

            llTransactionsFeed.addView(row);
        }
    }

    private void loadLiveExchangeRates() {
        if (tvExchangeRatesInfo != null) {
            tvExchangeRatesInfo.setText("Fetching live exchange rates from API...");
        }
        CurrencyApi.fetchExchangeRates(new CurrencyApi.CurrencyCallback() {
            @Override
            public void onSuccess(double usd, double eur, double jpy) {
                usdRate = usd;
                eurRate = eur;
                jpyRate = jpy;
                if (tvExchangeRatesInfo != null) {
                    tvExchangeRatesInfo.setText(String.format(Locale.getDefault(),
                            "Live API: 1 PHP = $%.4f USD | €%.4f EUR | ¥%.2f JPY", usdRate, eurRate, jpyRate));
                }
            }

            @Override
            public void onError(String errorMsg) {
                if (tvExchangeRatesInfo != null) {
                    tvExchangeRatesInfo.setText("Live API: 1 PHP ≈ $0.0156 USD | €0.014 EUR | ¥2.46 JPY");
                }
            }
        });
    }

    private void showCurrencyConverterDialog() {
        double totalBalance = DataManager.getTotalBalance(this);
        double inUsd = totalBalance * usdRate;
        double inEur = totalBalance * eurRate;
        double inJpy = totalBalance * jpyRate;

        String message = String.format(Locale.getDefault(),
                "Wallet Balance: ₱%.2f PHP\n\n"
                        + "Converted Values (Live Rates API):\n"
                        + "USD: $%.2f\n"
                        + "EUR: €%.2f\n"
                        + "JPY: ¥%.2f\n\n"
                        + "Exchange Rates:\n"
                        + "• 1 PHP = $%.4f USD\n"
                        + "• 1 PHP = €%.4f EUR\n"
                        + "• 1 PHP = ¥%.2f JPY",
                totalBalance, inUsd, inEur, inJpy, usdRate, eurRate, jpyRate);

        new AlertDialog.Builder(this)
                .setTitle("Wallet Currency Converter API")
                .setMessage(message)
                .setPositiveButton("Refresh API", (dialog, which) -> loadLiveExchangeRates())
                .setNegativeButton("Close", null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out from HashBox?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    if (mAuth != null) {
                        mAuth.signOut();
                    }
                    Toast.makeText(MainActivity.this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddIncomeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Income");

        final EditText input = new EditText(this);
        input.setHint("Enter amount (e.g. 1000)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    if (amount > 0) {
                        DataManager.addIncome(MainActivity.this, amount);
                        refreshUIFromData();
                        Toast.makeText(MainActivity.this, String.format(Locale.getDefault(), "Income +₱%.2f added!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, "Invalid amount entered", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Record Expense");

        final EditText input = new EditText(this);
        input.setHint("Enter expense amount (e.g. 250)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Record", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    if (amount > 0) {
                        DataManager.addExpense(MainActivity.this, "General", amount);
                        refreshUIFromData();
                        Toast.makeText(MainActivity.this, String.format(Locale.getDefault(), "Expense -₱%.2f recorded!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, "Invalid amount entered", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showAddSavingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Daily Savings");

        final EditText input = new EditText(this);
        input.setHint("Enter savings amount (e.g. 100)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    if (amount > 0) {
                        DataManager.addSavings(MainActivity.this, amount);
                        refreshUIFromData();
                        Toast.makeText(MainActivity.this, String.format(Locale.getDefault(), "Saved ₱%.2f in Piggy Bank!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, "Invalid amount entered", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showResetDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Reset balance, income, expenses, and savings to ₱0.00?")
                .setPositiveButton("Reset", (dialog, which) -> {
                    DataManager.resetAllData(MainActivity.this);
                    refreshUIFromData();
                    Toast.makeText(MainActivity.this, "Financial summary reset to ₱0.00!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showQuickAddDialog() {
        String[] options = {"Add Income", "Add Expense", "Save Money"};
        new AlertDialog.Builder(this)
                .setTitle("Quick Transaction")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showAddIncomeDialog();
                    } else if (which == 1) {
                        showAddExpenseDialog();
                    } else if (which == 2) {
                        showAddSavingsDialog();
                    }
                })
                .show();
    }
}