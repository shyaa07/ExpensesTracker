package com.example.expensetracker;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.expensetracker.databinding.ActivityConverterBinding;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONObject;

// Pattern based on: HCI Worksheet (Volley request) and https://google.github.io/volley/
// Source: Claude (AI tool), API: https://open.er-api.com/v6/latest/USD (free, no key)
// Adapted by: <your name>. Changes: <what you changed>
public class ConverterActivity extends AppCompatActivity {

    private static final String API_URL = "https://open.er-api.com/v6/latest/USD";

    private ActivityConverterBinding binding;
    private RequestQueue queue;
    private JSONObject rates;   // null until the API answers

    private final String[] currencies = {"LKR", "USD", "EUR", "GBP", "INR", "AUD",
            "CAD", "SGD", "JPY", "AED", "CNY", "MYR"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConverterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        queue = Volley.newRequestQueue(this);

        // Currency dropdowns (default USD to LKR)
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, currencies);
        binding.actFrom.setAdapter(adapter);
        binding.actTo.setAdapter(adapter);
        binding.actFrom.setText("USD", false);
        binding.actTo.setText("LKR", false);

        binding.btnConvBack.setOnClickListener(v -> finish());
        binding.btnSwap.setOnClickListener(v -> swapCurrencies());
        binding.btnConvert.setOnClickListener(v -> convert());

        fetchRates();
    }

    // Volley GET request. Volley already runs it off the main thread
    // and delivers the answer back on the main thread.
    private void fetchRates() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    rates = response.optJSONObject("rates");
                },
                error -> {
                    rates = null;
                    Snackbar.make(binding.getRoot(), R.string.conv_error_network,
                            Snackbar.LENGTH_LONG).show();
                });
        queue.add(request);
    }

    private void swapCurrencies() {
        String from = binding.actFrom.getText().toString();
        binding.actFrom.setText(binding.actTo.getText().toString(), false);
        binding.actTo.setText(from, false);
    }

    private void convert() {
        // Validation: amount must be a number greater than 0
        double amount;
        try {
            amount = Double.parseDouble(binding.etConvAmount.getText().toString().trim());
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            binding.tilConvAmount.setError(getString(R.string.error_amount));
            return;
        }
        binding.tilConvAmount.setError(null);

        // No rates yet (first request failed): try again instead of crashing
        if (rates == null) {
            fetchRates();
            return;
        }

        String from = binding.actFrom.getText().toString();
        String to = binding.actTo.getText().toString();
        double rateFrom = rates.optDouble(from, 0);
        double rateTo = rates.optDouble(to, 0);
        if (rateFrom == 0 || rateTo == 0) {
            Snackbar.make(binding.getRoot(), R.string.conv_error_currency,
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        // All rates are relative to USD: result = amount / rateFrom * rateTo
        double result = amount / rateFrom * rateTo;
        binding.tvConvResult.setText(getString(R.string.conv_result_format,
                amount, from, result, to));
        binding.tvConvRate.setText(getString(R.string.conv_rate_format,
                from, rateTo / rateFrom, to));
        binding.cardConvResult.setVisibility(android.view.View.VISIBLE);

        // TODO next step: save this conversion to conversion_history
    }
}