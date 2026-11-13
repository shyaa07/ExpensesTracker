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

/*
 * AddEditTransactionActivity (Member 1: Transactions feature)
 * One screen that does two jobs:
 *   - ADD mode:  opened with no transaction ID, so the form starts empty and Save inserts a new row.
 *   - EDIT mode: opened with a transaction ID (sent with putExtra), so the form is filled
 *                with that transaction and Save updates the existing row.
 * Data is saved with Room (SQLite) through TransactionDao.
 * Written by: J.I.Shamalee. Sources for each part are marked next to the code below.
 */
public class AddEditTransactionActivity extends AppCompatActivity {

    // View binding object: gives direct access to every view that has an ID in the layout
    private ActivityAddEditTransactionBinding binding;

    // The Room database (used to read and write transactions)
    private AppDatabase db;

    // The transaction being edited. null means we are in Add mode.
    private Transaction editing = null; // null = Add mode

    // Calendar holds the chosen date; dateFormat turns it into text like 2026-11-05
    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    // Temporary list; Member 2's categories can replace this later
    // Fixed list of categories shown in the dropdown
    private final String[] categories = {"Food", "Transport", "Bills", "Shopping", "Health", "Salary", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Source: View binding, https://developer.android.com/topic/libraries/view-binding
        binding = ActivityAddEditTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Source: Edge-to-edge insets, https://developer.android.com/develop/ui/views/layout/edge-to-edge
        // Adds padding so the content does not hide behind the status bar or navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Get the single shared database object
        db = AppDatabase.getInstance(this);

        // Source: Category list from the database (Category model and categoryDao): <s. sathusha>
        // Pattern: Room query on a background thread, then update the dropdown on the UI thread
        AppDatabase.databaseExecutor.execute(() -> {
            List<Category> list = db.categoryDao().getAll();
            if (list.isEmpty()) return;   // keep the fixed list if the categories were never opened
            String[] names = new String[list.size()];
            for (int i = 0; i < names.length; i++) names[i] = list.get(i).name;
            runOnUiThread(() -> binding.actCategory.setAdapter(new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, names)));
        });

