# Locket 2.6.0 · Đối chứng widget trên bản gộp không bật bản vá

Ngày 19/12/2026 UTC. **PASS** cho thay đổi kích thước trước đăng nhập trên Pixel Launcher. **BLOCKED** cho nghiệm thu sau đăng nhập và phát hành.

[Hai phép đo ban đầu](02-widget-launcher.md) khác nhau cả về cách đóng gói lẫn tài nguyên. Lần này thêm [đối chứng gộp](widget-control.json) có cùng chứng thư thử với bản vá, không chọn bản vá nào. [So sánh APK](apk-comparison.json) cho thấy hai bản ký thử có cùng bảng tài nguyên, kê khai và DEX, chỉ khác nội dung XML của widget trong phần tải đã so. [Phép so trước và sau gộp](49-merge-comparison.md) ghi riêng các khác biệt với bốn phần gốc.

| Mốc đo theo pixel | [Gốc](widget-stock.json) | [Gộp, ký lại](widget-control.json) | [Đã vá](widget-patched.json) |
|---|---:|---:|---:|
| Thêm widget | 452 × 588 | 452 × 588 | 452 × 588 |
| Kéo cạnh phải vào một cột | 452 × 588 | 452 × 588 | 205 × 588 |
| Kéo cạnh dưới lên một hàng | 452 × 588 | 452 × 588 | 205 × 273 |
| Kết thúc phép thử | 452 × 588 | 452 × 588 | 452 × 588 |

Ba AVD riêng dùng cùng bản dựng Android 15 API 35 Google Play, Pixel 6, 1080 × 2400, 420 dpi. Hai cột gốc và đã vá dùng lại số liệu trước. Với cột giữa, tạo máy mới `kx-widget-merged-35`, tắt camera trước và sau, RAM 3072 MiB, UID shell 2000, ro.debuggable=0. Đối chiếu SHA-256 trước khi cài và trên bản đã cài, mở ứng dụng rồi về màn hình chính. Chạy [công cụ tại ce8ec08f](../scripts/test_widget_launcher.py) với chế độ `control`. Nhấn widget mở MainActivity. Khi trở về, kích thước vẫn giữ nguyên. Đã xóa AVD tạm sau thử.

```powershell
python -X utf8 scripts/test_widget_launcher.py $adb emulator-5594 control report-control-new.json
```

Trong ba lượt này, chỉ bản có thay đổi XML cho phép thu nhỏ. Không kết luận về cắt ảnh, đồng bộ, đăng nhập, thông báo, pin, thiết bị thật hoặc trình khởi chạy khác. Cổng kiểm tra từ chối dùng lại máy ảo, dùng APK vá làm đối chứng hoặc ghi nhận đối chứng thu được như bản vá.
