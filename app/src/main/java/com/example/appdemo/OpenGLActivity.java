package com.example.appdemo;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OpenGLActivity extends AppCompatActivity {

    private GLSurfaceView glSurfaceView;
    private TextView tvInfo;
    private MyGLRenderer renderer;
    private FrameLayout canvasContainer;
    private CanvasShapeView canvasView;
    private boolean isComparing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_opengl);

        tvInfo = findViewById(R.id.tvInfo);
        glSurfaceView = findViewById(R.id.glSurfaceView);
        canvasContainer = findViewById(R.id.canvasContainer);

        glSurfaceView.setEGLContextClientVersion(2);
        renderer = new MyGLRenderer();
        glSurfaceView.setRenderer(renderer);
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        canvasView = new CanvasShapeView(this);
        canvasContainer.addView(canvasView);

        findViewById(R.id.btnShape).setOnClickListener(v -> {
            glSurfaceView.queueEvent(() -> renderer.nextShape());
            canvasView.nextShape();
            glSurfaceView.postDelayed(() -> showShapeInfo(), 100);
        });

        findViewById(R.id.btnChangeColor).setOnClickListener(v -> {
            glSurfaceView.queueEvent(() -> renderer.nextColor());
            canvasView.nextColor();
            glSurfaceView.postDelayed(() -> showColorInfo(), 100);
        });

        findViewById(R.id.btnSpeed).setOnClickListener(v -> {
            glSurfaceView.queueEvent(() -> renderer.nextSpeed());
            canvasView.nextSpeed();
            glSurfaceView.postDelayed(() -> showSpeedInfo(), 100);
        });

        showIntroInfo();
    }

    private void showIntroInfo() {
        StringBuilder info = new StringBuilder();
        info.append("OPENGL ES LÀ GÌ?\n\n");
        info.append("• API đồ họa cho thiết bị di động\n");
        info.append("• Render trực tiếp trên GPU\n");
        info.append("• Nhanh hơn Canvas/View\n\n");
        tvInfo.setText(info.toString());
    }

    private void showShapeInfo() {
        String shapeName = renderer.getCurrentShapeName();
        StringBuilder info = new StringBuilder();
        info.append("ĐỔI HÌNH: " + shapeName + "\n\n");
        info.append("Cả 2 bên đều đổi hình!\n");
        info.append("• Tam giác: 3 đỉnh\n");
        info.append("• Vuông: 4 đỉnh\n");
        info.append("• Ngũ giác: 5 đỉnh");
        tvInfo.setText(info.toString());
    }

    private void showColorInfo() {
        String colorName = renderer.getCurrentColorName();
        StringBuilder info = new StringBuilder();
        info.append("ĐỔI MÀU: " + colorName + "\n\n");
        info.append("Cả 2 bên đều đổi màu!\n");
        info.append("• Canvas: paint.setColor()\n");
        info.append("• OpenGL: uniform shader");
        tvInfo.setText(info.toString());
    }

    private void showSpeedInfo() {
        String speedName = renderer.getCurrentSpeedName();
        StringBuilder info = new StringBuilder();
        info.append("TỐC ĐỘ: " + speedName + "\n\n");
        info.append("Cả 2 bên đều đổi tốc độ!\n");
        info.append("• Canvas: animator duration\n");
        info.append("• OpenGL: rotation speed");
        tvInfo.setText(info.toString());
    }

    @Override
    protected void onResume() {
        super.onResume();
        glSurfaceView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        glSurfaceView.onPause();
        canvasView.stopAnimation();
    }

    class CanvasShapeView extends View {
        private Paint paint;
        private Path path;
        private float rotation = 0;
        private ValueAnimator animator;
        private boolean doHeavyWork = false;

        private int shapeIndex = 0;
        private int colorIndex = 0;
        private int speedIndex = 1; // Bắt đầu ở tốc độ bình thường (khớp với OpenGL)

        private int[] colors = { 0xFF6200EE, 0xFFF44336, 0xFF4CAF50, 0xFF2196F3, 0xFFFF9800 };
        private String[] colorNames = { "Tím", "Đỏ", "Xanh lá", "Xanh dương", "Cam" };
        private int[] durations = { 4000, 2000, 1000, 500 }; // Chậm, BT, Nhanh, Rất nhanh

        public CanvasShapeView(Context context) {
            super(context);
            paint = new Paint();
            paint.setColor(colors[0]);
            paint.setStyle(Paint.Style.FILL);
            paint.setAntiAlias(true);
            path = new Path();
            startAnimation();
        }

        private void startAnimation() {
            animator = ValueAnimator.ofFloat(0, 360);
            animator.setDuration(durations[speedIndex]);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(animation -> {
                rotation = (float) animation.getAnimatedValue();
                if (doHeavyWork) {
                    simulateHeavyWork();
                }
                invalidate();
            });
            animator.start();
        }

        public void setHeavyWork(boolean heavy) {
            doHeavyWork = heavy;
        }

        public void nextShape() {
            shapeIndex = (shapeIndex + 1) % 3;
            invalidate();
        }

        public void nextColor() {
            colorIndex = (colorIndex + 1) % colors.length;
            paint.setColor(colors[colorIndex]);
            invalidate();
        }

        public void nextSpeed() {
            speedIndex = (speedIndex + 1) % durations.length;
            if (animator != null) {
                animator.cancel();
            }
            startAnimation();
        }

        private void simulateHeavyWork() {
            long sum = 0;
            for (int i = 0; i < 300000; i++) {
                sum += Math.sqrt(i);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;
            int size = Math.min(width, height) / 3;

            canvas.save();
            canvas.rotate(rotation, centerX, centerY);

            path.reset();
            switch (shapeIndex) {
                case 0:
                    drawTriangle(centerX, centerY, size);
                    break;
                case 1:
                    drawSquare(centerX, centerY, size);
                    break;
                case 2:
                    drawPentagon(centerX, centerY, size);
                    break;
            }

            canvas.drawPath(path, paint);
            canvas.restore();
        }

        private void drawTriangle(int cx, int cy, int size) {
            path.moveTo(cx, cy - size);
            path.lineTo(cx - size, cy + size);
            path.lineTo(cx + size, cy + size);
            path.close();
        }

        private void drawSquare(int cx, int cy, int size) {
            path.moveTo(cx - size, cy - size);
            path.lineTo(cx + size, cy - size);
            path.lineTo(cx + size, cy + size);
            path.lineTo(cx - size, cy + size);
            path.close();
        }

        private void drawPentagon(int cx, int cy, int size) {
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(-90 + i * 72);
                float x = cx + (float) (size * Math.cos(angle));
                float y = cy + (float) (size * Math.sin(angle));
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
        }

        public void stopAnimation() {
            if (animator != null) {
                animator.cancel();
            }
        }
    }
}
