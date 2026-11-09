package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.expensetracker.databinding.ActivityHomeBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.widget.TextView;
import com.example.expensetracker.model.CategoryTotal;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private AppDatabase db;
    private String startDate;   // totals count from this date (yyyy-MM-dd)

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
        startDate = dateDaysAgo(0);

        // Today / This Week / This Month tabs
        binding.btnToday.setSelected(true);
        binding.btnToday.setOnClickListener(v -> selectPeriod(binding.btnToday, 0));
        binding.btnWeek.setOnClickListener(v -> selectPeriod(binding.btnWeek, 6));
        binding.btnMonth.setOnClickListener(v -> selectPeriod(binding.btnMonth, 29));

        // Opens the full transactions list (add, edit, delete)
        binding.btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        // Quick actions open the Add screen with the type preselected (explicit intent + extra)
        binding.btnQuickIncome.setOnClickListener(v -> openAdd("income"));
        binding.btnQuickExpense.setOnClickListener(v -> openAdd("expense"));

        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTransactionActivity.class)));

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
        loadData();
    }

    private void loadData() {
        AppDatabase.databaseExecutor.execute(() -> {
            double income = db.transactionDao().getTotalByTypeSince("income", startDate);
            double expense = db.transactionDao().getTotalByTypeSince("expense", startDate);
            double balance = income - expense;

            // Share of income spent (100 if there is spending but no income)
            int percent = income > 0
                    ? (int) Math.min(100, Math.round(expense / income * 100))
                    : (expense > 0 ? 100 : 0);

            String top = db.transactionDao().getTopExpenseCategory(startDate);
            double topAmount = top == null ? 0 : db.transactionDao().getCategoryTotalSince(top, startDate);
            List<CategoryTotal> cats = db.transactionDao().getTopCategories(startDate);

            runOnUiThread(() -> {
                showCategory(binding.tvCat1, binding.barCat1, cats, 0);
                showCategory(binding.tvCat2, binding.barCat2, cats, 1);
                showCategory(binding.tvCat3, binding.barCat3, cats, 2);
                binding.tvIncome.setText(getString(R.string.amount_format, income));
                binding.tvExpense.setText(getString(R.string.amount_format, expense));
                binding.tvBalance.setText(getString(R.string.amount_format, balance));

                binding.progressSpent.setProgressCompat(percent, true);
                binding.tvSpentPercent.setText(getString(R.string.spent_percent, percent));
                binding.tvTopCategory.setText(top == null
                        ? getString(R.string.no_spending)
                        : getString(R.string.top_category_value, top, topAmount));
            });
        });
    }

    // Highlights the tapped tab and reloads the totals for that period
    private void selectPeriod(View selected, int daysBack) {
        binding.btnToday.setSelected(false);
        binding.btnWeek.setSelected(false);
        binding.btnMonth.setSelected(false);
        selected.setSelected(true);
        startDate = dateDaysAgo(daysBack);
        loadData();
    }

    private void openAdd(String type) {
        Intent intent = new Intent(this, AddEditTransactionActivity.class);
        intent.putExtra(Constants.EXTRA_TYPE, type);
        startActivity(intent);
    }

// Fills one category row; hides it when there is no data for that position.
// The bar shows this category's share of the biggest category (so the top one is full).
    private void showCategory(TextView label, LinearProgressIndicator bar,
                              List<CategoryTotal> cats, int index) {
        if (cats == null || index >= cats.size()) {
            label.setVisibility(View.GONE);
            bar.setVisibility(View.GONE);
            return;
        }
        CategoryTotal c = cats.get(index);
        double max = cats.get(0).total;
        int percent = max > 0 ? (int) Math.round(c.total / max * 100) : 0;
        label.setVisibility(View.VISIBLE);
        bar.setVisibility(View.VISIBLE);
        label.setText(getString(R.string.cat_row_format, c.category, c.total));
        bar.setProgressCompat(percent, true);
    }

    // Returns yyyy-MM-dd for "daysAgo" days before today
    private String dateDaysAgo(int daysAgo) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }
}