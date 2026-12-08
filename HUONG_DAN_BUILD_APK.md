# Hướng dẫn xuất file cài đặt `.apk` cho điện thoại Android (Không cần cài Android Studio)

Bộ mã nguồn **Kiểm Tra Đường Ngắm AK (AK-Check Android)** đã được tích hợp sẵn:
- Kết nối Camera ngoài qua cổng **USB Type-C** (thư viện `UVCAndroid 1.0.13`)
- Zoom khung hình camera **1.0x – 3.0x**
- Dấu cộng **(+)** màu đỏ ở chính giữa màn hình có phím hiệu chỉnh lưu tọa độ
- Dùng phím cứng **Tăng / Giảm Âm Lượng** làm cò bắn (tương thích nút Bluetooth chụp ảnh & dây tai nghe)
- Trọn bộ **12 file âm thanh gốc** (`shot.mp3`, `score_1..10.mp3`, `miss.mp3`) và **ảnh Bia số 4 gốc**
- Cơ chế tự động nhận diện tâm bia báo điểm + Quản lý danh sách học sinh (Họ tên, Lớp, Lần 1/2/3, xuất CSV)

---

## Cách 1: Xuất file `.apk` tự động miễn phí bằng GitHub (Khuyên dùng — 3 phút)

1. Đăng nhập tài khoản **GitHub** (miễn phí tại `https://github.com`).
2. Bấm dấu **+** góc trên bên phải → chọn **New repository** → đặt tên (ví dụ `ak-check-android`) → bấm **Create repository**.
3. Giải nén file `AKCheckAndroid_Project.zip` trên máy tính, sau đó tải toàn bộ các thư mục và file bên trong (nhớ có cả thư mục `.github`) lên kho GitHub vừa tạo.
4. Chuyển sang tab **Actions** trên GitHub → chọn mục **Build AK-Check Android APK** → chờ khoảng 2–3 phút cho đến khi hiện dấu tích xanh.
5. Bấm vào lượt chạy vừa xong → kéo xuống mục **Artifacts** → bấm tải **`AK-Check-Android-APK`**, giải nén sẽ có file **`app-debug.apk`**.
6. Chép file `app-debug.apk` vào điện thoại Android và bấm cài đặt (bật quyền *Cài đặt ứng dụng không rõ nguồn gốc* nếu máy hỏi).

## Cách 2: Mở trực tiếp bằng Android Studio
1. Mở **Android Studio** trên máy tính → chọn **Open** → trỏ tới thư mục `AKCheckAndroid` đã giải nén.
2. Chờ Gradle đồng bộ xong → vào menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
3. Lấy file `.apk` tại `app/build/outputs/apk/debug/app-debug.apk`.
