
package com.example.androidapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidapp.R;
import com.example.androidapp.api.AiRecipeApi;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.model.ai.AiRecipeResponse;
import com.example.androidapp.model.ai.CustomRecipeRequest;
import com.example.androidapp.model.ai.InventoryRecipeRequest;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiResultActivity extends AppCompatActivity {

    private TextView tvDishName;
    private TextView chipTime;
    private TextView chipDifficulty;
    private TextView chipServings;
    private TextView tvDishDescription;

    private MaterialButton btnViewDetail;
    private MaterialButton btnSuggestAgain;

    private AiRecipeResponse recipe;

    private AiRecipeApi aiRecipeApi;
    private AiLoadingDialog loadingDialog;

    private String requestMode;
    private String customPrompt;
    private ArrayList<Integer> foodItemIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_result);

        bindViews();

        aiRecipeApi = ApiClient.getAiRecipeApi(this);
        loadingDialog = new AiLoadingDialog(this);

        // Lấy lại thông tin yêu cầu ban đầu.
        requestMode = getIntent().getStringExtra("requestMode");
        customPrompt = getIntent().getStringExtra("customPrompt");
        foodItemIds = getIntent().getIntegerArrayListExtra("foodItemIds");

        loadRecipe();
        setupButtons();
    }

    private void bindViews() {
        tvDishName = findViewById(R.id.tvDishName);
        chipTime = findViewById(R.id.chipTime);
        chipDifficulty = findViewById(R.id.chipDifficulty);
        chipServings = findViewById(R.id.chipServings);
        tvDishDescription = findViewById(R.id.tvDishDescription);

        btnViewDetail = findViewById(R.id.btnViewDetail);
        btnSuggestAgain = findViewById(R.id.btnSuggestAgain);
    }

    private void loadRecipe() {
        String recipeJson = getIntent().getStringExtra("recipeJson");

        if (recipeJson == null || recipeJson.isEmpty()) {
            Toast.makeText(
                    this,
                    "Không tìm thấy dữ liệu món ăn",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        try {
            recipe = new Gson().fromJson(
                    recipeJson,
                    AiRecipeResponse.class
            );

            if (recipe == null) {
                throw new Exception("Dữ liệu món ăn không hợp lệ");
            }

            displayRecipe();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Lỗi đọc dữ liệu món ăn: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

            finish();
        }
    }

    private void displayRecipe() {
        tvDishName.setText(recipe.recipeName != null
                ? recipe.recipeName
                : "Món ăn gợi ý");

        int totalTime = recipe.preparationTime + recipe.cookingTime;

        chipTime.setText(totalTime + " phút");

        chipDifficulty.setText(translateDifficulty(recipe.difficulty));

        chipServings.setText(recipe.servings + " người");

        tvDishDescription.setText(
                recipe.description != null
                        ? recipe.description
                        : "Chưa có mô tả cho món ăn này."
        );
    }

    private String translateDifficulty(String difficulty) {
        if (difficulty == null) {
            return "Chưa xác định";
        }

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

    private void setupButtons() {

        // Mở màn hình chi tiết món ăn.
        btnViewDetail.setOnClickListener(v -> {
            if (recipe == null) {
                Toast.makeText(
                        this,
                        "Không có dữ liệu món ăn",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String recipeJson = new Gson().toJson(recipe);

            Intent intent = new Intent(
                    AiResultActivity.this,
                    DetailRecipeActivity.class
            );

            intent.putExtra("recipeJson", recipeJson);

            startActivity(intent);
        });

        // Gợi ý một món ăn khác.
        btnSuggestAgain.setOnClickListener(v -> suggestAnotherRecipe());
    }

    private void suggestAnotherRecipe() {

        if (loadingDialog.isShowing()) {
            return;
        }

        btnSuggestAgain.setEnabled(false);

        loadingDialog.show();

        if ("custom".equalsIgnoreCase(requestMode)) {

            if (customPrompt == null || customPrompt.trim().isEmpty()) {
                finishLoading();

                Toast.makeText(
                        this,
                        "Không tìm thấy nội dung yêu cầu ban đầu",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            CustomRecipeRequest request =
                    new CustomRecipeRequest(customPrompt);

            aiRecipeApi.suggestCustom(request)
                    .enqueue(new Callback<AiRecipeResponse>() {
                        @Override
                        public void onResponse(
                                Call<AiRecipeResponse> call,
                                Response<AiRecipeResponse> response) {

                            handleRecipeResponse(response);
                        }

                        @Override
                        public void onFailure(
                                Call<AiRecipeResponse> call,
                                Throwable t) {

                            handleApiFailure(t);
                        }
                    });

        } else if ("inventory".equalsIgnoreCase(requestMode)) {

            if (foodItemIds == null || foodItemIds.isEmpty()) {
                finishLoading();

                Toast.makeText(
                        this,
                        "Không tìm thấy danh sách thực phẩm đã chọn",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            InventoryRecipeRequest request =
                    new InventoryRecipeRequest(foodItemIds);

            aiRecipeApi.suggestFromInventory(request)
                    .enqueue(new Callback<AiRecipeResponse>() {
                        @Override
                        public void onResponse(
                                Call<AiRecipeResponse> call,
                                Response<AiRecipeResponse> response) {

                            handleRecipeResponse(response);
                        }

                        @Override
                        public void onFailure(
                                Call<AiRecipeResponse> call,
                                Throwable t) {

                            handleApiFailure(t);
                        }
                    });

        } else {
            finishLoading();

            Toast.makeText(
                    this,
                    "Không xác định được chế độ gợi ý món ăn",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void handleRecipeResponse(Response<AiRecipeResponse> response) {

        finishLoading();

        if (response.isSuccessful() && response.body() != null) {

            // Chỉ thay món ăn hiện tại khi nhận được kết quả hợp lệ.
            recipe = response.body();

            displayRecipe();

            Toast.makeText(
                    this,
                    "Đã tạo món ăn mới!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {
            String errorMessage = "Không thể tạo món ăn mới";

            if (response.errorBody() != null) {
                try {
                    errorMessage += ": " + response.errorBody().string();
                } catch (Exception ignored) {
                }
            }

            Toast.makeText(
                    this,
                    errorMessage,
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void handleApiFailure(Throwable t) {

        finishLoading();

        Toast.makeText(
                this,
                "Lỗi kết nối: " + t.getMessage(),
                Toast.LENGTH_LONG
        ).show();
    }

    private void finishLoading() {

        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }

        btnSuggestAgain.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }

        super.onDestroy();
    }
}
