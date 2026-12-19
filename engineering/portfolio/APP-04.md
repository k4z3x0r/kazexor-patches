# APP-04 · Amazon Music · Clarify queue reordering

R-04 · `codex/v2-app-04` · `task-app-04` · **BLOCKED**. [Danh mục](inventory.json) ghi 20 thẻ nhưng chỉ 19 danh mục phát hành có `com.amazon.mp3`. [Google Play](https://play.google.com/store/apps/details?id=com.amazon.mp3) xác nhận Amazon Mobile LLC. [#319](https://github.com/k4z3x0r/kazexor-patches/issues/319) chỉ nhắc mã gói trong danh sách theo dõi. Khi rà các vấn đề và bình luận theo trang, chưa thấy bằng chứng TalkBack đọc nhầm hành động trong hàng đợi.

## Phân biệt phát nhạc và đổi thứ tự

[Đề xuất](README.md) phụ thuộc vào việc hàng đợi hiện tại cho phép đổi thứ tự. Chưa có [APK gốc](local-inputs.json) để xác minh. Trên máy thử riêng, xác minh phiên bản, chứng thư và loại tài khoản được phép. Xếp ba bài thử A, B, C. Để A phát, chọn tay nắm của C bằng TalkBack, chuyển C lên trước B rồi hoàn nguyên. Không ghi tên bài, thông tin tài khoản hay âm thanh.

- Tiêu chí đạt gồm đọc đúng thao tác một lần trong từng ngôn ngữ, giữ nguyên bài đang phát, thứ tự A–C–B rồi A–B–C, và không đổi danh sách đã lưu. Đối chiếu cả hàng đang phát và hàng không thể di chuyển.
- Nếu thiếu thao tác sắp xếp cho người dùng trợ năng, chỉ thêm nhãn sẽ không giải quyết được. Dừng đề xuất này khi thiếu hành động, đã có nhãn đúng hoặc nút dùng chung với phát nhạc. Không thay giới hạn tài khoản.
- Chỉ thử trên mẫu XML tự tạo khi xác nhận có tay nắm riêng và chuỗi đã dịch phù hợp. Từ chối trùng tay nắm, thiếu chuỗi hoặc sai phiên bản. Lần áp dụng thứ hai không thay đổi thêm. Cần đối chiếu bản gốc, bản chỉ ký lại và ứng viên trước khi xét phân phối.
