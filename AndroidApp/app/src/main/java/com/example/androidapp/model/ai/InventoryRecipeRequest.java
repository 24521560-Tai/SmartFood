package com.example.androidapp.model.ai;

import java.util.List;

public class InventoryRecipeRequest {
    public List<Integer> foodItemIds;

    public InventoryRecipeRequest(List<Integer> foodItemIds) {
        this.foodItemIds = foodItemIds;
    }
}