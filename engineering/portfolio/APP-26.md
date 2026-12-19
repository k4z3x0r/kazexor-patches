# APP-26 · YouTube TV · Mark the focused guide cell

**BLOCKED** · R-26 · `codex/v2-app-26` · `task-app-26` · mốc `c4106b29`.

[Google Play](https://play.google.com/store/apps/details?hl=en&id=com.google.android.youtube.tvunplugged) xác nhận YouTube TV của Google LLC, mã `com.google.android.youtube.tvunplugged`. [Trợ giúp YouTube TV](https://support.google.com/youtubetv/answer/7067974?hl=en) mô tả thẻ Live cho phép duyệt các kênh và lịch phát. Không suy từ đó cấu trúc lưới, độ dày viền hay quyền xem. [Lịch sử](inventory.json) có 28 danh mục phát hành. [Sổ đầu vào](local-inputs.json) chưa có bộ này. Lọc vấn đề mở, đóng và bình luận theo tên cùng hậu tố tvunplugged chưa tìm thấy tình huống mất dấu tiêu điểm.

## Đo bằng điều khiển TV

1. **MANUAL_TEST_REQUIRED** trên Android TV thật, tài khoản thử đủ quyền tại khu vực được hỗ trợ. Dùng bản gốc đã xác minh. Từ thẻ Live di chuyển qua hai kênh và ba khoảng giờ kể cả một ô phát trực tiếp, sau đó đi ngược. Chỉ ghi tọa độ tương đối và số lần mất viền, không thu lịch xem. Nếu đã nhận biết rõ từng bước thì bỏ [đề xuất](README.md).
2. Chỉ cân nhắc viền phía trong khi XML có trạng thái tiêu điểm riêng. Loại nền dùng chung cho trạng thái đang phát, đã chọn hoặc bị vô hiệu hóa, và bề mặt vẽ động. Mẫu có hai ô liền nhau phải giữ nguyên kích thước, chữ, chỉ báo và khoảng cách khi đổi tiêu điểm.
3. Đối chiếu gốc, ký lại và ứng viên cùng độ phân giải. Mỗi lần nhấn di chuyển đúng như gốc, chỉ một ô mang viền tiêu điểm, không tự phát kênh hoặc đổi thứ tự. Dừng nếu bản ký lại khác hành vi. Chưa chạy thử hoặc xác minh tương thích.
