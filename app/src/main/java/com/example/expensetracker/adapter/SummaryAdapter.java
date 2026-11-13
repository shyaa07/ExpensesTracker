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

// Sources:
// - RecyclerView, Adapter and ViewHolder pattern: HCI Worksheet 8
// - RecyclerView guide: https://developer.android.com/develop/ui/views/layout/recyclerview
// - View binding (ItemSummaryBinding): https://developer.android.com/topic/libraries/view-binding
// - Progress indicator (setProgressCompat, setIndicatorColor):
//   https://m3.material.io/components/progress-indicators/overview
// - Claude (AI tool): adapter and bind code


/*
 * SummaryAdapter
 * Fills a RecyclerView with one row per category showing the category name, its total amount,
 * its share of all spending as a percentage, and a coloured progress bar.
 * The data comes from the query that adds up expenses per category (CategoryTotal).
 */
public class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.VH> {

    // One item per category: the category name and the amount spent in it
    private List<CategoryTotal> rows = new ArrayList<>();
    private Map<String, String> colours;   // category name to hex colour
    private double total;                  // total of all categories, used to work out percentages

    // Gives the adapter new data and redraws the list
    public void setData(List<CategoryTotal> rows, Map<String, String> colours, double total) {
        this.rows = rows;
        this.colours = colours;
        this.total = total;
        notifyDataSetChanged();
    }

    // Creates one empty row from the item_summary layout
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemSummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    // Fills one row with the data for its category
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CategoryTotal r = rows.get(position);
        // This category's share of all spending, rounded to a whole number (0 if nothing is spent)
        int percent = total > 0 ? (int) Math.round(r.total / total * 100) : 0;

        h.b.tvSummaryName.setText(r.category);
        h.b.tvSummaryAmount.setText(h.itemView.getContext()
                .getString(R.string.amount_format, r.total));
        h.b.tvSummaryPercent.setText(h.itemView.getContext()
                .getString(R.string.summary_percent, percent));
        h.b.barSummary.setProgressCompat(percent, false);   // false = no animation

        // Use the category's own colour when it has one
        int colour = Color.parseColor("#1E6F5C");   // default green if the category has no colour
        try {
            String hex = colours == null ? null : colours.get(r.category);
            if (hex != null) colour = Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            // keep the default colour (the saved text was not a valid colour code)
        }
        // Colour the small dot and the progress bar with the category colour
        ViewCompat.setBackgroundTintList(h.b.viewSummaryColour, ColorStateList.valueOf(colour));
        h.b.barSummary.setIndicatorColor(colour);
    }

    // Number of rows to draw
    @Override
    public int getItemCount() {
        return rows == null ? 0 : rows.size();
    }

    // Holds the views of one row so they are not looked up again while scrolling
    static class VH extends RecyclerView.ViewHolder {
        final ItemSummaryBinding b;
        VH(ItemSummaryBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}