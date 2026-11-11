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
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Transaction;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Pattern based on: HCI Worksheet 7 (explicit intents with extras)
// Source: Claude (AI tool), new layout, category dropdown and payment method
// Adapted by: <your name>. Changes: <what you changed>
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
        AppDatabase.databaseExecutor.execute(() -> {
            List<Category> list = db.categoryDao().getAll();
            if (list.isEmpty()) return;   // keep the fixed list if the categories were never opened
            String[] names = new String[list.size()];
            for (int i = 0; i < names.length; i++) names[i] = list.get(i).name;
            runOnUiThread(() -> binding.actCategory.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, names)));
        });

        db = AppDatabase.getInstance(this);

        // Category dropdown (default = first item)
        binding.actCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories));
        binding.actCategory.setText(categories[0], false);

        // Expense / Income pill (default = Expense)
        setType(false);
        // Opened from a quick action on Home: preselect the type that was passed in
        if ("income".equals(getIntent().getStringExtra(Constants.EXTRA_TYPE))) {
            setType(true);
        }
        binding.rbExpense.setOnClickListener(v -> setType(false));
        binding.rbIncome.setOnClickListener(v -> setType(true));

        // Default date = today
        binding.etDate.setText(dateFormat.format(calendar.getTime()));
        binding.etDate.setOnClickListener(v -> showDatePicker());

        binding.btnSave.setOnClickListener(v -> saveTransaction());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnBack.setOnClickListener(v -> finish());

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

    // Highlights the chosen type in the pill
    private void setType(boolean income) {
        binding.rbIncome.setSelected(income);
        binding.rbExpense.setSelected(!income);
        binding.tvPaymentLabel.setText(income ? R.string.label_received : R.string.label_payment);
    }

    private void selectPayment(String method) {
        if (Constants.PAY_CARD.equals(method)) {
            binding.chipGroupPayment.check(R.id.chipCard);
        } else if (Constants.PAY_BANK.equals(method)) {
            binding.chipGroupPayment.check(R.id.chipBank);
        } else {
            binding.chipGroupPayment.check(R.id.chipCash);   // also used for old rows with no method
        }
    }

    private String selectedPayment() {
        int id = binding.chipGroupPayment.getCheckedChipId();
        if (id == R.id.chipCard) return Constants.PAY_CARD;
        if (id == R.id.chipBank) return Constants.PAY_BANK;
        return Constants.PAY_CASH;
    }

    private void fillForm(Transaction t) {
        binding.etAmount.setText(String.valueOf(t.amount));
        binding.etDate.setText(t.date);
        binding.etNote.setText(t.note);
        setType("income".equals(t.type));
        binding.actCategory.setText(t.category, false);
        selectPayment(t.paymentMethod);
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
        t.type = binding.rbIncome.isSelected() ? "income" : "expense";
        t.category = binding.actCategory.getText().toString();
        t.paymentMethod = selectedPayment();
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