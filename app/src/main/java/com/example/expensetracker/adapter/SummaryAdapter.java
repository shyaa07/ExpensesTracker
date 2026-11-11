package com.example.expensetracker.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.databinding.ItemSummaryBinding;
import com.example.expensetracker.model.CategoryTotal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Pattern based on: HCI Worksheet 8 (RecyclerView, Adapter, ViewHolder)
// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
public class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.VH> {

    private List<CategoryTotal> rows = new ArrayList<>();
    private Map<String, String> colours;   // category name to hex colour
    private double total;

    public void setData(List<CategoryTotal> rows, Map<String, String> colours, double total) {
        this.rows = rows;
        this.colours = colours;
        this.total = total;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemSummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CategoryTotal r = rows.get(position);
        int percent = total > 0 ? (int) Math.round(r.total / total * 100) : 0;

        h.b.tvSummaryName.setText(r.category);
        h.b.tvSummaryAmount.setText(h.itemView.getContext()
                .getString(R.string.amount_format, r.total));
        h.b.tvSummaryPercent.setText(h.itemView.getContext()
                .getString(R.string.summary_percent, percent));
        h.b.barSummary.setProgressCompat(percent, false);

        // Use the category's own colour when it has one
        int colour = Color.parseColor("#1E6F5C");
        try {
            String hex = colours == null ? null : colours.get(r.category);
            if (hex != null) colour = Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            // keep the default colour
        }
        ViewCompat.setBackgroundTintList(h.b.viewSummaryColour, ColorStateList.valueOf(colour));
        h.b.barSummary.setIndicatorColor(colour);
    }

    @Override
    public int getItemCount() {
        return rows == null ? 0 : rows.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemSummaryBinding b;
        VH(ItemSummaryBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}