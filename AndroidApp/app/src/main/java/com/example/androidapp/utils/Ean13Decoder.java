package com.example.androidapp.utils;

import android.graphics.Bitmap;

import java.util.Arrays;

/**
 * Giải mã mã vạch EAN-13, tự viết từ đầu (không dùng thư viện barcode).
 *
 * Có 2 cách dùng:
 *   1) decode(Bitmap)                          : đọc từ ảnh chụp
 *   2) decode(byte[] luma, w, h, rowStride)    : đọc từ khung hình camera (kênh sáng Y)
 *
 * Cấu trúc EAN-13 (95 "module" bề rộng bằng nhau, tạo thành 59 vạch):
 *   [Guard đầu: 3][6 số trái: 24][Guard giữa: 5][6 số phải: 24][Guard cuối: 3]
 *   Mỗi chữ số = 7 module, gồm 4 vạch (đen/trắng xen kẽ).
 */
public class Ean13Decoder {

    // Chữ số bên TRÁI, kiểu L
    private static final String[] L_CODE = {
            "0001101", "0011001", "0010011", "0111101", "0100011",
            "0110001", "0101111", "0111011", "0110111", "0001011"
    };

    // Chữ số bên TRÁI, kiểu G
    private static final String[] G_CODE = {
            "0100111", "0110011", "0011011", "0100001", "0011101",
            "0111001", "0000101", "0010001", "0001001", "0010111"
    };

    // Chữ số bên PHẢI, kiểu R
    private static final String[] R_CODE = {
            "1110010", "1100110", "1101100", "1000010", "1011100",
            "1001110", "1010000", "1000100", "1001000", "1110100"
    };

    // Chữ số đầu tiên được "giấu" trong thứ tự L/G của 6 số bên trái
    private static final String[] FIRST_DIGIT = {
            "LLLLLL", "LLGLGG", "LLGGLG", "LLGGGL", "LGLLGG",
            "LGGLLG", "LGGGLL", "LGLGLG", "LGLGGL", "LGGLGL"
    };

    // Độ rộng (đơn vị module) của 4 vạch trong mỗi mã 7 bit, tính sẵn 1 lần.
    // Ví dụ "0001101" -> vạch trắng 3, đen 2, trắng 1, đen 1 -> {3, 2, 1, 1}
    private static final int[][] L_W = widthsOf(L_CODE);
    private static final int[][] G_W = widthsOf(G_CODE);
    private static final int[][] R_W = widthsOf(R_CODE);

    // Số dòng quét theo mỗi hướng (số lẻ), trải từ 10% đến 90% khung hình
    private static final int LINES = 25;

    // Sai số tối đa cho phép khi so khớp 1 chữ số (cộng 4 vạch, đơn vị module)
    private static final double MAX_ERROR = 1.2;

    // ====== Cách 1: đọc từ Bitmap (ảnh chụp) ======

    public static String decode(Bitmap bitmap) {
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pixels = new int[w];

        for (int i = 0; i < LINES; i++) {
            int y = lineCoordinate(i, h);
            bitmap.getPixels(pixels, 0, w, 0, y, w, 1);

            int[] lum = new int[w];
            for (int x = 0; x < w; x++) {
                int p = pixels[x];
                int r = (p >> 16) & 0xFF;
                int g = (p >> 8) & 0xFF;
                int b = p & 0xFF;
                lum[x] = (299 * r + 587 * g + 114 * b) / 1000;
            }

            String result = decodeLum(lum);
            if (result != null) return result;
        }
        return null;
    }

    // ====== Cách 2: đọc từ khung hình camera (kênh sáng Y) ======

    /**
     * luma     : dữ liệu kênh sáng của khung hình (mỗi byte = độ sáng 1 pixel)
     * rowStride: số byte của 1 dòng trong bộ nhớ (có thể lớn hơn width)
     *
     * Khung hình camera có thể bị xoay so với thực tế, nên quét cả dòng NGANG lẫn dòng DỌC.
     */
    public static String decode(byte[] luma, int width, int height, int rowStride) {
        // Quét các dòng ngang
        int[] row = new int[width];
        for (int i = 0; i < LINES; i++) {
            int y = lineCoordinate(i, height);
            int offset = y * rowStride;
            for (int x = 0; x < width; x++) {
                row[x] = luma[offset + x] & 0xFF;
            }
            String result = decodeLum(row);
            if (result != null) return result;
        }

        // Quét các dòng dọc (mã vạch nằm dọc trong khung hình)
        int[] col = new int[height];
        for (int i = 0; i < LINES; i++) {
            int x = lineCoordinate(i, width);
            for (int y = 0; y < height; y++) {
                col[y] = luma[y * rowStride + x] & 0xFF;
            }
            String result = decodeLum(col);
            if (result != null) return result;
        }
        return null;
    }

