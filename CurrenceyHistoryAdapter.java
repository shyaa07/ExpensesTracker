package com.example.expensetracker.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.databinding.ItemHistoryBinding;
import com.example.expensetracker.model.ConversionHistory;

import java.util.ArrayList;
import java.util.List;

// Pattern based on: HCI Worksheet 8 (RecyclerView, Adapter, ViewHolder)
// Source: Claude (AI tool), history list adapter
// Adapted by: <your name>. Changes: <what you changed>
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    // The Activity shows the confirmation dialog, the adapter only reports the tap
    public interface OnDeleteListener {
        void onDelete(ConversionHistory item);
    }

    private List<ConversionHistory> list = new ArrayList<>();
    private final OnDeleteListener listener;

    public HistoryAdapter(OnDeleteListener listener) {
        this.listener = listener;
    }

    public void setData(List<ConversionHistory> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryBinding b = ItemHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ConversionHistory item = list.get(position);
        Context ctx = h.itemView.getContext();

        h.b.tvPair.setText(ctx.getString(R.string.hist_pair_format, item.fromCurrency, item.toCurrency));
        h.b.tvDetail.setText(ctx.getString(R.string.hist_detail_format,
                item.amount, item.fromCurrency, item.result, item.toCurrency));
        h.b.tvDate.setText(item.date);

        h.b.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemHistoryBinding b;

        VH(ItemHistoryBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
