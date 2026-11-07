package com.example.expensetracker.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.expensetracker.R;
import com.example.expensetracker.databinding.TransactionItemBinding;
import com.example.expensetracker.model.Transaction;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Pattern based on: HCI Worksheet 8 (RecyclerView, Adapter, ViewHolder)
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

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
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TransactionItemBinding b = TransactionItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction t = list.get(position);
        TransactionItemBinding b = holder.binding;

        b.tvCategory.setText(t.category);
        b.tvNote.setText(t.note);
        b.tvDate.setText(t.date);

        boolean isIncome = "income".equals(t.type);
        String sign = isIncome ? "+ " : "- ";
        b.tvAmount.setText(sign + String.format(Locale.US, "Rs. %.2f", t.amount));
        b.tvAmount.setTextColor(ContextCompat.getColor(b.getRoot().getContext(),
                isIncome ? R.color.income : R.color.expense));

        b.btnEdit.setOnClickListener(v -> listener.onEdit(t));
        b.btnDelete.setOnClickListener(v -> listener.onDelete(t));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        final TransactionItemBinding binding;

        TransactionViewHolder(TransactionItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}