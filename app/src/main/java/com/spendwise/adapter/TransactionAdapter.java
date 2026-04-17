package com.spendwise.adapter;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.spendwise.R;
import com.spendwise.model.Transaction;
import java.util.*;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnEditListener { void onEdit(Transaction e); }
    public interface OnDeleteListener { void onDelete(Transaction e); }

    private final List<Transaction> items = new ArrayList<>();
    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    public TransactionAdapter(List<Transaction> initialList, OnEditListener edit, OnDeleteListener delete) {
        this.items.addAll(initialList);
        this.editListener = edit;
        this.deleteListener = delete;
    }

    // ✅ FIXED METHOD
    public void setData(List<Transaction> newList) {
        items.clear();
        items.addAll(newList);
        notifyDataSetChanged();
    }

    public Transaction getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Transaction e = items.get(position);
        boolean isIncome = "INCOME".equals(e.getType());

        h.tvTitle.setText(e.getTitle());

        h.tvCategory.setText(
                e.getCategory() +
                        (e.getTag() != null && !e.getTag().isEmpty() ? " · " + e.getTag() : "")
        );

        h.tvDate.setText(e.getDate() != null ? e.getDate() : "");

        h.tvAmount.setText(
                (isIncome ? "+" : "-") + "Rs. " + String.format("%,.2f", e.getAmount())
        );

        h.tvAmount.setTextColor(Color.parseColor(isIncome ? "#34d399" : "#fb7185"));

        h.tvType.setText(e.getType());
        h.tvType.setTextColor(Color.parseColor(isIncome ? "#34d399" : "#fb7185"));

        h.itemView.setOnClickListener(v -> editListener.onEdit(e));
        h.itemView.setOnLongClickListener(v -> {
            deleteListener.onDelete(e);
            return true;
        });
        h.itemView.setScaleX(0.9f);
        h.itemView.setScaleY(0.9f);
        h.itemView.setAlpha(0f);

        h.itemView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(200)
                .start();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDate, tvAmount, tvType;

        ViewHolder(View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvDate = v.findViewById(R.id.tvDate);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvType = v.findViewById(R.id.tvType);
        }
    }
}