package com.example.appdemo;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ✅ ĐÃ TỐI ƯU: Heavy work trên Background Thread
 * 
 * Giải pháp: Sử dụng ExecutorService cho background work
 */
public class ExampleAfterJank {

    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    // ✅ ĐÚNG: Tính toán nặng trên Background Thread
    public void loadDataGood() {

        // Chạy heavy work trên background thread
        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Heavy computation - KHÔNG block Main Thread!
                long sum = 0;
                for (int i = 0; i < 1000000; i++) {
                    sum += Math.sqrt(i) * Math.sin(i);
                }

                // Network call - KHÔNG block Main Thread!
                // String response = httpClient.get("https://api.example.com/data");

                // Database query - KHÔNG block Main Thread!
                // List<User> users = database.getAll();

                final long result = sum;

                // Quay lại Main Thread để update UI
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        // Update UI trên Main Thread
                        // textView.setText("Result: " + result);
                    }
                });
            }
        });

        /*
         * Kết quả:
         * - Main Thread tự do
         * - Frame time < 16ms
         * - FPS ổn định 60
         * - Animation mượt mà
         * - UI responsive
         */
    }

    // ✅ Modern approach với Coroutines (Kotlin) hoặc RxJava
    /*
     * // Kotlin Coroutines
     * fun loadDataModern() {
     * lifecycleScope.launch {
     * val result = withContext(Dispatchers.IO) {
     * // Heavy work on IO thread
     * computeHeavyStuff()
     * }
     * // Back on Main thread
     * textView.text = "Result: $result"
     * }
     * }
     */
}
