# APP-23 · Gmail · Reveal attachment sizes

R-23 · `codex/v2-app-23` · `task-app-23` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.google.android.gm) xác định `com.google.android.gm`. Có [20 danh mục phát hành](inventory.json) nhưng không có [APK đầu vào](local-inputs.json). Đã rà vấn đề và bình luận theo trang. [#33](https://github.com/k4z3x0r/kazexor-patches/issues/33) yêu cầu hỗ trợ Gmail, sau đó có trao đổi về thông báo chậm và việc dừng bộ cũ. [#270](https://github.com/k4z3x0r/kazexor-patches/issues/270) nói về Zalo. Chưa có bằng chứng phần dung lượng bị cắt.

## Tách tệp đính kèm khỏi liên kết

[Trợ giúp Gmail](https://support.google.com/mail/answer/6584/send-attachments-with-your-gmail-message-android?co=GENIE.Platform%3DAndroid) phân biệt tệp đính kèm và liên kết Drive. Giới hạn tùy loại tài khoản. [Đề xuất](README.md) chỉ xét hai tệp nhỏ thực sự được đính kèm vào thư nháp.

- Dùng máy riêng với bản gốc đã xác minh và tài khoản thử được phép đồng bộ thư nháp. Không mở hộp thư cá nhân. Để trống người nhận. Đính kèm hai tệp tổng hợp có tiền tố dài giống nhau, một cỡ KB và một cỡ MB. Không gửi thư. Hủy đúng nháp thử sau phép đo.
- Ở 100% và 200%, kiểm tra chữ số, dấu thập phân và đơn vị theo ngôn ngữ. Giữ quy tắc làm tròn gốc, khả năng phân biệt phần cuối tên và nút gỡ đúng tệp. Thử thứ tự ngược để phát hiện nhầm nhãn theo vị trí.
- Chỉ thử giới hạn chiều rộng nếu có trường XML riêng. Từ chối mẫu chỉ có liên kết Drive, tiến trình tải, dung lượng chưa biết, hoặc kiểu dùng chung với thư đến. Không tính lại dung lượng, không đọc nội dung. Trên mẫu tự tạo, lần áp dụng thứ hai phải giữ nguyên bố cục. Nếu bản gốc không hiển thị dung lượng theo thiết kế, dừng đề xuất.
