
package com.example.androidapp.activity;

import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.androidapp.R;
import com.example.androidapp.api.ApiClient;
import com.example.androidapp.api.UserApi;
import com.example.androidapp.model.AvatarUploadResponse;
import com.example.androidapp.model.MessageResponse;
import com.example.androidapp.model.SetupProfileRequest;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SetupProfileActivity extends AppCompatActivity {

    private TextInputEditText edtDisplayName;
    private ImageView imgSelectedAvatar;

    private MaterialCardView avatarCard1;
    private MaterialCardView avatarCard2;
    private MaterialCardView avatarCard3;
    private MaterialCardView avatarCard4;
    private MaterialCardView avatarCard5;
    private MaterialCardView avatarCard6;
    private MaterialCardView avatarCard7;
    private MaterialCardView avatarCard8;

    private Button btnStart;
    private Button btnChooseGallery;

    private UserApi userApi;

    // Avatar mặc định
    private String selectedAvatar = "avatar_carrot";

    // Ảnh thư viện chỉ được giữ tạm, chưa upload
    private Uri selectedGalleryUri = null;

    private boolean isSubmitting = false;

    // Mở thư viện ảnh
    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            selectedGalleryUri = uri;

                            // Không upload ở bước này, chỉ hiển thị xem trước
                            Glide.with(this)
                                    .load(uri)
                                    .centerCrop()
                                    .placeholder(R.drawable.avatar_carrot)
                                    .error(R.drawable.avatar_carrot)
                                    .into(imgSelectedAvatar);

                            // Bỏ highlight các avatar có sẵn
                            resetAvatarCards();

                            // Đánh dấu đang chọn ảnh thư viện
                            selectedAvatar = null;
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_profile);

        // Ánh xạ view
        edtDisplayName = findViewById(R.id.edtDisplayName);
        imgSelectedAvatar = findViewById(R.id.imgSelectedAvatar);

        avatarCard1 = findViewById(R.id.avatarCard1);
        avatarCard2 = findViewById(R.id.avatarCard2);
        avatarCard3 = findViewById(R.id.avatarCard3);
        avatarCard4 = findViewById(R.id.avatarCard4);
        avatarCard5 = findViewById(R.id.avatarCard5);
        avatarCard6 = findViewById(R.id.avatarCard6);
        avatarCard7 = findViewById(R.id.avatarCard7);
        avatarCard8 = findViewById(R.id.avatarCard8);

        btnStart = findViewById(R.id.btnStart);
        btnChooseGallery = findViewById(R.id.btnChooseGallery);

        userApi = ApiClient.getUserApi(this);

        // Chọn avatar có sẵn
        avatarCard1.setOnClickListener(v ->
                selectAvatar(avatarCard1, "avatar_carrot",
                        R.drawable.avatar_carrot));

        avatarCard2.setOnClickListener(v ->
                selectAvatar(avatarCard2, "avatar_broccoli",
                        R.drawable.avatar_broccoli));

        avatarCard3.setOnClickListener(v ->
                selectAvatar(avatarCard3, "avatar_tomato",
                        R.drawable.avatar_tomato));

        avatarCard4.setOnClickListener(v ->
                selectAvatar(avatarCard4, "avatar_cabbage",
                        R.drawable.avatar_cabbage));

        avatarCard5.setOnClickListener(v ->
                selectAvatar(avatarCard5, "avatar_corn",
                        R.drawable.avatar_corn));

        avatarCard6.setOnClickListener(v ->
                selectAvatar(avatarCard6, "avatar_avocado",
                        R.drawable.avatar_avocado));

        avatarCard7.setOnClickListener(v ->
                selectAvatar(avatarCard7, "avatar_orange",
                        R.drawable.avatar_orange));

        avatarCard8.setOnClickListener(v ->
                selectAvatar(avatarCard8, "avatar_chili",
                        R.drawable.avatar_chili));

        // Avatar mặc định
        selectAvatar(
                avatarCard1,
                "avatar_carrot",
                R.drawable.avatar_carrot
        );

        // Mở thư viện
        btnChooseGallery.setOnClickListener(v -> {
            if (!isSubmitting) {
                galleryLauncher.launch("image/*");
            }
        });

        // Bắt đầu thiết lập hồ sơ
        btnStart.setOnClickListener(v -> updateProfile());
    }

    // =====================================================
    // CHỌN AVATAR CÓ SẴN
    // =====================================================

    private void selectAvatar(
            MaterialCardView selectedCard,
            String avatarName,
            int avatarResource
    ) {
        if (isSubmitting) return;

        selectedAvatar = avatarName;

        // Đã chọn avatar có sẵn thì bỏ ảnh thư viện
        selectedGalleryUri = null;

        imgSelectedAvatar.setImageResource(avatarResource);

        resetAvatarCards();

        selectedCard.setStrokeColor(getColor(R.color.green));
        selectedCard.setStrokeWidth(2);
    }

    // =====================================================
    // RESET CARD AVATAR
    // =====================================================

    private void resetAvatarCards() {
        MaterialCardView[] cards = {
                avatarCard1, avatarCard2,
                avatarCard3, avatarCard4,
                avatarCard5, avatarCard6,
                avatarCard7, avatarCard8
        };

        for (MaterialCardView card : cards) {
            card.setStrokeColor(getColor(R.color.avatar_border));
            card.setStrokeWidth(1);
        }
    }

    // =====================================================
    // BẮT ĐẦU THIẾT LẬP HỒ SƠ
    // =====================================================

    private void updateProfile() {

        if (isSubmitting) return;

        String displayName = edtDisplayName.getText()
                .toString()
                .trim();

        if (displayName.isEmpty()) {
            edtDisplayName.setError("Vui lòng nhập tên hiển thị");
            edtDisplayName.requestFocus();
            return;
        }

        // Chặn gửi request nhiều lần
        setSubmitting(true);

        // Trường hợp chọn ảnh thư viện
        if (selectedGalleryUri != null) {
            uploadSelectedAvatar(displayName);
            return;
        }

        // Trường hợp chọn avatar có sẵn
        if (selectedAvatar == null || selectedAvatar.isEmpty()) {
            setSubmitting(false);
            Toast.makeText(
                    this,
                    "Vui lòng chọn ảnh đại diện",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Không cần upload, gọi API thiết lập hồ sơ trực tiếp
        completeProfileSetup(displayName, selectedAvatar);
    }

    // =====================================================
    // TẠO FILE TẠM TỪ ẢNH THƯ VIỆN
    // =====================================================

    private File createAvatarTempFile(Uri uri) throws Exception {

        ContentResolver resolver = getContentResolver();
        String mimeType = resolver.getType(uri);

        if (mimeType == null ||
                (!mimeType.equals("image/jpeg")
                        && !mimeType.equals("image/png")
                        && !mimeType.equals("image/webp"))) {

            throw new Exception("Định dạng ảnh không được hỗ trợ.");
        }

        String extension;

        if (mimeType.equals("image/png")) {
            extension = ".png";
        } else if (mimeType.equals("image/webp")) {
            extension = ".webp";
        } else {
            extension = ".jpg";
        }

        File tempFile = File.createTempFile(
                "avatar_",
                extension,
                getCacheDir()
        );

        try (
                InputStream inputStream = resolver.openInputStream(uri);
                FileOutputStream outputStream =
                        new FileOutputStream(tempFile)
        ) {
            if (inputStream == null) {
                throw new Exception("Không thể đọc ảnh đã chọn.");
            }

            byte[] buffer = new byte[8192];
            int bytesRead;
            long totalBytes = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {

                totalBytes += bytesRead;

                // Giới hạn ảnh 5 MB
                if (totalBytes > 5 * 1024 * 1024) {
                    throw new Exception("Ảnh không được vượt quá 5 MB.");
                }

                outputStream.write(buffer, 0, bytesRead);
            }

        } catch (Exception e) {
            if (tempFile.exists()) {
                tempFile.delete();
            }
            throw e;
        }

        return tempFile;
    }

    // =====================================================
    // UPLOAD ẢNH ĐÃ CHỌN
    // =====================================================

    private void uploadSelectedAvatar(String displayName) {

        File tempFile;

        try {
            tempFile = createAvatarTempFile(selectedGalleryUri);

        } catch (Exception e) {
            setSubmitting(false);

            Toast.makeText(
                    this,
                    e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String mimeType = getContentResolver()
                .getType(selectedGalleryUri);

        RequestBody requestBody = RequestBody.create(
                tempFile,
                MediaType.parse(mimeType)
        );

        MultipartBody.Part imagePart =
                MultipartBody.Part.createFormData(
                        "image",
                        tempFile.getName(),
                        requestBody
                );

        userApi.uploadAvatar(imagePart).enqueue(
                new Callback<AvatarUploadResponse>() {

                    @Override
                    public void onResponse(
                            Call<AvatarUploadResponse> call,
                            Response<AvatarUploadResponse> response
                    ) {

                        if (tempFile.exists()) {
                            tempFile.delete();
                        }

                        if (isFinishing() || isDestroyed()) return;

                        if (response.isSuccessful()
                                && response.body() != null
                                && response.body().getAvatar() != null
                                && !response.body().getAvatar().isEmpty()) {

                            // Nhận đường dẫn ảnh từ server
                            String uploadedAvatar =
                                    response.body().getAvatar();

                            // Chỉ sau khi upload thành công mới lưu hồ sơ
                            completeProfileSetup(
                                    displayName,
                                    uploadedAvatar
                            );

                        } else {
                            setSubmitting(false);

                            Toast.makeText(
                                    SetupProfileActivity.this,
                                    "Upload ảnh thất bại: HTTP "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<AvatarUploadResponse> call,
                            Throwable t
                    ) {

                        if (tempFile.exists()) {
                            tempFile.delete();
                        }

                        if (isFinishing() || isDestroyed()) return;

                        setSubmitting(false);

                        Toast.makeText(
                                SetupProfileActivity.this,
                                "Không thể upload ảnh:\n"
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // =====================================================
    // LƯU HỒ SƠ LÊN SERVER
    // =====================================================

    private void completeProfileSetup(
            String displayName,
            String avatar
    ) {

        SetupProfileRequest request =
                new SetupProfileRequest(displayName, avatar);

        userApi.updateProfile(request).enqueue(
                new Callback<MessageResponse>() {

                    @Override
                    public void onResponse(
                            Call<MessageResponse> call,
                            Response<MessageResponse> response
                    ) {

                        if (isFinishing() || isDestroyed()) return;

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    SetupProfileActivity.this,
                                    "Thiết lập hồ sơ thành công!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    SetupProfileActivity.this,
                                    HomeActivity.class
                            );

                            startActivity(intent);
                            finish();

                        } else {

                            setSubmitting(false);

                            String error = "";

                            try {
                                if (response.errorBody() != null) {
                                    error = response.errorBody().string();
                                }
                            } catch (Exception e) {
                                error = e.getMessage();
                            }

                            Toast.makeText(
                                    SetupProfileActivity.this,
                                    "Thiết lập hồ sơ thất bại"
                                            + "\nHTTP " + response.code()
                                            + "\n" + error,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<MessageResponse> call,
                            Throwable t
                    ) {

                        if (isFinishing() || isDestroyed()) return;

                        setSubmitting(false);

                        Toast.makeText(
                                SetupProfileActivity.this,
                                "Không thể kết nối server:\n"
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                }
        );
    }

    // =====================================================
    // TRẠNG THÁI ĐANG GỬI
    // =====================================================

    private void setSubmitting(boolean submitting) {

        isSubmitting = submitting;

        btnStart.setEnabled(!submitting);
        btnChooseGallery.setEnabled(!submitting);

        avatarCard1.setEnabled(!submitting);
        avatarCard2.setEnabled(!submitting);
        avatarCard3.setEnabled(!submitting);
        avatarCard4.setEnabled(!submitting);
        avatarCard5.setEnabled(!submitting);
        avatarCard6.setEnabled(!submitting);
        avatarCard7.setEnabled(!submitting);
        avatarCard8.setEnabled(!submitting);

        btnStart.setText(
                submitting
                        ? "Đang thiết lập..."
                        : "Bắt đầu sử dụng"
        );
    }
}
