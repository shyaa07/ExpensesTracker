package com.example.expensetracker;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.example.expensetracker.databinding.ActivityCategoriesBinding;

// Written by: S.Sathusha ( Categories, Budget and Summary feature)
// Sources:
// - Fragments and FragmentManager: HCI Lesson 3 slides
// - Fragment transactions: https://developer.android.com/guide/fragments/transactions
// - Saving state on rotation (onSaveInstanceState): https://developer.android.com/guide/components/activities/activity-lifecycle#saras
// - Claude (AI tool): activity structure and tab switching code


/*
 * CategoriesActivity
 * A host screen for three fragments (Categories, Budget, Summary).
 * It shows one fragment at a time inside a container and switches between them with tab buttons.
 */
public class CategoriesActivity extends AppCompatActivity {

    // View binding object for activity_categories.xml
    private ActivityCategoriesBinding binding;

    // Remembers which tab is open, so the highlight can be restored after the phone rotates
    private int currentTab = 0;   // 0 = Categories, 1 = Budget, 2 = Summary

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Padding so content does not hide behind the status bar or navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Back closes the screen; each tab button opens its own fragment
        binding.btnCatBack.setOnClickListener(v -> finish());
        binding.btnTabCategories.setOnClickListener(v -> showTab(0));
        binding.btnTabBudget.setOnClickListener(v -> showTab(1));
        binding.btnTabSummary.setOnClickListener(v -> showTab(2));

        // savedInstanceState is null the first time the screen opens, so start on the Categories tab
        if (savedInstanceState == null) {
            showTab(0);
        } else {
            // After a rotation Android restores the fragment itself; only restore the highlight
            currentTab = savedInstanceState.getInt("tab", 0);
            highlight(currentTab);
        }
    }

    // Opens the fragment for the chosen tab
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
        // replace() swaps whatever fragment is in the container for the new one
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

    // Called before the screen is destroyed (for example on rotation): saves which tab was open
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("tab", currentTab);
    }
}