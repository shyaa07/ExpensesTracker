package com.example.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.expensetracker.adapter.SummaryAdapter;
import com.example.expensetracker.databinding.FragmentSummaryBinding;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.CategoryTotal;
import com.google.android.material.snackbar.Snackbar;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/*
 * SummaryFragment (S.Sathusha: Monthly Summary tab)
 * Shows how much was spent in each category for one month, with a total and a progress bar per
 * category. The user can move to earlier months and share the summary as text with any app.
 * Written by: <S.Sathusha>. Sources for each part are marked next to the code below.
 * Code written with: Claude (AI tool), as in the original file header (Member 2 to confirm).
 */
public class SummaryFragment extends Fragment {

    // Source: View binding in fragments, https://developer.android.com/topic/libraries/view-binding#fragments
    private FragmentSummaryBinding binding;
    private AppDatabase db;

    // Source: RecyclerView adapter, HCI Worksheet 8 (see SummaryAdapter.java)
    private SummaryAdapter adapter;
    private int monthOffset = 0;   // 0 = this month, -1 = last month, and so on

    // Kept so the Share button can build its text without querying again
    private List<CategoryTotal> lastRows = new ArrayList<>();
    private double lastTotal = 0;
    private String lastMonthLabel = "";

    // Source: Fragment lifecycle, HCI Lesson 3 slides and https://developer.android.com/guide/fragments/lifecycle
    // onCreateView builds the fragment's layout (a fragment has no setContentView like an activity)
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSummaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    // Runs once the layout exists: set up the list and the buttons
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());

        // Source: RecyclerView setup, HCI Worksheet 8
        adapter = new SummaryAdapter();
        binding.rvSummary.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSummary.setAdapter(adapter);

        // Previous month button: go one month back and reload
        binding.btnPrevMonth.setOnClickListener(v -> {
            monthOffset--;
            load();
        });
        // Next month button: only allowed back towards the current month
        binding.btnNextMonth.setOnClickListener(v -> {
            if (monthOffset < 0) {   // no future months
                monthOffset++;
                load();
            }
        });
        binding.btnShareSummary.setOnClickListener(v -> shareSummary());
    }

    // Reloads the figures every time the fragment comes back into view
    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    // Reads one month of expense totals per category and shows them
    private void load() {
        // Source: Calendar and SimpleDateFormat, https://developer.android.com/reference/java/util/Calendar
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);   // avoids day 31 rolling into the next month
        c.add(Calendar.MONTH, monthOffset);
        // monthKey ("2026-11") is used in the database query; label ("November 2026") is shown to the user
        String monthKey = new SimpleDateFormat("yyyy-MM", Locale.US).format(c.getTime());
        String label = new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(c.getTime());

        // Source: Background thread, https://developer.android.com/guide/background/threading
        AppDatabase.databaseExecutor.execute(() -> {
            // Expense total per category for this month (query in TransactionDao)
            List<CategoryTotal> rows = db.transactionDao().getCategoryTotalsForMonth(monthKey);
            // Each category's own colour, looked up by name, so the bars match the Categories tab
            Map<String, String> colours = new HashMap<>();
            for (Category cat : db.categoryDao().getAll()) {
                colours.put(cat.name, cat.colour);
            }
            // Grand total of all categories (used for the percentages)
            double total = 0;
            for (CategoryTotal r : rows) total += r.total;
            final double grandTotal = total;

            // The user may have left the screen while the query ran, so check before touching views
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                if (binding == null) return;
                // Remember the data so Share does not need to query again
                lastRows = rows;
                lastTotal = grandTotal;
                lastMonthLabel = label;

                binding.tvSummaryMonth.setText(label);
                binding.tvSummaryTotal.setText(getString(R.string.amount_format, grandTotal));
                adapter.setData(rows, colours, grandTotal);
                // Empty state: message when the month has no spending, list when it has
                binding.tvSummaryEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvSummary.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);

                // Dim and disable the Next button while already on the current month
                boolean canGoNext = monthOffset < 0;
                binding.btnNextMonth.setEnabled(canGoNext);
                binding.btnNextMonth.setAlpha(canGoNext ? 1f : 0.3f);
            });
        });
    }

    // Source: Implicit intent (ACTION_SEND), HCI Worksheet 10 and https://developer.android.com/training/sharing/send
    // Implicit intent: Android shows a chooser and the user picks any app that can share text
    private void shareSummary() {
        // Nothing to share when the month has no spending: tell the user instead
        if (lastRows.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.summary_empty, Snackbar.LENGTH_SHORT).show();
            return;
        }
        // Build the text: a heading, one line per category, then the total
        StringBuilder text = new StringBuilder(getString(R.string.share_header, lastMonthLabel))
                .append("\n");
        for (CategoryTotal r : lastRows) {
            text.append(getString(R.string.share_line, r.category, r.total)).append("\n");
        }
        text.append(getString(R.string.summary_total, lastTotal));

        // An action (SEND) plus the data (plain text); no app is named, so the user chooses
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_header, lastMonthLabel));
        send.putExtra(Intent.EXTRA_TEXT, text.toString());
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    // Source: Clearing the binding in fragments, https://developer.android.com/topic/libraries/view-binding#fragments
    // A fragment's views are destroyed before the fragment itself, so release the binding here
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}