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

/*
 * HomeActivity (J.I.Shamalee: Home screen)
 * The first screen of the app. It shows today's date, the all-time balance with total income
 * and total expenses, how many income and expense transactions exist, and buttons that open
 * the other screens (Transactions, Add income, Add expense, Categories, Converter).
 * Sources for each part are marked next to the code below.
 */
public class HomeActivity extends AppCompatActivity {

    // Source: View binding, HCI Worksheet 10 and https://developer.android.com/topic/libraries/view-binding
    // Gives direct access to every view that has an ID in activity_home.xml
    private ActivityHomeBinding binding;

    // The shared Room database
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Source (layout activity_home.xml): Claude (AI tool), J.I.Shamalee

        // Source: Edge-to-edge insets, https://developer.android.com/develop/ui/views/layout/edge-to-edge
        // Adds padding so the content does not hide behind the status bar or navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Get the single shared database object
        db = AppDatabase.getInstance(this);

        // Source: SimpleDateFormat, https://developer.android.com/reference/java/text/SimpleDateFormat

// Shows today's date under the greeting, e.g. "Tuesday, 10 Nov"
        binding.tvToday.setText(new SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(new Date()));

        // Source: Explicit intent, HCI Worksheet 7
        // Opens the full transactions list (add, edit, delete)
        binding.btnTransactions.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        // Source: Explicit intent with an extra, HCI Worksheet 7

        // Tapping a count tile opens the list filtered to that type (explicit intent + extra)
        binding.cardIncomeCount.setOnClickListener(v -> openList("income"));
        binding.cardExpenseCount.setOnClickListener(v -> openList("expense"));

        // Source: Explicit intent with an extra, HCI Worksheet 7
        // Quick actions open the Add screen with the type preselected (explicit intent + extra)
        binding.btnQuickIncome.setOnClickListener(v -> openAdd("income"));
        binding.btnQuickExpense.setOnClickListener(v -> openAdd("expense"));

        // Connects to Member 2's screen (Categories, Budget and Summary tabs)
        binding.btnCategories.setOnClickListener(v ->
                startActivity(new Intent(this, CategoriesActivity.class)));

        // Connects to Member 3's screen (Currency Converter)
        binding.btnConverter.setOnClickListener(v ->
                startActivity(new Intent(this, ConverterActivity.class)));


    }

    // Opens the transactions list showing only one type ("income" or "expense")
    // The type travels to MainActivity as an intent extra
    private void openList(String type) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(Constants.EXTRA_FILTER, type);
        startActivity(intent);
    }

    // Runs every time Home comes back into view (for example after adding a transaction),
    // so the totals are always up to date
    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    // Source: Background thread, https://developer.android.com/guide/background/threading
    // All database reads run on a background thread, then the screen is updated on the UI thread
    private void loadData() {
        AppDatabase.databaseExecutor.execute(() -> {
            // Totals of everything ever saved (no date filter)
            double income = db.transactionDao().getTotalByType("income");
            double expense = db.transactionDao().getTotalByType("expense");
            double balance = income - expense;   // balance = income minus expenses

            // How many income and expense transactions exist
            int incomeCount = db.transactionDao().getCountByType("income");
            int expenseCount = db.transactionDao().getCountByType("expense");

            // Counts per payment method (read here, but not shown on this screen at the moment)
            int cash = db.transactionDao().getCountByMethod(Constants.PAY_CASH);
            int card = db.transactionDao().getCountByMethod(Constants.PAY_CARD);
            int bank = db.transactionDao().getCountByMethod(Constants.PAY_BANK);

            // Views can only be changed on the main (UI) thread, so switch back with runOnUiThread
            runOnUiThread(() -> {
                // amount_format is a string resource, so the number formatting lives in strings.xml
                binding.tvIncome.setText(getString(R.string.amount_format, income));
                binding.tvExpense.setText(getString(R.string.amount_format, expense));
                binding.tvBalance.setText(getString(R.string.amount_format, balance));

                binding.tvIncomeCount.setText(String.valueOf(incomeCount));
                binding.tvExpenseCount.setText(String.valueOf(expenseCount));


            });
        });
    }

    // Opens the Add screen with Income or Expense already selected
    // The form reads this extra (EXTRA_TYPE) and highlights the matching side of the pill
    private void openAdd(String type) {
        Intent intent = new Intent(this, AddEditTransactionActivity.class);
        intent.putExtra(Constants.EXTRA_TYPE, type);
        startActivity(intent);
    }
}