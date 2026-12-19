# Mốc kiểm chứng Zalo Android 14 cách ly

Ngày 19/12/2026 UTC. Sau các lượt khám phá bắt đầu quá sớm sau khi AVD khởi động, phép đo chính được lặp lại trên ba AVD riêng đã xóa dữ liệu. Mỗi bộ được cài sau khi Android báo boot complete, chờ thêm 30 giây, rồi mới mở Zalo. Hồ sơ thoát ban đầu đều bằng 0. Mã băm, trạng thái tiến trình và tiền cảnh, cùng chẩn đoán đã lọc nằm trong [zalo-api34.json](zalo-api34.json).

Kết quả: stock PASS (3/3 mẫu tiến trình/tiền cảnh, 0 bản ghi thoát); control chỉ ký lại FAIL ở mẫu cuối (2/3, 16 bản ghi EXIT_SELF); patched FAIL tiêu chí ổn định (3/3 mẫu tiền cảnh, 16 bản ghi EXIT_SELF). Chẩn đoán từ logcat chỉ ghi tên lớp ngoại lệ, nhóm sự kiện và số liệu hệ thống; các lần thấy `process_died` của gói ký thử không kèm ngoại lệ. Đây là tương quan, chưa xác định nguyên nhân. Bản ghi thoát không phải số lượt mở ứng dụng.

Các lượt khám phá không chờ máy ổn định có khi stock cũng FAIL; đã loại chúng khỏi trạng thái nghiệm thu và giữ lại trong thư mục audit ngoài nhánh tích hợp để truy nguyên. Trình đo mới yêu cầu khoảng chờ 30 giây sau cài và cổng bắt buộc giá trị này. Cổng cũng kiểm tra AVD riêng, mã băm đầu vào, hồ sơ thoát ban đầu, mẫu quan sát và định dạng chẩn đoán đã lọc.

Kiểm chứng mã sau cập nhật: Gradle `test` PASS (5 bài Kotlin); `scripts/test_gate.py` PASS (75 bài); `scripts/provenance_attribution_gate.py --strict` PASS, MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`. Cổng `--strict --release` chặn đúng các bằng chứng còn thiếu: Zalo API 34, Zalo API 35 đối chứng ký thử, Zalo khởi động/tính năng và nghiệm thu thủ công Locket. Phát hành vẫn BLOCKED; máy thật hiện thấy là Xiaomi 22081212G, máy chính, không cài APK lên đó.

## Kiểm tra đối chứng bổ sung trên Android 15

Ngày 19/12/2026 UTC, bản Zalo 26.12.02 chỉ ký lại cũng được thử trên AVD API 35 độc lập sau khi chờ 30 giây. Mã băm ba APK khớp hồ sơ trước đó; không có gói hay hồ sơ thoát cũ. Lệnh mở được chấp nhận, nhưng cả ba mẫu 3/7/15 giây đều không có tiến trình hoặc màn hình tiền cảnh. Hệ thống ghi một `EXIT_SELF`, trạng thái 0. Phép thử cặp trên cùng cấu hình AVD cho stock 3/3 PASS và control 3/3 FAIL, hồ sơ giữa lượt bằng 0. [Biên bản API 35](15-zalo-api35-control-retest.md) và dữ liệu đã lọc được thêm vào kiểm toán; không ghi log thô. Kết quả cho thấy stock chạy ổn định ở cùng môi trường, còn bộ ký thử tự thoát; chưa xác định cơ chế nội bộ.
