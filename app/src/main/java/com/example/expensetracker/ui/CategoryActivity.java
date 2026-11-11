package com.example.expensetracker.ui;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.expensetracker.R;

// Source: OpenAI ChatGPT assistance.
// Adapted by: Divakar. Record your own changes.
public class CategoryActivity extends AppCompatActivity {

    private static final String STATE_TAB = "member2_selected_tab";

    private static final String TAB_CATEGORIES = "categories";
    private static final String TAB_BUDGET = "budget";
    private static final String TAB_SUMMARY = "summary";

    private String selectedTab = TAB_CATEGORIES;

    private Button categoriesTab;
    private Button budgetTab;
    private Button summaryTab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        categoriesTab = findViewById(R.id.member2CategoriesTab);
        budgetTab = findViewById(R.id.member2BudgetTab);
        summaryTab = findViewById(R.id.member2SummaryTab);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.categoryScreenRoot),
                (view, insets) -> {
                    Insets safeArea = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            safeArea.left,
                            safeArea.top,
                            safeArea.right,
                            safeArea.bottom
                    );

                    return insets;
                }
        );

        ViewCompat.requestApplyInsets(
                findViewById(R.id.categoryScreenRoot)
        );

        categoriesTab.setOnClickListener(
                view -> openTab(TAB_CATEGORIES)
        );

        budgetTab.setOnClickListener(
                view -> openTab(TAB_BUDGET)
        );

        summaryTab.setOnClickListener(
                view -> openTab(TAB_SUMMARY)
        );

        if (savedInstanceState == null) {
            openTab(TAB_CATEGORIES);
        } else {
            selectedTab = savedInstanceState.getString(
                    STATE_TAB,
                    TAB_CATEGORIES
            );

            updateTabButtons();
        }
    }

    private void openTab(String tab) {
        Fragment fragment;

        if (TAB_BUDGET.equals(tab)) {
            fragment = new BudgetFragment();
        } else if (TAB_SUMMARY.equals(tab)) {
            fragment = new MonthlySummaryFragment();
        } else {
            fragment = new CategoryFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.categoryFragmentContainer,
                        fragment
                )
                .commit();

        selectedTab = tab;
        updateTabButtons();
    }

    private void updateTabButtons() {
        categoriesTab.setEnabled(
                !TAB_CATEGORIES.equals(selectedTab)
        );

        budgetTab.setEnabled(
                !TAB_BUDGET.equals(selectedTab)
        );

        summaryTab.setEnabled(
                !TAB_SUMMARY.equals(selectedTab)
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_TAB, selectedTab);
        super.onSaveInstanceState(outState);
    }
}