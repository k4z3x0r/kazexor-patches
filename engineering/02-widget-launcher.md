# Locket 2.6.0 · Đối chứng trên Pixel Launcher

Ngày 19/12/2026 UTC. Android 15 API 35, ảnh hệ thống Google Play x86_64 với hỗ trợ arm64-v8a, Pixel 6, 1080 × 2400, 420 dpi, trình khởi chạy mặc định phiên bản 15. Hai máy ảo mới tách dữ liệu, không đăng nhập. Không lấy hình ảnh, liên hệ hay thông tin từ điện thoại cá nhân.

| Thao tác | [Bản gốc](widget-stock.json) | [Bản thử](widget-patched.json) |
|---|---|---|
| Thêm vào màn hình chính | 452 × 588 px | 452 × 588 px |
| Kéo cạnh phải sang trái một cột | 452 × 588 px | 205 × 588 px |
| Kéo cạnh dưới lên một hàng | 452 × 588 px | 205 × 273 px |
| Nhấn vào widget | Mở MainActivity | Mở MainActivity |
| Quay lại màn hình chính | Giữ nguyên | Giữ kích thước nhỏ |
| Kéo lại hai cạnh trên bản thử | Không cần thay đổi | 452 × 588 px |

Đo bằng giới hạn của phần tử widget_image trong cây giao diện hệ thống. Kích thước phần tử không phải kích thước của ảnh bên trong. Ở trạng thái chưa đăng nhập, widget hiển thị lời mời thiết lập. Chưa kiểm thử cắt xén ảnh, đồng bộ sau đăng nhập, pin, mạng hoặc thiết bị thật. Bản thử đã được gộp các phần APK và ký lại, còn đối chứng dùng các phần gốc. So sánh này kết hợp với kiểm tra tài nguyên, không loại trừ mọi khác biệt do đóng gói.

## Tái hiện

Tạo hai máy ảo trống đúng cấu hình trên, ngôn ngữ tiếng Anh và tên như trong báo cáo. Chỉ dùng bản gốc đã đối chiếu hoặc bản ký thử có SHA-256 khớp [biên bản](runtime.json). Mở ứng dụng một lần, về màn hình chính và để trống khu vực bên dưới đồng hồ. Không chạy trên điện thoại chính. Chỉ định đường dẫn adb và số cổng thực tế.

```sh
python scripts/test_widget_launcher.py /path/to/adb emulator-5584 stock stock.json
python scripts/test_widget_launcher.py /path/to/adb emulator-5582 patched patched.json
```

[Kịch bản](../scripts/test_widget_launcher.py) kiểm tra tên máy ảo, kích thước, mật độ và SHA-256 các APK đã cài. Nếu widget chưa có, kịch bản mở bộ chọn và thêm widget. Phép thử dừng khi gặp cấu hình lạ. CI kiểm tra lại bằng chứng đã lưu cho hai máy và từ chối báo cáo không khớp. CI không tự chạy lại máy ảo hay nhận tệp APK.
