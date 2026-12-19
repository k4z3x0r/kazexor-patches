# APP-55 · LINE · Keep sticker previews dismissible

**BLOCKED** · R-55 · `codex/v2-app-55` · `task-app-55` · mốc `c4106b29`. [Google Play](https://play.google.com/store/apps/details?id=jp.naver.line.android) xác định `jp.naver.line.android`. Chưa có [bộ gốc](local-inputs.json) dù gói xuất hiện trong [22 danh mục đã phát hành](inventory.json). Tìm theo LINE app và naver chưa thấy tình huống tương ứng trong các vấn đề và bình luận.

## Điều kiện tránh gửi nhầm

[Trung tâm trợ giúp LINE](https://help.line.me/line/?contentId=20000182&lang=en) cảnh báo khi tắt xem trước, chạm nhãn dán sẽ gửi ngay. Phải xác nhận xem trước đã bật trên máy thử trước khi chạm. Nếu không xác nhận được thì dừng, không đổi tùy chọn. Chỉ dùng khay thông thường, loại gợi ý trả lời, ghép nhiều nhãn và nội dung hết hạn.

## Phép đo khi xoay

1. Mở cuộc trò chuyện thử riêng không có tin chờ, chọn một nhãn miễn phí đúng một lần ở chiều dọc. Kiểm tra có nút đóng riêng. Không chạm lại vào nhãn. Nếu không có nút riêng hoặc không hỗ trợ xoay, dừng để xem lại [đề xuất](README.md).
2. Xoay ngang cả hai phía, kiểm tra nút đóng nằm trọn trong khay, tránh vùng khuyết và thanh điều hướng. Nếu ứng dụng tự đóng xem trước khi xoay, thử khởi đầu ở chiều ngang sau khi xác nhận chế độ xem trước. Dùng TalkBack chọn đúng nút đóng. Kiểm tra khay vẫn thao tác được và không có tin nhắn mới.
3. Mẫu ngoại tuyến mô phỏng hai phía vùng khuyết, thử cỡ chữ lớn. Từ chối bố cục trong đó thay lề nút đóng làm dịch chuyển vùng gửi. Không thay cử chỉ, quyền tải hay chế độ xem trước. Chưa chạy kiểm thử thiết bị.
