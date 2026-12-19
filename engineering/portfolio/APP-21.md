# APP-21 · YouTube TV di động · Differentiate recording actions

R-21 · `codex/v2-app-21` · `task-app-21` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.unplugged) xác nhận `com.google.android.apps.youtube.unplugged` hỗ trợ ghi trên đám mây. Đây là dịch vụ YouTube TV trên điện thoại, khác gói YouTube dành cho Android TV. Chưa có [APK gốc](local-inputs.json) hoặc báo cáo khớp lỗi chạm nhầm khi rà vấn đề và bình luận theo trang. Có [28 danh mục lịch sử](inventory.json).

## Tránh thay đổi lịch ghi

[Google](https://support.google.com/youtubetv/answer/7129564?hl=en-BZ) cho biết thêm chương trình vào thư viện sẽ ghi cả lượt đang phát và sắp phát. Không giả định sẽ có hộp xác nhận hoặc cơ hội hủy. [Đề xuất](README.md) chỉ xét cách phân biệt hai hành động nếu chúng thực sự đứng cạnh nhau trong cùng bảng.

1. Dùng tài khoản thử đủ điều kiện, ở khu vực được hỗ trợ và trên điện thoại đã xác minh bộ cài. Chỉ quan sát trạng thái có sẵn. Không đăng ký, thêm, xóa chương trình hay thay cài đặt vị trí.
2. Đối chiếu chương trình đang phát và sắp phát với phông lớn trên màn hình hẹp. Kiểm tra nhãn và thứ tự TalkBack bằng cách chuyển tiêu điểm, không kích hoạt nút. Quay lại bằng Back và xác nhận lịch ghi không đổi. Không lưu lịch xem hoặc tên chương trình.
3. Mô phỏng chạm mép trên mẫu XML tự tạo với bộ đếm cục bộ riêng cho từng nút. Yêu cầu mỗi lần chạm chỉ tăng đúng một bộ đếm, hai lần áp dụng cho cùng kết quả và không thay liên kết hành động. Loại mẫu khi chỉ có một nút, có nút sinh động hoặc khoảng cách đẩy nút ra khỏi cửa sổ. Nếu giao diện gốc đã đủ tách biệt thì dừng.
