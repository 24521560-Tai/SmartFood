package com.example.androidapp.activity;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.animation.ValueAnimator;

import com.example.androidapp.R;

import java.util.ArrayList;
import java.util.List;

public class AiLoadingDialog {

    private final Dialog dialog;
    private final View[] dots;
    private final List<ObjectAnimator> animators = new ArrayList<>();

    public AiLoadingDialog(Context context) {
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_ai_loading);

        // Không cho đóng khi bấm ra ngoài hoặc bấm nút Back lúc đang chờ
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        Window window = dialog.getWindow();
        if (window != null) {
            // Nền trong suốt để thấy thẻ bo tròn, phía sau làm mờ
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            window.setDimAmount(0.5f);
        }

        dots = new View[]{
                dialog.findViewById(R.id.dot1),
                dialog.findViewById(R.id.dot2),
                dialog.findViewById(R.id.dot3)
        };
    }

    public void show() {
        if (dialog.isShowing()) return;
        dialog.show();
        startDotsAnimation();
    }

    public void dismiss() {
        stopDotsAnimation();
        if (dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    public boolean isShowing() {
        return dialog.isShowing();
    }

    // 3 chấm nhấp nháy lần lượt từ trái sang phải
    private void startDotsAnimation() {
        stopDotsAnimation();

        for (int i = 0; i < dots.length; i++) {
            ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(
                    dots[i],
                    PropertyValuesHolder.ofFloat(View.ALPHA, 0.3f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 0.7f, 1.1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.7f, 1.1f)
            );
            animator.setDuration(500);
            animator.setStartDelay(i * 180L);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.start();

            animators.add(animator);
        }
    }

    private void stopDotsAnimation() {
        for (ObjectAnimator animator : animators) {
            animator.cancel();
        }
        animators.clear();
    }
}