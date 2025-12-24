# BÁO CÁO CHI TIẾT: JANK DETECTION TRONG ANDROID

## Môn học: Lập trình đồ họa / Tối ưu hiệu năng Android
### Chương 8: Graphics Optimization

---

# PHẦN I: LÝ THUYẾT VỀ JANK

## 1. JANK LÀ GÌ?

**Jank** là thuật ngữ chỉ hiện tượng **giật, lag** khi ứng dụng không thể render đủ 60 frames/giây (FPS).

### 1.1 Nguyên lý hoạt động

- Màn hình refresh ở tần số **60Hz** (60 lần/giây)
- Mỗi frame phải render trong **16.67ms** (1000ms ÷ 60 = 16.67ms)
- Nếu render quá 16ms → **dropped frame** → người dùng thấy giật

```
CÔNG THỨC:
60 FPS = 60 frames/giây
1000ms ÷ 60 = 16.67ms/frame ≈ 16ms

Ngưỡng FPS:
- >= 55 FPS: Mượt mà (Xanh lá)
- >= 30 FPS: Chấp nhận được (Cam)  
- < 30 FPS: Giật lag nghiêm trọng (Đỏ)
```

### 1.2 Minh họa Frame Budget

**Trường hợp bình thường (Mượt):**
```
┌─────────┬─────────┬─────────┬─────────┬─────────┐
│ Frame 1 │ Frame 2 │ Frame 3 │ Frame 4 │ Frame 5 │
│  15ms   │  14ms   │  16ms   │  15ms   │  14ms   │
└─────────┴─────────┴─────────┴─────────┴─────────┘
     ↓         ↓         ↓         ↓         ↓
   VSYNC    VSYNC    VSYNC    VSYNC    VSYNC
   
→ Tất cả frames được hiển thị đúng lúc → MƯỢT MÀ
```

**Trường hợp Jank (Giật):**
```
┌─────────┬───────────────────┬─────────┐
│ Frame 1 │     Frame 2       │ Frame 3 │
│  15ms   │      35ms         │  15ms   │
└─────────┴───────────────────┴─────────┘
     ↓         ↓    ↓              ↓
   VSYNC    VSYNC MISS!         VSYNC
                  ↑
            Frame bị bỏ qua!
            
→ Frame 2 mất 35ms > 16ms → Bỏ qua 1 VSYNC → GIẬT
```

### 1.3 Quá trình Render mỗi Frame

Mỗi frame trải qua 5 bước trong **Rendering Pipeline**:

| Bước | Tên | Mô tả | Thời gian ước tính |
|------|-----|-------|-------------------|
| 1 | **Input** | Xử lý touch events, keyboard | 1-2ms |
| 2 | **Animation** | Cập nhật giá trị animation | 1-2ms |
| 3 | **Measure** | Đo kích thước Views (onMeasure) | 2-4ms |
| 4 | **Layout** | Tính vị trí Views (onLayout) | 2-4ms |
| 5 | **Draw** | Vẽ lên Canvas (onDraw) | 4-8ms |

**Tổng = ~10-20ms → Phải tối ưu để < 16ms!**

---

## 2. CHOREOGRAPHER - API ĐO FPS

**Choreographer** là class Android dùng để đồng bộ với **VSYNC** (tín hiệu refresh màn hình).

### 2.1 Code đo FPS trong Demo:

```java
private void startFpsMonitoring() {
    isMonitoring = true;                    // Bật cờ monitoring
    lastFrameTime = System.nanoTime();      // Ghi nhận thời điểm bắt đầu

    // Đăng ký callback với Choreographer
    Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            // Callback này được gọi MỖI FRAME (mỗi lần VSYNC)
            
            if (!isMonitoring) return;      // Nếu dừng thì thoát
            
            frameCount++;                    // Tăng bộ đếm frame
            long elapsed = frameTimeNanos - lastFrameTime;  // Thời gian đã trôi qua
            
            // Tính FPS mỗi 1 giây (1 tỷ nanoseconds)
            if (elapsed >= 1_000_000_000) {
                // Công thức: FPS = (số frame / thời gian) × 1 tỷ
                currentFps = frameCount * 1_000_000_000f / elapsed;
                
                updateFpsDisplay();          // Cập nhật giao diện
                frameCount = 0;              // Reset bộ đếm
                lastFrameTime = frameTimeNanos;  // Ghi nhận thời điểm mới
            }
            
            // Đăng ký lại callback cho frame tiếp theo (tạo vòng lặp)
            Choreographer.getInstance().postFrameCallback(this);
        }
    });
}
```

