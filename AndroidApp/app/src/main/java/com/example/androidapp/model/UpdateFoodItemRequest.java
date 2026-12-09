
package com.example.androidapp.model;

public class UpdateFoodItemRequest {
    private String name;
    private Integer categoryId;
    private double quantity;
    private String unit;
    private String expiryDate;
    private String note;

    public UpdateFoodItemRequest(
            String name,
            Integer categoryId,
            double quantity,
            String unit,
            String expiryDate,
            String note
    ) {
        this.name = name;
        this.categoryId = categoryId;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
        this.note = note;
    }
}
