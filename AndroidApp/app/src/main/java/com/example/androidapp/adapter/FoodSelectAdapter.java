package com.example.androidapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.androidapp.R;
import com.example.androidapp.model.FoodItemResponse;
import com.google.android.material.card.MaterialCardView;
import com.example.androidapp.api.ApiClient;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class FoodSelectAdapter
        extends RecyclerView.Adapter<FoodSelectAdapter.FoodViewHolder> {

    // Báo cho Fragment biết số nguyên liệu đã chọn thay đổi
    public interface OnSelectionChangedListener {
        void onSelectionChanged(int selectedCount);
    }

    private final List<FoodItemResponse> items = new ArrayList<>();
    // Các thực phẩm đang được chọn (giữ nguyên khi lọc / tìm kiếm)
    private final Set<FoodItemResponse> selected = new LinkedHashSet<>();
    private final OnSelectionChangedListener listener;

    public FoodSelectAdapter(OnSelectionChangedListener listener) {
        this.listener = listener;
    }

    // ===== Hàm cho Fragment gọi =====

    public void setItems(List<FoodItemResponse> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public void clearSelection() {
        selected.clear();
        notifyDataSetChanged();
        notifySelectionChanged();
    }

    public int getSelectedCount() {
        return selected.size();
    }

    public List<FoodItemResponse> getSelectedItems() {
        return new ArrayList<>(selected);
    }

    private void notifySelectionChanged() {
        if (listener != null) {
            listener.onSelectionChanged(selected.size());
        }
    }

    // ===== Adapter =====

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_select, parent, false);

        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull FoodViewHolder holder, int position) {

        FoodItemResponse food = items.get(position);

        holder.txtFoodName.setText(food.getName());
        holder.txtCategory.setText(food.getCategoryName());

        // Số lượng hiện có
        double quantity = food.getQuantity();
        String quantityText;

        if (quantity == Math.floor(quantity)) {
            quantityText = String.valueOf((long) quantity);
        } else {
            quantityText = String.valueOf(quantity);
        }

        holder.txtQuantity.setText(
                "Hiện có: " + quantityText + " " + food.getUnit()
        );

        // Hạn sử dụng
        boolean expired = bindExpiry(holder, food);

        // Ảnh
        bindImage(holder, food);

        // Trạng thái chọn
        boolean isSelected = selected.contains(food);
        holder.cbSelect.setChecked(isSelected);
        applyCardStyle(holder.cardFoodSelect, isSelected);

        // Thực phẩm quá hạn: làm mờ, không cho chọn
        holder.itemView.setAlpha(expired ? 0.5f : 1f);

        holder.itemView.setOnClickListener(v -> {
            if (expired) {
                Toast.makeText(
                        v.getContext(),
                        "Thực phẩm đã quá hạn, không thể chọn",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (selected.contains(food)) {
                selected.remove(food);
            } else {
                selected.add(food);
            }

            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                notifyItemChanged(pos);
            }
            notifySelectionChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Viền xanh + nền xanh nhạt khi được chọn
    private void applyCardStyle(MaterialCardView card, boolean isSelected) {
        if (isSelected) {
            card.setStrokeColor(0xFFA5D6A7);
            card.setCardBackgroundColor(0xFFF1F8F2);
        } else {
            card.setStrokeColor(0xFFE0E0E0);
            card.setCardBackgroundColor(0xFFFFFFFF);
        }
    }

    // Trả về true nếu thực phẩm đã quá hạn
    private boolean bindExpiry(FoodViewHolder holder, FoodItemResponse food) {
        try {
            String date = food.getExpiryDate().substring(0, 10);
            LocalDate expiryDate = LocalDate.parse(date);
            long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);

            if (days < 0) {
                holder.txtExpiry.setText("Quá hạn " + Math.abs(days) + " ngày");
                holder.txtExpiry.setTextColor(0xFFD32F2F);
                return true;

            } else if (days == 0) {
                holder.txtExpiry.setText("Hết hạn hôm nay");
                holder.txtExpiry.setTextColor(0xFFD32F2F);

            } else {
                holder.txtExpiry.setText("Còn " + days + " ngày");
                holder.txtExpiry.setTextColor(days <= 3 ? 0xFFFF9800 : 0xFF2E7D32);
            }

        } catch (Exception e) {
            holder.txtExpiry.setText("Chưa rõ hạn");
            holder.txtExpiry.setTextColor(0xFF78909C);
        }
        return false;
    }

    private void bindImage(FoodViewHolder holder, FoodItemResponse food) {
        String imageUrl = food.getImageUrl();

        if (imageUrl != null && !imageUrl.isEmpty()) {

            // Đường dẫn ảnh lưu trên Backend (giống adapter kho)
            if (imageUrl.startsWith("/")) {
                imageUrl = ApiClient.BASE_URL + imageUrl.substring(1);
            }

            Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .into(holder.imgFood);

        } else {
            holder.imgFood.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardFoodSelect;
        ImageView imgFood;
        TextView txtFoodName, txtCategory, txtQuantity, txtExpiry;
        CheckBox cbSelect;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);

            cardFoodSelect = itemView.findViewById(R.id.cardFoodSelect);
            imgFood = itemView.findViewById(R.id.imgFood);
            txtFoodName = itemView.findViewById(R.id.txtFoodName);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtQuantity = itemView.findViewById(R.id.txtQuantity);
            txtExpiry = itemView.findViewById(R.id.txtExpiry);
            cbSelect = itemView.findViewById(R.id.cbSelect);
        }
    }
}