# Danh mục bản thử

**2.0.0-dev.1** · **2 bản vá** cho **2 ứng dụng** · [Danh mục Morphe](patches-list.json) · [Trang chính](README.md)

Các bản vá tĩnh mặc định bỏ chọn. Dựng lại từ [APK gốc](docs/compatibility/stock.json) và bỏ chọn bản vá để hoàn tác. Không cài đè ứng dụng đang chứa dữ liệu.

## Locket (com.locket.Locket)

2.6.0 · mã 684 · API 29 trở lên · arm64-v8a

**Allow a narrower home screen widget**

Lower both Locket widget resize limits from 110 dp to 48 dp. The initial size stays at 2 × 2 cells. Available sizes depend on your launcher.

Khởi động `PASS` · Nghiệm thu tính năng `BLOCKED`

Ngưỡng kéo giảm từ 110 xuống 48 dp trên cả hai chiều. Kích thước ban đầu vẫn là 2 × 2 ô. [Pixel Launcher](engineering/02-widget-launcher.md) cho phép thu xuống 1 × 1 ô.
[Dịch vụ từ chối đăng nhập trên bản ký thử](engineering/43-locket-auth.md). Chưa nghiệm thu đồng bộ ảnh và thông báo.

## Zalo (com.zing.zalo)

26.12.02 · mã 261202901 · API 32 trở lên · arm64-v8a

**Hide conversation shortcuts in Android sharing**

Remove Zalo's sharing shortcut declaration while keeping the normal share action. Older chooser services and cached suggestions may remain.

Khởi động `FAIL` · Nghiệm thu tính năng `BLOCKED`

Bỏ khai báo hội thoại trong bảng chia sẻ Android. Gợi ý cũ có thể còn trong bộ nhớ đệm hoặc dịch vụ chọn người nhận.
Bản ký thử [tự thoát khi khởi động](engineering/09-zalo-case.md).
Cần thư mục phân biệt chữ hoa và chữ thường cho Morphe và tệp tạm của Java.

[Tiêu chí nghiệm thu](engineering/01-requirements.md) · [Kết quả kiểm thử](docs/REBUILD_REPORT.md)
