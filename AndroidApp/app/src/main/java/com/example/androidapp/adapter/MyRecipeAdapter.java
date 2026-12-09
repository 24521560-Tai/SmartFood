package com.example.androidapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.model.ai.AiRecipeHistoryResponse;

import java.util.ArrayList;
import java.util.List;

public class MyRecipeAdapter extends RecyclerView.Adapter<MyRecipeAdapter.RecipeViewHolder> {

    public interface OnRecipeClickListener {
        void onRecipeClick(AiRecipeHistoryResponse recipe);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(AiRecipeHistoryResponse recipe, int position);
    }

    private final List<AiRecipeHistoryResponse> recipes = new ArrayList<>();

    private final OnRecipeClickListener recipeClickListener;
    private final OnFavoriteClickListener favoriteClickListener;

    public MyRecipeAdapter(
            OnRecipeClickListener recipeClickListener,
            OnFavoriteClickListener favoriteClickListener
    ) {
        this.recipeClickListener = recipeClickListener;
        this.favoriteClickListener = favoriteClickListener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_recipe, parent, false);

        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecipeViewHolder holder,
            int position
    ) {
        AiRecipeHistoryResponse recipe = recipes.get(position);

        // Tên món
        holder.tvRecipeName.setText(recipe.recipeName);

        // Mô tả
        if (recipe.description != null && !recipe.description.trim().isEmpty()) {
            holder.tvRecipeDescription.setText(recipe.description);
            holder.tvRecipeDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvRecipeDescription.setVisibility(View.GONE);
        }

        // Tổng thời gian
        holder.tvRecipeTime.setText(recipe.getTotalTime() + " phút");

        // Độ khó
        holder.tvRecipeDifficulty.setText(getDifficultyText(recipe.difficulty));

        // Số khẩu phần
        holder.tvRecipeServings.setText(recipe.servings + " khẩu phần");

        // Trạng thái yêu thích
        if (recipe.isFavorite) {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite);
            holder.btnFavorite.setContentDescription("Bỏ yêu thích");
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
            holder.btnFavorite.setContentDescription("Thêm vào yêu thích");
        }

        // Nhấn vào thẻ để xem chi tiết
        holder.itemView.setOnClickListener(v -> {
            if (recipeClickListener != null) {
                recipeClickListener.onRecipeClick(recipe);
            }
        });

        // Nhấn tim không mở trang chi tiết
        holder.btnFavorite.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION
                    && favoriteClickListener != null) {

                favoriteClickListener.onFavoriteClick(
                        recipes.get(currentPosition),
                        currentPosition
                );
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    // Cập nhật danh sách công thức
    public void setRecipes(List<AiRecipeHistoryResponse> newRecipes) {
        recipes.clear();

        if (newRecipes != null) {
            recipes.addAll(newRecipes);
        }

        notifyDataSetChanged();
    }

    // Cập nhật trạng thái yêu thích của một món
    public void updateFavorite(int position, boolean isFavorite) {
        if (position < 0 || position >= recipes.size()) {
            return;
        }

        recipes.get(position).isFavorite = isFavorite;
        notifyItemChanged(position);
    }

    private String getDifficultyText(String difficulty) {
        if (difficulty == null) return "Chưa rõ";

        switch (difficulty.toLowerCase()) {
            case "easy":
                return "Dễ";

            case "medium":
            case "moderate":
                return "Trung bình";

            case "hard":
            case "difficult":
                return "Khó";

            default:
                return difficulty;
        }
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {

        TextView tvRecipeName;
        TextView tvRecipeDescription;
        TextView tvRecipeTime;
        TextView tvRecipeDifficulty;
        TextView tvRecipeServings;
        ImageView btnFavorite;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvRecipeDescription = itemView.findViewById(R.id.tvRecipeDescription);
            tvRecipeTime = itemView.findViewById(R.id.tvRecipeTime);
            tvRecipeDifficulty = itemView.findViewById(R.id.tvRecipeDifficulty);
            tvRecipeServings = itemView.findViewById(R.id.tvRecipeServings);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}
