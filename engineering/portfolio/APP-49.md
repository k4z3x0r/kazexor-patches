# APP-49 · WhatsApp · Separate voice recording cancellation

**BLOCKED** · R-49 · `codex/v2-app-49` · `task-app-49` · mốc `c4106b29`. [Google Play](https://play.google.com/store/apps/details?id=com.whatsapp) xác nhận `com.whatsapp`. Có [28 danh mục phát hành](inventory.json), chưa có [APK đã xác minh](local-inputs.json). Bình luận [#265](https://github.com/k4z3x0r/kazexor-patches/issues/265) chỉ nhắc WhatsApp trong ví dụ về album ảnh. Chưa thấy bằng chứng bấm nhầm khi ghi âm.

## Phạm vi bản nháp

[WhatsApp](https://faq.whatsapp.com/1044960269529733/?cms_platform=android) hướng dẫn nghe trước tin nhắn thoại. [Meta](https://about.fb.com/news/2022/03/new-voice-message-features-on-whatsapp/) mô tả tạm dừng và ghi tiếp. Cần quan sát riêng khi đang ghi rảnh tay, tạm dừng và nghe lại. Chưa rõ nút xóa và gửi có đứng cạnh nhau ở trạng thái nào. Loại thao tác vuốt trước khi khóa, tin nhắn video và chế độ nghe một lần.

1. Trên thiết bị riêng, dùng cuộc trò chuyện với chính tài khoản thử, kiểm tra trước rằng không có bản nháp. Ngắt mạng, dùng âm mẫu vô danh, khóa ghi rồi tạm dừng. Nếu thao tác không khả dụng ngoại tuyến, dừng. Không nhấn gửi, không thử chạm sát nút gửi trên ứng dụng thật.
2. Đo khoảng trống và thứ tự TalkBack, chỉ chọn đúng nút xóa. Xác nhận microphone đã dừng, không có bong bóng mới, hàng đợi gửi hoặc bản nháp khi mở lại. Không lưu âm thanh hoặc nội dung trò chuyện.
3. Chỉ thử chạm ranh giới trên mẫu ngoại tuyến tự tạo với bộ đếm hành động. Hủy phải gọi xóa đúng một lần và gửi bằng không. Khoảng trống không được gọi hành động nào. Từ chối bố cục dùng chung với video hoặc không có hai hành động riêng. Nếu không tái hiện được nguy cơ, dừng [đề xuất](README.md). Chưa triển khai.