### 2.2 Giải thích chi tiết:

| Dòng code | Giải thích |
|-----------|------------|
| `Choreographer.getInstance()` | Lấy singleton Choreographer của hệ thống |
| `postFrameCallback()` | Đăng ký callback được gọi mỗi VSYNC |
| `doFrame(long frameTimeNanos)` | Callback với tham số là thời gian frame (nanoseconds) |
| `1_000_000_000` | 1 tỷ nanoseconds = 1 giây |
| `frameCount * 1_000_000_000f / elapsed` | Công thức tính FPS |

---

# PHẦN II: CÁC TRƯỜNG HỢP GÂY JANK

## TRƯỜNG HỢP 1: HEAVY COMPUTATION

### Mô tả vấn đề:
Thực hiện vòng lặp tính toán nặng trực tiếp trên **Main Thread** (UI Thread).

### Code trong Demo:

```java
private void simulateHeavyComputation() {
    long sum = 0;
    for (int i = 0; i < 500000; i++) {      // Lặp 500,000 lần
        sum += Math.sqrt(i);                 // Tính căn bậc 2
    }
    // Vòng lặp này mất ~30-50ms
    // Vượt quá 16ms → Frame bị dropped → JANK!
}
```

### Phân tích:

| Yếu tố | Giá trị |
|--------|---------|
| Số lần lặp | 500,000 |
| Phép tính mỗi lần | Math.sqrt() |
| Thời gian ước tính | 30-50ms |
| Frame budget | 16ms |
| Kết quả | **JANK** (vượt 16ms) |

### Tại sao gây Jank?

```
Timeline của 1 frame khi có Heavy Computation:
┌─────────────────────────────────────────────────────┐
│ Input │ Animation │ Measure │ Layout │ Draw        │
│ 2ms   │   1ms     │   3ms   │  4ms   │  6ms        │
└─────────────────────────────────────────────────────┘
                                              ↓
                              ┌───────────────────────────────┐
                              │ simulateHeavyComputation()    │
                              │         30-50ms               │
                              └───────────────────────────────┘
                                              ↓
                              TỔNG = 16ms + 35ms = 51ms > 16ms
                                              ↓
                                          JANK!
```

### Giải pháp:

```java
// CÁCH 1: AsyncTask (Deprecated nhưng vẫn hoạt động)
new AsyncTask<Void, Void, Long>() {
    @Override
    protected Long doInBackground(Void... voids) {
        long sum = 0;
        for (int i = 0; i < 500000; i++) {
            sum += Math.sqrt(i);
        }
        return sum;
    }
    
    @Override
    protected void onPostExecute(Long result) {
        // Cập nhật UI ở đây
    }
}.execute();

// CÁCH 2: ExecutorService
ExecutorService executor = Executors.newSingleThreadExecutor();
executor.execute(() -> {
    long sum = 0;
    for (int i = 0; i < 500000; i++) {
        sum += Math.sqrt(i);
    }
    // Quay lại Main Thread để update UI
    runOnUiThread(() -> {
        // Cập nhật UI
    });
});

// CÁCH 3: Kotlin Coroutines
lifecycleScope.launch {
    val result = withContext(Dispatchers.IO) {
        var sum = 0L
        for (i in 0 until 500000) {
            sum += Math.sqrt(i.toDouble()).toLong()
        }
        sum
    }
    // Cập nhật UI
}
```

---

## TRƯỜNG HỢP 2: BITMAP LOADING

### Mô tả vấn đề:
Load và xử lý ảnh Bitmap lớn trên Main Thread.

### Code trong Demo:

```java
private void simulateBitmapLoading() {
    try {
        // Cấu hình decode options
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = false;     // Thực sự decode (không chỉ đọc metadata)
        
        // Tạo bitmap 1000x1000 pixels
        // ARGB_8888 = 4 bytes/pixel → 1000 × 1000 × 4 = 4MB RAM!
        Bitmap bitmap = Bitmap.createBitmap(1000, 1000, Bitmap.Config.ARGB_8888);
        
        // Xử lý từng pixel (RẤT CHẬM!)
        for (int x = 0; x < 500; x++) {
            for (int y = 0; y < 500; y++) {
                // setPixel() gọi 250,000 lần!
                bitmap.setPixel(x, y, 0xFF000000 | (x * y));
            }
        }
        
        // Giải phóng memory - QUAN TRỌNG để tránh memory leak
        bitmap.recycle();
        
    } catch (Exception e) {
        e.printStackTrace();
    }
}
```

