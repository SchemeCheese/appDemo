package com.example.appdemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Module 1: Layout Optimization
        Button btnLayoutOptimization = findViewById(R.id.btnLayoutOptimization);
        btnLayoutOptimization.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, LayoutOptimizationActivity.class));
            }
        });

        // Module 2: Overdraw
        Button btnOverdraw = findViewById(R.id.btnOverdraw);
        btnOverdraw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, OverdrawActivity.class));
            }
        });

        // Module 3: Jank Detection
        Button btnJank = findViewById(R.id.btnJank);
        btnJank.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, JankActivity.class));
            }
        });

        // Module 4: OpenGL ES
        Button btnOpenGL = findViewById(R.id.btnOpenGL);
        btnOpenGL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, OpenGLActivity.class));
            }
        });

        // Module 5: Texture Compression
        Button btnTexture = findViewById(R.id.btnTexture);
        btnTexture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, TextureCompressionActivity.class));
            }
        });
    }
}
