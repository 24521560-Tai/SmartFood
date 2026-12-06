package com.example.androidapp.adapter;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class CategoryChipAdapter
        extends RecyclerView.Adapter<CategoryChipAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(int position, String categoryName);
    }

    private final List<String> categories;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0; // 0 = "Tất cả"

    public CategoryChipAdapter(List<String> categories,
                               OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    // Đổi chip đang được chọn (dùng khi chọn từ nút ☰)
    public void setSelectedPosition(int position) {
        int old = selectedPosition;
        selectedPosition = position;
        notifyItemChanged(old);
        notifyItemChanged(selectedPosition);
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_chip, parent, false);

        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CategoryViewHolder holder, int position) {

        String name = categories.get(position);
        holder.txtCategoryName.setText(name);

        boolean selected = position == selectedPosition;

        if (selected) {
            holder.cardCategory.setCardBackgroundColor(0xFFC8E6C9);
            holder.txtCategoryName.setTypeface(null, Typeface.BOLD);
        } else {
            holder.cardCategory.setCardBackgroundColor(0xFFFFFFFF);
            holder.txtCategoryName.setTypeface(null, Typeface.NORMAL);
        }

        holder.cardCategory.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            setSelectedPosition(pos);

            if (listener != null) {
                listener.onCategoryClick(pos, categories.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardCategory;
        TextView txtCategoryName;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);

            cardCategory = itemView.findViewById(R.id.cardCategory);
            txtCategoryName = itemView.findViewById(R.id.txtCategoryName);
        }
    }
}