### Phân tích chi tiết:

| Yếu tố | Giá trị | Vấn đề |
|--------|---------|--------|
| Kích thước bitmap | 1000 × 1000 pixels | Quá lớn |
| Bytes per pixel | 4 (ARGB_8888) | Tốn RAM |
| Tổng RAM | 4MB | Gây áp lực bộ nhớ |
| Số lần setPixel() | 500 × 500 = 250,000 | Cực kỳ chậm |
| Thời gian | 50-100ms | >>> 16ms |

### Tại sao setPixel() chậm?

```java
// setPixel() nội bộ phải:
// 1. Kiểm tra bounds
// 2. Kiểm tra mutable
// 3. Lock native bitmap
// 4. Ghi giá trị pixel
// 5. Unlock native bitmap
// → Mỗi lần gọi có overhead lớn!
```

### Giải pháp:

```java
// CÁCH 1: Dùng thư viện Glide (Recommended)
Glide.with(context)
    .load(imageUrl)                    // URL hoặc resource
    .placeholder(R.drawable.loading)   // Ảnh loading
    .error(R.drawable.error)           // Ảnh khi lỗi
    .into(imageView);                  // Target ImageView

// CÁCH 2: Giảm kích thước khi decode
BitmapFactory.Options options = new BitmapFactory.Options();
options.inSampleSize = 4;  // Giảm 4x → 1000/4 = 250 pixels
Bitmap bitmap = BitmapFactory.decodeFile(path, options);

// CÁCH 3: Xử lý pixels nhanh hơn với copyPixelsFromBuffer
int[] pixels = new int[width * height];
// Xử lý array pixels
for (int i = 0; i < pixels.length; i++) {
    pixels[i] = calculateColor(i);
}
bitmap.setPixels(pixels, 0, width, 0, 0, width, height);  // 1 lần gọi!
```

### So sánh hiệu năng:

| Phương pháp | Thời gian | Ghi chú |
|-------------|-----------|---------|
| setPixel() trong loop | 50-100ms | Rất chậm |
| setPixels() một lần | 5-10ms | Nhanh hơn 10x |
| Glide async loading | 0ms (UI) | Không block UI |

---

## TRƯỜNG HỢP 3: LAYOUT INFLATION

### Mô tả vấn đề:
Inflate layout liên tục hoặc có view hierarchy quá sâu.

### Code trong Demo:

```java
private void simulateLayoutInflation() {
    try {
        // Lấy LayoutInflater từ Context
        LayoutInflater inflater = LayoutInflater.from(this);
        
        // Inflate 10 layouts liên tiếp
        for (int i = 0; i < 10; i++) {
            // Mỗi lần inflate:
            // 1. Parse XML
            // 2. Tạo View objects
            // 3. Set attributes
            View view = inflater.inflate(R.layout.activity_jank, null, false);
            
            // Simulate complex view hierarchy processing
            processViewHierarchy(view);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void processViewHierarchy(View view) {
    // Bắt buộc view đo kích thước
    view.measure(
        View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY)
    );
    // Measure tốn thời gian nếu view hierarchy phức tạp
}
```

### Phân tích quá trình Inflate:

```
inflater.inflate(R.layout.activity_jank, null, false)
                    │
                    ▼
    ┌───────────────────────────────┐
    │ 1. Read XML file from APK     │ ~5ms
    └───────────────────────────────┘
                    │
                    ▼
    ┌───────────────────────────────┐
    │ 2. Parse XML with XmlPullParser│ ~10ms
    └───────────────────────────────┘
                    │
                    ▼
    ┌───────────────────────────────┐
    │ 3. Create View objects         │ ~5ms
    │    (new LinearLayout, etc.)    │
    └───────────────────────────────┘
                    │
                    ▼
    ┌───────────────────────────────┐
    │ 4. Set attributes from XML     │ ~5ms
    │    (padding, background, etc.)│
    └───────────────────────────────┘
                    │
                    ▼
            TOTAL: ~25ms per inflate
            
10 lần inflate = 250ms >>> 16ms → JANK!
```

### View Hierarchy Problem:

```xml
<!-- BAD: Layout quá sâu (5 levels) -->
<LinearLayout>                          <!-- Level 1 -->
    <LinearLayout>                      <!-- Level 2 -->
        <LinearLayout>                  <!-- Level 3 -->
            <LinearLayout>              <!-- Level 4 -->
                <TextView/>             <!-- Level 5 -->
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</LinearLayout>

<!-- Mỗi level thêm 1 pass measure/layout! -->
```

