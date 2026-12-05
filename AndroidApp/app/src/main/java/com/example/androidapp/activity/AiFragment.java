package com.example.androidapp.activity;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.androidapp.R;
import com.google.android.material.button.MaterialButton;

public class AiFragment extends Fragment {

    private static final int COLOR_GREEN = Color.parseColor("#2E7D32");
    private static final int COLOR_TEXT_DARK = Color.parseColor("#263238");

    private MaterialButton btnTabDescribe, btnTabPick;
    private View layoutDescribe, layoutPick;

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

        btnTabDescribe = view.findViewById(R.id.btnTabDescribe);
        btnTabPick = view.findViewById(R.id.btnTabPick);
        layoutDescribe = view.findViewById(R.id.layoutDescribe);
        layoutPick = view.findViewById(R.id.layoutPick);

        btnTabDescribe.setOnClickListener(v -> showDescribeTab());
        btnTabPick.setOnClickListener(v -> showPickTab());

        // Mặc định mở tab "Nhập mô tả"
        showDescribeTab();
    }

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

    // Tab được chọn: nền xanh, chữ trắng. Tab còn lại: nền trong suốt, chữ đen
    private void setTabSelected(MaterialButton button, boolean selected) {
        if (selected) {
            button.setBackgroundTintList(ColorStateList.valueOf(COLOR_GREEN));
            button.setTextColor(Color.WHITE);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            button.setTextColor(COLOR_TEXT_DARK);
        }
    }
}