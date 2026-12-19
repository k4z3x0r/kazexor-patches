# APP-56 · Telegram trên Google Play · Read full folder names

R-56 · `codex/v2-app-56` · `task-app-56` · mốc `c4106b29`. **BLOCKED**. [Telegram phân biệt](https://core.telegram.org/reproducible-builds) `org.telegram.messenger` từ [Google Play](https://play.google.com/store/apps/details?id=org.telegram.messenger) với `org.telegram.messenger.web` tải trực tiếp của APP-57. [Sổ lịch sử](inventory.json) ghi 22 danh mục phát hành cho APP-56. Chưa có [đầu vào](local-inputs.json) đúng kênh.

## Giả định phải kiểm tra trước

[Telegram mô tả thư mục](https://telegram.org/blog/folders) dưới dạng các thẻ có thể chuyển bằng thao tác vuốt. Chưa xác nhận có hộp chuyển thư mục riêng như [đề xuất](README.md). Bình luận [#265](https://github.com/k4z3x0r/kazexor-patches/issues/265) nhắc Telegram như một album ảnh, không mô tả tên thư mục cuộc trò chuyện bị cắt. Không chuyển đề xuất sang thanh thẻ nếu không tìm thấy hộp chuyển.

## Thiết kế phép thử

- Dùng tài khoản thử đã có hai thư mục với tên hợp lệ dài bằng nhau, chỉ khác ký tự cuối. Mỗi thư mục chứa một cuộc trò chuyện thử khác nhau. Không đọc tin, tạo liên kết chia sẻ hoặc sửa bộ lọc.
- Nếu có hộp chuyển, đối chiếu tên đầy đủ, ký tự cuối và nhãn TalkBack ở 100% và 200% khi cửa sổ hẹp. Chọn từng tên, xác nhận đúng thẻ và danh sách thử rồi chuyển về thẻ ban đầu. Nếu phân biệt được cả hai tên trong giao diện gốc, dừng.
- Trên mẫu tự tạo, chỉ cho phép tối đa hai dòng trong hàng của hộp chuyển. Giữ nguyên huy hiệu đếm, thứ tự và vùng chạm, kể cả khi xuống dòng. Từ chối kiểu dùng chung với thanh thẻ hoặc nhãn trên từng cuộc trò chuyện. Chưa xác minh cấu trúc, biên dịch hay chạy bản vá.
