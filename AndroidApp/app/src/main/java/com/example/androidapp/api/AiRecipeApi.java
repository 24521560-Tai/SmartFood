
package com.example.androidapp.api;

import com.example.androidapp.model.ai.AiRecipeResponse;
import com.example.androidapp.model.ai.AiRecipeHistoryResponse;
import com.example.androidapp.model.ai.CustomRecipeRequest;
import com.example.androidapp.model.ai.InventoryRecipeRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AiRecipeApi {

    // Gợi ý món ăn từ kho thực phẩm
    @POST("api/AiRecipe/inventory")
    Call<AiRecipeResponse> suggestFromInventory(
            @Body InventoryRecipeRequest request
    );

    // Gợi ý món ăn theo mô tả tùy chỉnh
    @POST("api/AiRecipe/custom")
    Call<AiRecipeResponse> suggestCustom(
            @Body CustomRecipeRequest request
    );

    // Lấy lịch sử công thức
    @GET("api/AiRecipe/history")
    Call<List<AiRecipeHistoryResponse>> getHistory();

    // Lấy danh sách công thức yêu thích
    @GET("api/AiRecipe/favorites")
    Call<List<AiRecipeHistoryResponse>> getFavorites();

    // Thêm công thức vào yêu thích
    @PUT("api/AiRecipe/{id}/favorite")
    Call<Void> addFavorite(
            @Path("id") int recipeId
    );

    // Xóa công thức khỏi yêu thích
    @DELETE("api/AiRecipe/{id}/favorite")
    Call<Void> removeFavorite(
            @Path("id") int recipeId
    );
    // Lấy chi tiết công thức theo ID
    @GET("api/AiRecipe/{id}")
    Call<AiRecipeResponse> getRecipeDetail(
            @Path("id") int recipeId
    );
}
