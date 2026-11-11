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

// Pattern based on: HCI Worksheet (Fragments, RecyclerView, implicit intents)
// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
public class SummaryFragment extends Fragment {

    private FragmentSummaryBinding binding;
    private AppDatabase db;
    private SummaryAdapter adapter;
    private int monthOffset = 0;   // 0 = this month, -1 = last month, and so on

    // Kept so the Share button can build its text without querying again
    private List<CategoryTotal> lastRows = new ArrayList<>();
    private double lastTotal = 0;
    private String lastMonthLabel = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSummaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());

        adapter = new SummaryAdapter();
        binding.rvSummary.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSummary.setAdapter(adapter);

        binding.btnPrevMonth.setOnClickListener(v -> {
            monthOffset--;
            load();
        });
        binding.btnNextMonth.setOnClickListener(v -> {
            if (monthOffset < 0) {   // no future months
                monthOffset++;
                load();
            }
        });
        binding.btnShareSummary.setOnClickListener(v -> shareSummary());
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);   // avoids day 31 rolling into the next month
        c.add(Calendar.MONTH, monthOffset);
        String monthKey = new SimpleDateFormat("yyyy-MM", Locale.US).format(c.getTime());
        String label = new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(c.getTime());

        AppDatabase.databaseExecutor.execute(() -> {
            List<CategoryTotal> rows = db.transactionDao().getCategoryTotalsForMonth(monthKey);
            Map<String, String> colours = new HashMap<>();
            for (Category cat : db.categoryDao().getAll()) {
                colours.put(cat.name, cat.colour);
            }
            double total = 0;
            for (CategoryTotal r : rows) total += r.total;
            final double grandTotal = total;

            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                if (binding == null) return;
                lastRows = rows;
                lastTotal = grandTotal;
                lastMonthLabel = label;

                binding.tvSummaryMonth.setText(label);
                binding.tvSummaryTotal.setText(getString(R.string.amount_format, grandTotal));
                adapter.setData(rows, colours, grandTotal);
                binding.tvSummaryEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
                binding.rvSummary.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);

                boolean canGoNext = monthOffset < 0;
                binding.btnNextMonth.setEnabled(canGoNext);
                binding.btnNextMonth.setAlpha(canGoNext ? 1f : 0.3f);
            });
        });
    }

    // Implicit intent: Android shows a chooser and the user picks any app that can share text
    private void shareSummary() {
        if (lastRows.isEmpty()) {
            Snackbar.make(binding.getRoot(), R.string.summary_empty, Snackbar.LENGTH_SHORT).show();
            return;
        }
        StringBuilder text = new StringBuilder(getString(R.string.share_header, lastMonthLabel))
                .append("\n");
        for (CategoryTotal r : lastRows) {
            text.append(getString(R.string.share_line, r.category, r.total)).append("\n");
        }
        text.append(getString(R.string.summary_total, lastTotal));

        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_header, lastMonthLabel));
        send.putExtra(Intent.EXTRA_TEXT, text.toString());
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}