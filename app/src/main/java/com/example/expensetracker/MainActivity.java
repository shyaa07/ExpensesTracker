package com.example.expensetracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.expensetracker.adapter.TransactionAdapter;
import com.example.expensetracker.databinding.ActivityMainBinding;
import com.example.expensetracker.model.Transaction;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;
import android.content.Intent;
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppDatabase db;
    private TransactionAdapter adapter;
    private String filterType = null;   // null = show every transaction

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);
        filterType = getIntent().getStringExtra(Constants.EXTRA_FILTER);
        if ("income".equals(filterType)) {
            binding.tvListTitle.setText(R.string.title_income_transactions);
        } else if ("expense".equals(filterType)) {
            binding.tvListTitle.setText(R.string.title_expense_transactions);
        }
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new TransactionAdapter(new TransactionAdapter.OnItemActionListener() {
            @Override
            public void onEdit(Transaction t) {
                Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
                intent.putExtra(Constants.TRANSACTION_ID, t.id);
                startActivity(intent);
            }
            @Override
            public void onDelete(Transaction t) {
                confirmDelete(t);
            }
        });
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTransactions.setAdapter(adapter);

       binding.fabAdd.setOnClickListener(v ->
            startActivity(new Intent(this, AddEditTransactionActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    private void loadTransactions() {
        AppDatabase.databaseExecutor.execute(() -> {
            // Dummy data on first run so the list is not empty
            if (db.transactionDao().getAll().isEmpty()) {
                insertDummy("Food", "Lunch at the canteen", 650, "expense", "2026-11-05");
                insertDummy("Transport", "Bus fare", 120, "expense", "2026-11-05");
                insertDummy("Salary", "Part-time job", 25000, "income", "2026-11-01");
                insertDummy("Shopping", "Notebook and pens", 1450, "expense", "2026-11-03");
                insertDummy("Bills", "Mobile reload", 500, "expense", "2026-11-02");
            }
            List<Transaction> list = queryList();
            runOnUiThread(() -> {
                adapter.setData(list);
                binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
    // Returns all transactions, or only one type when a filter was passed in
    private List<Transaction> queryList() {
        if (filterType == null) {
            return db.transactionDao().getAll();
        }
        return db.transactionDao().getByType(filterType);
    }

    private void insertDummy(String category, String note, double amount, String type, String date) {
        Transaction t = new Transaction();
        t.category = category;
        t.note = note;
        t.amount = amount;
        t.type = type;
        t.date = date;
        db.transactionDao().insert(t);
    }

    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppDatabase.databaseExecutor.execute(() -> {
                            db.transactionDao().delete(t);
                            List<Transaction> list = queryList();
                            runOnUiThread(() -> {
                                adapter.setData(list);
                                binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                                Snackbar.make(binding.getRoot(), R.string.deleted,
                                        Snackbar.LENGTH_SHORT).show();
                            });
                        }))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}