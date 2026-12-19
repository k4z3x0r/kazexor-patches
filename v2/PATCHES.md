# Hai bản vá thử nghiệm

Danh mục [do Morphe tạo](patches-list.json) cho phiên bản 2.0.0-dev.1. Chưa có gói v2 công khai. Cả hai thay đổi đều cố định tại lúc vá và mặc định bỏ chọn.

| Ứng dụng | Tên trong Morphe | Tác dụng và giới hạn |
|---|---|---|
| Zalo 26.12.02 · 261202901 · API 32+ | Hide conversation shortcuts in Android sharing | Bỏ khai báo đích hội thoại khỏi XML chia sẻ. Không xóa gợi ý đã lưu hay dịch vụ chọn người nhận cũ. Zalo tự thoát khi thử gói đã ký lại. |
| Locket 2.6.0 · 684 · API 29+ | Allow a narrower home screen widget | Giảm ngưỡng kéo hai chiều từ 110 xuống 48 dp. Lúc thêm vẫn là 2 × 2 ô. Kích thước khả dụng tùy trình khởi chạy. |

Chỉ thử với các phần APK arm64-v8a đã ghi trong [hồ sơ tương thích](docs/compatibility/stock.json). Để hoàn tác hãy dựng lại từ đầu vào gốc, bỏ chọn bản vá. Không ghi đè ứng dụng đang chứa dữ liệu. [Tiêu chí nghiệm thu](engineering/01-requirements.md).
