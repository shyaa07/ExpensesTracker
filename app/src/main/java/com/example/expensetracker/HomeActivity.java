package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.expensetracker.databinding.ActivityHomeBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Source: Claude (AI tool), Home screen layout and summary logic
// Adapted by: <your name>. Changes: <what you changed>
public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        // Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
// Shows today's date under the greeting, e.g. "Tuesday, 10 Nov"
        binding.tvToday.setText(new SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(new Date()));

        // Opens the full transactions list (add, edit, delete)
        binding.btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        // Tapping a count tile opens the list filtered to that type (explicit intent + extra)
        binding.cardIncomeCount.setOnClickListener(v -> openList("income"));
        binding.cardExpenseCount.setOnClickListener(v -> openList("expense"));

        // Quick actions open the Add screen with the type preselected (explicit intent + extra)
        binding.btnQuickIncome.setOnClickListener(v -> openAdd("income"));
        binding.btnQuickExpense.setOnClickListener(v -> openAdd("expense"));

        // TODO Member 2: replace the Toast with an Intent to your Categories/Budget activity
        binding.btnCategories.setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());

        // TODO Member 3: replace the Toast with an Intent to your Currency Converter activity
        binding.btnConverter.setOnClickListener(v ->
                Toast.makeText(this, R.string.coming_soon, Toast.LENGTH_SHORT).show());


    }

    private void openList(String type) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(Constants.EXTRA_FILTER, type);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    // All database reads run on a background thread, then the screen is updated on the UI thread
    private void loadData() {
        AppDatabase.databaseExecutor.execute(() -> {
            double income = db.transactionDao().getTotalByType("income");
            double expense = db.transactionDao().getTotalByType("expense");
            double balance = income - expense;

            int incomeCount = db.transactionDao().getCountByType("income");
            int expenseCount = db.transactionDao().getCountByType("expense");

            int cash = db.transactionDao().getCountByMethod(Constants.PAY_CASH);
            int card = db.transactionDao().getCountByMethod(Constants.PAY_CARD);
            int bank = db.transactionDao().getCountByMethod(Constants.PAY_BANK);

            runOnUiThread(() -> {
                binding.tvIncome.setText(getString(R.string.amount_format, income));
                binding.tvExpense.setText(getString(R.string.amount_format, expense));
                binding.tvBalance.setText(getString(R.string.amount_format, balance));

                binding.tvIncomeCount.setText(String.valueOf(incomeCount));
                binding.tvExpenseCount.setText(String.valueOf(expenseCount));

                binding.tvCashCount.setText(String.valueOf(cash));
                binding.tvCardCount.setText(String.valueOf(card));
                binding.tvBankCount.setText(String.valueOf(bank));
            });
        });
    }

    private void openAdd(String type) {
        Intent intent = new Intent(this, AddEditTransactionActivity.class);
        intent.putExtra(Constants.EXTRA_TYPE, type);
        startActivity(intent);
    }
}