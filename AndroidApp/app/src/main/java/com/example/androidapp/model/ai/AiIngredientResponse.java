package com.example.androidapp.model.ai;

public class AiIngredientResponse {
    public Integer foodItemId;
    public String foodName;
    public Double quantity;
    public String unit;
    public String ingredientType;

    public Boolean isFromInventory;
    public Double availableQuantity;
    public Double missingQuantity;
    public String inventoryStatus;
}