```xml
<!-- GOOD: Flatten với ConstraintLayout (1 level) -->
<ConstraintLayout>                      <!-- Level 1 -->
    <TextView
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"/>
    <ImageView
        app:layout_constraintTop_toBottomOf="@id/text"/>
</ConstraintLayout>

<!-- Chỉ 1 pass measure/layout! -->
```

### Giải pháp:

```java
// CÁCH 1: ViewHolder Pattern (RecyclerView)
public class MyViewHolder extends RecyclerView.ViewHolder {
    TextView title;
    ImageView image;
    
    public MyViewHolder(View itemView) {
        super(itemView);
        // Chỉ inflate 1 lần, tái sử dụng nhiều lần
        title = itemView.findViewById(R.id.title);
        image = itemView.findViewById(R.id.image);
    }
}

// CÁCH 2: ViewStub cho lazy loading
<ViewStub
    android:id="@+id/stub_import"
    android:inflatedId="@+id/panel_import"
    android:layout="@layout/heavy_layout"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"/>

// Chỉ inflate khi cần:
ViewStub stub = findViewById(R.id.stub_import);
stub.inflate();

// CÁCH 3: <merge> tag khi include
<!-- child_layout.xml -->
<merge xmlns:android="...">
    <TextView .../>
    <Button .../>
</merge>

<!-- Không tạo thêm wrapper ViewGroup -->
```

---

## TRƯỜNG HỢP 4: MEMORY ALLOCATION

### Mô tả vấn đề:
Tạo nhiều objects liên tục → Garbage Collector phải chạy → UI bị freeze.

### Code trong Demo:

```java
private void simulateMemoryAllocation() {
    // PHẦN 1: Tạo nhiều byte arrays lớn
    for (int i = 0; i < 100; i++) {
        // Allocate 100KB mỗi lần → 100 × 100KB = 10MB mỗi frame!
        byte[] data = new byte[100 * 1024];
        memoryList.add(data);               // Giữ reference
        
        // Giới hạn để tránh OutOfMemoryError
        if (memoryList.size() > 50) {
            memoryList.remove(0);           // Xóa item cũ
            // → Object không còn reference → GC sẽ thu hồi
            // → GC chạy → UI freeze!
        }
    }
    
    // PHẦN 2: Tạo nhiều String objects (BAD PRACTICE!)
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 10000; i++) {
        // Mỗi lần + tạo ra String mới!
        sb.append("String allocation test " + i + "\n");
        //         ↑
        //    String tạm được tạo ở đây!
    }
}
```

### Phân tích Memory Allocation:

```
Mỗi frame khi gọi simulateMemoryAllocation():

┌─────────────────────────────────────────────────────────┐
│ Heap Memory                                             │
├─────────────────────────────────────────────────────────┤
│ [byte[100KB]] [byte[100KB]] [byte[100KB]] ... x 100     │
│ = 10 MB allocated mỗi frame!                            │
├─────────────────────────────────────────────────────────┤
│ [String] [String] [String] ... x 10,000                 │
│ = Hàng nghìn String objects                             │
└─────────────────────────────────────────────────────────┘
                    │
                    ▼
        ┌─────────────────────┐
        │  Heap đầy!          │
        │  Trigger GC         │
        └─────────────────────┘
                    │
                    ▼
        ┌─────────────────────┐
        │  GC Running         │
        │  ~5-50ms            │
        │  (Stop The World!)  │
        └─────────────────────┘
                    │
                    ▼
              UI FREEZE!
```

### Garbage Collection Impact:

| Loại GC | Thời gian | Impact |
|---------|-----------|--------|
| Minor GC (Young Gen) | 5-10ms | Nhẹ |
| Major GC (Full GC) | 50-100ms+ | Nghiêm trọng |

### String Concatenation Problem:

```java
// BAD: Mỗi + tạo String mới
String result = "";
for (int i = 0; i < 1000; i++) {
    result = result + "text";  // Tạo String mới mỗi lần!
}
// → Tạo 1000 String objects → GC phải thu hồi 999 objects!

// GOOD: StringBuilder chỉ tạo 1 object
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append("text");  // Không tạo object mới
}
String result = sb.toString();  // Chỉ 1 String cuối cùng
```

### Giải pháp:

