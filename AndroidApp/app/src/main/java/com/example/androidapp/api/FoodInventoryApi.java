
package com.example.androidapp.api;

import com.example.androidapp.model.FoodItemResponse;
import com.example.androidapp.model.UpdateFoodItemRequest;
import com.example.androidapp.model.UpdateFoodItemResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface FoodInventoryApi {

    @GET("api/FoodItems")
    Call<List<FoodItemResponse>> getMyFoodItems();

    @GET("api/FoodItems/{id}")
    Call<FoodItemResponse> getFoodItemById(@Path("id") int id);

    @DELETE("api/FoodItems/{id}")
    Call<Void> deleteFoodItem(@Path("id") int id);

    @PUT("api/FoodItems/{id}")
    Call<UpdateFoodItemResponse> updateFoodItem(
            @Path("id") int id,
            @Body UpdateFoodItemRequest request
    );
}
