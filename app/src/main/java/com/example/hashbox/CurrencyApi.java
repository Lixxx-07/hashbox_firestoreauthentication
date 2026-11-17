package com.example.hashbox;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CurrencyApi {

    public interface CurrencyCallback {
        void onSuccess(double usdRate, double eurRate, double jpyRate);
        void onError(String errorMsg);
    }

    private static final String API_URL = "https://open.er-api.com/v6/latest/PHP";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void fetchExchangeRates(CurrencyCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) {
                        response.append(line);
                    }
                    in.close();

                    JSONObject jsonObject = new JSONObject(response.toString());
                    JSONObject rates = jsonObject.getJSONObject("rates");

                    double usd = rates.optDouble("USD", 0.0156);
                    double eur = rates.optDouble("EUR", 0.0140);
                    double jpy = rates.optDouble("JPY", 2.46);

                    mainHandler.post(() -> callback.onSuccess(usd, eur, jpy));
                } else {
                    mainHandler.post(() -> callback.onError("Server response: " + responseCode));
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage() != null ? e.getMessage() : "Error connecting to Exchange Rate API"));
            }
        });
    }
}