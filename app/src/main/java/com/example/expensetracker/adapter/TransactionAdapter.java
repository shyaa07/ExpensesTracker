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

// Sources:
// - RecyclerView, Adapter and ViewHolder pattern: HCI Worksheet 8
// - RecyclerView guide: https://developer.android.com/develop/ui/views/layout/recyclerview
// - View binding (ItemTransactionBinding): https://developer.android.com/topic/libraries/view-binding

// - Claude (AI tool): new card layout and bind code


/*
 * TransactionAdapter (J.I.Shamalee: Transactions feature)
 * The adapter is the "bridge" between the list of Transaction objects and the RecyclerView.
 * For every transaction it fills one card (item_transaction.xml) with the category icon,
 * note, date, amount, type and payment method, and it reports Edit and Delete taps
 * back to the screen that owns the list.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    // Callback interface: the adapter only reports the tap, and the Activity decides what to do
    // (open the edit form, or show the delete confirmation dialog)
    public interface OnItemActionListener {
        void onEdit(Transaction t);
        void onDelete(Transaction t);
    }

    // The data currently shown in the list (starts empty)
    private List<Transaction> list = new ArrayList<>();
    private final OnItemActionListener listener;

    public TransactionAdapter(OnItemActionListener listener) {
        this.listener = listener;
    }

    // Replaces the list with new data and tells the RecyclerView to redraw its rows
    public void setData(List<Transaction> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    // Called when the RecyclerView needs a new empty card: inflate the layout and wrap it in a ViewHolder
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding b = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    // Called for each visible row: copies one transaction's data into the card's views
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Transaction t = list.get(position);   // the transaction for this row
        boolean isIncome = "income".equals(t.type);

        // Basic text fields
        h.b.tvIcon.setText(iconFor(t.category));   // emoji that matches the category
        h.b.tvCategory.setText(t.category);
        h.b.tvNote.setText(t.note);
        h.b.tvDate.setText(t.date);

        // Green for income, red for expense (the type label below also says it in words,
        // so colour is never the only signal)
        int colorRes = isIncome ? R.color.income : R.color.expense;
        h.b.tvAmount.setTextColor(ContextCompat.getColor(h.itemView.getContext(), colorRes));
        // amount_format is a string resource with a placeholder, so the number is formatted
        // from strings.xml instead of being joined to text in the code
        h.b.tvAmount.setText(h.itemView.getContext()
                .getString(R.string.amount_format, t.amount));

        // Label under the amount: "Income" or "Expense", plus the payment method if there is one.
        // Older rows saved before payment methods existed have none, so they show only the type.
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

    // Tells the RecyclerView how many rows to draw
    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    // Picks an emoji for a category name; anything unknown gets the money bag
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

    // ViewHolder: keeps references to one card's views, so findViewById is not repeated while scrolling
    static class VH extends RecyclerView.ViewHolder {
        final ItemTransactionBinding b;
        VH(ItemTransactionBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}