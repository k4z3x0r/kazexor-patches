# APP-57 · Telegram tải trực tiếp · Protect update dialog readability

**BLOCKED** cho triển khai và phân phối. R-57, nhánh `codex/v2-app-57`, thư mục `task-app-57`, mốc `76a02aa3`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét khả năng đọc phần mô tả cập nhật khi cỡ chữ lớn trên điện thoại Android.

## Phân biệt hai kênh

- **PASS** cho đối chiếu mã gói qua tài liệu. [Telegram cho Android](https://telegram.org/android) xác nhận bản tải trực tiếp nhận cập nhật từ telegram.org. [Tài liệu chính thức của Telegram](https://core.telegram.org/reproducible-builds) phân biệt rõ `org.telegram.messenger.web` của bản tải từ trang chủ và `org.telegram.messenger` của [Google Play](https://play.google.com/store/apps/details?id=org.telegram.messenger). APP-56 và APP-57 cần mẫu và kết luận riêng. Không chọn theo tên hiển thị hoặc chỉ theo tiền tố.
- [Hồ sơ lịch sử](inventory.json) ghi nhận APP-57 trong 22 danh mục có phát hành, mốc đầu v1.75.0 và cuối v1.92.0. Không có bộ tương ứng trong [sổ APK](local-inputs.json). **UNVERIFIED** cho phiên bản, chứng thư, cấu trúc tài nguyên và hành vi hiện tại. Không tải hay cài ứng dụng.
- Đã đọc danh sách vấn đề mở và đóng theo trang. Không có tiêu đề chứa Telegram hoặc nội dung khớp mã gói trực tiếp, Telegram Direct hay Telegram APK. Tìm theo từ khóa không loại trừ mô tả khác. Chưa có bằng chứng phần ghi chú che nút hoặc mất chữ.

## Giới hạn và điều kiện mở lại

[Đặc tả cập nhật của Telegram](https://core.telegram.org/constructor/help.appUpdate) mô tả số phiên bản, nội dung có định dạng và tùy chọn `can_not_skip` yêu cầu hiển thị thông tin. Tài liệu không đảm bảo mọi lần cập nhật đều có hộp thoại, hai nút hoặc lựa chọn hoãn. Chỉ kiểm tra hoãn khi giao diện gốc cho phép. Không thêm nút, không thay xử lý bắt buộc, nguồn tải, lịch kiểm tra hay trình cài đặt.

1. **MANUAL_TEST_REQUIRED**. Dùng bộ gốc đã xác minh trên điện thoại thử riêng không root. Chờ thông báo chính thức xuất hiện tự nhiên. Khi không có thông báo phù hợp, ghi chưa đo được, không tạo thông báo giả trong ứng dụng. Chỉ ghi cỡ chữ, kích thước cửa sổ, số dòng bị che, khả năng cuộn và số hành động thấy được. Không đọc tin nhắn.
2. Thử phông 100% và 200%, màn hình hẹp, hai hướng chữ, xoay khi được hỗ trợ và TalkBack. Đọc được phiên bản, dòng đầu và cuối, định dạng, nhãn và thứ tự tiêu điểm các nút sẵn có. Cuộn đến cuối không kích hoạt liên kết hay cập nhật. Với thông báo tùy chọn chỉ chọn hoãn nếu có, không nhấn tải. Nếu giao diện gốc đáp ứng hoặc chỉ có giao diện hệ thống, dừng đề xuất.
3. Chỉ xét XML khi có bố cục riêng cho phần mô tả và tái hiện được lỗi. Trên mẫu tự tạo, kiểm tra mô tả ngắn, nhiều đoạn và liên kết dài. Từ chối sai kênh, sai phiên bản, bố cục dùng chung, thiếu hoặc trùng vùng cuộn. Yêu cầu áp dụng lần hai không thay đổi thêm, giữ nguyên mọi hành động, bỏ chọn phục hồi bố cục gốc. Trước khi đề xuất phân phối, đối chiếu bản gốc, đối chứng ký lại và ứng viên trên cùng kiểu thông báo. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**.
