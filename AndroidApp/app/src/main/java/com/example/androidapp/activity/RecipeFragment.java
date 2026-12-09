
package com.example.androidapp.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.adapter.MyRecipeAdapter;
import com.example.androidapp.api.AiRecipeApi;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.model.ai.AiRecipeHistoryResponse;
import com.example.androidapp.model.ai.AiRecipeResponse;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeFragment extends Fragment {

    private MaterialButton btnRecent, btnFavorites;

    private TextView tvSectionTitle;
    private TextView tvRecipeCount;
    private TextView tvEmptyTitle;
    private TextView tvEmptyDescription;

    private RecyclerView rvRecipes;
    private View layoutEmpty;

    private MyRecipeAdapter adapter;
    private AiRecipeApi aiRecipeApi;

    private boolean showingFavorites = false;
    private boolean favoriteRequestInProgress = false;
    private boolean detailRequestInProgress = false;

    private final List<AiRecipeHistoryResponse> currentRecipes =
            new ArrayList<>();

    private Call<List<AiRecipeHistoryResponse>> currentListCall;
    private Call<Void> favoriteCall;
    private Call<AiRecipeResponse> detailCall;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(
                R.layout.activity_my_recipes,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState
    ) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);

        aiRecipeApi = ApiClient.getAiRecipeApi(requireContext());

        setupRecyclerView();
        setupTabButtons();

        updateTabUI();
        loadHistory();
    }

    private void initViews(View view) {

        btnRecent = view.findViewById(R.id.btnRecent);
        btnFavorites = view.findViewById(R.id.btnFavorites);

        tvSectionTitle = view.findViewById(R.id.tvSectionTitle);
        tvRecipeCount = view.findViewById(R.id.tvRecipeCount);

        tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle);
        tvEmptyDescription = view.findViewById(R.id.tvEmptyDescription);

        rvRecipes = view.findViewById(R.id.rvRecipes);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
    }

    private void setupRecyclerView() {

        adapter = new MyRecipeAdapter(
                // Nhấn vào công thức
                this::openRecipeDetail,

                // Nhấn nút yêu thích
                this::toggleFavorite
        );

        rvRecipes.setLayoutManager(
                new GridLayoutManager(requireContext(), 2)
        );

        rvRecipes.setAdapter(adapter);
    }

    private void setupTabButtons() {

        btnRecent.setOnClickListener(v -> {
            if (showingFavorites) {
                showingFavorites = false;
                updateTabUI();
                loadHistory();
            }
        });

        btnFavorites.setOnClickListener(v -> {
            if (!showingFavorites) {
                showingFavorites = true;
                updateTabUI();
                loadFavorites();
            }
        });
    }

    // Cập nhật giao diện hai tab
    private void updateTabUI() {

        if (showingFavorites) {

            btnFavorites.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#2E7D32")
                    )
            );

            btnFavorites.setTextColor(Color.WHITE);

            btnRecent.setBackgroundTintList(
                    ColorStateList.valueOf(Color.TRANSPARENT)
            );

            btnRecent.setTextColor(
                    Color.parseColor("#607D68")
            );

            tvSectionTitle.setText("Công thức yêu thích");

        } else {

            btnRecent.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#2E7D32")
                    )
            );

            btnRecent.setTextColor(Color.WHITE);

            btnFavorites.setBackgroundTintList(
                    ColorStateList.valueOf(Color.TRANSPARENT)
            );

            btnFavorites.setTextColor(
                    Color.parseColor("#607D68")
            );

            tvSectionTitle.setText("Công thức gần đây");
        }
    }

    // Lấy lịch sử công thức
    private void loadHistory() {

        if (currentListCall != null) {
            currentListCall.cancel();
        }

        currentListCall = aiRecipeApi.getHistory();

        currentListCall.enqueue(
                new Callback<List<AiRecipeHistoryResponse>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<AiRecipeHistoryResponse>> call,
                            @NonNull Response<List<AiRecipeHistoryResponse>> response
                    ) {
                        if (!isViewAvailable()) return;

                        if (response.isSuccessful()
                                && response.body() != null) {

                            displayRecipes(response.body());

                        } else {
                            showError("Không thể tải lịch sử công thức");
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<AiRecipeHistoryResponse>> call,
                            @NonNull Throwable t
                    ) {
                        if (call.isCanceled() || !isViewAvailable()) {
                            return;
                        }

                        showError("Lỗi kết nối: " + t.getMessage());
                    }
                }
        );
    }

    // Lấy danh sách yêu thích
    private void loadFavorites() {

        if (currentListCall != null) {
            currentListCall.cancel();
        }

        currentListCall = aiRecipeApi.getFavorites();

        currentListCall.enqueue(
                new Callback<List<AiRecipeHistoryResponse>>() {

                    @Override
                    public void onResponse(
                            @NonNull Call<List<AiRecipeHistoryResponse>> call,
                            @NonNull Response<List<AiRecipeHistoryResponse>> response
                    ) {
                        if (!isViewAvailable()) return;

                        if (response.isSuccessful()
                                && response.body() != null) {

                            displayRecipes(response.body());

                        } else {
                            showError("Không thể tải danh sách yêu thích");
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<List<AiRecipeHistoryResponse>> call,
                            @NonNull Throwable t
                    ) {
                        if (call.isCanceled() || !isViewAvailable()) {
                            return;
                        }

                        showError("Lỗi kết nối: " + t.getMessage());
                    }
                }
        );
    }

    // Hiển thị danh sách công thức
    private void displayRecipes(List<AiRecipeHistoryResponse> recipes) {

        currentRecipes.clear();

        if (recipes != null) {
            currentRecipes.addAll(recipes);
        }

        adapter.setRecipes(currentRecipes);

        tvRecipeCount.setText(currentRecipes.size() + " món");

        boolean isEmpty = currentRecipes.isEmpty();

        rvRecipes.setVisibility(
                isEmpty ? View.GONE : View.VISIBLE
        );

        layoutEmpty.setVisibility(
                isEmpty ? View.VISIBLE : View.GONE
        );

        if (isEmpty) {

            if (showingFavorites) {
                tvEmptyTitle.setText("Chưa có món yêu thích");

                tvEmptyDescription.setText(
                        "Nhấn vào biểu tượng trái tim để lưu món ăn bạn thích nhé."
                );

            } else {
                tvEmptyTitle.setText("Chưa có công thức nào");

                tvEmptyDescription.setText(
                        "Những món ăn bạn đã được AI gợi ý sẽ xuất hiện ở đây."
                );
            }
        }
    }

    // Thêm hoặc bỏ yêu thích
    private void toggleFavorite(
            AiRecipeHistoryResponse recipe,
            int position
    ) {

        if (favoriteRequestInProgress) {
            return;
        }

        favoriteRequestInProgress = true;

        boolean newFavoriteState = !recipe.isFavorite;

        favoriteCall = newFavoriteState
                ? aiRecipeApi.addFavorite(recipe.id)
                : aiRecipeApi.removeFavorite(recipe.id);

        favoriteCall.enqueue(new Callback<Void>() {

            @Override
            public void onResponse(
                    @NonNull Call<Void> call,
                    @NonNull Response<Void> response
            ) {
                favoriteRequestInProgress = false;

                if (!isViewAvailable()) return;

                if (response.isSuccessful()) {

                    recipe.isFavorite = newFavoriteState;

                    if (showingFavorites && !newFavoriteState) {
                        loadFavorites();
                    } else {
                        adapter.updateFavorite(position, newFavoriteState);
                    }

                    Toast.makeText(
                            requireContext(),
                            newFavoriteState
                                    ? "Đã thêm vào yêu thích"
                                    : "Đã bỏ yêu thích",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {
                    Toast.makeText(
                            requireContext(),
                            "Không thể cập nhật yêu thích",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<Void> call,
                    @NonNull Throwable t
            ) {
                favoriteRequestInProgress = false;

                if (call.isCanceled() || !isViewAvailable()) {
                    return;
                }

                Toast.makeText(
                        requireContext(),
                        "Lỗi kết nối khi cập nhật yêu thích",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // Lấy chi tiết công thức rồi mở DetailRecipeActivity
    private void openRecipeDetail(AiRecipeHistoryResponse recipe) {

        if (detailRequestInProgress) {
            return;
        }

        detailRequestInProgress = true;

        detailCall = aiRecipeApi.getRecipeDetail(recipe.id);

        detailCall.enqueue(new Callback<AiRecipeResponse>() {

            @Override
            public void onResponse(
                    @NonNull Call<AiRecipeResponse> call,
                    @NonNull Response<AiRecipeResponse> response
            ) {
                detailRequestInProgress = false;

                if (!isViewAvailable()) return;

                if (response.isSuccessful() && response.body() != null) {

                    String recipeJson = new Gson().toJson(response.body());

                    Intent intent = new Intent(
                            requireContext(),
                            DetailRecipeActivity.class
                    );

                    intent.putExtra("recipeJson", recipeJson);

                    startActivity(intent);

                } else {
                    Toast.makeText(
                            requireContext(),
                            "Không thể tải chi tiết công thức",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<AiRecipeResponse> call,
                    @NonNull Throwable t
            ) {
                detailRequestInProgress = false;

                if (call.isCanceled() || !isViewAvailable()) {
                    return;
                }

                Toast.makeText(
                        requireContext(),
                        "Lỗi kết nối khi tải công thức",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void showError(String message) {
        if (!isViewAvailable()) return;

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    // Kiểm tra Fragment còn hoạt động và có View
    private boolean isViewAvailable() {
        return isAdded() && getView() != null;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (currentListCall != null) {
            currentListCall.cancel();
            currentListCall = null;
        }

        if (favoriteCall != null) {
            favoriteCall.cancel();
            favoriteCall = null;
        }

        if (detailCall != null) {
            detailCall.cancel();
            detailCall = null;
        }

        favoriteRequestInProgress = false;
        detailRequestInProgress = false;

        if (rvRecipes != null) {
            rvRecipes.setAdapter(null);
        }

        adapter = null;

        btnRecent = null;
        btnFavorites = null;

        tvSectionTitle = null;
        tvRecipeCount = null;
        tvEmptyTitle = null;
        tvEmptyDescription = null;

        rvRecipes = null;
        layoutEmpty = null;
    }
}
