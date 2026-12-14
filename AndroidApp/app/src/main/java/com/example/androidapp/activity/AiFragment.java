
package com.example.androidapp.activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.adapter.FoodSelectAdapter;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.api.AiRecipeApi;
import com.example.androidapp.api.FoodInventoryApi;
import com.example.androidapp.model.FoodItemResponse;
import com.example.androidapp.model.ai.AiRecipeResponse;
import com.example.androidapp.model.ai.CustomRecipeRequest;
import com.example.androidapp.model.ai.InventoryRecipeRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiFragment extends Fragment {

    private static final int COLOR_GREEN = Color.parseColor("#2E7D32");
    private static final int COLOR_TEXT_DARK = Color.parseColor("#263238");

    // Thanh chuyển tab + nội dung 2 tab
    private MaterialButton btnTabDescribe, btnTabPick;
    private View layoutDescribe, layoutPick;

    // Tab nhập mô tả
    private TextInputEditText etDescription;
    private MaterialButton btnSuggest;

    // Tab chọn nguyên liệu
    private RecyclerView rvFoodSelect;
    private TextView tvEmptyFood, tvSelectedCount;
    private TextInputEditText etSearchFood;
    private ChipGroup chipGroupCategory;
    private MaterialButton btnSuggestPick;

    private FoodSelectAdapter adapter;

    private final List<FoodItemResponse> allFoods = new ArrayList<>();

    private String currentCategory = "";
    private String currentKeyword = "";

    private AiLoadingDialog loadingDialog;

    public AiFragment() {
        super();
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_ai_suggest, container, false);
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        bindViews(view);

        btnTabDescribe.setOnClickListener(v -> showDescribeTab());
        btnTabPick.setOnClickListener(v -> showPickTab());

        // Nút gợi ý ở tab nhập mô tả
        btnSuggest.setOnClickListener(v -> suggestCustomRecipe());

        // Nút gợi ý ở tab chọn nguyên liệu
        btnSuggestPick.setOnClickListener(v -> suggestInventoryRecipe());

        setupFoodList();
        setupSearch();
        setupCategoryChips();

        showDescribeTab();
        loadFoodItems();
    }

    private void bindViews(View view) {
        btnTabDescribe = view.findViewById(R.id.btnTabDescribe);
        btnTabPick = view.findViewById(R.id.btnTabPick);

        layoutDescribe = view.findViewById(R.id.layoutDescribe);
        layoutPick = view.findViewById(R.id.layoutPick);

        etDescription = view.findViewById(R.id.etDescription);
        btnSuggest = view.findViewById(R.id.btnSuggest);

        rvFoodSelect = view.findViewById(R.id.rvFoodSelect);
        tvEmptyFood = view.findViewById(R.id.tvEmptyFood);
        tvSelectedCount = view.findViewById(R.id.tvSelectedCount);
        etSearchFood = view.findViewById(R.id.etSearchFood);
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        btnSuggestPick = view.findViewById(R.id.btnSuggestPick);
    }

    // ==================== CHUYỂN TAB ====================

    private void showDescribeTab() {
        layoutDescribe.setVisibility(View.VISIBLE);
        layoutPick.setVisibility(View.GONE);

        setTabSelected(btnTabDescribe, true);
        setTabSelected(btnTabPick, false);
    }

    private void showPickTab() {
        layoutDescribe.setVisibility(View.GONE);
        layoutPick.setVisibility(View.VISIBLE);

        setTabSelected(btnTabDescribe, false);
        setTabSelected(btnTabPick, true);
    }

    private void setTabSelected(MaterialButton button, boolean selected) {
        if (selected) {
            button.setBackgroundTintList(ColorStateList.valueOf(COLOR_GREEN));
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            button.setTextColor(COLOR_TEXT_DARK);
        }
    }

    // ==================== GỢI Ý MÓN ĂN ====================

    /**
     * Chế độ nhập mô tả:
     * POST api/AiRecipe/custom
     */

    private void suggestCustomRecipe() {
        String prompt = etDescription.getText() == null
                ? ""
                : etDescription.getText().toString().trim();

        // Kiểm tra nội dung trước khi gọi API
        String validationError = validateAiPrompt(prompt);

        if (validationError != null) {
            etDescription.setError(validationError);
            etDescription.requestFocus();
            return;
        }

        if (!isAdded()) return;

        AiRecipeApi api = ApiClient.getAiRecipeApi(requireContext());

        CustomRecipeRequest request = new CustomRecipeRequest(prompt);

        showLoading();

        api.suggestCustom(request).enqueue(new Callback<AiRecipeResponse>() {
            @Override
            public void onResponse(
                    Call<AiRecipeResponse> call,
                    Response<AiRecipeResponse> response) {

                dismissLoading();

                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null) {

                    AiRecipeResponse recipe = response.body();

                    // AI từ chối yêu cầu
                    if (!recipe.success) {
                        Toast.makeText(
                                requireContext(),
                                recipe.message != null
                                        ? recipe.message
                                        : "SmartFood chỉ hỗ trợ gợi ý và hướng dẫn chế biến món ăn.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    // AI trả về công thức hợp lệ
                    openResultScreen(
                            recipe,
                            "custom",
                            prompt,
                            null
                    );

                } else {
                    showApiError(response);
                }
            }

            @Override
            public void onFailure(
                    Call<AiRecipeResponse> call,
                    Throwable t) {

                dismissLoading();

                if (!isAdded()) return;

                Toast.makeText(
                        requireContext(),
                        "Không thể kết nối đến máy chủ: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }


    /**
     * Chế độ chọn nguyên liệu trong kho:
     * POST api/AiRecipe/inventory
     */
    private void suggestInventoryRecipe() {
        List<FoodItemResponse> selectedFoods = adapter.getSelectedItems();

        if (selectedFoods == null || selectedFoods.isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    "Vui lòng chọn ít nhất 1 nguyên liệu",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Lấy ID của các thực phẩm đã chọn
        ArrayList<Integer> foodItemIds = new ArrayList<>();

        for (FoodItemResponse food : selectedFoods) {
            foodItemIds.add(food.getId());
        }

        if (!isAdded()) return;

        AiRecipeApi api = ApiClient.getAiRecipeApi(requireContext());

        InventoryRecipeRequest request =
                new InventoryRecipeRequest(foodItemIds);

        showLoading();

        api.suggestFromInventory(request).enqueue(new Callback<AiRecipeResponse>() {
            @Override
            public void onResponse(
                    Call<AiRecipeResponse> call,
                    Response<AiRecipeResponse> response) {

                dismissLoading();

                if (!isAdded()) return;

                if (response.isSuccessful() && response.body() != null) {

                    AiRecipeResponse recipe = response.body();

                    // AI từ chối yêu cầu
                    if (!recipe.success) {
                        Toast.makeText(
                                requireContext(),
                                recipe.message != null
                                        ? recipe.message
                                        : "SmartFood chỉ hỗ trợ gợi ý và hướng dẫn chế biến món ăn.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    // AI trả về công thức hợp lệ
                    openResultScreen(
                            recipe,
                            "inventory",
                            null,
                            foodItemIds
                    );

                } else {
                    showApiError(response);
                }
            }

            @Override
            public void onFailure(
                    Call<AiRecipeResponse> call,
                    Throwable t) {

                dismissLoading();

                if (!isAdded()) return;

                Toast.makeText(
                        requireContext(),
                        "Không thể kết nối đến máy chủ: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }


    private String validateAiPrompt(String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return "Vui lòng nhập mô tả món ăn.";
        }

        String text = prompt.trim();

        // Kiểm tra độ dài tối thiểu 20 ký tự
        int length = text.codePointCount(0, text.length());

        if (length < 15) {
            return "Yêu cầu quá ngắn. Vui lòng mô tả đầy đủ hơn.";
        }


// Tách câu thành các từ và kiểm tra độ dài
        String[] words = text.split("\\s+");

        for (String word : words) {
            if (word.codePointCount(0, word.length()) >= 6) {
                return "Nội dung không hợp lệ";
            }
        }


        // Phải chứa ít nhất một chữ cái
        if (!text.matches("(?s).*\\p{L}.*")) {
            return "Nội dung không hợp lệ. Vui lòng nhập bằng chữ.";
        }

        // Loại bỏ khoảng trắng để kiểm tra nội dung lặp ký tự
        String compact = text.replaceAll("\\s+", "");

        int[] characters = compact.codePoints().toArray();

        if (characters.length >= 10) {
            boolean allSame = true;

            for (int i = 1; i < characters.length; i++) {
                if (characters[i] != characters[0]) {
                    allSame = false;
                    break;
                }
            }

            if (allSame) {
                return "Nội dung không hợp lệ. Vui lòng nhập lại.";
            }
        }

        return null;
    }

    /**
     * Chuyển toàn bộ kết quả AI sang AiResultActivity.
     * Lưu cả ingredients và steps trong JSON để màn hình chi tiết
     * có thể sử dụng lại dữ liệu này.
     */
    private void openResultScreen(
            AiRecipeResponse recipe,
            String mode,
            String prompt,
            ArrayList<Integer> foodItemIds) {

        if (!isAdded() || recipe == null) return;

        String recipeJson = new Gson().toJson(recipe);

        Intent intent = new Intent(
                requireContext(),
                AiResultActivity.class
        );

        intent.putExtra("recipeJson", recipeJson);
        intent.putExtra("requestMode", mode);

        if (prompt != null) {
            intent.putExtra("customPrompt", prompt);
        }

        if (foodItemIds != null) {
            intent.putIntegerArrayListExtra("foodItemIds", foodItemIds);
        }

        startActivity(intent);
    }

    private void showLoading() {
        if (!isAdded()) return;

        if (loadingDialog == null) {
            loadingDialog = new AiLoadingDialog(requireContext());
        }

        if (!loadingDialog.isShowing()) {
            loadingDialog.show();
        }
    }

    private void dismissLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    private void showApiError(Response<AiRecipeResponse> response) {
        String message = "Không thể tạo món ăn. HTTP " + response.code();

        try {
            if (response.errorBody() != null) {
                String errorBody = response.errorBody().string();

                if (!errorBody.isEmpty()) {
                    message += "\n" + errorBody;
                }
            }
        } catch (Exception ignored) {
        }

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    // ==================== DANH SÁCH NGUYÊN LIỆU ====================

    private void setupFoodList() {
        adapter = new FoodSelectAdapter(count -> updateSelectedCount(count));

        rvFoodSelect.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFoodSelect.setAdapter(adapter);

        updateSelectedCount(0);
    }

    private void updateSelectedCount(int count) {
        tvSelectedCount.setText("Đã chọn: " + count + " nguyên liệu");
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

                        if (response.isSuccessful() && response.body() != null) {
                            allFoods.clear();
                            allFoods.addAll(response.body());

                            adapter.clearSelection();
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

    // ==================== TÌM KIẾM + LỌC DANH MỤC ====================

    private void setupSearch() {
        etSearchFood.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                currentKeyword = s.toString().trim();
                applyFilter();
            }
        });
    }

    private void setupCategoryChips() {
        for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
            View child = chipGroupCategory.getChildAt(i);

            if (child instanceof Chip) {
                Chip chip = (Chip) child;

                chip.setOnClickListener(v -> {
                    if (chip.getId() == R.id.chipAll) {
                        currentCategory = "";
                    } else {
                        currentCategory = chip.getText().toString();
                    }

                    applyFilter();
                });
            }
        }
    }

    private void applyFilter() {
        List<FoodItemResponse> filtered = new ArrayList<>();

        String keyword = normalize(currentKeyword);
        String category = normalize(currentCategory);

        for (FoodItemResponse food : allFoods) {

            if (isExpired(food)) {
                continue;
            }

            boolean matchCategory = category.isEmpty()
                    || normalize(food.getCategoryName()).equals(category);

            boolean matchKeyword = keyword.isEmpty()
                    || normalize(food.getName()).contains(keyword);

            if (matchCategory && matchKeyword) {
                filtered.add(food);
            }
        }

        adapter.setItems(filtered);

        tvEmptyFood.setText("Không có thực phẩm còn hạn phù hợp");
        tvEmptyFood.setVisibility(
                filtered.isEmpty() ? View.VISIBLE : View.GONE
        );
    }

    // true nếu hạn sử dụng đã qua trước hôm nay.
    // Không đọc được hạn thì coi như chưa quá hạn.
    private boolean isExpired(FoodItemResponse food) {
        try {
            String date = food.getExpiryDate().substring(0, 10);
            LocalDate expiryDate = LocalDate.parse(date);

            return expiryDate.isBefore(LocalDate.now());

        } catch (Exception e) {
            return false;
        }
    }

    // Bỏ dấu + chữ thường để tìm "ca" vẫn ra "Cà chua"
    private String normalize(String text) {
        if (text == null) return "";

        String result = Normalizer.normalize(
                text.toLowerCase(Locale.ROOT),
                Normalizer.Form.NFD
        );

        return result
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .trim();
    }

    @Override
    public void onDestroyView() {
        dismissLoading();
        loadingDialog = null;

        super.onDestroyView();
    }
}
