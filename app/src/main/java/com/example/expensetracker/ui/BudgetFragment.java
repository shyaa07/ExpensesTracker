package com.example.expensetracker.ui;

import android.content.Context;
import android.content.SharedPreferences;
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

import com.example.expensetracker.AppDatabase;
import com.example.expensetracker.R;
import com.example.expensetracker.dao.CategoryDao;
import com.example.expensetracker.databinding.FragmentBudgetBinding;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

// Source: OpenAI ChatGPT assistance.
// Adapted by: Divakar. Add details of your own changes.
public class BudgetFragment extends Fragment {

    private static final String PREFS_NAME = "member2_budgets";
    private static final String STATE_MONTH = "budget_selected_month";

    private FragmentBudgetBinding binding;
    private SharedPreferences preferences;
    private CategoryDao categoryDao;

    private final Calendar selectedMonth = Calendar.getInstance();

    private LiveData<Double> expensesSource;

    private BigDecimal monthlyBudget;
    private BigDecimal monthlyExpenses = BigDecimal.ZERO;

    private boolean expensesLoaded;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentBudgetBinding.inflate(
                inflater, container, false
        );

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        preferences = requireContext().getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        categoryDao = AppDatabase.getInstance(
                requireContext()
        ).categoryDao();

        if (savedInstanceState != null) {
            selectedMonth.setTimeInMillis(
                    savedInstanceState.getLong(
                            STATE_MONTH,
                            selectedMonth.getTimeInMillis()
                    )
            );
        }

        // Always move from the first day to avoid month-end rollover.
        selectedMonth.set(Calendar.DAY_OF_MONTH, 1);

        binding.budgetPreviousButton.setOnClickListener(
                clickedView -> changeMonth(-1)
        );

        binding.budgetNextButton.setOnClickListener(
                clickedView -> changeMonth(1)
        );

        binding.budgetSaveButton.setOnClickListener(
                clickedView -> saveBudget()
        );

