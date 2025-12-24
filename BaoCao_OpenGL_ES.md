# BÁO CÁO: OPENGL ES - TỐI ƯU ĐỒ HỌA TRÊN ANDROID

---

## 1. GIỚI THIỆU OPENGL ES

### 1.1. OpenGL ES là gì?

**OpenGL ES** (OpenGL for Embedded Systems) là API đồ họa tiêu chuẩn cho các thiết bị nhúng như điện thoại, tablet, TV thông minh.

- **OpenGL:** API đồ họa gốc cho máy tính
- **ES:** Phiên bản rút gọn, tối ưu cho thiết bị di động

### 1.2. Các phiên bản

| Phiên bản | Năm | Đặc điểm |
|-----------|-----|----------|
| OpenGL ES 1.0 | 2003 | Fixed pipeline, đơn giản |
| OpenGL ES 2.0 | 2007 | Programmable shaders |
| OpenGL ES 3.0 | 2012 | Compute shaders, instancing |
| OpenGL ES 3.2 | 2015 | Tessellation, geometry shaders |

**Android hỗ trợ:** ES 2.0+ (từ Android 2.2)

---

## 2. ĐIỂM MẠNH CỦA OPENGL ES

### 2.1. Render trên GPU

```
┌─────────────────────────────────────┐
│          CANVAS (CPU)               │
│  CPU xử lý từng pixel → CHẬM        │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│         OPENGL ES (GPU)             │
│  GPU xử lý triệu pixel → NHANH      │
└─────────────────────────────────────┘
```

### 2.2. Xử lý song song

- **GPU có hàng nghìn cores nhỏ**
- Xử lý nhiều pixel cùng lúc
- Canvas: 1 pixel/lệnh → OpenGL: 1000+ pixels/lệnh

### 2.3. Không block Main Thread

- OpenGL chạy trên **GL Thread** riêng
- Main Thread vẫn xử lý UI, touch events
- Animation mượt 60 FPS

### 2.4. Hardware Acceleration

- Tận dụng phần cứng GPU
- Tiết kiệm pin hơn CPU
- Xử lý 3D, texture, lighting hiệu quả

---

## 3. OPENGL ES DÙNG ĐỂ LÀM GÌ?

| Ứng dụng | Ví dụ |
|----------|-------|
| **Game 2D** | Candy Crush, Angry Birds |
| **Game 3D** | PUBG, Call of Duty Mobile |
| **Video Player** | VLC, YouTube (decode) |
| **Camera Filters** | Snapchat, Instagram |
| **AR/VR** | Pokemon Go, Google Cardboard |
| **Animation phức tạp** | Particle effects, transitions |
| **Maps** | Google Maps 3D |

---

## 4. QUY TRÌNH RENDER (GRAPHICS PIPELINE)

### 4.1. Sơ đồ Pipeline

```
┌─────────────────────────────────────────┐
│  1. APPLICATION STAGE (CPU)             │
│     → Chuẩn bị vertices, colors         │
│     → Gửi data đến GPU                  │
└─────────────────┬───────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│  2. VERTEX SHADER (GPU)                 │
│     → Xử lý từng đỉnh                   │
│     → Biến đổi tọa độ (MVP matrix)      │
│     → Chạy SONG SONG                    │
└─────────────────┬───────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│  3. PRIMITIVE ASSEMBLY                  │
│     → Lắp ráp đỉnh thành hình           │
│     → Triangle, Line, Point             │
└─────────────────┬───────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│  4. RASTERIZATION                       │
│     → Chuyển hình → pixels (fragments)  │
│     → Xác định pixel nào thuộc hình     │
└─────────────────┬───────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│  5. FRAGMENT SHADER (GPU)               │
│     → Tô màu từng pixel                 │
│     → Áp dụng texture, lighting         │
│     → Chạy SONG SONG                    │
└─────────────────┬───────────────────────┘
                  ↓
┌─────────────────────────────────────────┐
│  6. FRAMEBUFFER                         │
│     → Lưu kết quả                       │
│     → Hiển thị lên màn hình             │
└─────────────────────────────────────────┘
```

