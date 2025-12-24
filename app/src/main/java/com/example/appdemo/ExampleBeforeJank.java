package com.example.appdemo;

/**
 * ❌ CHƯA TỐI ƯU: Heavy work trên Main Thread
 * 
 * Vấn đề: Block main thread => Jank (giật lag)
 */
public class ExampleBeforeJank {

    // ❌ SAI: Tính toán nặng trên Main Thread
    public void loadDataBad() {
        // Đây là OnClick handler chạy trên Main Thread

        // Heavy computation - BLOCK MAIN THREAD!
        long sum = 0;
        for (int i = 0; i < 1000000; i++) {
            sum += Math.sqrt(i) * Math.sin(i);
        }

        // Network call - BLOCK MAIN THREAD!
        // String response = httpClient.get("https://api.example.com/data");

        // Database query - BLOCK MAIN THREAD!
        // List<User> users = database.getAll();

        // Update UI
        // textView.setText("Result: " + sum);

        /*
         * Kết quả:
         * - Frame time > 16ms
         * - FPS giảm mạnh
         * - Animation giật
         * - UI không responsive
         * - ANR (App Not Responding) nếu > 5 giây
         */
    }
}
