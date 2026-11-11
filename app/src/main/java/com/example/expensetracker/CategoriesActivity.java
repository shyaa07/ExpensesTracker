package com.example.expensetracker;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.example.expensetracker.databinding.ActivityCategoriesBinding;

// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
// Hosts three fragments (Categories, Budget, Summary) and switches between them with tabs
public class CategoriesActivity extends AppCompatActivity {

    private ActivityCategoriesBinding binding;
    private int currentTab = 0;   // 0 = Categories, 1 = Budget, 2 = Summary

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        binding.btnCatBack.setOnClickListener(v -> finish());
        binding.btnTabCategories.setOnClickListener(v -> showTab(0));
        binding.btnTabBudget.setOnClickListener(v -> showTab(1));
        binding.btnTabSummary.setOnClickListener(v -> showTab(2));

        if (savedInstanceState == null) {
            showTab(0);
        } else {
            // After a rotation Android restores the fragment itself; only restore the highlight
            currentTab = savedInstanceState.getInt("tab", 0);
            highlight(currentTab);
        }
    }

    private void showTab(int tab) {
        currentTab = tab;
        highlight(tab);
        Fragment fragment;
        if (tab == 1) {
            fragment = new BudgetFragment();
        } else if (tab == 2) {
            fragment = new SummaryFragment();
        } else {
            fragment = new CategoryFragment();
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.categoryContainer, fragment)
                .commit();
    }

    // Orange pill on the selected tab
    private void highlight(int tab) {
        binding.btnTabCategories.setSelected(tab == 0);
        binding.btnTabBudget.setSelected(tab == 1);
        binding.btnTabSummary.setSelected(tab == 2);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("tab", currentTab);
    }
}