    // ====== Chọn dòng nào để quét ======

    /**
     * Quét từ GIỮA ra NGOÀI (giữa, rồi lệch ra 2 bên), vì mã vạch thường
     * nằm gần giữa khung hình nên sẽ tìm thấy nhanh hơn.
     */
    private static int lineCoordinate(int i, int size) {
        int center = LINES / 2;
        int step = (i + 1) / 2;
        int pos = (i % 2 == 1) ? center - step : center + step; // 0..LINES-1

        int v = (int) (size * (0.10 + 0.80 * pos / (LINES - 1.0)));
        if (v >= size) v = size - 1;
        return v;
    }

    // ====== Bước 1: làm mượt + nhị phân hóa ======

    /** lum: độ sáng từng pixel trên 1 dòng (0 = đen, 255 = trắng). */
    private static String decodeLum(int[] lum) {
        int n = lum.length;
        if (n < 100) return null;

        // Làm mượt nhẹ để bớt nhiễu hạt
        int[] s = smooth(lum);

        int min = 255, max = 0;
        for (int x = 0; x < n; x++) {
            if (s[x] < min) min = s[x];
            if (s[x] > max) max = s[x];
        }

        // Dòng gần như một màu => không có mã vạch
        if (max - min < 40) return null;

        // Cách 1: một ngưỡng chung cho cả dòng
        int[] th = new int[n];
        Arrays.fill(th, (min + max) / 2);
        String result = decodeWithThreshold(s, th);
        if (result != null) return result;

        // Cách 2: ngưỡng thay đổi theo vùng (chịu được bóng đổ, ánh sáng không đều)
        return decodeWithThreshold(s, localMean(s));
    }

    private static int[] smooth(int[] lum) {
        int n = lum.length;
        int[] out = new int[n];
        out[0] = lum[0];
        out[n - 1] = lum[n - 1];
        for (int i = 1; i < n - 1; i++) {
            out[i] = (lum[i - 1] + 2 * lum[i] + lum[i + 1]) / 4;
        }
        return out;
    }