```java
// CÁCH 1: Object Pooling
public class BitmapPool {
    private Queue<Bitmap> pool = new LinkedList<>();
    
    public Bitmap acquire(int width, int height) {
        Bitmap bitmap = pool.poll();
        if (bitmap == null) {
            bitmap = Bitmap.createBitmap(width, height, Config.ARGB_8888);
        }
        return bitmap;
    }
    
    public void release(Bitmap bitmap) {
        pool.offer(bitmap);  // Tái sử dụng thay vì tạo mới
    }
}

// CÁCH 2: Tránh autoboxing
// BAD
Integer sum = 0;
for (int i = 0; i < 1000; i++) {
    sum = sum + i;  // int → Integer → int → Integer (4 objects!)
}

// GOOD
int sum = 0;  // Primitive, không tạo object
for (int i = 0; i < 1000; i++) {
    sum = sum + i;
}

// CÁCH 3: Pre-allocate collections
// BAD
ArrayList<String> list = new ArrayList<>();  // Capacity = 10
for (int i = 0; i < 10000; i++) {
    list.add("item");  // Resize nhiều lần → Copy arrays
}

// GOOD
ArrayList<String> list = new ArrayList<>(10000);  // Pre-allocate
for (int i = 0; i < 10000; i++) {
    list.add("item");  // Không cần resize
}
```

---

# PHẦN III: ANIMATION VÀ JANK TRIGGER

## Code Animation trong Demo:

```java
private void startAnimation() {
    // Tính toán khoảng cách di chuyển
    int containerWidth = animationContainer.getWidth();  // Chiều rộng container
    int viewWidth = dpToPx(60);                          // 60dp → pixels
    
    // Tạo ObjectAnimator
    ObjectAnimator animator = ObjectAnimator.ofFloat(
        animatedView,               // View sẽ animate
        "translationX",             // Property: di chuyển theo trục X
        0,                          // Giá trị bắt đầu (vị trí gốc)
        containerWidth - viewWidth  // Giá trị kết thúc (bên phải)
    );
    
    animator.setDuration(2000);                     // Thời gian: 2 giây
    animator.setRepeatCount(ValueAnimator.INFINITE);  // Lặp vô hạn
    animator.setRepeatMode(ValueAnimator.REVERSE);    // Đi rồi quay về
    
    // QUAN TRỌNG: Callback được gọi MỖI FRAME
    animator.addUpdateListener(animation -> {
        // Callback này chạy ~60 lần/giây
        
        switch (currentJankType) {
            case JANK_NONE:
                // Không làm gì → Animation mượt
                break;
                
            case JANK_COMPUTATION:
                simulateHeavyComputation();  // Block 30-50ms
                break;
                
            case JANK_BITMAP:
                simulateBitmapLoading();     // Block 50-100ms
                break;
                
            case JANK_LAYOUT:
                simulateLayoutInflation();   // Block 100-250ms
                break;
                
            case JANK_MEMORY:
                simulateMemoryAllocation();  // Trigger GC
                break;
        }
    });
    
    animator.start();  // Bắt đầu animation
}
```

### Flow Diagram:

```
┌─────────────────┐
│  User nhấn nút  │
└────────┬────────┘
         │
         ▼
┌─────────────────────┐
│ currentJankType = X │  (NONE, COMPUTATION, BITMAP, LAYOUT, MEMORY)
└────────┬────────────┘
         │
         ▼
┌─────────────────┐
│ startAnimation()│
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────────────────────┐
│                   MỖI FRAME (~16ms)                  │
│  ┌─────────────────────────────────────────────┐    │
│  │ addUpdateListener callback được gọi         │    │
│  │                 │                           │    │
│  │                 ▼                           │    │
│  │  ┌─────────────────────────────────┐        │    │
│  │  │ switch(currentJankType)         │        │    │
│  │  │  NONE → (không làm gì) → MƯỢT   │        │    │
│  │  │  COMPUTATION → loop 500K → JANK │        │    │
│  │  │  BITMAP → setPixel → JANK       │        │    │
│  │  │  LAYOUT → inflate → JANK        │        │    │
│  │  │  MEMORY → allocate → JANK       │        │    │
│  │  └─────────────────────────────────┘        │    │
│  └─────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────┘
```

---

# PHẦN IV: HIỂN THỊ FPS

## Code Update FPS Display:

