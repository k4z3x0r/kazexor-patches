# Đo lại Zalo trên Android 14 và đối chiếu danh mục

Ngày 19/12/2026 UTC. [Kết quả đã lọc](zalo-api34-timed.json) từ mã 64209bb0. Mỗi bộ dùng một AVD Pixel 6 mới, tên và thư mục dữ liệu riêng, ảnh Google Play API 34 có ARM64 dịch, không tải snapshot. Chạy lần lượt bộ chỉ ký lại, bộ gốc và bộ gộp đã vá. Kiểm tra đầu vào bằng chứng thư, SHA-256 và căn chỉnh. Đối chiếu tệp đã cài, chờ 30 giây, xác nhận không có bản ghi thoát ban đầu. Mỗi bộ nhận một lệnh mở. Không đăng nhập. Gỡ đúng bộ thử sau khi đối chiếu lại và tắt từng máy ảo.

| Bộ | Mốc bắt đầu đọc trạng thái (ms) | Tiền cảnh và có tiến trình | Bản ghi thoát | Dòng System.exit | Kết quả |
|---|---|---|---|---|---|
| Chỉ ký lại | 3000, 7000, 15000 | 3/3 | 16 | 17 | FAIL |
| Gốc | 3000, 7000, 15001 | 3/3 | 0 | 0 | PASS |
| Đã vá | 3000, 7000, 15000 | 0/3 | 16 | 16 | FAIL |

## Kết luận và giới hạn

**BLOCKED**. Mọi bản ghi thoát ở lượt này đều là EXIT_SELF với mã 0. Hệ thống ghi lịch sử tiến trình, không đếm số lần người dùng mở ứng dụng. Số dòng log và số bản ghi thoát có thể khác vì chúng được đọc nối tiếp từ hai nguồn. Mỗi mẫu chỉ thể hiện thời điểm bắt đầu truy vấn ADB. Không khẳng định cùng một tiến trình sống xuyên suốt các lần lấy mẫu. Bản chỉ ký lại đã tự thoát dù xuất hiện ở cả ba mốc. Chưa xác định lý do nội bộ. Không suy ra riêng chữ ký là nguyên nhân. Xem [phép thử Android 15](34-zalo-reverse.md).

Giữ [hồ sơ cũ](zalo-api34.json). Hai tập lệnh trước chờ lần lượt 3, 7 và 15 giây nên thời điểm thực tế sớm nhất tương ứng là 3, 10 và 25 giây kể từ lúc lệnh mở trả về. Không dùng các nhãn cũ làm thời điểm tuyệt đối. Bộ lọc trước có thể gộp dòng lặp hoặc gán lỗi tiến trình khác khi log xen kẽ. Không sử dụng số nhóm lỗi cũ để quy nguyên nhân. Lượt mới dùng đồng hồ đơn điệu, đếm từng dòng theo PID ở đầu bản ghi và bỏ nội dung thô. Cổng từ chối mốc sớm hoặc trễ từ một giây, kết quả trái hồ sơ thoát và đối chứng đăng nhập Locket trùng khai báo giữa hai mã gói.

## Phạm vi danh mục

Đối chiếu 58 dòng [tác vụ](portfolio/README.md) với [nguồn công khai](portfolio/public-sources.md), 56 hồ sơ riêng ngoài danh mục và hai bộ đang thử. Kiểm tra tệp, tiêu đề, mã gói, người phụ trách, trạng thái và liên kết cục bộ. Không tự mở đường dẫn bên ngoài từ hồ sơ ứng dụng. Giữ yêu cầu xác nhận chế độ xem trước của LINE, không bấm thêm bản ghi YouTube TV và không thay lựa chọn cập nhật bắt buộc của Telegram.

Gradle 9.9.3 dựng lại đúng MPP, năm kiểm thử tài nguyên và kiểm tra API đạt. Đã kiểm tra 14 lớp DEX, 229 thành phần và 398 tệp phụ thuộc. Tùy chọn --warning-mode all báo Configuration.setVisible(boolean) khi cấu hình mô-đun patches. Không tìm thấy lời gọi này trong tập lệnh Kotlin DSL của dự án. Cần kiểm tra lại trước khi nâng Gradle.
