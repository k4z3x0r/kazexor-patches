# APP-29 · CamScanner · Clarify page rotation buttons

R-29 · `codex/v2-app-29` · `task-app-29` · `c4106b29`. **BLOCKED** do [thiếu APK](local-inputs.json) của `com.intsig.camscanner`.

[Google Play](https://play.google.com/store/apps/details?gl=US&hl=en_US&id=com.intsig.camscanner) mô tả quét và chỉnh tài liệu. [Sổ lịch sử](inventory.json) ghi 22 danh mục phát hành. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) ghi phiên bản 7.30.5.2611260000 khi theo dõi cửa hàng. Bình luận nói về lưu trữ hồ sơ cũ. Không có kết quả TalkBack cho hai nút xoay. Chưa xác nhận có đủ hai nút riêng.

## Kiểm tra hướng xoay

- Dùng tài liệu tự tạo ngoại tuyến, trang đầu có mũi tên hướng lên và bốn góc đánh số, trang hai là đối chứng. Trên máy riêng với bản gốc đã kiểm chứng, nghe từng nhãn và kiểm tra hướng thực sau từng thao tác. Nếu chỉ có một nút xoay hoặc đã phân biệt được cả hai thì dừng [đề xuất](README.md).
- Chỉ cho phép liên kết mô tả khi tìm được tài nguyên bản địa hóa đúng chiều cho từng nút riêng trong trình sửa trang. Từ chối nhãn dùng cho xoay camera, thiếu bản dịch, hai nút trùng đích hoặc hành động sinh động. Trên mẫu tự tạo, lặp lại không tạo nhãn thứ hai.
- **MANUAL_TEST_REQUIRED**. Đối chiếu ba bản theo quy trình chung. TalkBack đọc đúng một nhãn mỗi nút kể cả khi giao diện phải sang trái. Xoay trái rồi phải đưa trang đầu về hướng cũ, trang hai không đổi. Không lưu lên mạng, không dùng giấy tờ thật. Chưa xác minh phiên bản hay chứng thư.
