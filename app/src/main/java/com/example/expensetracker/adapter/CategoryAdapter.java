package com.example.expensetracker.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.databinding.ItemCategoryBinding;
import com.example.expensetracker.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Source: OpenAI ChatGPT assistance.
// Adapted by: Divakar. Record your own changes.
public class CategoryAdapter
        extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface Listener {
        void onEdit(Category category);
        void onDelete(Category category);
    }

    private final List<Category> categories = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitCategories(List<Category> updatedCategories) {
        categories.clear();

        if (updatedCategories != null) {
            categories.addAll(updatedCategories);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CategoryViewHolder holder,
            int position
    ) {
        Category category = categories.get(position);

        holder.binding.categoryName.setText(category.name);

        int colour;

        try {
            colour = Color.parseColor(category.colour);
        } catch (IllegalArgumentException exception) {
            colour = Color.GRAY;
        }

        float density = holder.itemView.getResources()
                .getDisplayMetrics().density;

        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.RECTANGLE);
        badge.setCornerRadius(14 * density);
        badge.setColor(
                ColorUtils.blendARGB(colour, Color.WHITE, 0.85f)
        );

        holder.binding.categoryColour.setBackground(badge);
        holder.binding.categoryColour.setText(iconFor(category.name));
        holder.binding.categoryColour.setTextColor(colour);

        holder.binding.categoryEditButton.setContentDescription(
                holder.itemView.getContext().getString(
                        R.string.category_edit_named,
                        category.name
                )
        );

        holder.binding.categoryDeleteButton.setContentDescription(
                holder.itemView.getContext().getString(
                        R.string.category_delete_named,
                        category.name
                )
        );

        holder.binding.categoryEditButton.setOnClickListener(
                view -> listener.onEdit(category)
        );

        holder.binding.categoryDeleteButton.setOnClickListener(
                view -> listener.onDelete(category)
        );
    }

    private String iconFor(String name) {
        String lower = name.toLowerCase(Locale.ROOT);

        if (lower.contains("food") || lower.contains("dining")) {
            return "🍴";
        }

        if (lower.contains("transport") || lower.contains("travel")) {
            return "🚗";
        }

        if (lower.contains("entertainment")) {
            return "🎬";
        }

        if (lower.contains("housing") || lower.contains("rent")) {
            return "🏠";
        }

        if (lower.contains("health")) {
            return "❤";
        }

        if (lower.contains("shopping")) {
            return "🛍";
        }

        if (lower.contains("bill")) {
            return "🧾";
        }

        String trimmed = name.trim();

        return trimmed.isEmpty()
                ? "•"
                : trimmed.substring(
                0,
                trimmed.offsetByCodePoints(0, 1)
        ).toUpperCase(Locale.ROOT);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}