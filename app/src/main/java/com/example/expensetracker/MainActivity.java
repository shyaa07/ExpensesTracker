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

/*
 * MainActivity (J.I.Shamalee: Transactions feature)
 * Shows the list of transactions in a RecyclerView.
 *  - Edit opens AddEditTransactionActivity with the transaction's ID.
 *  - Delete asks for confirmation, then removes the row from the Room database.
 *  - The + button opens the same form in Add mode.
 *  - If Home passes a filter ("income" or "expense"), only that type is listed.
 *  Sources for each part are marked next to the code below.
 */
public class MainActivity extends AppCompatActivity {

    // Source: View binding, HCI Worksheet 10 and https://developer.android.com/topic/libraries/view-binding
    // Direct access to the views in activity_main.xml
    private ActivityMainBinding binding;

    // The shared Room database
    private AppDatabase db;

    // Source: RecyclerView adapter, HCI Worksheet 8 (see TransactionAdapter.java)
    // Connects the list of transactions to the RecyclerView rows
    private TransactionAdapter adapter;

    private String filterType = null;   // null = show every transaction

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Source: Edge-to-edge display, https://developer.android.com/develop/ui/views/layout/edge-to-edge
        // Draw behind the system bars, then show the layout
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Padding so content does not hide behind the status bar or navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        db = AppDatabase.getInstance(this);

        // Source: Filter by type (EXTRA_FILTER, title change, Back button): <J.I. SHAMALEE>
        // Did Home ask for only income or only expense? (null means show everything)
        filterType = getIntent().getStringExtra(Constants.EXTRA_FILTER);
        // Change the screen title to match the filter
        if ("income".equals(filterType)) {
            binding.tvListTitle.setText(R.string.title_income_transactions);
        } else if ("expense".equals(filterType)) {
            binding.tvListTitle.setText(R.string.title_expense_transactions);
        }
        // Back button closes this screen and returns to Home
        binding.btnBack.setOnClickListener(v -> finish());

        // Source: Adapter with a listener interface, HCI Worksheet 8
        // The adapter reports Edit and Delete taps back to this activity through a listener
        adapter = new TransactionAdapter(new TransactionAdapter.OnItemActionListener() {
            @Override
            public void onEdit(Transaction t) {
                // Source: Explicit intent with putExtra, HCI Worksheet 7
                // Open the form and pass the transaction's ID
                Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
                intent.putExtra(Constants.TRANSACTION_ID, t.id);
                startActivity(intent);
            }
            @Override
            public void onDelete(Transaction t) {
                confirmDelete(t);   // ask first, never delete straight away
            }
        });
        // Source: LinearLayoutManager, HCI Worksheet 8
        // Lays the rows out in a vertical list
        binding.rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvTransactions.setAdapter(adapter);

        // Source: Explicit intent, HCI Worksheet 7
        // The + button opens the form with no ID, so it starts in Add mode
        binding.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditTransactionActivity.class)));
    }

    // Runs every time the screen comes back into view (for example after saving in the form),
    // so the list always shows the latest data
    @Override
    protected void onResume() {
        super.onResume();
        loadTransactions();
    }

    // Reads the transactions from the database and shows them in the list
    private void loadTransactions() {
        // Source: Background thread, https://developer.android.com/guide/background/threading
        // Database work runs on a background thread so the screen does not freeze
        AppDatabase.databaseExecutor.execute(() -> {
            // Source: Dummy data on first run: Claude (AI tool)
            // Dummy data on first run so the list is not empty
            if (db.transactionDao().getAll().isEmpty()) {
                insertDummy("Food", "Lunch at the canteen", 650, "expense", "2026-11-05");
                insertDummy("Transport", "Bus fare", 120, "expense", "2026-11-05");
                insertDummy("Salary", "Part-time job", 25000, "income", "2026-11-01");
                insertDummy("Shopping", "Notebook and pens", 1450, "expense", "2026-11-03");
                insertDummy("Bills", "Mobile reload", 500, "expense", "2026-11-02");
            }
            List<Transaction> list = queryList();
            // Only the main thread may change the screen, so switch back to it here
            runOnUiThread(() -> {
                adapter.setData(list);   // hand the new data to the RecyclerView
                // Show the "no transactions" message only when the list is empty
                binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }
    // Source: queryList and filter logic: <J.I.Shamalee>
    // Returns all transactions, or only one type when a filter was passed in
    private List<Transaction> queryList() {
        if (filterType == null) {
            return db.transactionDao().getAll();
        }
        return db.transactionDao().getByType(filterType);
    }

    // Saves one sample transaction (used only for the first-run dummy data)
    private void insertDummy(String category, String note, double amount, String type, String date) {
        Transaction t = new Transaction();
        t.category = category;
        t.note = note;
        t.amount = amount;
        t.type = type;
        t.date = date;
        db.transactionDao().insert(t);
    }

    // Source: AlertDialog, HCI Worksheet 7 and https://developer.android.com/develop/ui/views/components/dialogs
    // Shows a confirmation dialog; the transaction is deleted only if the user taps Delete
    private void confirmDelete(Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        AppDatabase.databaseExecutor.execute(() -> {
                            db.transactionDao().delete(t);       // remove the row
                            List<Transaction> list = queryList(); // reload what is left
                            runOnUiThread(() -> {
                                adapter.setData(list);
                                binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                                // Source: Snackbar, https://developer.android.com/reference/com/google/android/material/snackbar/Snackbar
                                // Feedback message so the user knows it worked
                                Snackbar.make(binding.getRoot(), R.string.deleted,
                                        Snackbar.LENGTH_SHORT).show();
                            });
                        }))
                .setNegativeButton(android.R.string.cancel, null)   // Cancel: do nothing
                .show();
    }
}