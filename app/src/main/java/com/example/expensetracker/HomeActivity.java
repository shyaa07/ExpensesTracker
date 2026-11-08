package com.example.expensetracker;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensetracker.adapter.TransactionAdapter;
import com.example.expensetracker.databinding.ActivityHomeBinding;
import com.example.expensetracker.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.snackbar.Snackbar;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private AppDatabase db;
    private TransactionAdapter adapter;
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

        // Recent transactions list
        adapter = new TransactionAdapter(new TransactionAdapter.OnItemActionListener() {
            @Override
            public void onEdit(Transaction t) {
                Intent intent = new Intent(HomeActivity.this, AddEditTransactionActivity.class);
                intent.putExtra(Constants.TRANSACTION_ID, t.id);
                startActivity(intent);
            }

            @Override
            public void onDelete(Transaction t) {
                confirmDelete(t);
            }
        });
        binding.rvRecent.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecent.setAdapter(adapter);

        // Today / This Week / This Month tabs
        binding.togglePeriod.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnToday)      startDate = dateDaysAgo(0);
            else if (checkedId == R.id.btnWeek)  startDate = dateDaysAgo(6);
            else                                 startDate = dateDaysAgo(29);
            loadData();
        });

        binding.btnSeeAll.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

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
            List<Transaction> recent = db.transactionDao().getRecent();

            runOnUiThread(() -> {
                binding.tvIncome.setText(getString(R.string.amount_format, income));
                binding.tvExpense.setText(getString(R.string.amount_format, expense));
                binding.tvBalance.setText(getString(R.string.amount_format, balance));

                adapter.setData(recent == null ? new ArrayList<>() : recent);
                boolean empty = recent == null || recent.isEmpty();
                binding.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                binding.rvRecent.setVisibility(empty ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppDatabase.databaseExecutor.execute(() -> {
                            db.transactionDao().delete(t);
                            runOnUiThread(() -> {
                                loadData();
                                Snackbar.make(binding.getRoot(), R.string.deleted,
                                        Snackbar.LENGTH_SHORT).show();
                            });
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    // Returns yyyy-MM-dd for "daysAgo" days before today
    private String dateDaysAgo(int daysAgo) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }
}