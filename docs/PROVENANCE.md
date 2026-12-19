# Nguồn gốc và giới hạn bằng chứng

[Hồ sơ từng tệp](provenance-registry.json) ghi nhận tệp, tác giả hoặc nhóm đóng góp, lịch sử, nguồn, giấy phép, kiểm thử và SHA-256. Chuẩn hóa xuống dòng LF cho văn bản. Tệp nhị phân được băm nguyên trạng.

Thư mục triển khai ban đầu trống. Chỉ tiếp nhận công cụ dựng đã kiểm tra, API, tài liệu nền tảng và thông tin đo từ APK gốc. Kiểm toán mã cũ ở thư mục riêng. Đã tiếp xúc với lịch sử và tài liệu dự án, có trợ giúp của AI. Hai bản vá được viết trong đợt này. Đợt rà tự động tách biệt đã kiểm tra [nguồn của hai bản vá](../engineering/reviews/product-origin.json), gồm yêu cầu trước triển khai và đối chiếu với APK gốc. Vẫn cần chủ dự án duyệt trước phân phối. Việc trùng mã băm xác nhận nội dung đã ghi, không xác nhận tác giả.

Đầu vào được kiểm tra bằng apksigner, aapt2 và [chữ ký công bố](compatibility/stock.json). Lịch sử tải ban đầu của các tệp cục bộ chưa có chứng từ riêng. Không phân phối ứng dụng gốc. Xem [nguồn và mốc so sánh](UPSTREAM.md).