### 4.2. Shaders

**Vertex Shader:** Xử lý đỉnh
```glsl
uniform mat4 uMVPMatrix;
attribute vec4 vPosition;
void main() {
    gl_Position = uMVPMatrix * vPosition;
}
```

**Fragment Shader:** Tô màu pixel
```glsl
precision mediump float;
uniform vec4 vColor;
void main() {
    gl_FragColor = vColor;
}
```

---

## 5. TẠI SAO OPENGL TỐI ƯU HƠN CANVAS?

### 5.1. So sánh kiến trúc

| Tiêu chí | Canvas | OpenGL ES |
|----------|--------|-----------|
| **Bộ xử lý** | CPU | GPU |
| **Số cores** | 4-8 cores lớn | 100-1000 cores nhỏ |
| **Thread** | Main Thread | GL Thread |
| **Xử lý** | Tuần tự | Song song |

### 5.2. Ví dụ: Vẽ 10,000 pixels

**Canvas (CPU):**
```
Core 1: pixel 1 → pixel 2 → ... → pixel 10000
Thời gian: 10,000 bước = 10ms
```

**OpenGL (GPU với 1000 cores):**
```
Core 1: pixel 1-10
Core 2: pixel 11-20
...
Core 1000: pixel 9991-10000

Thời gian: 10 bước = 0.1ms
```

### 5.3. Kết quả

| | Canvas | OpenGL |
|-|--------|--------|
| **Thời gian** | 10ms | 0.1ms |
| **Tốc độ** | 1x | **100x nhanh hơn** |

---

## 6. SO SÁNH CANVAS VÀ OPENGL ES

### 6.1. Quy trình Canvas

```
MAIN THREAD:
  invalidate() → onDraw() → rotate() → drawPath()
       ↓            ↓           ↓           ↓
     (yêu cầu)  (callback)  (CPU tính) (CPU vẽ pixel)
                                            ↓
                                    Gửi bitmap → GPU
```

**Vấn đề:** Tất cả trên Main Thread → có thể lag UI

### 6.2. Quy trình OpenGL

```
GL THREAD:           GPU:
onDrawFrame()   →   Vertex Shader (song song)
     ↓                     ↓
 Gửi data       →   Fragment Shader (song song)
                           ↓
                      Framebuffer
```

**Ưu điểm:** Main Thread được giải phóng → UI mượt

### 6.3. So sánh code các nút

| Nút | Canvas | OpenGL |
|-----|--------|--------|
| **Đổi hình** | `shapeIndex++` + `invalidate()` | `currentCoords` + `initBuffer()` |
| **Đổi màu** | `paint.setColor(hex)` | `glUniform4fv(RGBA)` |
| **Tốc độ** | Thay `animator.duration` | Thay `rotationSpeed` |

### 6.4. Bảng tổng kết

| Tiêu chí | Canvas | OpenGL ES |
|----------|--------|-----------|
| Độ khó code | ⭐ Dễ | ⭐⭐⭐ Khó |
| Tốc độ | ⭐ Chậm | ⭐⭐⭐ Nhanh |
| 3D Support | ❌ Không | ✅ Có |
| Texture | ⚠️ Hạn chế | ✅ Đầy đủ |
| Shader | ❌ Không | ✅ Có |
| Block UI | ⚠️ Có thể | ✅ Không |

---

## 7. KẾT LUẬN

### Dùng Canvas khi:
- UI đơn giản (button, text, icon)
- Vẽ ít, không cần animation phức tạp
- Cần code nhanh

### Dùng OpenGL ES khi:
- Game 2D/3D
- Animation 60 FPS
- Xử lý video, camera filters
- AR/VR
- Performance là ưu tiên

### Quy tắc:
> **"Nếu Canvas đủ dùng → dùng Canvas. Nếu cần performance → dùng OpenGL ES."**
