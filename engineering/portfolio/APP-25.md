# APP-25 · YouTube cho Android TV · Restore focus to player controls

R-25 · `codex/v2-app-25` · `task-app-25` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.google.android.youtube.tv) xác định `com.google.android.youtube.tv`. [Trợ giúp YouTube trên TV](https://support.google.com/youtube/answer/7583931?hl=en) mô tả cách dùng phím lên hoặc xuống để hiện chi tiết khi đang xem. Tài liệu không đảm bảo thứ tự tiêu điểm giữa thanh tiến trình và từng hàng nút. [28 danh mục quá khứ](inventory.json) không cho biết bố cục phiên bản hiện nay. Chưa tìm thấy vấn đề hay bình luận phù hợp khi lọc theo trang.

## Phân biệt hiện lớp điều khiển và di chuyển tiêu điểm

[Đề xuất](README.md) chỉ xét lúc điều khiển đã hiện. Thiếu [APK gốc](local-inputs.json) và kết quả đo trên Android TV. Không dùng thao tác chạm trên điện thoại hoặc kết quả YouTube TV di động thay cho điều khiển từ xa.

- **REAL_DEVICE_TEST_REQUIRED**. Xác minh chứng thư, phiên bản và kiểu thiết bị. Phát video thử được phép tua. Dùng điều khiển vật lý để hiện các nút, đưa tiêu điểm đến thanh tiến trình, nhấn xuống rồi lên. Ghi vai trò đích sau mỗi lần bấm, không ghi nội dung hoặc lịch sử xem. Lặp lại khi tạm dừng và sau khi lớp điều khiển tự ẩn rồi hiện lại.
- Yêu cầu luôn thấy một tiêu điểm khi di chuyển, không tua hoặc kích hoạt nút ngoài ý muốn, có đường quay lại thanh tiến trình và có thể dùng Back để đóng lớp điều khiển theo hành vi gốc. Không thay chức năng trái, phải, chọn và Back. Đối chiếu luồng trực tiếp không tua được nếu có.
- Nếu tái hiện vòng cụt, chỉ xét liên kết tiêu điểm XML tĩnh giữa các nút thực sự có mặt. Kiểm tra đồ thị trên mẫu tự tạo có nút ẩn, đích bị thiếu, đích trùng và hàng tùy chọn bị loại bỏ. Từ chối đích không nhận tiêu điểm, giao diện điều khiển từ xa qua dịch vụ hoặc lớp vẽ động. Áp dụng lại phải giữ nguyên đường đi. Dừng nếu bản gốc đi lại được.
