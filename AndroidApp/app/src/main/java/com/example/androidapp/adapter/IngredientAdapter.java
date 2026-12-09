
package com.example.androidapp.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.model.ai.AiIngredientResponse;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class IngredientAdapter
        extends RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder> {

    private final List<AiIngredientResponse> ingredients = new ArrayList<>();

    public IngredientAdapter(List<AiIngredientResponse> ingredients) {
        setIngredients(ingredients);
    }

    public void setIngredients(List<AiIngredientResponse> newIngredients) {
        ingredients.clear();

        if (newIngredients != null) {
            ingredients.addAll(newIngredients);
        }

        // Đưa nguyên liệu chính lên đầu danh sách.
        Collections.sort(ingredients, new Comparator<AiIngredientResponse>() {
            @Override
            public int compare(AiIngredientResponse a, AiIngredientResponse b) {
                boolean aMain = isMainIngredient(a);
                boolean bMain = isMainIngredient(b);

                if (aMain == bMain) return 0;

                return aMain ? -1 : 1;
            }
        });

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_ingredient, parent, false);

        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull IngredientViewHolder holder, int position) {

        AiIngredientResponse ingredient = ingredients.get(position);

        // Tên nguyên liệu
        holder.tvIngredientName.setText(
                ingredient.foodName != null ? ingredient.foodName : "Chưa có tên"
        );

        // Loại nguyên liệu
        holder.tvIngredientType.setText(
                translateIngredientType(ingredient.ingredientType)
        );

        // Số lượng cần dùng
        holder.tvRequiredQuantity.setText(
                "Cần dùng: " + formatQuantity(ingredient.quantity)
                        + " " + safeUnit(ingredient.unit)
        );

        // Mặc định ẩn thông tin đối chiếu để tránh dữ liệu từ ViewHolder cũ.
        holder.layoutInventoryComparison.setVisibility(View.GONE);
        holder.tvMissingQuantity.setVisibility(View.GONE);

        // Chỉ hiển thị đối chiếu khi nguyên liệu được lấy từ kho.
        if (Boolean.TRUE.equals(ingredient.isFromInventory)) {

            holder.layoutInventoryComparison.setVisibility(View.VISIBLE);

            holder.tvAvailableQuantity.setText(
                    "Trong kho: " + formatQuantity(ingredient.availableQuantity)
                            + " " + safeUnit(ingredient.unit)
            );

            boolean isInsufficient = isInsufficient(ingredient);

            if (isInsufficient) {
                holder.tvInventoryStatus.setText("Chưa đủ nguyên liệu");
                holder.tvInventoryStatus.setTextColor(
                        Color.parseColor("#D32F2F")
                );

                if (ingredient.missingQuantity != null
                        && ingredient.missingQuantity > 0) {

                    holder.tvMissingQuantity.setVisibility(View.VISIBLE);

                    holder.tvMissingQuantity.setText(
                            "Thiếu: " + formatQuantity(ingredient.missingQuantity)
                                    + " " + safeUnit(ingredient.unit)
                    );
                }

            } else {
                holder.tvInventoryStatus.setText("Đủ nguyên liệu");
                holder.tvInventoryStatus.setTextColor(
                        Color.parseColor("#2E7D32")
                );
            }
        }
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    // Kiểm tra nguyên liệu có phải nguyên liệu chính không.
    private static boolean isMainIngredient(AiIngredientResponse ingredient) {
        if (ingredient == null || ingredient.ingredientType == null) {
            return false;
        }

        String type = ingredient.ingredientType.trim().toLowerCase(Locale.ROOT);

        return type.contains("main")
                || type.contains("chinh");
    }

    // Chuyển loại nguyên liệu sang tiếng Việt.
    private String translateIngredientType(String type) {
        if (type == null) return "Nguyên liệu";

        String value = type.trim().toLowerCase(Locale.ROOT);

        if (value.contains("main") || value.contains("chinh")) {
            return "Nguyên liệu chính";
        }

        if (value.contains("seasoning")
                || value.contains("spice")
                || value.contains("gia vị")
                || value.contains("gia vi")) {
            return "Gia vị";
        }

        if (value.contains("support")
                || value.contains("phu")) {
            return "Nguyên liệu phụ";
        }

        return "Nguyên liệu";
    }

    // Kiểm tra tình trạng thiếu nguyên liệu.
    private boolean isInsufficient(AiIngredientResponse ingredient) {

        if (ingredient.missingQuantity != null
                && ingredient.missingQuantity > 0) {
            return true;
        }

        if (ingredient.inventoryStatus != null) {
            String status = ingredient.inventoryStatus
                    .trim().toLowerCase(Locale.ROOT);

            if (status.contains("insufficient")
                    || status.contains("not enough")
                    || status.contains("thiếu")
                    || status.contains("thieu")
                    || status.contains("không đủ")
                    || status.contains("khong du")) {
                return true;
            }

            if (status.contains("sufficient")
                    || status.contains("enough")
                    || status.equals("đủ")
                    || status.equals("du")) {
                return false;
            }
        }

        if (ingredient.quantity != null
                && ingredient.availableQuantity != null) {
            return ingredient.availableQuantity < ingredient.quantity;
        }

        return false;
    }

    private String formatQuantity(Double quantity) {
        if (quantity == null) return "—";

        return BigDecimal.valueOf(quantity)
                .stripTrailingZeros()
                .toPlainString();
    }

    private String safeUnit(String unit) {
        return unit != null ? unit : "";
    }

    static class IngredientViewHolder extends RecyclerView.ViewHolder {

        TextView tvIngredientName;
        TextView tvIngredientType;
        TextView tvRequiredQuantity;
        TextView tvAvailableQuantity;
        TextView tvInventoryStatus;
        TextView tvMissingQuantity;
        View layoutInventoryComparison;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);

            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvIngredientType = itemView.findViewById(R.id.tvIngredientType);
            tvRequiredQuantity = itemView.findViewById(R.id.tvRequiredQuantity);

            layoutInventoryComparison =
                    itemView.findViewById(R.id.layoutInventoryComparison);

            tvAvailableQuantity =
                    itemView.findViewById(R.id.tvAvailableQuantity);

            tvInventoryStatus =
                    itemView.findViewById(R.id.tvInventoryStatus);

            tvMissingQuantity =
                    itemView.findViewById(R.id.tvMissingQuantity);
        }
    }
}
