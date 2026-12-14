package com.example.androidapp.model.ai;

import java.util.List;

public class AiRecipeResponse {
    public boolean success;
    public String message;
    public int id;
    public boolean isFavorite;
    public String recipeName;
    public String description;

    public int servings;
    public String difficulty;

    public int preparationTime;
    public int cookingTime;

    public List<AiIngredientResponse> ingredients;
    public List<AiRecipeStepResponse> steps;
}