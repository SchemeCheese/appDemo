package com.example.appdemo;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JankActivity extends AppCompatActivity {

    private TextView tvFps;
    private TextView tvInfo;
    private FrameLayout animationContainer;
    private View animatedView;
    private ProgressBar progressBar;

    private long lastFrameTime = 0;
    private int frameCount = 0;
    private float currentFps = 0;
    private boolean isMonitoring = false;

    private static final int PROBLEM_NONE = 0;
    private static final int PROBLEM_COMPUTATION = 1;
    private static final int PROBLEM_MEMORY = 2;

    private int currentProblem = PROBLEM_NONE;
    private boolean isSolutionApplied = false;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    private byte[] reusableBuffer = new byte[100 * 1024];
    private StringBuilder reusableStringBuilder = new StringBuilder(10000);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jank);

        tvFps = findViewById(R.id.tvFps);
        tvInfo = findViewById(R.id.tvInfo);
        animationContainer = findViewById(R.id.animationContainer);
        progressBar = findViewById(R.id.progressBar);

        animatedView = new View(this);
        animatedView.setBackgroundColor(0xFF6200EE);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dpToPx(60), dpToPx(60));
        animationContainer.addView(animatedView, params);

        findViewById(R.id.btnJankComputation).setOnClickListener(v -> {
            currentProblem = PROBLEM_COMPUTATION;
            isSolutionApplied = false;
            startAnimation();
            showJankComputationInfo();
        });

        findViewById(R.id.btnSolutionComputation).setOnClickListener(v -> {
            if (currentProblem == PROBLEM_COMPUTATION) {
                isSolutionApplied = true;
                startAnimation();
                showSolutionComputationInfo();
            } else {
                showWrongSolutionInfo("Background Thread", "Heavy Computation");
            }
        });

        findViewById(R.id.btnJankMemory).setOnClickListener(v -> {
            currentProblem = PROBLEM_MEMORY;
            isSolutionApplied = false;
            startAnimation();
            showJankMemoryInfo();
        });

        findViewById(R.id.btnSolutionMemory).setOnClickListener(v -> {
            if (currentProblem == PROBLEM_MEMORY) {
                isSolutionApplied = true;
                startAnimation();
                showSolutionMemoryInfo();
            } else {
                showWrongSolutionInfo("Object Pool", "Memory Allocation");
            }
        });

        findViewById(R.id.btnSmooth).setOnClickListener(v -> {
            currentProblem = PROBLEM_NONE;
            isSolutionApplied = false;
            startAnimation();
        });

        startFpsMonitoring();
    }

    private void startAnimation() {
        int containerWidth = animationContainer.getWidth();
        int viewWidth = dpToPx(60);

        ObjectAnimator animator = ObjectAnimator.ofFloat(
                animatedView, "translationX", 0, containerWidth - viewWidth);
        animator.setDuration(2000);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);

        animator.addUpdateListener(animation -> {
            switch (currentProblem) {
                case PROBLEM_COMPUTATION:
                    if (isSolutionApplied) {
                        solutionComputation();
                    } else {
                        jankComputation();
                    }
                    break;
                case PROBLEM_MEMORY:
                    if (isSolutionApplied) {
                        solutionMemory();
                    } else {
                        jankMemory();
                    }
                    break;
            }
        });

        animator.start();
    }

    private void jankComputation() {
        long sum = 0;
        for (int i = 0; i < 500000; i++) {
            sum += Math.sqrt(i);
        }
    }

    private void jankMemory() {
        for (int i = 0; i < 50; i++) {
            byte[] data = new byte[100 * 1024];
            data[0] = 1;
        }
        String result = "";
        for (int i = 0; i < 1000; i++) {
            result = result + "text" + i;
        }
    }

    private void solutionComputation() {
        executor.execute(() -> {
            long sum = 0;
            for (int i = 0; i < 500000; i++) {
                sum += Math.sqrt(i);
            }
        });
    }

    private void solutionMemory() {
        reusableBuffer[0] = 1;
        reusableBuffer[1] = 2;
        reusableStringBuilder.setLength(0);
        for (int i = 0; i < 100; i++) {
            reusableStringBuilder.append("text").append(i);
        }
    }

    private void startFpsMonitoring() {
        isMonitoring = true;
        lastFrameTime = System.nanoTime();

        Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
            @Override
            public void doFrame(long frameTimeNanos) {
                if (!isMonitoring)
                    return;

                frameCount++;
                long elapsed = frameTimeNanos - lastFrameTime;

                if (elapsed >= 1_000_000_000) {
                    currentFps = frameCount * 1_000_000_000f / elapsed;
                    updateFpsDisplay();
                    frameCount = 0;
                    lastFrameTime = frameTimeNanos;
                }

                Choreographer.getInstance().postFrameCallback(this);
            }
        });
    }

    private void updateFpsDisplay() {
        String fpsText = String.format("%.1f FPS", currentFps);
        tvFps.setText(fpsText);
        int progress = (int) Math.min(currentFps / 60 * 100, 100);
        progressBar.setProgress(progress);
        if (currentFps >= 55) {
            tvFps.setTextColor(0xFF4CAF50);
        } else if (currentFps >= 30) {
            tvFps.setTextColor(0xFFFF9800);
        } else {
            tvFps.setTextColor(0xFFF44336);
        }
    }

    private void showWrongSolutionInfo(String solution, String correctProblem) {
        StringBuilder info = new StringBuilder();
        info.append("SAI GIẢI PHÁP!\n\n");
        info.append("'" + solution + "' chỉ fix được\n");
        info.append("'" + correctProblem + "'\n\n");
        tvInfo.setText(info.toString());
    }

    private void showJankComputationInfo() {
        StringBuilder info = new StringBuilder();
        info.append("JANK: HEAVY COMPUTATION\n\n");
        info.append("Vấn đề:\n");
        info.append("• Loop 500,000 lần\n");
        info.append("• Chạy trên Main Thread\n");
        info.append("• Block UI > 16ms\n\n");
        tvInfo.setText(info.toString());
    }

    private void showSolutionComputationInfo() {
        StringBuilder info = new StringBuilder();
        info.append("FIXED: BACKGROUND THREAD\n\n");
        info.append("Giải pháp:\n");
        info.append("• CÙNG công việc 500K loop\n");
        info.append("• Chạy trên thread khác\n");
        info.append("• Main Thread FREE!\n\n");
        info.append("executor.execute(() -> {\n");
        info.append("});");
        tvInfo.setText(info.toString());
    }

    private void showJankMemoryInfo() {
        StringBuilder info = new StringBuilder();
        info.append("JANK: MEMORY ALLOCATION\n\n");
        info.append("Vấn đề:\n");
        info.append("• Tạo 50 array 100KB mới\n");
        info.append("• String += tạo object mới\n");
        info.append("• GC chạy → UI freeze\n\n");
        tvInfo.setText(info.toString());
    }

    private void showSolutionMemoryInfo() {
        StringBuilder info = new StringBuilder();
        info.append("FIXED: OBJECT POOL\n\n");
        info.append("Giải pháp:\n");
        info.append("• Pre-allocate buffer\n");
        info.append("• TÁI SỬ DỤNG, không new\n");
        info.append("• StringBuilder thay String+\n\n");
        info.append("Không new = Không GC = Mượt!");
        tvInfo.setText(info.toString());
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isMonitoring = false;
        executor.shutdown();
    }
}
