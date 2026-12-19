# APP-17 · Messenger · Space conversation shortcuts

**BLOCKED** cho triển khai và phân phối. R-17, nhánh `codex/v2-app-17`, thư mục `task-app-17`, ngày 19/12/2026 UTC, mốc `cdbfb406`. [Đề xuất](README.md) tách hai vùng chạm trong khung xem trước cần xác nhận cả sự hiện diện của khung trong bản gốc và nguyên nhân mở hội thoại ngoài ý muốn.

## Phạm vi báo cáo

- [#168](https://github.com/k4z3x0r/kazexor-patches/issues/168) còn mở. Người dùng chạm trong khung xem trước rồi hội thoại mở trên Messenger 589.0.0.118.98 (347826075), Android 16 API 36, giao diện tiếng Việt, bộ 1.79.0 với 70/130 bản vá. Chưa mô tả điểm chạm cụ thể, nút đóng hoặc trạng thái đã đọc. [Bình luận duy nhất](https://github.com/k4z3x0r/kazexor-patches/issues/168#issuecomment-7678261745) đề nghị thử lại trên Messenger 590.0.0.61.199 với bộ mới hơn. Chưa có kết quả thử lại. Không suy ra lỗi do hai vùng chạm chồng nhau hoặc đã hết trên 590.
- [Trang Messenger](https://play.google.com/store/apps/details?id=com.facebook.orca) xác nhận ứng dụng của Meta. [Meta mô tả quyền hiển thị xác nhận đã đọc](https://about.fb.com/news/2023/12/default-end-to-end-encryption-on-messenger/amp/). Vì người dùng có thể tắt hiển thị, việc phía gửi không thấy xác nhận chưa đủ chứng minh thao tác đóng giữ nguyên trạng thái chưa đọc. Không thay đổi tùy chọn riêng tư hoặc xử lý đọc tin.

## Đối chiếu cục bộ

**PASS** cho đối chiếu với [sổ đầu vào](local-inputs.json). `messenger/base.apk` và `messenger.apk` có cùng SHA-256 `332b80b0de078f2cf3b500568a32f72cfccfd027da6b457ca31320debaa7ad1e`, chỉ tính một bộ. Android Build Tools 36.0.0, `aapt2 dump badging` trả về com.facebook.orca 590.0.0.61.199 (348023597). `apksigner verify --print-certs` đạt, dấu vân tay ứng dụng khớp sổ theo API 24–32 (e3f9e1e0…) và từ 33 (911d6044…). Tách riêng chứng thư dấu nguồn. **UNVERIFIED** cho nhà phát hành của tệp vì chưa đối chiếu độc lập hai chứng thư.

Trong `aapt2 dump resources`, cả 17 mục layout và 5.064/5.082 mục id bị bỏ tên. 18 tên id còn lại đều bắt đầu bằng jobscheduler_. Duyệt mọi dòng (file) thuộc các mục layout, kể cả biến thể cấu hình, được 31 đường dẫn XML khác nhau. Với từng đường dẫn, chạy `aapt2 dump xmltree base.apk --file <đường-dẫn>` rồi tìm không phân biệt hoa thường preview, shortcut, thread, conversation, chat, dismiss, close. Không có kết quả. Các tham chiếu số và giao diện tạo khi chạy vẫn có thể liên quan. Chưa xác định được bố cục riêng cho phép thay đổi an toàn.

## Điều kiện mở lại

1. Xác minh nguồn trước khi thử. Trên điện thoại riêng không root, đối chiếu bản gốc với bản đối chứng chỉ ký lại, cùng phiên bản, ngôn ngữ và cỡ chữ. Chủ tài khoản thử tự dùng hội thoại mẫu được phép, chỉ ghi trạng thái mở, đóng và chưa đọc. Nếu bản gốc không có khung và hai điều khiển được đề xuất, dừng phương án XML. Không dùng triển khai 1.x để dựng lại khung.
2. Đo riêng vùng chạm mở và đóng theo [hướng dẫn trợ năng Android](https://developer.android.com/guide/topics/ui/accessibility/apps), mục tiêu mỗi vùng ít nhất 48 × 48 dp, không chồng nhau. Thử tâm, mép chung và vùng trống, cả hai hướng chữ, phông 100% và 200%, chạm thường và TalkBack. Nếu chạm vùng trống vẫn mở dù hai đích đã tách, kiểm tra hành vi vùng chứa trước khi đề xuất sửa khoảng cách.
3. Đóng phải trở về danh sách đúng vị trí và giữ trạng thái chưa đọc tại máy nhận. Chọn mở phải vào đúng hội thoại mẫu một lần. So với hành vi gốc khi quay lại. Chỉ xét thay đổi XML nếu có tài nguyên riêng, từ chối mục thiếu, trùng hoặc dùng chung, kiểm tra áp dụng hai lần và hoàn tác. Không thu nội dung, ảnh màn hình, danh tính hoặc nhật ký hội thoại.

**MANUAL_TEST_REQUIRED** cho hành vi. Chưa mở ứng dụng, xem tin nhắn hoặc thay đổi dữ liệu. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** cho đợt khảo sát.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.messenger.com](https://www.messenger.com/.well-known/assetlinks.json) khớp 2/2 chứng thư quan sát trên 1 phần APK của `com.facebook.orca`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
