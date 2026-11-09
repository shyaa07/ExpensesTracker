package com.example.expensetracker.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.databinding.ItemTransactionBinding;
import com.example.expensetracker.model.Transaction;

import java.util.ArrayList;
import java.util.List;

// Pattern based on: HCI Worksheet 8 (RecyclerView, Adapter, ViewHolder)
// Source: Claude (AI tool), new card layout and bind code
// Adapted by: <your name>. Changes: <what you changed>
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    public interface OnItemActionListener {
        void onEdit(Transaction t);
        void onDelete(Transaction t);
    }

    private List<Transaction> list = new ArrayList<>();
    private final OnItemActionListener listener;

    public TransactionAdapter(OnItemActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Transaction> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding b = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Transaction t = list.get(position);
        boolean isIncome = "income".equals(t.type);

        h.b.tvIcon.setText(iconFor(t.category));
        h.b.tvCategory.setText(t.category);
        h.b.tvNote.setText(t.note);
        h.b.tvDate.setText(t.date);

        int colorRes = isIncome ? R.color.income : R.color.expense;
        h.b.tvAmount.setTextColor(ContextCompat.getColor(h.itemView.getContext(), colorRes));
        h.b.tvAmount.setText(h.itemView.getContext()
                .getString(R.string.amount_format, t.amount));
        String typeLabel = h.itemView.getContext()
                .getString(isIncome ? R.string.income : R.string.expense);
        if (t.paymentMethod == null || t.paymentMethod.isEmpty()) {
            h.b.tvType.setText(typeLabel);
        } else {
            h.b.tvType.setText(h.itemView.getContext()
                    .getString(R.string.type_with_method, typeLabel, t.paymentMethod));
        }

        // Pencil = edit, bin = delete (the Activity shows the confirmation dialog)
        h.b.btnEdit.setOnClickListener(v -> listener.onEdit(t));
        h.b.btnDelete.setOnClickListener(v -> listener.onDelete(t));
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    private String iconFor(String category) {
        if (category == null) return "💰";
        switch (category.toLowerCase()) {
            case "food":      return "🍔";
            case "groceries": return "🛒";
            case "transport": return "🚌";
            case "bills":     return "🧾";
            case "salary":    return "💼";
            case "shopping":  return "🛍️";
            default:          return "💰";
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemTransactionBinding b;
        VH(ItemTransactionBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}