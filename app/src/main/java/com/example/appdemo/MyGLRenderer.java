package com.example.appdemo;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.SystemClock;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class MyGLRenderer implements GLSurfaceView.Renderer {

    private Triangle triangle;
    private final float[] projectionMatrix = new float[16];
    private final float[] viewMatrix = new float[16];
    private final float[] mvpMatrix = new float[16];
    private final float[] rotationMatrix = new float[16];

    // Interactive controls
    private boolean isPaused = false;
    private float rotationSpeed = 0.090f;
    private float pausedAngle = 0f;
    private long pauseTime = 0;

    // Speed levels
    private static final float[] SPEED_LEVELS = { 0.045f, 0.090f, 0.180f, 0.360f };
    private static final String[] SPEED_NAMES = { "0.5x", "1x", "2x", "4x" };
    private int currentSpeedIndex = 1;

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.1f, 0.1f, 0.2f, 1.0f);
        triangle = new Triangle();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        float ratio = (float) width / height;
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1, 1, 3, 7);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        Matrix.setLookAtM(viewMatrix, 0,
                0, 0, 3,
                0, 0, 0,
                0, 1, 0);

        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, viewMatrix, 0);

        float angle;
        if (isPaused) {
            angle = pausedAngle;
        } else {
            long time = SystemClock.uptimeMillis() % 4000L;
            angle = rotationSpeed * ((int) time);
        }

        Matrix.setRotateM(rotationMatrix, 0, angle, 0, 0, -1.0f);

        float[] scratch = new float[16];
        Matrix.multiplyMM(scratch, 0, mvpMatrix, 0, rotationMatrix, 0);

        triangle.draw(scratch);
    }

    // Interactive methods
    public void togglePause() {
        if (isPaused) {
            isPaused = false;
        } else {
            isPaused = true;
            long time = SystemClock.uptimeMillis() % 4000L;
            pausedAngle = rotationSpeed * ((int) time);
        }
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void nextSpeed() {
        currentSpeedIndex = (currentSpeedIndex + 1) % SPEED_LEVELS.length;
        rotationSpeed = SPEED_LEVELS[currentSpeedIndex];
    }

    public String getCurrentSpeedName() {
        return SPEED_NAMES[currentSpeedIndex];
    }

    public void nextColor() {
        if (triangle != null) {
            triangle.nextColor();
        }
    }

    public String getCurrentColorName() {
        if (triangle != null) {
            return triangle.getCurrentColorName();
        }
        return "";
    }

    public void nextShape() {
        if (triangle != null) {
            triangle.nextShape();
        }
    }

    public String getCurrentShapeName() {
        if (triangle != null) {
            return triangle.getCurrentShapeName();
        }
        return "";
    }

    public static int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        return shader;
    }
}
