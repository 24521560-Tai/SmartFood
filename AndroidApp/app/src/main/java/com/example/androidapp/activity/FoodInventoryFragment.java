package com.example.androidapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.adapter.CategoryChipAdapter;
import com.example.androidapp.adapter.FoodInventoryAdapter;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.api.FoodInventoryApi;
import com.example.androidapp.model.FoodItemResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodInventoryFragment extends Fragment {

    private ActivityResultLauncher<Intent> detailLauncher;

    private RecyclerView recyclerFoodItems;
    private RecyclerView recyclerCategories;
    private TextInputEditText edtSearchFood;
    private MaterialButton btnAllCategories;

    private FoodInventoryAdapter adapter;
    private CategoryChipAdapter categoryAdapter;

    // Danh sách đang hiển thị (adapter giữ tham chiếu tới list này)
    private final List<FoodItemResponse> foodList = new ArrayList<>();

    // Toàn bộ thực phẩm tải từ backend (chưa lọc)
    private final List<FoodItemResponse> allFoods = new ArrayList<>();

    // 10 danh mục của SmartFood, "Tất cả" đứng đầu
    private final List<String> categoryNames = new ArrayList<>(Arrays.asList(
            "Tất cả",
            "Rau củ",
            "Trái cây",
            "Thịt",
            "Hải sản",
            "Sữa & sản phẩm từ sữa",
            "Đồ uống",
            "Đồ khô",
            "Gia vị",
            "Bánh kẹo",
            "Khác"
    ));

    // Điều kiện lọc hiện tại
    private String currentCategory = "";  // rỗng = Tất cả
    private String currentKeyword = "";

    public FoodInventoryFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        detailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                        loadFoodItems();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_food_inventory,
                container,
                false
        );

        // 1. Ánh xạ view
        recyclerFoodItems = view.findViewById(R.id.recyclerFoodItems);
        recyclerCategories = view.findViewById(R.id.recyclerCategories);
        edtSearchFood = view.findViewById(R.id.edtSearchFood);
        btnAllCategories = view.findViewById(R.id.btnAllCategories);

        // 2. Danh sách thực phẩm
        recyclerFoodItems.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new FoodInventoryAdapter(foodList, food -> {
            Intent intent = new Intent(
                    requireContext(),
                    FoodDetailActivity.class
            );

            intent.putExtra("food_id", food.getId());

            detailLauncher.launch(intent);
        });

        recyclerFoodItems.setAdapter(adapter);

        // 3. Tìm kiếm + danh mục
        setupSearch();
        setupCategories();

        // 4. Lấy dữ liệu từ Backend
        loadFoodItems();

        return view;
    }

    private void loadFoodItems() {

        FoodInventoryApi api = ApiClient
                .getRetrofit(requireContext())
                .create(FoodInventoryApi.class);

        api.getMyFoodItems().enqueue(
                new Callback<List<FoodItemResponse>>() {

                    @Override
                    public void onResponse(
                            Call<List<FoodItemResponse>> call,
                            Response<List<FoodItemResponse>> response) {

                        if (!isAdded()) return;

                        if (response.isSuccessful()
                                && response.body() != null) {

                            allFoods.clear();
                            allFoods.addAll(response.body());

                            // Giữ nguyên từ khóa và danh mục đang chọn
                            applyFilter();

                        } else {
                            Toast.makeText(
                                    requireContext(),
                                    "Không thể tải danh sách thực phẩm. HTTP "
                                            + response.code(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<FoodItemResponse>> call,
                            Throwable t) {

                        if (!isAdded()) return;

                        Toast.makeText(
                                requireContext(),
                                "Lỗi kết nối: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // ===== Tìm kiếm =====

    private void setupSearch() {
        edtSearchFood.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                currentKeyword = s.toString().trim();
                applyFilter();
            }
        });
    }

    // ===== Danh mục =====

    private void setupCategories() {
        // Thanh chip cuộn ngang
        recyclerCategories.setLayoutManager(
                new LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                )
        );

        categoryAdapter = new CategoryChipAdapter(categoryNames, (position, name) -> {
            currentCategory = (position == 0) ? "" : name;
            applyFilter();
        });

        recyclerCategories.setAdapter(categoryAdapter);

        // Nút ☰: mở hộp thoại xem tất cả danh mục
        btnAllCategories.setOnClickListener(v -> showAllCategoriesDialog());
    }

    private void showAllCategoriesDialog() {
        String[] items = categoryNames.toArray(new String[0]);

        new AlertDialog.Builder(requireContext())
                .setTitle("Chọn danh mục")
                .setSingleChoiceItems(
                        items,
                        categoryAdapter.getSelectedPosition(),
                        (dialog, which) -> {
                            categoryAdapter.setSelectedPosition(which);
                            recyclerCategories.scrollToPosition(which);

                            currentCategory = (which == 0) ? "" : categoryNames.get(which);
                            applyFilter();

                            dialog.dismiss();
                        }
                )
                .setNegativeButton("Đóng", null)
                .show();
    }

    // ===== Lọc =====

    // Lọc allFoods theo danh mục + từ khóa rồi cập nhật danh sách hiển thị.
    // Kho hiển thị cả thực phẩm quá hạn (khác với màn AI gợi ý).
    private void applyFilter() {
        String keyword = normalize(currentKeyword);
        String category = normalize(currentCategory);

        foodList.clear();

        for (FoodItemResponse food : allFoods) {
            boolean matchCategory = category.isEmpty()
                    || normalize(food.getCategoryName()).equals(category);

            boolean matchKeyword = keyword.isEmpty()
                    || normalize(food.getName()).contains(keyword);

            if (matchCategory && matchKeyword) {
                foodList.add(food);
            }
        }

        adapter.notifyDataSetChanged();
    }

    // Bỏ dấu + chữ thường để tìm "ca" vẫn ra "Cà chua"
    private String normalize(String text) {
        if (text == null) return "";

        String result = Normalizer.normalize(
                text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);

        return result
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .trim();
    }
}