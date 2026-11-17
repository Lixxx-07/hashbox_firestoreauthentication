package com.example.hashbox;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DataManager {

    private static final String PREF_NAME = "HashBoxPrefs";

    private static final String KEY_TOTAL_BALANCE = "total_balance";
    private static final String KEY_TOTAL_INCOME = "total_income";
    private static final String KEY_TOTAL_EXPENSE = "total_expense";
    private static final String KEY_DAILY_SAVINGS = "daily_savings";

    private static final String KEY_FOOD_EXPENSE = "food_expense";
    private static final String KEY_SHOPPING_EXPENSE = "shopping_expense";
    private static final String KEY_BILLS_EXPENSE = "bills_expense";
    private static final String KEY_TRANSPORT_EXPENSE = "transport_expense";

    private static final String KEY_TRANSACTIONS = "transactions_json";

    public static class Transaction {
        public String title;
        public double amount;
        public boolean isPositive;
        public String timestamp;

        public Transaction(String title, double amount, boolean isPositive, String timestamp) {
            this.title = title;
            this.amount = amount;
            this.isPositive = isPositive;
            this.timestamp = timestamp;
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static double getTotalBalance(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_TOTAL_BALANCE, Double.doubleToLongBits(0.00)));
    }

    public static void setTotalBalance(Context context, double balance) {
        getPrefs(context).edit().putLong(KEY_TOTAL_BALANCE, Double.doubleToLongBits(balance)).apply();
    }

    public static double getTotalIncome(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_TOTAL_INCOME, Double.doubleToLongBits(0.00)));
    }

    public static double getTotalExpense(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_TOTAL_EXPENSE, Double.doubleToLongBits(0.00)));
    }

    public static double getDailySavings(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_DAILY_SAVINGS, Double.doubleToLongBits(0.00)));
    }

    public static double getFoodExpense(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_FOOD_EXPENSE, Double.doubleToLongBits(0.00)));
    }

    public static double getShoppingExpense(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_SHOPPING_EXPENSE, Double.doubleToLongBits(0.00)));
    }

    public static double getBillsExpense(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_BILLS_EXPENSE, Double.doubleToLongBits(0.00)));
    }

    public static double getTransportExpense(Context context) {
        return Double.longBitsToDouble(getPrefs(context).getLong(KEY_TRANSPORT_EXPENSE, Double.doubleToLongBits(0.00)));
    }

    // Helper Actions
    public static void addIncome(Context context, double amount) {
        double balance = getTotalBalance(context) + amount;
        double income = getTotalIncome(context) + amount;
        setTotalBalance(context, balance);
        getPrefs(context).edit().putLong(KEY_TOTAL_INCOME, Double.doubleToLongBits(income)).apply();
        addTransaction(context, "Income Added", amount, true);
    }

    public static void addExpense(Context context, String category, double amount) {
        double balance = getTotalBalance(context) - amount;
        double expense = getTotalExpense(context) + amount;
        setTotalBalance(context, balance);
        getPrefs(context).edit().putLong(KEY_TOTAL_EXPENSE, Double.doubleToLongBits(expense)).apply();

        if ("Food & Dining".equalsIgnoreCase(category)) {
            double catVal = getFoodExpense(context) + amount;
            getPrefs(context).edit().putLong(KEY_FOOD_EXPENSE, Double.doubleToLongBits(catVal)).apply();
        } else if ("Shopping & Retail".equalsIgnoreCase(category)) {
            double catVal = getShoppingExpense(context) + amount;
            getPrefs(context).edit().putLong(KEY_SHOPPING_EXPENSE, Double.doubleToLongBits(catVal)).apply();
        } else if ("Bills & Utilities".equalsIgnoreCase(category)) {
            double catVal = getBillsExpense(context) + amount;
            getPrefs(context).edit().putLong(KEY_BILLS_EXPENSE, Double.doubleToLongBits(catVal)).apply();
        } else if ("Transportation".equalsIgnoreCase(category)) {
            double catVal = getTransportExpense(context) + amount;
            getPrefs(context).edit().putLong(KEY_TRANSPORT_EXPENSE, Double.doubleToLongBits(catVal)).apply();
        }

        addTransaction(context, category + " Expense", amount, false);
    }

    public static void addSavings(Context context, double amount) {
        double balance = getTotalBalance(context) - amount;
        double savings = getDailySavings(context) + amount;
        setTotalBalance(context, balance);
        getPrefs(context).edit().putLong(KEY_DAILY_SAVINGS, Double.doubleToLongBits(savings)).apply();
        addTransaction(context, "Daily Savings", amount, false);
    }

    public static void depositWallet(Context context, double amount) {
        double balance = getTotalBalance(context) + amount;
        setTotalBalance(context, balance);
        addTransaction(context, "Wallet Deposit", amount, true);
    }

    public static void transferWallet(Context context, double amount) {
        double balance = getTotalBalance(context) - amount;
        setTotalBalance(context, balance);
        addTransaction(context, "Wallet Transfer Out", amount, false);
    }

    public static void resetExpensesOnly(Context context) {
        getPrefs(context).edit()
                .putLong(KEY_FOOD_EXPENSE, Double.doubleToLongBits(0.00))
                .putLong(KEY_SHOPPING_EXPENSE, Double.doubleToLongBits(0.00))
                .putLong(KEY_BILLS_EXPENSE, Double.doubleToLongBits(0.00))
                .putLong(KEY_TRANSPORT_EXPENSE, Double.doubleToLongBits(0.00))
                .apply();
    }

    public static void resetAllData(Context context) {
        getPrefs(context).edit().clear().apply();
    }

    // Transactions Serialization
    public static List<Transaction> getTransactions(Context context) {
        List<Transaction> list = new ArrayList<>();
        String json = getPrefs(context).getString(KEY_TRANSACTIONS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                list.add(new Transaction(
                        obj.optString("title"),
                        obj.optDouble("amount"),
                        obj.optBoolean("isPositive"),
                        obj.optString("timestamp")
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addTransaction(Context context, String title, double amount, boolean isPositive) {
        List<Transaction> list = getTransactions(context);
        String timestamp = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        list.add(0, new Transaction(title, amount, isPositive, timestamp));

        if (list.size() > 25) {
            list = list.subList(0, 25);
        }

        JSONArray array = new JSONArray();
        for (Transaction t : list) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("title", t.title);
                obj.put("amount", t.amount);
                obj.put("isPositive", t.isPositive);
                obj.put("timestamp", t.timestamp);
                array.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        getPrefs(context).edit().putString(KEY_TRANSACTIONS, array.toString()).apply();
    }
}