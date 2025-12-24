# BÁO CÁO: NÉN TEXTURE TRONG OPENGL ES

---

## 1. TEXTURE LÀ GÌ?

**Texture** = Hình ảnh 2D được "dán" lên bề mặt 3D.

```
Cube trống + Texture gỗ = Hộp gỗ
Sphere    + Texture đất = Quả địa cầu
Plane     + Texture cỏ  = Sân cỏ
```

**Ứng dụng:** Game, 3D, AR/VR

---

## 2. NÉN TEXTURE TỐI ƯU GÌ?

### 2.1. Vấn đề: Texture KHÔNG nén rất tốn bộ nhớ

```
Texture 512×512 RGBA = 1 MB RAM
Texture 1024×1024    = 4 MB RAM
Texture 2048×2048    = 16 MB RAM!
```

### 2.2. Giải pháp: Nén Texture

| Lợi ích | Giải thích |
|---------|------------|
| **Giảm bộ nhớ GPU** | 4-16 lần nhỏ hơn |
| **Load nhanh hơn** | File nhỏ = tải nhanh |
| **APK nhỏ hơn** | App dễ tải từ Store |
| **Tiết kiệm pin** | Ít băng thông bộ nhớ |
| **Render nhanh hơn** | GPU cache hiệu quả |

### 2.3. Đặc biệt: GPU giải nén trực tiếp

```
Texture thường (PNG):
  File → CPU giải nén → RAM → GPU    ← Chậm

Texture nén (ETC2/ASTC):
  File → GPU giải nén trực tiếp      ← Nhanh!
```

---

## 3. CÁC KIỂU NÉN TEXTURE

### 3.1. ETC2

| Đặc điểm | Giá trị |
|----------|---------|
| **Tên đầy đủ** | Ericsson Texture Compression 2 |
| **Yêu cầu** | OpenGL ES 3.0+ (Android 4.3+) |
| **Tỷ lệ nén** | 4-8x |
| **Hỗ trợ** | 99% thiết bị Android |

### 3.2. ASTC

| Đặc điểm | Giá trị |
|----------|---------|
| **Tên đầy đủ** | Adaptive Scalable Texture Compression |
| **Yêu cầu** | OpenGL ES 3.1+ (Android 5.0+) |
| **Tỷ lệ nén** | 4-36x (linh hoạt) |
| **Đặc biệt** | Hỗ trợ HDR, chất lượng cao |

---

## 4. SO SÁNH

### 4.1. Kích thước (Texture 512×512 RGBA)

```
Không nén  ████████████████████████ 1024 KB (100%)
ETC2       ██████                    256 KB (25%)
ASTC 4×4   ██████                    256 KB (25%)
ASTC 8×8   ██                         64 KB (6%)
ASTC 12×12 █                          28 KB (3%)
```

### 4.2. Bảng so sánh

| Tiêu chí | Không nén | ETC2 | ASTC |
|----------|-----------|------|------|
| **Kích thước** | 100% | 25% | 3-25% |
| **Chất lượng** | 100% | 95% | 98% |
| **Hỗ trợ** | 100% | 99% | 80% |
| **HDR** | ✅ | ❌ | ✅ |
| **Linh hoạt** | - | Thấp | Cao |

### 4.3. Khi nào dùng gì?

| Tình huống | Chọn |
|------------|------|
| Cần hỗ trợ mọi thiết bị | ETC2 |
| Cần chất lượng cao nhất | ASTC 4×4 |
| Cần file siêu nhỏ | ASTC 8×8 hoặc 12×12 |
| Texture HDR/Lightmap | ASTC |

---

## 5. KẾT LUẬN

| Câu hỏi | Trả lời |
|---------|---------|
| **Texture là gì?** | Hình ảnh dán lên 3D |
| **Tối ưu gì?** | Giảm bộ nhớ 4-36x, load nhanh, tiết kiệm pin |
| **Các kiểu?** | ETC2 (chuẩn), ASTC (hiện đại) |
| **Nên dùng?** | **LUÔN nén texture** trong game/app |