    /** Ngưỡng của mỗi pixel = độ sáng trung bình của các pixel xung quanh nó. */
    private static int[] localMean(int[] s) {
        int n = s.length;
        int half = Math.max(16, n / 12);

        int[] prefix = new int[n + 1]; // prefix[i] = tổng s[0..i-1]
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + s[i];

        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            int lo = Math.max(0, i - half);
            int hi = Math.min(n - 1, i + half);
            out[i] = (prefix[hi + 1] - prefix[lo]) / (hi - lo + 1);
        }
        return out;
    }

    // ====== Bước 2: đo độ rộng các vạch ======

    private static String decodeWithThreshold(int[] s, int[] th) {
        int n = s.length;
        int[] runs = new int[n];
        int count = 0;

        boolean currentDark = s[0] < th[0];
        boolean firstDark = currentDark;
        int len = 0;
        for (int x = 0; x < n; x++) {
            boolean dark = s[x] < th[x];
            if (dark == currentDark) {
                len++;
            } else {
                runs[count++] = len;
                currentDark = dark;
                len = 1;
            }
        }
        runs[count++] = len;

        if (count < 59) return null; // không đủ vạch cho 1 mã EAN-13

        // Thử đọc xuôi
        String result = tryRuns(runs, count, firstDark);
        if (result != null) return result;

        // Thử đọc ngược (mã vạch bị ngược đầu)
        boolean lastDark = (count % 2 == 1) ? firstDark : !firstDark;
        int[] reversed = new int[count];
        for (int i = 0; i < count; i++) reversed[i] = runs[count - 1 - i];
        return tryRuns(reversed, count, lastDark);
    }

    // ====== Bước 3: tìm điểm bắt đầu mã vạch ======

    private static String tryRuns(int[] runs, int count, boolean firstDark) {
        int start = firstDark ? 0 : 1; // vạch đen nằm ở các vị trí cùng tính chẵn/lẻ
        for (int i = start; i + 58 < count; i += 2) {
            String result = decodeFrom(runs, i);
            if (result != null) return result;
        }
        return null;
    }

    // ====== Bước 4 + 5 + 6: kiểm tra guard, so khớp chữ số, kiểm tra checksum ======

    private static String decodeFrom(int[] runs, int s) {
        // Lọc nhanh: 3 vạch của guard đầu phải có độ rộng gần bằng nhau
        int a = runs[s], b = runs[s + 1], c = runs[s + 2];
        int mn = Math.min(a, Math.min(b, c));
        int mx = Math.max(a, Math.max(b, c));
        if (mn < 1 || mx * 2 > mn * 5) return null;

        // Độ rộng 1 module = tổng 59 vạch / 95
        int total = 0;
        for (int k = 0; k < 59; k++) total += runs[s + k];
        double unit = total / 95.0;
        if (unit < 1.0) return null;

        if (!looksLikeGuard(runs, s, 3, unit)) return null;
        if (!looksLikeGuard(runs, s + 27, 5, unit)) return null;
        if (!looksLikeGuard(runs, s + 56, 3, unit)) return null;

        int[] digits = new int[13];
        StringBuilder parity = new StringBuilder();

        // 6 chữ số trái
        for (int d = 0; d < 6; d++) {
            int code = matchLeft(runs, s + 3 + d * 4);
            if (code < 0) return null;
            if (code < 10) {
                parity.append('L');
                digits[d + 1] = code;
            } else {
                parity.append('G');
                digits[d + 1] = code - 10;
            }
        }

        // Suy ra chữ số đầu tiên từ thứ tự L/G
        int first = indexOf(FIRST_DIGIT, parity.toString());
        if (first < 0) return null;
        digits[0] = first;

        // 6 chữ số phải
        for (int d = 0; d < 6; d++) {
            int code = matchRight(runs, s + 32 + d * 4);
            if (code < 0) return null;
            digits[d + 7] = code;
        }

        // Kiểm tra checksum
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            sum += digits[i] * (i % 2 == 0 ? 1 : 3);
        }
        int check = (10 - sum % 10) % 10;
        if (check != digits[12]) return null;

        StringBuilder sb = new StringBuilder();
        for (int dg : digits) sb.append(dg);
        return sb.toString();
    }

    // ====== So khớp chữ số (chịu được ảnh hơi nhòe) ======

    /**
     * Chữ số bên trái: so 4 vạch với tất cả mẫu L và G, chọn mẫu GIỐNG NHẤT.
     * Trả về: 0-9 nếu là kiểu L, 10-19 nếu là kiểu G (chữ số = giá trị - 10), -1 nếu không khớp.
     */
    private static int matchLeft(int[] runs, int pos) {
        double[] w = normalize(runs, pos);
        if (w == null) return -1;

        double best = MAX_ERROR;
        int code = -1;
        for (int d = 0; d < 10; d++) {
            double e = error(w, L_W[d]);
            if (e < best) {
                best = e;
                code = d;
            }
            e = error(w, G_W[d]);
            if (e < best) {
                best = e;
                code = 10 + d;
            }
        }
        return code;
    }

    /** Chữ số bên phải: so với các mẫu R, trả về chữ số 0-9 hoặc -1. */
    private static int matchRight(int[] runs, int pos) {
        double[] w = normalize(runs, pos);
        if (w == null) return -1;

        double best = MAX_ERROR;
        int code = -1;
        for (int d = 0; d < 10; d++) {
            double e = error(w, R_W[d]);
            if (e < best) {
                best = e;
                code = d;
            }
        }
        return code;
    }

    /** Quy 4 vạch về thang 7 module (tổng bằng 7). */
    private static double[] normalize(int[] runs, int pos) {
        int total = runs[pos] + runs[pos + 1] + runs[pos + 2] + runs[pos + 3];
        if (total < 7) return null;
        double[] w = new double[4];
        for (int k = 0; k < 4; k++) {
            w[k] = runs[pos + k] * 7.0 / total;
        }
        return w;
    }

    /** Tổng chênh lệch giữa độ rộng đo được và độ rộng của mẫu. Càng nhỏ càng giống. */
    private static double error(double[] w, int[] p) {
        return Math.abs(w[0] - p[0]) + Math.abs(w[1] - p[1])
                + Math.abs(w[2] - p[2]) + Math.abs(w[3] - p[3]);
    }

    // ====== Các hàm phụ ======

    private static boolean looksLikeGuard(int[] runs, int from, int count, double unit) {
        for (int k = 0; k < count; k++) {
            double ratio = runs[from + k] / unit;
            if (ratio < 0.5 || ratio > 1.8) return false;
        }
        return true;
    }

    /** Đổi mỗi mã 7 bit thành độ rộng 4 vạch liên tiếp. */
    private static int[][] widthsOf(String[] codes) {
        int[][] result = new int[codes.length][4];
        for (int i = 0; i < codes.length; i++) {
            String bits = codes[i];
            int run = 0;
            int count = 0;
            for (int k = 0; k < bits.length(); k++) {
                if (k > 0 && bits.charAt(k) != bits.charAt(k - 1)) {
                    result[i][count++] = run;
                    run = 0;
                }
                run++;
            }
            result[i][count] = run;
        }
        return result;
    }

    private static int indexOf(String[] table, String value) {
        for (int i = 0; i < table.length; i++) {
            if (table[i].equals(value)) return i;
        }
        return -1;
    }
}