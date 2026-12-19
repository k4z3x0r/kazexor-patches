# APP-37 · ChatGPT · Separate copy and feedback controls

**BLOCKED** · R-37 · `codex/v2-app-37` · `task-app-37` · `c4106b29`. [Google Play](https://play.google.com/store/apps/details?id=com.openai.chatgpt) xác nhận `com.openai.chatgpt`. [Sổ lịch sử](inventory.json) chỉ ghi ba danh mục v1.5.0 đến v1.5.2. Không có [bộ gốc](local-inputs.json) để kiểm tra.

[Hướng dẫn OpenAI](https://help.openai.com/en/articles/20001723-using-the-new-experience-in-the-chatgpt-mobile-app) nêu nút dưới câu trả lời và trình đơn tùy chọn. Chưa xác nhận nút sao chép và phản hồi luôn nằm cạnh nhau. Đã lọc vấn đề mở, đóng và bình luận theo ChatGPT và OpenAI. Bình luận về đăng nhập và rà soát mã tự động không chứng minh thao tác sao chép gây gửi đánh giá.

## Giới hạn thử nghiệm

1. Chỉ dùng máy riêng có bộ nhớ tạm trống và câu trả lời mẫu đã có sẵn trong tài khoản thử. Không đọc hội thoại khác, gửi yêu cầu, đánh giá hoặc mở liên kết chia sẻ. Nếu chỉ có mục trong trình đơn hoặc hai đích chạm đã tách rõ, bỏ [đề xuất](README.md).
2. Trên mô hình ngoại tuyến với bộ đếm hành động, chạm giữa và sát mép từng nút ở hai hướng chữ, chữ lớn và màn hình hẹp. Sao chép phải tăng đúng một bộ đếm, phản hồi và chia sẻ đều bằng không. Từ chối tài nguyên dùng chung với sao chép khối mã, thanh đang tạo câu trả lời hoặc bố cục thay đổi động.
3. **MANUAL_TEST_REQUIRED**. Trên bản gốc, ký lại và ứng viên chỉ chạm tâm nút sao chép sau khi xác định rõ mục tiêu. Dán trong vùng thử cục bộ, so đúng văn bản mẫu, kiểm tra không hiện bảng phản hồi và không thay trạng thái đánh giá. Không thử chạm ranh giới trên dịch vụ thật. Chưa xác minh giao diện hay tương thích.
