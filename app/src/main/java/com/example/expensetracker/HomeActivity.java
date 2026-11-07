package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.expensetracker.databinding.ActivityHomeBinding;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        binding.btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        // TODO Member 2: replace the Toast with an Intent to your Categories/Budget activity
        binding.btnCategories.setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());

        // TODO Member 3: replace the Toast with an Intent to your Currency Converter activity
        binding.btnConverter.setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTotals();
    }

    private void loadTotals() {
        AppDatabase.databaseExecutor.execute(() -> {
            double income = db.transactionDao().getTotalByType("income");
            double expense = db.transactionDao().getTotalByType("expense");
            double balance = income - expense;
            runOnUiThread(() -> {
                binding.tvIncome.setText(String.format(Locale.US, "Rs. %.2f", income));
                binding.tvExpense.setText(String.format(Locale.US, "Rs. %.2f", expense));
                binding.tvBalance.setText(String.format(Locale.US, "Rs. %.2f", balance));
            });
        });
    }
}