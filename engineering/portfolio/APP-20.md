# APP-20 · YouTube Kids · Readable parent timer labels

R-20 · `codex/v2-app-20` · `task-app-20` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.kids) nhận diện `com.google.android.apps.youtube.kids`. [Google hướng dẫn phụ huynh](https://support.google.com/youtubekids/answer/6130558?hl=en) vào cài đặt qua xác minh, điều chỉnh thời lượng rồi chủ động bắt đầu hẹn giờ. Khi hết giờ ứng dụng khóa và cần thao tác của người lớn. Chưa thấy báo cáo phù hợp khi lọc vấn đề và bình luận theo tên sản phẩm và mã gói.

## Chỉ xét nhãn trước khi bắt đầu

[28 danh mục lịch sử](inventory.json) không cho biết cách bố trí hiện tại. Thiếu [APK gốc](local-inputs.json). [Đề xuất](README.md) chỉ xét số và đơn vị ngay trên màn hình chọn thời lượng sau khi người lớn hoàn tất xác minh bình thường. Không dùng hồ sơ trẻ em, không ghi mã hay câu trả lời, không thay xác minh, thời hạn hoặc màn hình khóa.

- Người lớn thử trên máy riêng với bản đã xác minh, khi chưa có bộ đếm đang chạy. Chọn giá trị thấp nhất, cao nhất và điểm chuyển từ một sang hai chữ số nếu có. So số và đơn vị do TalkBack đọc với phần hiển thị khi dùng thanh trượt và nút tăng giảm. Thử cửa sổ hẹp, cỡ chữ 200% và hướng chữ phải sang trái.
- Rời màn hình trước khi bắt đầu. Xác nhận không có bộ đếm tự chạy và lần vào lại vẫn tuân thủ quy trình gốc. Tách phép thử hết giờ nếu được phép trên môi trường riêng, chỉ quan sát trạng thái khóa tự nhiên.
- Loại đề xuất nếu bản gốc đã đọc đủ. Chỉ thử XML riêng của nhãn trên mẫu tự tạo, từ chối thành phần dùng chung với màn hình xác minh hoặc đồng hồ đếm ngược. Hai lần áp dụng phải giữ nguyên giới hạn, bước nhảy và các hành động. Chưa thử thiết bị hoặc tạo bản vá.