        loadSelectedMonth();
    }

    private void changeMonth(int amount) {
        selectedMonth.add(Calendar.MONTH, amount);
        loadSelectedMonth();
    }

    private String preferenceKey() {
        SimpleDateFormat formatter = new SimpleDateFormat(
                "yyyy-MM",
                Locale.US
        );

        return "budget_" + formatter.format(selectedMonth.getTime());
    }

    private void loadSelectedMonth() {
        // Stop listening to the previously selected month's expenses.
        if (expensesSource != null) {
            expensesSource.removeObservers(getViewLifecycleOwner());
        }

        SimpleDateFormat titleFormatter = new SimpleDateFormat(
                "MMMM yyyy",
                Locale.getDefault()
        );

        binding.budgetMonthText.setText(
                titleFormatter.format(selectedMonth.getTime())
        );

        String storedBudget = preferences.getString(
                preferenceKey(),
                null
        );

        monthlyBudget = null;

        if (storedBudget != null) {
            try {
                BigDecimal value = new BigDecimal(storedBudget);

                if (value.signum() > 0) {
                    monthlyBudget = value;
                }
            } catch (NumberFormatException ignored) {
                // Invalid stored data is treated as no budget.
            }
        }

        binding.budgetLimitInput.setError(null);

        binding.budgetLimitInput.setText(
                monthlyBudget == null
                        ? ""
                        : monthlyBudget.toPlainString()
        );

        monthlyExpenses = BigDecimal.ZERO;
        expensesLoaded = false;
        renderBudget();

        SimpleDateFormat dateFormatter = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        );

        String startDate = dateFormatter.format(
                selectedMonth.getTime()
        );

        Calendar followingMonth = (Calendar) selectedMonth.clone();
        followingMonth.add(Calendar.MONTH, 1);

        String endDate = dateFormatter.format(
                followingMonth.getTime()
        );

        expensesSource = categoryDao.observeMonthlyTotal(
                "expense",
                startDate,
                endDate
        );

        expensesSource.observe(
                getViewLifecycleOwner(),
                amount -> {
                    monthlyExpenses = BigDecimal.valueOf(
                            amount == null ? 0.0 : amount
                    ).setScale(2, RoundingMode.HALF_UP);

                    expensesLoaded = true;
                    renderBudget();
                }
        );
    }

    private void saveBudget() {
        String input = binding.budgetLimitInput
                .getText()
                .toString()
                .trim();

        // Accept either a decimal point or a decimal comma.
        input = input.replace(',', '.');

        BigDecimal value;

        try {
            if (!input.matches("[0-9]+(\\.[0-9]{1,2})?")) {
                throw new NumberFormatException();
            }

            value = new BigDecimal(input);

            if (value.signum() <= 0
                    || value.compareTo(
                    new BigDecimal("999999999999.99")
            ) > 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            binding.budgetLimitInput.setError(
                    getString(R.string.budget_invalid)
            );
            return;
        }

        monthlyBudget = value.setScale(2, RoundingMode.HALF_UP);

        // Example key: budget_2026-11
        // Store decimal money as a String rather than a float.
        preferences.edit()
                .putString(
                        preferenceKey(),
                        monthlyBudget.toPlainString()
                )
                .apply();

        binding.budgetLimitInput.setError(null);
        binding.budgetLimitInput.setText(
                monthlyBudget.toPlainString()
        );

        renderBudget();

        Toast.makeText(
                requireContext(),
                R.string.budget_saved,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void renderBudget() {
        binding.budgetTotalText.setText(
                monthlyBudget == null
                        ? getString(R.string.budget_unavailable)
                        : formatMoney(monthlyBudget)
        );

        if (!expensesLoaded) {
            binding.budgetSpentText.setText(
                    R.string.budget_unavailable
            );
            binding.budgetRemainingText.setText(
                    R.string.budget_unavailable
            );
            binding.budgetRemainingLabel.setText(
                    R.string.budget_remaining_label
            );
            binding.budgetProgressBar.setProgress(0);
            binding.budgetProgressText.setText(
                    R.string.budget_loading
            );
            return;
        }

        binding.budgetSpentText.setText(
                formatMoney(monthlyExpenses)
        );

        if (monthlyBudget == null) {
            binding.budgetRemainingLabel.setText(
                    R.string.budget_remaining_label
            );
            binding.budgetRemainingText.setText(
                    R.string.budget_unavailable
            );
            binding.budgetProgressBar.setProgress(0);
            binding.budgetProgressText.setText(
                    R.string.budget_not_set
            );
            return;
        }

        BigDecimal remaining = monthlyBudget.subtract(
                monthlyExpenses
        );

        boolean overBudget = remaining.signum() < 0;

        binding.budgetRemainingLabel.setText(
                overBudget
                        ? R.string.budget_over_label
                        : R.string.budget_remaining_label
        );

        binding.budgetRemainingText.setText(
                formatMoney(remaining.abs())
        );

        binding.budgetRemainingText.setTextColor(
                ContextCompat.getColor(
                        requireContext(),
                        overBudget ? R.color.expense : R.color.budget_ink
                )
        );

        BigDecimal percentage = monthlyExpenses
                .multiply(new BigDecimal("100"))
                .divide(monthlyBudget, 0, RoundingMode.HALF_UP);

        // The bar stops at 100%; the text can show overspending.
        int progress = percentage
                .max(BigDecimal.ZERO)
                .min(new BigDecimal("100"))
                .intValue();

        binding.budgetProgressBar.setProgress(progress);

        // Keep the displayed percentage within an integer's range.
        int displayedPercentage = percentage
                .max(BigDecimal.ZERO)
                .min(BigDecimal.valueOf(Integer.MAX_VALUE))
                .intValue();

        binding.budgetProgressText.setText(
                getString(
                        R.string.budget_percentage,
                        displayedPercentage
                )
        );
    }

    private String formatMoney(BigDecimal amount) {
        return getString(
                R.string.amount_format,
                amount.doubleValue()
        );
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
        if (expensesSource != null) {
            expensesSource.removeObservers(getViewLifecycleOwner());
            expensesSource = null;
        }

        binding = null;
        super.onDestroyView();
    }
}