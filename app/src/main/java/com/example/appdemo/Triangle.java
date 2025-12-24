package com.example.appdemo;

import android.opengl.GLES20;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

public class Triangle {

        private FloatBuffer vertexBuffer;
        private final int program;
        private int positionHandle;
        private int colorHandle;
        private int mvpMatrixHandle;

        static final int COORDS_PER_VERTEX = 3;

        // Triangle vertices
        static float triangleCoords[] = {
                        0.0f, 0.622008459f, 0.0f,
                        -0.5f, -0.311004243f, 0.0f,
                        0.5f, -0.311004243f, 0.0f
        };

        // Square vertices
        static float squareCoords[] = {
                        -0.5f, 0.5f, 0.0f,
                        -0.5f, -0.5f, 0.0f,
                        0.5f, -0.5f, 0.0f,
                        -0.5f, 0.5f, 0.0f,
                        0.5f, -0.5f, 0.0f,
                        0.5f, 0.5f, 0.0f
        };

        // Pentagon vertices (5 triangles from center)
        static float pentagonCoords[] = {
                        // Triangle 1
                        0.0f, 0.0f, 0.0f,
                        0.0f, 0.5f, 0.0f,
                        -0.475f, 0.154f, 0.0f,
                        // Triangle 2
                        0.0f, 0.0f, 0.0f,
                        -0.475f, 0.154f, 0.0f,
                        -0.294f, -0.404f, 0.0f,
                        // Triangle 3
                        0.0f, 0.0f, 0.0f,
                        -0.294f, -0.404f, 0.0f,
                        0.294f, -0.404f, 0.0f,
                        // Triangle 4
                        0.0f, 0.0f, 0.0f,
                        0.294f, -0.404f, 0.0f,
                        0.475f, 0.154f, 0.0f,
                        // Triangle 5
                        0.0f, 0.0f, 0.0f,
                        0.475f, 0.154f, 0.0f,
                        0.0f, 0.5f, 0.0f
        };

        // Available colors
        private static final float[][] COLORS = {
                        { 0.63671875f, 0.20703125f, 0.76171875f, 1.0f }, // Purple
                        { 0.91796875f, 0.26171875f, 0.20703125f, 1.0f }, // Red
                        { 0.12890625f, 0.58984375f, 0.95703125f, 1.0f }, // Blue
                        { 0.29296875f, 0.68359375f, 0.31250000f, 1.0f }, // Green
                        { 1.00000000f, 0.75781250f, 0.02734375f, 1.0f }, // Yellow
                        { 0.00000000f, 0.73828125f, 0.83203125f, 1.0f } // Cyan
        };

        private int currentColorIndex = 0;
        private int currentShapeIndex = 0; // 0=triangle, 1=square, 2=pentagon
        private float[] currentCoords;
        float color[] = { 0.63671875f, 0.20703125f, 0.76171875f, 1.0f };

        private int vertexCount;
        private int vertexStride = COORDS_PER_VERTEX * 4;

        private final String vertexShaderCode = "uniform mat4 uMVPMatrix;" +
                        "attribute vec4 vPosition;" +
                        "void main() {" +
                        "  gl_Position = uMVPMatrix * vPosition;" +
                        "}";

        private final String fragmentShaderCode = "precision mediump float;" +
                        "uniform vec4 vColor;" +
                        "void main() {" +
                        "  gl_FragColor = vColor;" +
                        "}";

        public Triangle() {
                currentCoords = triangleCoords;
                vertexCount = triangleCoords.length / COORDS_PER_VERTEX;
                initBuffer();

                int vertexShader = MyGLRenderer.loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode);
                int fragmentShader = MyGLRenderer.loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode);

                program = GLES20.glCreateProgram();
                GLES20.glAttachShader(program, vertexShader);
                GLES20.glAttachShader(program, fragmentShader);
                GLES20.glLinkProgram(program);
        }

        private void initBuffer() {
                ByteBuffer bb = ByteBuffer.allocateDirect(currentCoords.length * 4);
                bb.order(ByteOrder.nativeOrder());
                vertexBuffer = bb.asFloatBuffer();
                vertexBuffer.put(currentCoords);
                vertexBuffer.position(0);
                vertexCount = currentCoords.length / COORDS_PER_VERTEX;
        }

        public void nextColor() {
                currentColorIndex = (currentColorIndex + 1) % COLORS.length;
                color = COLORS[currentColorIndex].clone();
        }

        public String getCurrentColorName() {
                String[] names = { "Tím", "Đỏ", "Xanh dương", "Xanh lá", "Vàng", "Cyan" };
                return names[currentColorIndex];
        }

        public void nextShape() {
                currentShapeIndex = (currentShapeIndex + 1) % 3;
                switch (currentShapeIndex) {
                        case 0:
                                currentCoords = triangleCoords;
                                break;
                        case 1:
                                currentCoords = squareCoords;
                                break;
                        case 2:
                                currentCoords = pentagonCoords;
                                break;
                }
                initBuffer();
        }

        public String getCurrentShapeName() {
                String[] names = { "Tam giác", "Hình vuông", "Ngũ giác" };
                return names[currentShapeIndex];
        }

        public void draw(float[] mvpMatrix) {
                GLES20.glUseProgram(program);

                positionHandle = GLES20.glGetAttribLocation(program, "vPosition");
                GLES20.glEnableVertexAttribArray(positionHandle);
                GLES20.glVertexAttribPointer(positionHandle, COORDS_PER_VERTEX,
                                GLES20.GL_FLOAT, false, vertexStride, vertexBuffer);

                colorHandle = GLES20.glGetUniformLocation(program, "vColor");
                GLES20.glUniform4fv(colorHandle, 1, color, 0);

                mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");
                GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0);

                GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount);

                GLES20.glDisableVertexAttribArray(positionHandle);
        }
}
