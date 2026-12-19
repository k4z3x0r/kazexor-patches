# Locket 2.6.0 · Mở biểu mẫu đăng nhập trên Xiaomi và đối chứng Zalo

## Locket trên điện thoại

Ngày 19/12/2026 UTC. [Biên bản đã lọc](locket-api35-phone-entry.json). Trên Xiaomi 22081212G Android 15 ARM64, bản Lab vẫn báo không thể đăng nhập sau khi chạm Thử lại. Không thu được dòng mới theo UID trong khoảng quan sát đó. Theo yêu cầu thay bản cài trên điện thoại, đã gỡ Locket cũ và bản Lab, cài bản thử giữ mã gói gốc. Không đưa APK cũ hoặc dữ liệu tài khoản vào kho. Gỡ ứng dụng xóa phiên đăng nhập cục bộ.

Xác nhận chữ ký thử và căn chỉnh trước khi cài. Đối chiếu SHA-256 trên thiết bị bằng ADB thường và kiểm tra lại với quyền root. Ứng dụng không yêu cầu root. Lệnh mở trả về thành công, TotalTime 1.861 ms. Chạm Đăng nhập đưa tới ô email và lựa chọn dùng số điện thoại. Không còn hộp lỗi ở bước này. Không thấy bản ghi thoát của bản mới khi kiểm tra, có đăng ký nhà cung cấp widget. Không nhập hoặc ghi thông tin xác thực.

**PASS** cho cài, mở và đến biểu mẫu trên điện thoại này. **MANUAL_TEST_REQUIRED** cho xác thực, điều hướng, camera, đồng bộ, thông báo, widget có nội dung và độ ổn định. Thiết bị đã root. Không dùng kết quả này làm [nghiệm thu điện thoại không root](13-device-acceptance.md). [Đối chứng đổi tên](37-locket-login.md) vẫn là căn cứ phân biệt hai mã gói.

## Đối chứng Zalo đang chạy trước khi chuyển sang điện thoại

[Biên bản API 35](zalo-api35-preserved.json) đo riêng trên một AVD mới. Dùng đúng ba phần [giữ nguyên vị trí](41-zalo-preserved.md) rồi thử bộ gốc. Cả hai dùng install-multiple --no-incremental, xác nhận băm trước và sau cài, chờ 30 giây, hồ sơ thoát trống trước khi mở và kiểm tra gói vắng mặt sau khi gỡ. Bộ đo dựa trên 64209bb0, đổi đích sang API 35, tên AVD, nhãn hai bộ và cách cài. Máy ảo này đã tắt.

Bộ ký thử không còn tiến trình ở cả ba mốc, có một EXIT_SELF mã 0 và một dòng System.exit. Bộ gốc ở tiền cảnh cả ba mốc và không có bản ghi thoát. **BLOCKED** cho Zalo. Không thay đổi Zalo trên điện thoại.
