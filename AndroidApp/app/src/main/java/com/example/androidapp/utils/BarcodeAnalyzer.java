package com.example.androidapp.utils;

import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Phân tích hình ảnh từ CameraX và nhận diện mã vạch EAN-13
 * bằng thuật toán tự cài đặt (Ean13Decoder), không dùng thư viện barcode.
 */
public class BarcodeAnalyzer implements ImageAnalysis.Analyzer {

    // Callback trả kết quả Barcode về Activity
    private final OnBarcodeDetectedListener listener;

    // Ngăn không cho xử lý nhiều lần cùng một Barcode
    private final AtomicBoolean isScanned = new AtomicBoolean(false);

    public interface OnBarcodeDetectedListener {
        void onBarcodeDetected(String barcode);
    }

    public BarcodeAnalyzer(OnBarcodeDetectedListener listener) {
        this.listener = listener;
    }

    /**
     * Nhận từng khung hình từ CameraX.
     */
    @Override
    public void analyze(@NonNull ImageProxy imageProxy) {
        try {
            // Đã nhận diện được mã thì không xử lý các khung hình tiếp theo
            if (isScanned.get()) {
                return;
            }

            // Plane 0 của ảnh YUV chính là kênh sáng Y (độ xám) của khung hình
            ImageProxy.PlaneProxy plane = imageProxy.getPlanes()[0];
            ByteBuffer buffer = plane.getBuffer();
            byte[] data = new byte[buffer.remaining()];
            buffer.get(data);

            String barcodeValue = Ean13Decoder.decode(
                    data,
                    imageProxy.getWidth(),
                    imageProxy.getHeight(),
                    plane.getRowStride()
            );

            if (barcodeValue != null
                    && isScanned.compareAndSet(false, true)) {

                if (listener != null) {
                    listener.onBarcodeDetected(barcodeValue);
                }
            }
        } finally {
            // Luôn đóng ImageProxy, nếu không camera sẽ đứng hình.
            imageProxy.close();
        }
    }

    /**
     * Đặt lại trạng thái để cho phép quét mã mới.
     */
    public void reset() {
        isScanned.set(false);
    }

    /**
     * Không còn tài nguyên ML Kit cần giải phóng.
     * Giữ lại hàm này để ScanBarcodeActivity vẫn gọi được như cũ.
     */
    public void close() {
        // Không cần làm gì
    }
}