# BÁO CÁO: JANK DETECTION TRONG ANDROID

## 1. JANK LÀ GÌ?

**Jank** là hiện tượng animation hoặc UI bị giật, không mượt mà khi người dùng tương tác với ứng dụng.

### Nguyên lý 60 FPS:
- Màn hình refresh **60 lần/giây** (60 FPS)
- Mỗi frame phải render trong **16.67ms** (1000ms ÷ 60)
- Nếu frame > 16ms → **dropped frame** → người dùng thấy giật

```
60 FPS = 60 frames/giây
1000ms ÷ 60 = 16.67ms/frame

Frame hoàn thành < 16ms → Mượt ✅
Frame hoàn thành > 16ms → Jank ❌
```

---

## 2. NGUYÊN NHÂN GÂY JANK

### 2.1. Heavy Computation trên Main Thread
Thực hiện tính toán nặng trên luồng chính, block UI.

### 2.2. Memory Allocation liên tục
Tạo object mới liên tục → Garbage Collector chạy → UI freeze.

### 2.3. Các nguyên nhân khác (phổ biến):
- I/O trên Main Thread (đọc file, network)
- Inflate layout phức tạp
- View hierarchy quá sâu
- Bitmap xử lý đồng bộ

---

## 3. DEMO CODE: NGUYÊN NHÂN VÀ GIẢI PHÁP

### 3.1. HEAVY COMPUTATION

#### ❌ Code gây Jank:
```java
// JANK: Chạy trên Main Thread
private void jankComputation() {
    long sum = 0;
    for (int i = 0; i < 500000; i++) {
        sum += Math.sqrt(i);
    }
}
```

**Vấn đề:** Vòng lặp 500,000 lần chạy trên Main Thread, block UI > 16ms.

#### ✅ Giải pháp - Background Thread:
```java
private ExecutorService executor = Executors.newSingleThreadExecutor();

// SMOOTH: Chạy trên Background Thread
private void solutionComputation() {
    executor.execute(() -> {
        long sum = 0;
        for (int i = 0; i < 500000; i++) {
            sum += Math.sqrt(i);
        }
        // Nếu cần update UI:
        // runOnUiThread(() -> updateUI(sum));
    });
}
```

**Giải pháp:** Dùng `ExecutorService` để chạy công việc nặng trên thread khác, Main Thread được giải phóng.

---

### 3.2. MEMORY ALLOCATION

#### ❌ Code gây Jank:
```java
// JANK: Tạo object mới liên tục
private void jankMemory() {
    // Tạo 50 array 100KB mới
    for (int i = 0; i < 50; i++) {
        byte[] data = new byte[100 * 1024];
        data[0] = 1;
    }
    
    // String concatenation tạo object mới mỗi lần
    String result = "";
    for (int i = 0; i < 1000; i++) {
        result = result + "text" + i;  // Tạo String mới mỗi lần!
    }
}
```

**Vấn đề:** 
- Tạo nhiều object mới → Heap đầy
- Garbage Collector chạy → "Stop the world" → UI freeze

#### ✅ Giải pháp - Object Pool:
```java
// Pre-allocate buffer (tái sử dụng)
private byte[] reusableBuffer = new byte[100 * 1024];
private StringBuilder reusableStringBuilder = new StringBuilder(10000);

// SMOOTH: Tái sử dụng object đã tạo
private void solutionMemory() {
    // Tái sử dụng buffer, không tạo mới
    reusableBuffer[0] = 1;
    reusableBuffer[1] = 2;
    
    // StringBuilder thay vì String concatenation
    reusableStringBuilder.setLength(0);  // Reset
    for (int i = 0; i < 100; i++) {
        reusableStringBuilder.append("text").append(i);
    }
}
```

**Giải pháp:**
- **Object Pool:** Pre-allocate và tái sử dụng object
- **StringBuilder:** Thay vì `String +`, dùng `StringBuilder.append()`
- Không tạo object mới = Không GC = Mượt!

---

## 4. CÁCH PHÁT HIỆN JANK

### 4.1. Sử dụng Choreographer để đo FPS:
```java
private void startFpsMonitoring() {
    Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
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
```

### 4.2. Công cụ Android Studio:
- **Profiler** → CPU Profiler: Xem Main Thread bị block
- **Profiler** → Memory Profiler: Xem GC events
- **Layout Inspector**: Phân tích view hierarchy

---

## 5. BEST PRACTICES

| Vấn đề | Giải pháp |
|--------|-----------|
| Tính toán nặng | Background Thread (ExecutorService, Coroutines) |
| Tạo object nhiều | Object Pool, StringBuilder |
| I/O Operations | Async (Retrofit, Room với Coroutines) |
| Bitmap loading | Thư viện async (Glide, Picasso) |
| Layout phức tạp | ConstraintLayout, ViewHolder pattern |
| View hierarchy sâu | Flatten layout, merge tag |

---

## 6. KẾT LUẬN

- **Jank** xảy ra khi frame > 16ms
- **Nguyên nhân chính:** Heavy work trên Main Thread, Memory allocation liên tục
- **Giải pháp:** Background Thread, Object Pool, Async operations
- **Công cụ:** Choreographer, Android Profiler

### Quy tắc vàng:
> **Main Thread chỉ dành cho UI. Mọi công việc nặng phải chạy trên Background Thread!**