        // Source: Dropdown menu, https://m3.material.io/components/menus/overview (exposed dropdown)
        // Code written with: Claude (AI tool)
        // Category dropdown (default = first item)
        // ArrayAdapter feeds the category names into the dropdown list
        binding.actCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, categories));
        // false = set the text without opening the filter, so the full list still shows
        binding.actCategory.setText(categories[0], false);

        // Source: Expense / Income pill and setType: Claude (AI tool)
        // Expense / Income pill (default = Expense)
        setType(false);
        // Source: Quick actions from Home (EXTRA_TYPE)

        // Opened from a quick action on Home: preselect the type that was passed in
        if ("income".equals(getIntent().getStringExtra(Constants.EXTRA_TYPE))) {
            setType(true);
        }
        // Tapping a side of the pill switches the type
        binding.rbExpense.setOnClickListener(v -> setType(false));
        binding.rbIncome.setOnClickListener(v -> setType(true));

        // Default date = today
        binding.etDate.setText(dateFormat.format(calendar.getTime()));
        // The date field is not typed into; tapping it opens a calendar popup instead
        binding.etDate.setOnClickListener(v -> showDatePicker());

        // Save validates and stores; Cancel and Back just close the screen without saving
        binding.btnSave.setOnClickListener(v -> saveTransaction());
        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnBack.setOnClickListener(v -> finish());

        // Source: Explicit intent with an extra, HCI Worksheet 7
        // Edit mode: an ID was passed in by MainActivity
        // getIntExtra returns -1 when no ID was sent, which means Add mode
        int id = getIntent().getIntExtra(Constants.TRANSACTION_ID, -1);
        if (id != -1) {
            binding.tvFormTitle.setText(R.string.edit_title);
            // Source: Background thread, https://developer.android.com/guide/background/threading
            // Database work runs on a background thread so the screen does not freeze
            AppDatabase.databaseExecutor.execute(() -> {
                Transaction t = db.transactionDao().getById(id);
                // Views can only be changed on the main (UI) thread, so switch back with runOnUiThread
                runOnUiThread(() -> {
                    if (t != null) {
                        editing = t;      // remember it, so Save knows to update instead of insert
                        fillForm(t);      // show its values in the form
                    }
                });
            });
        }
    }

    // Highlights the chosen type in the pill
    // income = true highlights Income, false highlights Expense.
    // It also changes the label below ("Payment method" for expense, "Received via" for income).
    private void setType(boolean income) {
        binding.rbIncome.setSelected(income);
        binding.rbExpense.setSelected(!income);
        binding.tvPaymentLabel.setText(income ? R.string.label_received : R.string.label_payment);
    }

    // Source: Payment method chips, Chip/ChipGroup https://m3.material.io/components/chips/overview
    // Code written with: Claude (AI tool)
    // Ticks the payment chip (Cash / Card / Bank transfer) that matches a saved transaction
    private void selectPayment(String method) {
        if (Constants.PAY_CARD.equals(method)) {
            binding.chipGroupPayment.check(R.id.chipCard);
        } else if (Constants.PAY_BANK.equals(method)) {
            binding.chipGroupPayment.check(R.id.chipBank);
        } else {
            binding.chipGroupPayment.check(R.id.chipCash);   // also used for old rows with no method
        }
    }

    // Reads which payment chip is currently ticked and returns it as text to save
    private String selectedPayment() {
        int id = binding.chipGroupPayment.getCheckedChipId();
        if (id == R.id.chipCard) return Constants.PAY_CARD;
        if (id == R.id.chipBank) return Constants.PAY_BANK;
        return Constants.PAY_CASH;
    }

    // Edit mode only: copies the saved transaction's values into the form fields
    private void fillForm(Transaction t) {
        binding.etAmount.setText(String.valueOf(t.amount));
        binding.etDate.setText(t.date);
        binding.etNote.setText(t.note);
        setType("income".equals(t.type));
        binding.actCategory.setText(t.category, false);
        selectPayment(t.paymentMethod);
    }

    // Source: DatePickerDialog, https://developer.android.com/reference/android/app/DatePickerDialog
    // Opens the calendar popup, starting on the date currently in the calendar object
    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, day) -> {
            // Runs when the user taps OK: store the chosen date and show it in yyyy-MM-dd format
            calendar.set(year, month, day);
            binding.etDate.setText(dateFormat.format(calendar.getTime()));
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    // Source: Validate, then insert or update: Claude (AI tool); error on the field uses
    // TextInputLayout.setError, https://developer.android.com/reference/com/google/android/material/textfield/TextInputLayout
    // Validates the form, then inserts (Add mode) or updates (Edit mode) the transaction
    private void saveTransaction() {
        // Validation: amount must be a number greater than 0
        double amount;
        try {
            amount = Double.parseDouble(binding.etAmount.getText().toString().trim());
        } catch (NumberFormatException e) {
            amount = 0;   // empty or invalid text counts as 0, so validation fails below
        }
        if (amount <= 0) {
            // Show the error message on the field itself and stop; nothing is saved
            binding.tilAmount.setError(getString(R.string.error_amount));
            return;
        }
        binding.tilAmount.setError(null);   // clear any old error

        // Reuse the loaded transaction in Edit mode, or create a new one in Add mode
        final boolean isEdit = editing != null;
        final Transaction t = isEdit ? editing : new Transaction();

        // Copy the form values into the transaction object
        t.amount = amount;
        t.type = binding.rbIncome.isSelected() ? "income" : "expense";
        t.category = binding.actCategory.getText().toString();
        t.paymentMethod = selectedPayment();
        t.date = binding.etDate.getText().toString();
        t.note = binding.etNote.getText().toString().trim();

        // Save on a background thread (database calls must not block the screen)
        AppDatabase.databaseExecutor.execute(() -> {
            if (isEdit) {
                db.transactionDao().update(t);   // changes the existing row
            } else {
                db.transactionDao().insert(t);   // adds a new row
            }
            // Back on the main thread: show feedback, then close the screen
            runOnUiThread(() -> {
                Toast.makeText(this, isEdit ? R.string.updated : R.string.saved,
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}