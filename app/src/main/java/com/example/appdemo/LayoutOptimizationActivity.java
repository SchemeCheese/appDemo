package com.example.appdemo;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class LayoutOptimizationActivity extends AppCompatActivity {

    private TextView tvResult;
    private FrameLayout layoutContainer;
    private ViewStub viewStub;
    private boolean isStubInflated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layout_optimization);

        tvResult = findViewById(R.id.tvResult);
        layoutContainer = findViewById(R.id.layoutContainer);

        // Demo 1: So sánh LinearLayout vs RelativeLayout
        Button btnCompareLayouts = findViewById(R.id.btnCompareLayouts);
        btnCompareLayouts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compareLayouts();
            }
        });

        // Demo 2: Merge Tag
        Button btnMergeDemo = findViewById(R.id.btnMergeDemo);
        btnMergeDemo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMergeDemo();
            }
        });

        // Demo 3: Include Tag
        Button btnIncludeDemo = findViewById(R.id.btnIncludeDemo);
        btnIncludeDemo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showIncludeDemo();
            }
        });

        // Demo 4: ViewStub
        viewStub = findViewById(R.id.viewStub);
        Button btnViewStubDemo = findViewById(R.id.btnViewStubDemo);
        btnViewStubDemo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showViewStubDemo();
            }
        });
    }

    private void compareLayouts() {
        StringBuilder result = new StringBuilder();
        tvResult.setText(result.toString());

        for (int i = 0; i < 5; i++) {
            layoutContainer.removeAllViews();
            View v1 = LayoutInflater.from(this)
                    .inflate(R.layout.example_before_linear, layoutContainer, false);
            layoutContainer.addView(v1);

            layoutContainer.removeAllViews();
            View v2 = LayoutInflater.from(this)
                    .inflate(R.layout.example_after_relative, layoutContainer, false);
            layoutContainer.addView(v2);
        }

        layoutContainer.removeAllViews();
        System.gc();
        try {
            Thread.sleep(100);
        } catch (Exception e) {
        }

        int testCount = 20;
        long[] linearTimes = new long[testCount];
        long[] relativeTimes = new long[testCount];

        for (int i = 0; i < testCount; i++) {
            layoutContainer.removeAllViews();
            long startLinear = SystemClock.elapsedRealtimeNanos();
            View linearView = LayoutInflater.from(this)
                    .inflate(R.layout.example_before_linear, layoutContainer, false);
            layoutContainer.addView(linearView);
            long endLinear = SystemClock.elapsedRealtimeNanos();
            linearTimes[i] = endLinear - startLinear;

            layoutContainer.removeAllViews();
            long startRelative = SystemClock.elapsedRealtimeNanos();
            View relativeView = LayoutInflater.from(this)
                    .inflate(R.layout.example_after_relative, layoutContainer, false);
            layoutContainer.addView(relativeView);
            long endRelative = SystemClock.elapsedRealtimeNanos();
            relativeTimes[i] = endRelative - startRelative;
        }
        long avgLinear = calculateTrimmedMean(linearTimes);
        long avgRelative = calculateTrimmedMean(relativeTimes);

        result = new StringBuilder();

        result.append("LinearLayout (CHƯA TỐI ƯU):\n");
        result.append("   • 4 ViewGroups + 6 TextViews = 10 objects\n");
        result.append("   • Hierarchy depth: 3 levels\n");
        result.append("   • Thời gian: " + avgLinear + " μs\n\n");

        result.append("RelativeLayout (ĐÃ TỐI ƯU):\n");
        result.append("   • 1 ViewGroup + 6 TextViews = 7 objects\n");
        result.append("   • Hierarchy depth: 1 level\n");
        result.append("   • Thời gian: " + avgRelative + " μs\n\n");

        long timeSaved = avgLinear - avgRelative;

        result.append("📈 KẾT QUẢ:\n");
        if (timeSaved > 0) {
            float percentSaved = (float) timeSaved / avgLinear * 100;
            result.append("   ✓ RelativeLayout NHANH HƠN\n");
            result.append("   • Tiết kiệm: " + timeSaved + " μs\n");
            result.append("   • Nhanh hơn: " + String.format("%.1f", percentSaved) + "%\n");
        } else {
            result.append("   ⚠️ Kết quả gần bằng nhau\n");
            result.append("   • Layout đơn giản nên khó thấy khác biệt\n");
            result.append("   • Với layout phức tạp hơn → khác biệt rõ\n");
        }

        tvResult.setText(result.toString());
        layoutContainer.removeAllViews();
        View finalView = LayoutInflater.from(this)
                .inflate(R.layout.example_after_relative, layoutContainer, false);
        layoutContainer.addView(finalView);
    }

    private long calculateTrimmedMean(long[] times) {
        java.util.Arrays.sort(times);
        long sum = 0;
        for (int i = 2; i < times.length - 2; i++) {
            sum += times[i];
        }
        return sum / (times.length - 4) / 1000;
    }

    private void showMergeDemo() {
        StringBuilder result = new StringBuilder();
        result.append("MERGE TAG DEMO\n\n");

        layoutContainer.removeAllViews();
        long totalBeforeTime = 0;
        int testCount = 10;

        for (int i = 0; i < testCount; i++) {
            layoutContainer.removeAllViews();

            long start = SystemClock.elapsedRealtimeNanos();
            View view = LayoutInflater.from(this)
                    .inflate(R.layout.example_before_merge, layoutContainer, false);
            layoutContainer.addView(view);
            long end = SystemClock.elapsedRealtimeNanos();

            totalBeforeTime += (end - start);
        }
        long avgBeforeTime = totalBeforeTime / testCount / 1000;

        result.append("KHÔNG dùng <merge>:\n");
        result.append("   ContentView (FrameLayout)\n");
        result.append("   └── FrameLayout (THỪA!)\n");
        result.append("       ├── TextView\n");
        result.append("       └── Button\n");
        result.append("   • Thời gian: " + avgBeforeTime + " μs\n\n");

        long totalAfterTime = 0;

        for (int i = 0; i < testCount; i++) {
            layoutContainer.removeAllViews();

            long start = SystemClock.elapsedRealtimeNanos();
            LayoutInflater.from(this)
                    .inflate(R.layout.example_after_merge, layoutContainer, true);
            long end = SystemClock.elapsedRealtimeNanos();

            totalAfterTime += (end - start);
        }
        long avgAfterTime = totalAfterTime / testCount / 1000;

        result.append(" CÓ dùng <merge>:\n");
        result.append("   ContentView (FrameLayout)\n");
        result.append("   ├── TextView (trực tiếp!)\n");
        result.append("   └── Button (trực tiếp!)\n");
        result.append("   • Thời gian: " + avgAfterTime + " μs\n\n");
        long timeSaved = avgBeforeTime - avgAfterTime;

        result.append("LỢI ÍCH:\n");
        result.append("   • Loại bỏ 1 ViewGroup thừa\n");
        result.append("   • Tiết kiệm: " + timeSaved + " μs\n");
        result.append("   • Render nhanh hơn!");

        tvResult.setText(result.toString());

        layoutContainer.removeAllViews();
        LayoutInflater.from(this).inflate(R.layout.example_after_merge, layoutContainer, true);
    }

    private void showIncludeDemo() {
        StringBuilder result = new StringBuilder();
        result.append("INCLUDE TAG DEMO\n\n");

        result.append("File tái sử dụng: layout_reusable_header.xml\n\n");

        result.append("--- SCREEN A ---\n");
        result.append("Sử dụng: <include layout=\"@layout/layout_reusable_header\"/>\n\n");

        layoutContainer.removeAllViews();
        View screenA = LayoutInflater.from(this)
                .inflate(R.layout.example_include_screen_a, layoutContainer, false);
        layoutContainer.addView(screenA);

        tvResult.setText(result.toString());

        layoutContainer.postDelayed(new Runnable() {
            @Override
            public void run() {
                StringBuilder result2 = new StringBuilder();
                result2.append("INCLUDE TAG DEMO\n\n");
                result2.append("File tái sử dụng: layout_reusable_header.xml\n\n");
                result2.append("--- SCREEN B ---\n");
                result2.append("Sử dụng: <include layout=\"@layout/layout_reusable_header\"/>\n\n");
                result2.append("CÙNG HEADER!\n");
                result2.append("Chỉ cần sửa 1 file header.xml\n");
                result2.append("→ Tự động cập nhật ở TẤT CẢ screens!");

                layoutContainer.removeAllViews();
                View screenB = LayoutInflater.from(LayoutOptimizationActivity.this)
                        .inflate(R.layout.example_include_screen_b, layoutContainer, false);
                layoutContainer.addView(screenB);

                tvResult.setText(result2.toString());
            }
        }, 2000);
    }

    private void showViewStubDemo() {
        StringBuilder result = new StringBuilder();
        result.append("VIEWSTUB DEMO\n\n");

        result.append("ViewStub là gì?\n");
        result.append("   • View đặc biệt, không hiển thị\n");
        result.append("   • Lazy initialization\n");
        result.append("   • Chỉ inflate khi cần thiết\n\n");

        if (!isStubInflated) {
            result.append("Trạng thái: CHƯA INFLATE\n");
            result.append("   • ViewStub chiếm 0 pixels\n");
            result.append("   • Không tốn thời gian khởi tạo\n\n");

            long startTime = SystemClock.elapsedRealtimeNanos();
            View inflatedView = viewStub.inflate();
            long endTime = SystemClock.elapsedRealtimeNanos();

            isStubInflated = true;

            long inflateTime = (endTime - startTime) / 1000;
            result.append("ĐÃ INFLATE!\n");
            result.append("   • Thời gian inflate: " + inflateTime + " μs\n\n");
        } else {
            result.append(" Trạng thái: ĐÃ INFLATE\n");
            result.append("   • ViewStub đã bị thay thế\n");
            result.append("   • Không thể inflate lại\n\n");
        }

        result.append(" Ví dụ sử dụng:\n");
        result.append("   • Layout lỗi (chỉ hiện khi có lỗi)\n");
        result.append("   • Empty state (khi list trống)\n");
        result.append("   • Loading indicator\n\n");

        result.append("LỢI ÍCH:\n");
        result.append("   • Tiết kiệm bộ nhớ ban đầu\n");
        result.append("   • Tăng tốc khởi động app\n");
        result.append("   • Lazy loading pattern");

        tvResult.setText(result.toString());
    }
}
