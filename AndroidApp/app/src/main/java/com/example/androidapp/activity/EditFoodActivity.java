
package com.example.androidapp.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.androidapp.R;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.api.FoodInventoryApi;
import com.example.androidapp.model.CategoryItem;
import com.example.androidapp.model.FoodItemResponse;
import com.example.androidapp.model.UpdateFoodItemRequest;
import com.example.androidapp.model.UpdateFoodItemResponse;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditFoodActivity extends AppCompatActivity {

    private EditText edtFoodName;
    private Spinner spCategory;
    private EditText edtQuantity;
    private EditText edtUnit;
    private Button btnExpiryDate;
    private EditText edtNote;
    private Button btnCancel;
    private Button btnSave;

    private FoodInventoryApi foodApi;

    private int foodId;
    private String expiryDate = "";
    private boolean isBarcodeFood = false;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Danh mục cố định của SmartFood
    private final List<CategoryItem> categories = Arrays.asList(
            new CategoryItem(1, "Rau củ"),
            new CategoryItem(2, "Trái cây"),
            new CategoryItem(3, "Thịt"),
            new CategoryItem(4, "Hải sản"),
            new CategoryItem(5, "Sữa & sản phẩm từ sữa"),
            new CategoryItem(6, "Đồ uống"),
            new CategoryItem(7, "Đồ khô"),
            new CategoryItem(8, "Gia vị"),
            new CategoryItem(9, "Bánh kẹo"),
            new CategoryItem(10, "Khác")
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_food);

        initViews();

        foodId = getIntent().getIntExtra("food_id", -1);

        if (foodId == -1) {
            Toast.makeText(this,
                    "Không tìm thấy ID thực phẩm.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        foodApi = ApiClient.getRetrofit(this)
                .create(FoodInventoryApi.class);

        setupCategorySpinner();

        btnCancel.setOnClickListener(v -> finish());

        btnExpiryDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> updateFoodItem());

        loadFoodDetail();
    }

    private void initViews() {
        edtFoodName = findViewById(R.id.edtFoodName);
        spCategory = findViewById(R.id.spCategory);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtUnit = findViewById(R.id.edtUnit);
        btnExpiryDate = findViewById(R.id.btnExpiryDate);
        edtNote = findViewById(R.id.edtNote);
        btnCancel = findViewById(R.id.btnCancel);
        btnSave = findViewById(R.id.btnSave);
    }

    // Hiển thị tên danh mục trên Spinner
    private void setupCategorySpinner() {
        ArrayAdapter<CategoryItem> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategory.setAdapter(adapter);
    }

    // Tìm vị trí Spinner dựa vào categoryId từ database
    private void selectCategoryById(Integer categoryId) {
        if (categoryId == null) return;

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == categoryId) {
                spCategory.setSelection(i);
                return;
            }
        }
    }

    // Lấy thông tin thực phẩm từ API
    private void loadFoodDetail() {
        foodApi.getFoodItemById(foodId).enqueue(
                new Callback<FoodItemResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<FoodItemResponse> call,
                            @NonNull Response<FoodItemResponse> response
                    ) {
                        if (response.isSuccessful()
                                && response.body() != null) {

                            displayFoodDetail(response.body());

                        } else {
                            Toast.makeText(
                                    EditFoodActivity.this,
                                    "Không thể tải thông tin thực phẩm.",
                                    Toast.LENGTH_SHORT
                            ).show();
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<FoodItemResponse> call,
                            @NonNull Throwable t
                    ) {
                        Toast.makeText(
                                EditFoodActivity.this,
                                "Lỗi kết nối: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                        finish();
                    }
                }
        );
    }

    // Đổ dữ liệu lên giao diện
    private void displayFoodDetail(FoodItemResponse food) {

        edtFoodName.setText(food.getName());

        edtQuantity.setText(
                String.valueOf(food.getQuantity())
        );

        edtUnit.setText(food.getUnit());

        edtNote.setText(food.getNote());

        // Chọn danh mục theo ID
        selectCategoryById(food.getCategoryId());

        // Xử lý ngày hết hạn
        if (food.getExpiryDate() != null) {
            expiryDate = food.getExpiryDate().substring(
                    0, Math.min(10, food.getExpiryDate().length())
            );

            btnExpiryDate.setText(expiryDate);
        }

        // Có barcode nghĩa là thực phẩm lấy từ bảng Food
        isBarcodeFood = food.getBarcode() != null
                && !food.getBarcode().trim().isEmpty();

        // Thực phẩm có mã vạch không được sửa tên và danh mục gốc
        if (isBarcodeFood) {
            edtFoodName.setEnabled(false);
            spCategory.setEnabled(false);
        }
    }

    // Hiển thị DatePicker
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        if (!TextUtils.isEmpty(expiryDate)) {
            try {
                calendar.setTime(dateFormat.parse(expiryDate));
            } catch (Exception ignored) {
            }
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();

                    selectedDate.set(year, month, dayOfMonth);

                    expiryDate = dateFormat.format(
                            selectedDate.getTime()
                    );

                    btnExpiryDate.setText(expiryDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // Gửi yêu cầu cập nhật thực phẩm
    private void updateFoodItem() {

        String name = edtFoodName.getText()
                .toString().trim();

        String quantityText = edtQuantity.getText()
                .toString().trim();

        String unit = edtUnit.getText()
                .toString().trim();

        String note = edtNote.getText()
                .toString().trim();

        // Kiểm tra tên
        if (TextUtils.isEmpty(name)) {
            edtFoodName.setError("Vui lòng nhập tên thực phẩm.");
            edtFoodName.requestFocus();
            return;
        }

        // Kiểm tra số lượng
        if (TextUtils.isEmpty(quantityText)) {
            edtQuantity.setError("Vui lòng nhập số lượng.");
            edtQuantity.requestFocus();
            return;
        }

        double quantity;

        try {
            quantity = Double.parseDouble(
                    quantityText.replace(",", ".")
            );

            if (quantity <= 0) {
                edtQuantity.setError("Số lượng phải lớn hơn 0.");
                edtQuantity.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            edtQuantity.setError("Số lượng không hợp lệ.");
            edtQuantity.requestFocus();
            return;
        }

        // Kiểm tra đơn vị
        if (TextUtils.isEmpty(unit)) {
            edtUnit.setError("Vui lòng nhập đơn vị.");
            edtUnit.requestFocus();
            return;
        }

        // Kiểm tra ngày hết hạn
        if (TextUtils.isEmpty(expiryDate)) {
            Toast.makeText(
                    this,
                    "Vui lòng chọn ngày hết hạn.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Lấy ID danh mục được chọn
        CategoryItem selectedCategory =
                (CategoryItem) spCategory.getSelectedItem();

        if (selectedCategory == null) {
            Toast.makeText(
                    this,
                    "Vui lòng chọn danh mục.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int categoryId = selectedCategory.getId();

        // Gửi request cập nhật
        UpdateFoodItemRequest request =
                new UpdateFoodItemRequest(
                        name,
                        categoryId,
                        quantity,
                        unit,
                        expiryDate,
                        note
                );

        btnSave.setEnabled(false);

        foodApi.updateFoodItem(foodId, request).enqueue(
                new Callback<UpdateFoodItemResponse>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<UpdateFoodItemResponse> call,
                            @NonNull Response<UpdateFoodItemResponse> response
                    ) {
                        btnSave.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            Toast.makeText(
                                    EditFoodActivity.this,
                                    response.body().getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show();

                            setResult(RESULT_OK);
                            finish();

                        } else {
                            Toast.makeText(
                                    EditFoodActivity.this,
                                    "Cập nhật thất bại. Mã lỗi: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            @NonNull Call<UpdateFoodItemResponse> call,
                            @NonNull Throwable t
                    ) {
                        btnSave.setEnabled(true);

                        Toast.makeText(
                                EditFoodActivity.this,
                                "Lỗi kết nối: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }
}
