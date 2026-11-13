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

/*
 * ConverterActivity (V.Adhsyaa: Currency Converter feature)
 * Downloads today's exchange rates from an online API, lets the user pick two currencies,
 * type an amount, and shows the converted amount and the rate used.
 *Sources for each part are marked next to the code below.
 */
public class ConverterActivity extends AppCompatActivity {

    // Source: Free exchange-rate API (no key needed), https://www.exchangerate-api.com/docs/free
    // Returns a JSON object whose "rates" field holds every currency's value relative to 1 USD
    private static final String API_URL = "https://open.er-api.com/v6/latest/USD";

    // View binding object for activity_converter.xml
    private ActivityConverterBinding binding;

    // Source: Volley request queue, HCI Worksheet 9 and https://google.github.io/volley/
    private RequestQueue queue;
    private JSONObject rates;   // null until the API answers

    // Fixed list of currencies shown in the two dropdowns
    private final String[] currencies = {"LKR", "USD", "EUR", "GBP", "INR", "AUD",
            "CAD", "SGD", "JPY", "AED", "CNY", "MYR"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConverterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Padding so content does not hide behind the status bar or navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Creates the queue that sends the web requests
        queue = Volley.newRequestQueue(this);

        // Source: Dropdown menu, https://m3.material.io/components/menus/overview (exposed dropdown)
        // Currency dropdowns (default USD to LKR)
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, currencies);
        binding.actFrom.setAdapter(adapter);
        binding.actTo.setAdapter(adapter);
        // false = set the text without opening the filter, so the full list still shows
        binding.actFrom.setText("USD", false);
        binding.actTo.setText("LKR", false);

        // Back closes the screen; Swap exchanges the two currencies; Convert does the calculation
        binding.btnConvBack.setOnClickListener(v -> finish());
        binding.btnSwap.setOnClickListener(v -> swapCurrencies());
        binding.btnConvert.setOnClickListener(v -> convert());

        // Download the rates as soon as the screen opens
        fetchRates();
    }

    // Source: Volley JsonObjectRequest, HCI Worksheet 9 and https://google.github.io/volley/
    // Volley GET request. Volley already runs it off the main thread
    // and delivers the answer back on the main thread.
    private void fetchRates() {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, API_URL, null,
                response -> {
                    // Success: keep only the "rates" part of the answer
                    rates = response.optJSONObject("rates");
                },
                error -> {
                    // Failure (for example no internet): clear the rates and tell the user
                    rates = null;
                    // Source: Snackbar, https://developer.android.com/reference/com/google/android/material/snackbar/Snackbar
                    Snackbar.make(binding.getRoot(), R.string.conv_error_network,
                            Snackbar.LENGTH_LONG).show();
                });
        queue.add(request);   // sends the request
    }

    // Swaps the "from" and "to" currencies
    private void swapCurrencies() {
        String from = binding.actFrom.getText().toString();
        binding.actFrom.setText(binding.actTo.getText().toString(), false);
        binding.actTo.setText(from, false);
    }

    // Checks the input, then converts the amount using the downloaded rates
    private void convert() {
        // Validation: amount must be a number greater than 0
        double amount;
        try {
            amount = Double.parseDouble(binding.etConvAmount.getText().toString().trim());
        } catch (NumberFormatException e) {
            amount = 0;   // empty or invalid text counts as 0, so validation fails below
        }
        if (amount <= 0) {
            // Error message shown on the field itself; nothing is converted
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
        // Source: JSONObject.optDouble, https://developer.android.com/reference/org/json/JSONObject
        // optDouble returns 0 when the currency is missing, instead of crashing
        double rateFrom = rates.optDouble(from, 0);
        double rateTo = rates.optDouble(to, 0);
        if (rateFrom == 0 || rateTo == 0) {
            Snackbar.make(binding.getRoot(), R.string.conv_error_currency,
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        // All rates are relative to USD: result = amount / rateFrom * rateTo
        // (convert the amount to USD first, then from USD into the target currency)
        double result = amount / rateFrom * rateTo;
        // The format strings in strings.xml hold the wording, so no text is joined in the code
        binding.tvConvResult.setText(getString(R.string.conv_result_format,
                amount, from, result, to));
        binding.tvConvRate.setText(getString(R.string.conv_rate_format,
                from, rateTo / rateFrom, to));
        binding.cardConvResult.setVisibility(android.view.View.VISIBLE);

        // TODO next step: save this conversion to conversion_history
    }
}