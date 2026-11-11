package com.example.expensetracker.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.databinding.ItemCategoryBinding;
import com.example.expensetracker.model.Category;
import java.util.ArrayList;
import java.util.List;

// Pattern based on: HCI Worksheet 8 (RecyclerView, Adapter, ViewHolder)
// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface Listener {
        void onEdit(Category c);
        void onDelete(Category c);
    }

    private List<Category> list = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setData(List<Category> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Category c = list.get(position);
        h.b.tvCategoryName.setText(c.name);
        h.b.tvCategoryIcon.setText(CategoryIcons.emojiFor(c.name));

        // Default to the app's primary colour if the stored text is not a valid colour
        int colour = ContextCompat.getColor(h.itemView.getContext(), R.color.primary);
        try {
            if (c.colour != null) colour = Color.parseColor(c.colour);
        } catch (IllegalArgumentException e) {
            // keep the default
        }
        // Solid colour on the top bar, soft 18% version behind the icon
        ViewCompat.setBackgroundTintList(h.b.viewCategoryColour, ColorStateList.valueOf(colour));
        ViewCompat.setBackgroundTintList(h.b.tvCategoryIcon,
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(colour, 46)));

        h.b.btnCategoryEdit.setOnClickListener(v -> listener.onEdit(c));
        h.b.btnCategoryDelete.setOnClickListener(v -> listener.onDelete(c));
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemCategoryBinding b;
        VH(ItemCategoryBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}