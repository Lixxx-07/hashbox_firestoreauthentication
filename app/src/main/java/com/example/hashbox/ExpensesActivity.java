package com.example.hashbox;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;

public class ExpensesActivity extends AppCompatActivity {

    private TextView tvTotalExpensesHeader, tvAnalyticsIncome, tvAnalyticsExpenses, tvAnalyticsSavings;
    private TextView tvFoodAmount, tvShoppingAmount, tvBillsAmount, tvTransportAmount;
    private CardView cardAnalyticsIncome, cardAnalyticsExpenses, cardAnalyticsSavings;
    private CardView cardFood, cardShopping, cardBills, cardTransport;
    private LinearLayout llAnalyticsTransactionsFeed;
    private AppCompatButton btnClearExpenses;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        tvTotalExpensesHeader = findViewById(R.id.tv_total_expenses_header);
        tvAnalyticsIncome = findViewById(R.id.tv_analytics_income);
        tvAnalyticsExpenses = findViewById(R.id.tv_analytics_expenses);
        tvAnalyticsSavings = findViewById(R.id.tv_analytics_savings);

        tvFoodAmount = findViewById(R.id.tv_food_amount);
        tvShoppingAmount = findViewById(R.id.tv_shopping_amount);
        tvBillsAmount = findViewById(R.id.tv_bills_amount);
        tvTransportAmount = findViewById(R.id.tv_transport_amount);

        cardAnalyticsIncome = findViewById(R.id.card_analytics_income);
        cardAnalyticsExpenses = findViewById(R.id.card_analytics_expenses);
        cardAnalyticsSavings = findViewById(R.id.card_analytics_savings);

        cardFood = findViewById(R.id.card_food);
        cardShopping = findViewById(R.id.card_shopping);
        cardBills = findViewById(R.id.card_bills);
        cardTransport = findViewById(R.id.card_transport);

        llAnalyticsTransactionsFeed = findViewById(R.id.ll_analytics_transactions_feed);
        btnClearExpenses = findViewById(R.id.btn_clear_expenses);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        cardAnalyticsIncome.setOnClickListener(v -> showAddIncomeDialog());
        cardAnalyticsExpenses.setOnClickListener(v -> showAddExpenseDialog());
        cardAnalyticsSavings.setOnClickListener(v -> showAddSavingsDialog());

        cardFood.setOnClickListener(v -> showAddCategoryExpenseDialog("Food & Dining"));
        cardShopping.setOnClickListener(v -> showAddCategoryExpenseDialog("Shopping & Retail"));
        cardBills.setOnClickListener(v -> showAddCategoryExpenseDialog("Bills & Utilities"));
        cardTransport.setOnClickListener(v -> showAddCategoryExpenseDialog("Transportation"));

        btnClearExpenses.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Reset Analytics")
                    .setMessage("Reset all analytics figures and clear transaction history?")
                    .setPositiveButton("Reset", (dialog, which) -> {
                        DataManager.resetAllData(ExpensesActivity.this);
                        updateDisplay();
                        Toast.makeText(ExpensesActivity.this, "Analytics & transaction history reset!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_stats);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(ExpensesActivity.this, MainActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_wallet) {
                    startActivity(new Intent(ExpensesActivity.this, WalletActivity.class));
                    overridePendingTransition(0, 0);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(ExpensesActivity.this, ProfileActivity.class));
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
            bottomNavigationView.setSelectedItemId(R.id.nav_stats);
        }
        updateDisplay();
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
                        DataManager.addIncome(ExpensesActivity.this, amount);
                        updateDisplay();
                        Toast.makeText(ExpensesActivity.this, String.format(Locale.getDefault(), "Income +₱%.2f added!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(ExpensesActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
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
                        DataManager.addExpense(ExpensesActivity.this, "General", amount);
                        updateDisplay();
                        Toast.makeText(ExpensesActivity.this, String.format(Locale.getDefault(), "Expense -₱%.2f recorded!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(ExpensesActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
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
                        DataManager.addSavings(ExpensesActivity.this, amount);
                        updateDisplay();
                        Toast.makeText(ExpensesActivity.this, String.format(Locale.getDefault(), "Saved ₱%.2f in Piggy Bank!", amount), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(ExpensesActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showAddCategoryExpenseDialog(String categoryName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Log " + categoryName + " Expense");

        final EditText input = new EditText(this);
        input.setHint("Enter amount (e.g. 150)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Log Expense", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double amount = Double.parseDouble(val);
                    if (amount > 0) {
                        DataManager.addExpense(ExpensesActivity.this, categoryName, amount);
                        updateDisplay();
                        Toast.makeText(ExpensesActivity.this, String.format(Locale.getDefault(), "Logged ₱%.2f under %s", amount, categoryName), Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(ExpensesActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateDisplay() {
        double income = DataManager.getTotalIncome(this);
        double totalExpense = DataManager.getTotalExpense(this);
        double savings = DataManager.getDailySavings(this);

        double food = DataManager.getFoodExpense(this);
        double shopping = DataManager.getShoppingExpense(this);
        double bills = DataManager.getBillsExpense(this);
        double transport = DataManager.getTransportExpense(this);

        tvTotalExpensesHeader.setText(String.format(Locale.getDefault(), "₱%.2f", totalExpense));
        tvAnalyticsIncome.setText(String.format(Locale.getDefault(), "₱%.2f", income));
        tvAnalyticsExpenses.setText(String.format(Locale.getDefault(), "₱%.2f", totalExpense));
        tvAnalyticsSavings.setText(String.format(Locale.getDefault(), "₱%.2f", savings));

        tvFoodAmount.setText(String.format(Locale.getDefault(), "₱%.2f", food));
        tvShoppingAmount.setText(String.format(Locale.getDefault(), "₱%.2f", shopping));
        tvBillsAmount.setText(String.format(Locale.getDefault(), "₱%.2f", bills));
        tvTransportAmount.setText(String.format(Locale.getDefault(), "₱%.2f", transport));

        renderTransactionsFeed();
    }

    private void renderTransactionsFeed() {
        if (llAnalyticsTransactionsFeed == null) return;
        llAnalyticsTransactionsFeed.removeAllViews();

        List<DataManager.Transaction> list = DataManager.getTransactions(this);
        if (list.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No transactions logged yet");
            emptyText.setTextSize(13);
            emptyText.setTextColor(0xFF64748B);
            llAnalyticsTransactionsFeed.addView(emptyText);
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

            llAnalyticsTransactionsFeed.addView(row);
        }
    }
}