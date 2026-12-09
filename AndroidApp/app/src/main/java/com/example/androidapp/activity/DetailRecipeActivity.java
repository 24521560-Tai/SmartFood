
package com.example.androidapp.activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.adapter.IngredientAdapter;
import com.example.androidapp.api.AiRecipeApi;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.model.ai.AiRecipeResponse;
import com.example.androidapp.adapter.RecipeStepAdapter;
import com.google.gson.Gson;
import com.example.androidapp.R;

import android.view.WindowManager;
import android.os.Build;
import android.widget.ImageView;

import com.google.android.material.card.MaterialCardView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailRecipeActivity extends AppCompatActivity {

    private TextView tvRecipeName;
    private TextView tvRecipeDescription;
    private TextView tvCookTime;
    private TextView tvDifficulty;
    private TextView tvServings;

    private RecyclerView rvIngredients;
    private IngredientAdapter ingredientAdapter;

    private AiRecipeResponse recipe;

    private RecyclerView rvSteps;
    private RecipeStepAdapter stepAdapter;
    private MaterialCardView btnFavorite;
    private ImageView ivFavorite;;

    private AiRecipeApi aiRecipeApi;
    private boolean favoriteRequestInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Đảm bảo nội dung không bị đẩy lên phía sau thanh hệ thống
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(true);
        } else {
            getWindow().clearFlags(
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            );

            getWindow().getDecorView().setSystemUiVisibility(0);
        }

        setContentView(R.layout.activity_detail_recipe);

        initViews();

        // Nhận dữ liệu món ăn từ Activity trước.
        String recipeJson = getIntent().getStringExtra("recipeJson");

        if (recipeJson == null || recipeJson.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy dữ liệu món ăn",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            recipe = new Gson().fromJson(recipeJson, AiRecipeResponse.class);

            if (recipe == null) {
                throw new IllegalStateException("Recipe is null");
            }
            aiRecipeApi = ApiClient.getAiRecipeApi(this);

            updateFavoriteIcon();

            btnFavorite.setOnClickListener(v -> toggleFavorite());
            displayRecipeInfo();
            setupIngredients();
            setupSteps();

        } catch (Exception e) {
            Toast.makeText(this, "Không thể đọc dữ liệu món ăn",
                    Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        tvRecipeName = findViewById(R.id.tvRecipeName);
        tvRecipeDescription = findViewById(R.id.tvRecipeDescription);
        tvCookTime = findViewById(R.id.tvCookTime);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvServings = findViewById(R.id.tvServings);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        rvIngredients = findViewById(R.id.rvIngredients);
        rvSteps = findViewById(R.id.rvSteps);
        btnFavorite = findViewById(R.id.btnFavorite);
        ivFavorite = findViewById(R.id.ivFavorite);
    }

    private void displayRecipeInfo() {
        tvRecipeName.setText(recipe.recipeName != null
                ? recipe.recipeName : "Chưa có tên món ăn");

        tvRecipeDescription.setText(recipe.description != null
                ? recipe.description : "");

        int totalTime = recipe.preparationTime + recipe.cookingTime;
        tvCookTime.setText(totalTime + " phút");

        tvDifficulty.setText(translateDifficulty(recipe.difficulty));

        tvServings.setText(recipe.servings + " người");
    }

    private void setupIngredients() {
        rvIngredients.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvIngredients.setNestedScrollingEnabled(false);

        ingredientAdapter = new IngredientAdapter(recipe.ingredients);
        rvIngredients.setAdapter(ingredientAdapter);
    }
    private void updateFavoriteIcon() {
        if (recipe == null || ivFavorite == null) return;

        if (recipe.isFavorite) {
            // Đã yêu thích: trái tim đỏ
            ivFavorite.setImageResource(R.drawable.ic_favorite);
            ivFavorite.setContentDescription("Bỏ yêu thích");
        } else {
            // Chưa yêu thích: trái tim viền đen
            ivFavorite.setImageResource(R.drawable.ic_favorite_border);
            ivFavorite.setContentDescription("Thêm vào yêu thích");
        }
    }
    private void toggleFavorite() {
        if (recipe == null || recipe.id <= 0) {
            Toast.makeText(this,
                    "Không tìm thấy ID công thức",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (favoriteRequestInProgress) return;

        favoriteRequestInProgress = true;
        btnFavorite.setEnabled(false);

        Call<Void> call;

        if (recipe.isFavorite) {
            call = aiRecipeApi.removeFavorite(recipe.id);
        } else {
            call = aiRecipeApi.addFavorite(recipe.id);
        }

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(
                    Call<Void> call,
                    Response<Void> response
            ) {
                favoriteRequestInProgress = false;
                btnFavorite.setEnabled(true);

                if (response.isSuccessful()) {
                    recipe.isFavorite = !recipe.isFavorite;
                    updateFavoriteIcon();

                    String message = recipe.isFavorite
                            ? "Đã thêm vào yêu thích"
                            : "Đã bỏ yêu thích";

                    Toast.makeText(
                            DetailRecipeActivity.this,
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    Toast.makeText(
                            DetailRecipeActivity.this,
                            "Không thể cập nhật yêu thích",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                favoriteRequestInProgress = false;
                btnFavorite.setEnabled(true);

                if (call.isCanceled()) return;

                Toast.makeText(
                        DetailRecipeActivity.this,
                        "Lỗi kết nối: " + t.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
    private String translateDifficulty(String difficulty) {
        if (difficulty == null) return "Chưa xác định";

        switch (difficulty.trim().toLowerCase()) {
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
    private void setupSteps() {
        rvSteps.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvSteps.setNestedScrollingEnabled(false);

        stepAdapter = new RecipeStepAdapter(recipe.steps);
        rvSteps.setAdapter(stepAdapter);
    }
}
