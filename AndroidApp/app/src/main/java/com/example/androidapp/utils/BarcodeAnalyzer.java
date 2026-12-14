
package com.example.androidapp.utils;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.common.InputImage;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phân tích hình ảnh từ CameraX và nhận diện Barcode bằng ML Kit.
 */
public class BarcodeAnalyzer implements ImageAnalysis.Analyzer {

    // Bộ nhận diện Barcode của ML Kit
    private final BarcodeScanner barcodeScanner;

    // Callback trả kết quả Barcode về Activity
    private final OnBarcodeDetectedListener listener;

    // Ngăn không cho xử lý nhiều lần cùng một Barcode
    private final AtomicBoolean isScanned = new AtomicBoolean(false);

    public interface OnBarcodeDetectedListener {
        void onBarcodeDetected(String barcode);
    }

    public BarcodeAnalyzer(OnBarcodeDetectedListener listener) {
        this.listener = listener;
        this.barcodeScanner = BarcodeScanning.getClient();
    }

    /**
     * Nhận từng khung hình từ CameraX.
     */
    @Override
    @OptIn(markerClass = ExperimentalGetImage.class)
    public void analyze(@NonNull ImageProxy imageProxy) {

        // Đã nhận diện được mã thì không xử lý các khung hình tiếp theo
        if (isScanned.get()) {
            imageProxy.close();
            return;
        }

        processImage(imageProxy);
    }

    /**
     * Chuyển hình ảnh CameraX thành InputImage
     * và gửi đến ML Kit để nhận diện.
     */
    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImage(@NonNull ImageProxy imageProxy) {

        android.media.Image mediaImage = imageProxy.getImage();

        if (mediaImage == null) {
            imageProxy.close();
            return;
        }

        InputImage inputImage = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.getImageInfo().getRotationDegrees()
        );

        barcodeScanner.process(inputImage)
                .addOnSuccessListener(barcodes -> {

                    String barcodeValue = extractBarcode(barcodes);

                    if (barcodeValue != null
                            && validateBarcode(barcodeValue)
                            && isScanned.compareAndSet(false, true)) {

                        if (listener != null) {
                            listener.onBarcodeDetected(barcodeValue);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Nếu nhận diện thất bại, tiếp tục thử ở khung hình kế tiếp.
                })
                .addOnCompleteListener(task -> {
                    // Luôn đóng ImageProxy sau khi ML Kit xử lý xong.
                    imageProxy.close();
                });
    }

    /**
     * Trích xuất giá trị Barcode từ danh sách kết quả ML Kit.
     */
    private String extractBarcode(List<Barcode> barcodes) {

        if (barcodes == null || barcodes.isEmpty()) {
            return null;
        }

        for (Barcode barcode : barcodes) {

            String value = barcode.getRawValue();

            if (validateBarcode(value)) {
                return value.trim();
            }
        }

        return null;
    }

    /**
     * Kiểm tra dữ liệu Barcode có hợp lệ hay không.
     */
    private boolean validateBarcode(String value) {

        return value != null && !value.trim().isEmpty();
    }

    /**
     * Đặt lại trạng thái để cho phép quét mã mới.
     */
    public void reset() {
        isScanned.set(false);
    }

    /**
     * Giải phóng tài nguyên của ML Kit Scanner.
     */
    public void close() {
        barcodeScanner.close();
    }
}
