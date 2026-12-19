# Mốc kiểm chứng Zalo Android 14 cách ly

Ngày 19/12/2026 UTC. Thay biên bản Android 14 cũ dùng chung AVD bằng ba AVD độc lập: stock, control chỉ ký lại và gói patched. Mỗi lượt bắt đầu với gói Zalo chưa cài và hồ sơ thoát bằng 0; các mã băm APK cài, tên AVD và thuộc tính môi trường được lưu trong [zalo-api34.json](zalo-api34.json).

Kết quả: stock PASS (3/3 mẫu tiến trình và tiền cảnh, 0 hồ sơ thoát); control FAIL (1/3 mẫu tiến trình, 3/3 tiền cảnh, 13 hồ sơ EXIT_SELF); patched FAIL (1/3 mẫu tiến trình, 3/3 tiền cảnh, 16 hồ sơ EXIT_SELF). Đây là bản ghi hệ thống, không phải số lần mở ứng dụng. Kết quả xác nhận bản chỉ ký lại cũng gặp lỗi; chưa xác định nguyên nhân nội bộ.

Đã cập nhật trình đo cách ly và cổng để yêu cầu ba AVD riêng, hồ sơ thoát ban đầu bằng 0, mã băm đầu vào chính xác và đủ mẫu. Bổ sung kiểm thử hồi quy cho việc dùng chung AVD và hồ sơ thoát có sẵn. Kiểm chứng: Gradle `test` PASS (5 bài Kotlin); `scripts/test_gate.py` PASS (72 bài); `scripts/provenance_attribution_gate.py --strict` PASS, MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.

Phép thử này không giải quyết lỗi khởi động, không kiểm tra tính năng Zalo sau đăng nhập và không thay thế kiểm tra trên điện thoại thử. Phát hành vẫn BLOCKED. Không cài APK lên Xiaomi 22081212G đang kết nối vì đây là máy chính.
