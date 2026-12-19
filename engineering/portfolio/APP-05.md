# APP-05 · Remini · Distinguish before and after

R-05 · `codex/v2-app-05` · `task-app-05` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.bigwinepot.nwdn.international) mô tả tính năng cải thiện và phục hồi ảnh của `com.bigwinepot.nwdn.international`. [Lịch sử](inventory.json) có 21 danh mục phát hành. Chưa có [bộ gốc](local-inputs.json) để xác nhận thanh so sánh, cấu trúc hai nhãn hoặc độ tương phản. Không tìm thấy báo cáo khớp tên Remini hoặc mã gói trong các vấn đề và bình luận đã lọc theo trang.

## Thử trên lớp hiển thị

[Giả thuyết](README.md) cần đo trên ảnh nền đen, trắng và caro tự tạo, không có khuôn mặt hay dữ liệu cá nhân. Dùng bản gốc đã xác minh trên máy riêng. Nếu dịch vụ cần ảnh chân dung hoặc gửi dữ liệu chưa được phép, dừng phép thử. Không thay quyền sử dụng dịch vụ hay dấu trên ảnh.

1. Đưa thanh trượt đến hai đầu và giữa, đối chiếu nhãn với phía ảnh thực tế trong cả hai hướng chữ. Đo màu chữ và nền ngay phía sau từng nhãn. Đặt mục tiêu 4,5:1 cho chữ thường ở cả ba vị trí. Loại đề xuất nếu kết quả gốc đã đạt hoặc không có hai nhãn.
2. Chỉ xét nền nhãn cục bộ khi xác định được XML tách khỏi ảnh kết xuất. Mẫu âm gồm nhãn vẽ trực tiếp lên ảnh, một kiểu dùng chung và thiếu một phía. Không thay vùng chạm, hướng kéo, vị trí phân cách hay dữ liệu ảnh. Áp dụng hai lần phải cho cùng kết quả.
3. Đối chiếu bản gốc, bản chỉ ký lại và ứng viên trên cùng kết quả xử lý có thể dùng lại. Ảnh lưu không có nhãn giao diện, giữ kích thước và nội dung. Không suy ra tác động của lớp hiển thị từ hai lượt xử lý ảnh độc lập có thể cho đầu ra khác nhau.
