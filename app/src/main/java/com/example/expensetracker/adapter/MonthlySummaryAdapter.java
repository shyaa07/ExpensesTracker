package com.example.expensetracker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.model.CategoryTotal;

import java.util.ArrayList;
import java.util.List;

public class MonthlySummaryAdapter extends RecyclerView.Adapter<
        MonthlySummaryAdapter.SummaryViewHolder> {

    private final List<CategoryTotal> items = new ArrayList<>();

    public void submitItems(List<CategoryTotal> updatedItems) {
        items.clear();

        if (updatedItems != null) {
            items.addAll(updatedItems);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SummaryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_summary_category,
                        parent,
                        false
                );

        return new SummaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull SummaryViewHolder holder,
            int position
    ) {
        CategoryTotal item = items.get(position);

        String name = item.category;

        if (name == null || name.trim().isEmpty()) {
            name = holder.itemView.getContext().getString(
                    R.string.summary_uncategorised
            );
        }

        holder.nameText.setText(name);

        holder.amountText.setText(
                holder.itemView.getContext().getString(
                        R.string.amount_format,
                        item.total
                )
        );
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SummaryViewHolder extends RecyclerView.ViewHolder {

        final TextView nameText;
        final TextView amountText;

        SummaryViewHolder(View view) {
            super(view);

            nameText = view.findViewById(
                    R.id.summaryCategoryName
            );

            amountText = view.findViewById(
                    R.id.summaryCategoryAmount
            );
        }
    }
}