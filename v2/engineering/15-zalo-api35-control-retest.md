# Zalo 26.12.02 · đối chứng ký thử trên Android 15

Ngày 19/12/2026 UTC. Thử nghiệm bổ sung dùng AVD Pixel 6 Android 15 API 35, ảnh Google Play x86_64 có native bridge ARM64, bản hệ thống user (`ro.debuggable=0`, UID lệnh 2000). Gói `com.zing.zalo` chưa cài và hồ sơ thoát ban đầu rỗng. Đã xác minh SHA-256 từng phần, chữ ký thử, phiên bản ứng dụng 26.12.02 (261202901), chờ 30 giây sau cài, rồi mở màn hình SplashActivity.

Đây là bộ APK gốc chỉ căn chỉnh/ký lại, không áp dụng thay đổi XML. Android nhận lệnh mở, nhưng ứng dụng không còn chạy hoặc ở tiền cảnh tại các mốc 3, 7 và 15 giây. Hồ sơ tiến trình ghi một `EXIT_SELF`, trạng thái 0, `UNKNOWN` subreason. Không lưu log thô; chỉ lưu dữ liệu môi trường, mã băm, mẫu tiến trình và mã lý do thoát trong [zalo-api35-control-retest.json](zalo-api35-control-retest.json). Gói thử đã được gỡ khỏi AVD sau phép đo.

Sau đó, phép thử được lặp thành cặp trên cùng cấu hình AVD: APK stock chính thức chạy ổn định 3/3 mẫu, không có hồ sơ thoát; sau khi gỡ stock, hồ sơ giữa hai lượt trở về 0; bộ chỉ ký lại thất bại 3/3 mẫu với `EXIT_SELF`. Bằng chứng stock/control đặt cạnh nhau nằm trong [zalo-api35-paired-retest.json](zalo-api35-paired-retest.json). Điều này loại được lỗi chung của AVD ở lượt paired; vẫn chưa xác định lý do ứng dụng từ chối gói đã ký lại.

Kết quả **FAIL** xác nhận thêm rằng bản ký thử không ổn định trên API 35. Vì không có bản vá tài nguyên trong biến thể này, lỗi không thể quy riêng cho XML đã sửa. Kết quả phù hợp với vấn đề liên quan đến ký lại/đóng gói hoặc kiểm tra nội bộ ứng dụng, nhưng chưa xác định cơ chế. Không thử vượt kiểm tra toàn vẹn và không tuyên bố đã sửa. Giữ chặn phát hành cho Zalo 26.12.02.
