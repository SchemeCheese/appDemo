package com.example.appdemo;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OverdrawActivity extends AppCompatActivity {

    private FrameLayout overdrawContainer;
    private TextView tvInfo;
    private boolean isOptimized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_overdraw);

        overdrawContainer = findViewById(R.id.overdrawContainer);
        tvInfo = findViewById(R.id.tvInfo);

        Button btnToggle = findViewById(R.id.btnToggle);
        btnToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isOptimized = !isOptimized;
                if (isOptimized) {
                    showOptimizedLayout();
                    btnToggle.setText("Xem Layout CHƯA tối ưu");
                } else {
                    showOverdrawLayout();
                    btnToggle.setText("Xem Layout ĐÃ tối ưu");
                }
            }
        });

        showOverdrawLayout();
    }

    private void showOverdrawLayout() {
        overdrawContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.example_before_overdraw, overdrawContainer, false);
        overdrawContainer.addView(view);
        updateInfo(false);
    }

    private void showOptimizedLayout() {
        overdrawContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.example_after_overdraw, overdrawContainer, false);
        overdrawContainer.addView(view);
        updateInfo(true);
    }

    private void updateInfo(boolean optimized) {
        StringBuilder info = new StringBuilder();

        if (!optimized) {
            info.append("LAYOUT CHƯA TỐI ƯU\n\n");
            info.append("Mã màu Debug GPU Overdraw:\n");
            info.append("• Không màu: 0x (vẽ 1 lần)\n");
            info.append("• Xanh dương: 1x (vẽ 2 lần)\n");
            info.append("• Xanh lá: 2x (vẽ 3 lần)\n");
            info.append("• Đỏ: 3x+ (vẽ 4+ lần) ⚠️\n\n");
        } else {
            info.append("LAYOUT ĐÃ TỐI ƯU\n\n");
            info.append("Các kỹ thuật đã áp dụng:\n");
            info.append("✓ Loại bỏ background thừa\n");
            info.append("✓ Sử dụng android:background=\"@null\"\n");
            info.append("✓ Giảm số lượng layers\n");
            info.append("✓ Chỉ vẽ những gì cần thiết\n\n");
            info.append("💡 Kết quả:\n");
            info.append("• Giảm công việc cho GPU\n");
            info.append("• Tiết kiệm pin\n");
            info.append("• Tăng frame rate");
        }

        tvInfo.setText(info.toString());
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
