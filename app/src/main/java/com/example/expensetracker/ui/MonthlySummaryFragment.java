package com.example.expensetracker.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.expensetracker.AppDatabase;
import com.example.expensetracker.R;
import com.example.expensetracker.adapter.MonthlySummaryAdapter;
import com.example.expensetracker.dao.CategoryDao;
import com.example.expensetracker.databinding.FragmentMonthlySummaryBinding;
import com.example.expensetracker.model.CategoryTotal;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Source: OpenAI ChatGPT assistance.
// Adapted by: Divakar. Record your own changes.
public class MonthlySummaryFragment extends Fragment {

    private static final String STATE_MONTH = "summary_selected_month";

    private FragmentMonthlySummaryBinding binding;
    private CategoryDao categoryDao;
    private MonthlySummaryAdapter adapter;

    private final Calendar selectedMonth = Calendar.getInstance();

    private LiveData<Double> incomeSource;
    private LiveData<Double> expenseSource;
    private LiveData<List<CategoryTotal>> breakdownSource;

    private Double income;
    private Double expenses;
    private List<CategoryTotal> breakdown;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentMonthlySummaryBinding.inflate(
                inflater,
                container,
                false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        categoryDao = AppDatabase.getInstance(
                requireContext()
        ).categoryDao();

        adapter = new MonthlySummaryAdapter();

        binding.summaryRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        binding.summaryRecyclerView.setAdapter(adapter);

        if (savedInstanceState != null) {
            selectedMonth.setTimeInMillis(
                    savedInstanceState.getLong(
                            STATE_MONTH,
                            selectedMonth.getTimeInMillis()
                    )
            );
        }

        selectedMonth.set(Calendar.DAY_OF_MONTH, 1);

        binding.summaryPreviousButton.setOnClickListener(viewClicked -> {
            selectedMonth.add(Calendar.MONTH, -1);
            loadMonth();
        });

        binding.summaryNextButton.setOnClickListener(viewClicked -> {
            selectedMonth.add(Calendar.MONTH, 1);
            loadMonth();
        });

        binding.summaryShareButton.setOnClickListener(
                viewClicked -> shareSummary()
        );

        loadMonth();
    }

    private void loadMonth() {
        removeMonthObservers();

        income = null;
        expenses = null;
        breakdown = null;

        binding.summaryMonthText.setText(monthTitle());
        binding.summaryIncomeText.setText(R.string.summary_loading);
        binding.summaryExpenseText.setText(R.string.summary_loading);
        binding.summaryBalanceText.setText(R.string.summary_loading);
        binding.summaryEmptyText.setVisibility(View.GONE);
        binding.summaryShareButton.setEnabled(false);

        adapter.submitItems(null);

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        );

        String startDate = dateFormat.format(
                selectedMonth.getTime()
        );

        Calendar nextMonth = (Calendar) selectedMonth.clone();
        nextMonth.add(Calendar.MONTH, 1);

        String endDate = dateFormat.format(nextMonth.getTime());

        incomeSource = categoryDao.observeMonthlyTotal(
                "income", startDate, endDate
        );

        expenseSource = categoryDao.observeMonthlyTotal(
                "expense", startDate, endDate
        );

        breakdownSource = categoryDao.observeMonthlyCategoryTotals(
                startDate, endDate
        );

        incomeSource.observe(getViewLifecycleOwner(), value -> {
            income = value == null ? 0.0 : value;
            renderSummary();
        });

        expenseSource.observe(getViewLifecycleOwner(), value -> {
            expenses = value == null ? 0.0 : value;
            renderSummary();
        });

        breakdownSource.observe(getViewLifecycleOwner(), values -> {
            breakdown = values == null
                    ? new ArrayList<>()
                    : new ArrayList<>(values);

            renderSummary();
        });
    }

    private void renderSummary() {
        if (income == null || expenses == null || breakdown == null) {
            return;
        }

        double balance = monthlyBalance();

        binding.summaryIncomeText.setText(formatMoney(income));
        binding.summaryExpenseText.setText(formatMoney(expenses));
        binding.summaryBalanceText.setText(formatMoney(balance));

        binding.summaryBalanceText.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        balance < 0 ? R.color.expense : R.color.primary
                )
        );

        adapter.submitItems(breakdown);

        binding.summaryEmptyText.setVisibility(
                breakdown.isEmpty() ? View.VISIBLE : View.GONE
        );

        binding.summaryShareButton.setEnabled(true);
    }

    private double monthlyBalance() {
        return BigDecimal.valueOf(income)
                .subtract(BigDecimal.valueOf(expenses))
                .doubleValue();
    }

    private String monthTitle() {
        return new SimpleDateFormat(
                "MMMM yyyy",
                Locale.getDefault()
        ).format(selectedMonth.getTime());
    }

    private String formatMoney(double amount) {
        return getString(R.string.amount_format, amount);
    }

    private void appendLine(
            StringBuilder text,
            String label,
            double amount
    ) {
        text.append(
                getString(
                        R.string.summary_share_line,
                        label,
                        formatMoney(amount)
                )
        ).append('\n');
    }

    private void shareSummary() {
        if (income == null || expenses == null || breakdown == null) {
            return;
        }

        StringBuilder text = new StringBuilder();

        text.append(
                getString(
                        R.string.summary_share_heading,
                        monthTitle()
                )
        ).append("\n\n");

        appendLine(
                text,
                getString(R.string.summary_income_label),
                income
        );

        appendLine(
                text,
                getString(R.string.summary_expense_label),
                expenses
        );

        appendLine(
                text,
                getString(R.string.summary_balance_label),
                monthlyBalance()
        );

        text.append('\n')
                .append(getString(R.string.summary_breakdown_title))
                .append('\n');

        if (breakdown.isEmpty()) {
            text.append(getString(R.string.summary_empty));
        } else {
            for (CategoryTotal item : breakdown) {
                String name = item.category;

                if (name == null || name.trim().isEmpty()) {
                    name = getString(R.string.summary_uncategorised);
                }

                appendLine(text, name, item.total);
            }
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_SUBJECT,
                getString(R.string.summary_share_subject)
        );

        intent.putExtra(Intent.EXTRA_TEXT, text.toString());

        try {
            startActivity(
                    Intent.createChooser(
                            intent,
                            getString(R.string.summary_share)
                    )
            );
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(
                    requireContext(),
                    R.string.summary_no_share_app,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void removeMonthObservers() {
        if (incomeSource != null) {
            incomeSource.removeObservers(getViewLifecycleOwner());
        }

        if (expenseSource != null) {
            expenseSource.removeObservers(getViewLifecycleOwner());
        }

        if (breakdownSource != null) {
            breakdownSource.removeObservers(getViewLifecycleOwner());
        }

        incomeSource = null;
        expenseSource = null;
        breakdownSource = null;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putLong(
                STATE_MONTH,
                selectedMonth.getTimeInMillis()
        );

        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        removeMonthObservers();

        binding.summaryRecyclerView.setAdapter(null);
        binding = null;
        adapter = null;

        super.onDestroyView();
    }
}