```java
private void updateFpsDisplay() {
    // Format FPS với 1 số thập phân
    String fpsText = String.format("%.1f FPS", currentFps);
    tvFps.setText(fpsText);
    
    // Tính phần trăm cho ProgressBar (mục tiêu 60 FPS = 100%)
    int progress = (int) Math.min(currentFps / 60 * 100, 100);
    progressBar.setProgress(progress);
    
    // Thay đổi màu dựa trên mức FPS
    if (currentFps >= 55) {
        // 55-60 FPS: XANH LÁ - Mượt mà
        tvFps.setTextColor(0xFF4CAF50);
    } else if (currentFps >= 30) {
        // 30-55 FPS: CAM - Trung bình
        tvFps.setTextColor(0xFFFF9800);
    } else {
        // < 30 FPS: ĐỎ - Giật nghiêm trọng
        tvFps.setTextColor(0xFFF44336);
    }
}
```

### Bảng màu FPS:

| FPS Range | Màu | Hex Code | Trải nghiệm |
|-----------|-----|----------|-------------|
| >= 55 | 🟢 Xanh lá | #4CAF50 | Mượt mà |
| 30-55 | 🟡 Cam | #FF9800 | Chấp nhận được |
| < 30 | 🔴 Đỏ | #F44336 | Giật nghiêm trọng |

---

# PHẦN V: CÔNG CỤ PHÁT HIỆN JANK

## 5.1 Android Studio Tools

| Tool | Mô tả | Cách dùng |
|------|-------|-----------|
| **Android Profiler** | Theo dõi CPU, Memory, Network realtime | View → Tool Windows → Profiler |
| **Layout Inspector** | Xem hierarchy của Views | Tools → Layout Inspector |
| **GPU Profiler** | Profile GPU rendering | Trong Profiler, tab Graphics |
| **Systrace** | Trace chi tiết từng frame | Command line tool |

## 5.2 Trên thiết bị

```
Bật Debug GPU Overdraw:
Settings → Developer Options → Debug GPU Overdraw → Show overdraw areas

Bật Profile GPU Rendering:
Settings → Developer Options → Profile GPU Rendering → On screen as bars
```

## 5.3 Thư viện hữu ích

| Thư viện | Mục đích | Cài đặt |
|----------|----------|---------|
| **LeakCanary** | Phát hiện memory leaks | debugImplementation 'com.squareup.leakcanary:leakcanary-android:2.x' |
| **Takt** | Hiển thị FPS realtime | implementation 'jp.wasabeef:takt:1.x' |
| **BlockCanary** | Phát hiện UI blocking | implementation 'com.github.moduth:blockcanary-android:1.x' |

---

# PHẦN VI: KẾT LUẬN VÀ BEST PRACTICES

## Checklist tối ưu hiệu năng:

- [ ] Không thực hiện I/O trên Main Thread
- [ ] Không decode Bitmap trên Main Thread
- [ ] Sử dụng RecyclerView với ViewHolder pattern
- [ ] Flatten layout với ConstraintLayout
- [ ] Tránh overdraw (nhiều layer chồng nhau)
- [ ] Sử dụng StringBuilder cho String concatenation
- [ ] Object pooling để tránh GC
- [ ] Pre-allocate collections khi biết trước size
- [ ] Tránh autoboxing (int → Integer)
- [ ] Test trên thiết bị thật
- [ ] Profile thường xuyên với Android Profiler

## Công thức ghi nhớ:

```
╔════════════════════════════════════════╗
║         FRAME BUDGET = 16ms            ║
║                                        ║
║   60 FPS = 60 frames/giây              ║
║   1000ms ÷ 60 = 16.67ms/frame          ║
║                                        ║
║   >= 55 FPS = 🟢 Mượt mà               ║
║   >= 30 FPS = 🟡 Chấp nhận được        ║
║   < 30 FPS  = 🔴 Giật nghiêm trọng     ║
║                                        ║
║   > 16ms/frame = JANK!                 ║
╚════════════════════════════════════════╝
```

## Quy tắc vàng:

> **"Never do heavy work on the Main Thread!"**
> 
> Không bao giờ thực hiện công việc nặng trên Main Thread!

---

## TÀI LIỆU THAM KHẢO

1. Android Developer Documentation - Performance
   https://developer.android.com/topic/performance

2. "Rendering Performance 101" - Google I/O

3. Choreographer API Reference
   https://developer.android.com/reference/android/view/Choreographer

4. Android Profiler Guide
   https://developer.android.com/studio/profile/android-profiler

---

**Người thực hiện:** [Tên sinh viên]  
**MSSV:** [Mã số sinh viên]  
**Ngày:** 23/12/2024  
**Môn học:** [Tên môn học]
