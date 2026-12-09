
package com.example.androidapp.model.ai;

public class AiRecipeHistoryResponse {

    public int id;

    public String recipeName;
    public String description;
    public String mode;

    public int servings;
    public String difficulty;

    public int preparationTime;
    public int cookingTime;

    public boolean isFavorite;

    public String createdAt;

    // Tổng thời gian chuẩn bị và nấu
    public int getTotalTime() {
        return preparationTime + cookingTime;
    }
}
