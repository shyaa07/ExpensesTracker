package com.example.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.expensetracker.databinding.FragmentBudgetBinding;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Pattern based on: HCI Worksheet (SharedPreferences, Fragments)
// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
public class BudgetFragment extends Fragment {

    private FragmentBudgetBinding binding;
    private AppDatabase db;
    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBudgetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        // SharedPreferences stores small key/value settings, here the monthly budget
        prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);

        float saved = prefs.getFloat(Constants.KEY_BUDGET, 0f);
        if (saved > 0) {
            binding.etBudget.setText(String.format(Locale.US, "%.2f", saved));
        }
        binding.btnSaveBudget.setOnClickListener(v -> saveBudget());
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh();
    }

    private void saveBudget() {
        double amount;
        try {
            amount = Double.parseDouble(binding.etBudget.getText().toString().trim());
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (amount <= 0) {
            binding.tilBudget.setError(getString(R.string.error_budget));
            return;
        }
        binding.tilBudget.setError(null);
        prefs.edit().putFloat(Constants.KEY_BUDGET, (float) amount).apply();
        Snackbar.make(binding.getRoot(), R.string.budget_saved, Snackbar.LENGTH_SHORT).show();
        refresh();
    }

    // Reads this month's spending on a background thread, then updates the screen
    private void refresh() {
        String month = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        AppDatabase.databaseExecutor.execute(() -> {
            double spent = db.transactionDao().getExpenseTotalForMonth(month);
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> showBudget(spent));
        });
    }

    private void showBudget(double spent) {
        if (binding == null) return;
        double budget = prefs.getFloat(Constants.KEY_BUDGET, 0f);

        if (budget <= 0) {
            binding.tvBudgetAmount.setText(R.string.budget_not_set);
            binding.tvBudgetStatus.setText(R.string.budget_status_none);
            binding.tvBudgetPercent.setText("");
            binding.progressBudget.setProgressCompat(0, true);
            binding.tvBudgetSpent.setText(getString(R.string.budget_spent_only, spent));
            binding.tvBudgetRemaining.setText("");
            return;
        }

        int percent = (int) Math.min(100, Math.round(spent / budget * 100));
        boolean over = spent > budget;
        boolean near = !over && percent >= 80;

        int barColour = over ? R.color.expense : (near ? R.color.secondary : R.color.primary);
        int statusText = over ? R.string.budget_status_over
                : (near ? R.string.budget_status_near : R.string.budget_status_ok);

        binding.tvBudgetAmount.setText(getString(R.string.amount_format, budget));
        binding.tvBudgetStatus.setText(statusText);   // a text label as well as the colour
        binding.tvBudgetStatus.setTextColor(ContextCompat.getColor(requireContext(),
                over ? R.color.expense : R.color.text));
        binding.tvBudgetPercent.setText(getString(R.string.budget_percent_used, percent));
        binding.progressBudget.setIndicatorColor(ContextCompat.getColor(requireContext(), barColour));
        binding.progressBudget.setProgressCompat(percent, true);
        binding.tvBudgetSpent.setText(getString(R.string.budget_spent_of, spent, budget));
        binding.tvBudgetRemaining.setText(over
                ? getString(R.string.budget_over, spent - budget)
                : getString(R.string.budget_remaining, budget - spent));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}