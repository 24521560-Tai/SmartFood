package com.example.androidapp.activity;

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
import com.example.androidapp.api.FoodInventoryApi;
import com.example.androidapp.model.FoodItemResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

    // Tab "Tự chọn nguyên liệu"
    private RecyclerView rvFoodSelect;
    private TextView tvEmptyFood, tvSelectedCount;
    private TextInputEditText etSearchFood;
    private ChipGroup chipGroupCategory;
    private MaterialButton btnSuggestPick;

    private FoodSelectAdapter adapter;

    // Toàn bộ thực phẩm trong kho (chưa lọc)
    private final List<FoodItemResponse> allFoods = new ArrayList<>();

    // Điều kiện lọc hiện tại
    private String currentCategory = "";  // rỗng = Tất cả
    private String currentKeyword = "";

    public AiFragment() {
        super();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ai_suggest, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);

        btnTabDescribe.setOnClickListener(v -> showDescribeTab());
        btnTabPick.setOnClickListener(v -> showPickTab());

        setupFoodList();
        setupSearch();
        setupCategoryChips();

        btnSuggestPick.setOnClickListener(v -> {
            int count = adapter.getSelectedCount();

            if (count == 0) {
                Toast.makeText(requireContext(),
                        "Vui lòng chọn ít nhất 1 nguyên liệu",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: bước sau sẽ gửi adapter.getSelectedItems() lên API gợi ý
            Toast.makeText(requireContext(),
                    "Đã chọn " + count + " nguyên liệu",
                    Toast.LENGTH_SHORT).show();
        });

        // Mặc định mở tab "Nhập mô tả"
        showDescribeTab();

        // Lấy thực phẩm trong kho
        loadFoodItems();
    }

    private void bindViews(View view) {
        btnTabDescribe = view.findViewById(R.id.btnTabDescribe);
        btnTabPick = view.findViewById(R.id.btnTabPick);
        layoutDescribe = view.findViewById(R.id.layoutDescribe);
        layoutPick = view.findViewById(R.id.layoutPick);

        rvFoodSelect = view.findViewById(R.id.rvFoodSelect);
        tvEmptyFood = view.findViewById(R.id.tvEmptyFood);
        tvSelectedCount = view.findViewById(R.id.tvSelectedCount);
        etSearchFood = view.findViewById(R.id.etSearchFood);
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory);
        btnSuggestPick = view.findViewById(R.id.btnSuggestPick);
    }

    // ===== Chuyển tab =====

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

    // ===== Danh sách nguyên liệu =====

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

    // ===== Tìm kiếm + lọc danh mục =====

    private void setupSearch() {
        etSearchFood.addTextChangedListener(new TextWatcher() {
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

    // Lọc allFoods: bỏ thực phẩm quá hạn, rồi lọc theo danh mục + từ khóa
    private void applyFilter() {
        List<FoodItemResponse> filtered = new ArrayList<>();

        String keyword = normalize(currentKeyword);
        String category = normalize(currentCategory);

        for (FoodItemResponse food : allFoods) {

            // AI chỉ gợi ý từ thực phẩm còn hạn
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
        tvEmptyFood.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // true nếu hạn sử dụng đã qua (trước hôm nay).
    // Không đọc được hạn thì coi như chưa quá hạn.
    private boolean isExpired(FoodItemResponse food) {
        try {
            String date = food.getExpiryDate().substring(0, 10);
            LocalDate expiryDate = LocalDate.parse(date);
            long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
            return days < 0;
        } catch (Exception e) {
            return false;
        }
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