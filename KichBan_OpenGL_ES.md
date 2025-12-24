# KỊCH BẢN TRÌNH BÀY: OPENGL ES

## Thời gian: ~3-5 phút

---

## PHẦN 1: GIỚI THIỆU (30 giây)

### 📱 Thao tác: Mở màn hình OpenGL ES

### 🎤 Nói:
> "Đây là phần 4 - OpenGL ES. Mọi người có thể thấy một hình tam giác đang xoay trên màn hình."
>
> "OpenGL ES là gì? Đây là một thư viện đồ họa dành cho thiết bị di động. ES là viết tắt của Embedded Systems."
>
> "Điểm đặc biệt là nó render trực tiếp trên GPU - tức là card đồ họa của điện thoại, không phải CPU."

---

## PHẦN 2: DEMO ĐỔI HÌNH (45 giây)

### 📱 Thao tác: Nhấn nút "Đổi hình" 2-3 lần

### 🎤 Nói:
> "Đầu tiên em demo tính năng đổi hình."
>
> *(Nhấn nút)*
>
> "Đây là tam giác - có 3 đỉnh."
>
> *(Nhấn nút)*
>
> "Đây là hình vuông - thực ra nó được tạo từ 2 tam giác ghép lại."
>
> *(Nhấn nút)*
>
> "Đây là ngũ giác - 5 đỉnh."
>
> "Điểm quan trọng là: trong OpenGL, MỌI hình 3D đều được xây dựng từ các tam giác. Một nhân vật game có thể có hàng nghìn tam giác."

---

## PHẦN 3: DEMO ĐỔI MÀU (45 giây)

### 📱 Thao tác: Nhấn nút "Đổi màu" 2-3 lần

### 🎤 Nói:
> "Tiếp theo là đổi màu."
>
> *(Nhấn nút)*
>
> "Màu đỏ..."
>
> *(Nhấn nút)*
>
> "Màu xanh lá..."
>
> "Việc tô màu này do một chương trình gọi là Shader đảm nhiệm. Shader chạy trực tiếp trên GPU."
>
> "GPU có thể xử lý hàng triệu pixel cùng một lúc - đó là lý do tại sao nó rất nhanh."

---

## PHẦN 4: DEMO TỐC ĐỘ (45 giây)

### 📱 Thao tác: Nhấn nút "Tốc độ" 2-3 lần

### 🎤 Nói:
> "Cuối cùng là tốc độ xoay."
>
> *(Nhấn nút)*
>
> "Tốc độ chậm..."
>
> *(Nhấn nút)*
>
> "Tốc độ nhanh..."
>
> *(Nhấn nút)*
>
> "Rất nhanh..."
>
> "Mọi người có thể thấy animation rất mượt, không bị giật. Đây là vì OpenGL ES render ở 60 FPS và không block Main Thread."
>
> "So với Canvas hay View thông thường, OpenGL ES có thể nhanh hơn từ 10 đến 100 lần."

---

## PHẦN 5: KẾT LUẬN (30 giây)

### 🎤 Nói:
> "Tóm lại, OpenGL ES được sử dụng khi nào?"
>
> "Thứ nhất: Game 2D và 3D - như Candy Crush, PUBG."
>
> "Thứ hai: Animation phức tạp - như hiệu ứng trong app Tiktok."
>
> "Thứ ba: Khi cần performance cao mà Canvas/View không đáp ứng được."
>
> "Đó là phần OpenGL ES. Có ai có câu hỏi không ạ?"

---

## TÓM TẮT NHANH:

| Thời gian | Nội dung | Thao tác |
|-----------|----------|----------|
| 0:00-0:30 | Giới thiệu OpenGL ES | Mở app, xem hình xoay |
| 0:30-1:15 | Vertex/Đỉnh | Nhấn "Đổi hình" 3 lần |
| 1:15-2:00 | Shader/Màu sắc | Nhấn "Đổi màu" 3 lần |
| 2:00-2:45 | Animation 60 FPS | Nhấn "Tốc độ" 3 lần |
| 2:45-3:15 | Kết luận, Q&A | - |

---

## MẸO KHI TRÌNH BÀY:

1. **Nhấn nút CHẬM** - để mọi người kịp thấy thay đổi
2. **Giơ điện thoại cao** - hoặc chiếu màn hình lên máy chiếu
3. **Nói ngắn gọn** - không cần giải thích code chi tiết
4. **Nhấn mạnh "GPU"** - đây là điểm khác biệt chính
