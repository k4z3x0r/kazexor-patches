# APP-24 · Gboard · Increase number row legibility

R-24 · `codex/v2-app-24` · `task-app-24` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) nhận diện `com.google.android.inputmethod.latin`. [Google](https://support.google.com/gboard/answer/6102154?co=GENIE.Platform%3DAndroid&hl=en) đã cung cấp lựa chọn chủ đề. [#47](https://github.com/k4z3x0r/kazexor-patches/issues/47) có bình luận hỏi về việc hỗ trợ lại Gboard trong luồng báo lỗi truyền hình ảnh. Đối chiếu vấn đề và bình luận theo trang chưa thấy lỗi cụ thể về hàng số. [28 danh mục lịch sử](inventory.json) chưa chứng minh lợi ích riêng.

## Ưu tiên thử chủ đề có sẵn

Thiếu [bộ cài gốc](local-inputs.json). [Giả thuyết](README.md) cần kiểm tra trên máy thử riêng ngoại tuyến, không có dữ liệu thật. Không đổi bàn phím trên thiết bị cá nhân. Không thu phím, chụp vùng nhập, truy cập khay nhớ, ghi nội dung gợi ý hoặc thử ở trường mật khẩu.

1. Xác minh gói, chứng thư và phiên bản. Mở trường văn bản rỗng trong ứng dụng thử cục bộ. Phân biệt hàng số riêng với ký tự nhấn giữ và bàn phím chỉ nhập số. So chủ đề sáng, tối và có viền ở hai hướng màn hình. Nếu chủ đề có sẵn giải quyết vấn đề, ghi cách chọn và dừng.
2. Chỉ xét màu chữ số nếu có kiểu riêng cho hàng này. Đặt mục tiêu tương phản chữ thường tối thiểu 4,5:1 với nền phím. Từ chối mẫu dùng chung với hàng chữ, gợi ý hoặc ký hiệu phụ, màu tự sinh và phím tự vẽ. Mẫu XML tự tạo phải cho cùng kết quả khi áp dụng lại.
3. Gõ dãy số giả bằng tay trong cả hai hướng. Đối chiếu tại chỗ thứ tự, số lần nhận và vị trí chạm. Chỉ ghi đạt hoặc không đạt. Giữ nguyên mã phím, nhấn giữ, xử lý ngôn ngữ và phương thức nhập. Chưa có kiểm thử trên thiết bị.
