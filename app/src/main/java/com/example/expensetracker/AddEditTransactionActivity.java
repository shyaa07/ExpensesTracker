package com.example.expensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.expensetracker.databinding.ActivityAddEditTransactionBinding;
import com.example.expensetracker.model.Transaction;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

// Pattern based on: HCI Worksheet 7 (explicit intents with extras)
public class AddEditTransactionActivity extends AppCompatActivity {

    private ActivityAddEditTransactionBinding binding;
    private AppDatabase db;
    private Transaction editing = null; // null = Add mode
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    // Temporary list; Member 2's categories can replace this later
    private final String[] categories = {"Food", "Transport", "Bills", "Shopping", "Health", "Salary", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = AppDatabase.getInstance(this);

        binding.spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        // Default date = today
        binding.etDate.setText(dateFormat.format(calendar.getTime()));
        binding.etDate.setOnClickListener(v -> showDatePicker());

        binding.btnSave.setOnClickListener(v -> saveTransaction());
        binding.btnCancel.setOnClickListener(v -> finish());

        // Edit mode: an ID was passed in by MainActivity
        int id = getIntent().getIntExtra(Constants.TRANSACTION_ID, -1);
        if (id != -1) {
            binding.tvFormTitle.setText(R.string.edit_title);
            AppDatabase.databaseExecutor.execute(() -> {
                Transaction t = db.transactionDao().getById(id);
                runOnUiThread(() -> {
                    if (t != null) {
                        editing = t;
                        fillForm(t);
                    }
                });
            });
        }
    }

    private void fillForm(Transaction t) {
        binding.etAmount.setText(String.valueOf(t.amount));
        binding.etDate.setText(t.date);
        binding.etNote.setText(t.note);
        if ("income".equals(t.type)) {
            binding.rbIncome.setChecked(true);
        } else {
            binding.rbExpense.setChecked(true);
        }
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(t.category)) {
                binding.spCategory.setSelection(i);
            }
        }
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            calendar.set(year, month, day);
            binding.etDate.setText(dateFormat.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTransaction() {
        // Validation: amount must be a number greater than 0
        double amount;
        try {
            amount = Double.parseDouble(binding.etAmount.getText().toString().trim());
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            binding.tilAmount.setError(getString(R.string.error_amount));
            return;
        }
        binding.tilAmount.setError(null);

        final boolean isEdit = editing != null;
        final Transaction t = isEdit ? editing : new Transaction();
        t.amount = amount;
        t.type = binding.rbIncome.isChecked() ? "income" : "expense";
        t.category = binding.spCategory.getSelectedItem().toString();
        t.date = binding.etDate.getText().toString();
        t.note = binding.etNote.getText().toString().trim();

        AppDatabase.databaseExecutor.execute(() -> {
            if (isEdit) {
                db.transactionDao().update(t);
            } else {
                db.transactionDao().insert(t);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, isEdit ? R.string.updated : R.string.saved,
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}