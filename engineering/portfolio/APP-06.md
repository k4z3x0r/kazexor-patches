# APP-06 · Booking.com · Keep cancellation terms in view

**BLOCKED** cho triển khai và phân phối. R-06, nhánh `codex/v2-app-06`, thư mục `task-app-06`, mốc `8197792f`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét khả năng đọc điều kiện hủy của một phương án lưu trú trước khi đặt. Chưa tái hiện tình trạng cắt chữ.

## Căn cứ và phạm vi

[Trang ứng dụng](https://play.google.com/store/apps/details?id=com.booking) giới thiệu lựa chọn hủy miễn phí ở nhiều chỗ nghỉ. [Điều khoản Booking.com, mục A9](https://www.booking.com/content/terms.html) mô tả nơi xem chính sách của từng nhà cung cấp và sự khác nhau về phí hủy, hoàn tiền. Vì vậy cần kiểm tra từng phương án trong cùng một chỗ nghỉ, kể cả phương án không hoàn tiền. Không tự tính hạn, chuyển múi giờ, thêm nhãn miễn phí hoặc suy diễn nội dung mà ứng dụng không cung cấp.

Đã đọc phân trang các issue mở và đóng, lọc tiêu đề và nội dung theo Booking và mã gói, rồi đọc bình luận của bốn mục khớp. [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) liệt kê ứng dụng trong kế hoạch chung. [#259](https://github.com/k4z3x0r/kazexor-patches/issues/259), [#272](https://github.com/k4z3x0r/kazexor-patches/issues/272) và [#319](https://github.com/k4z3x0r/kazexor-patches/issues/319) liệt kê gói trong báo cáo tự động. Không mục nào trong bốn mục này chứng minh lỗi cắt điều kiện hủy.

## Đối chiếu tĩnh

- **PASS** cho đối chiếu với [hồ sơ đầu vào](local-inputs.json). SHA-256 của ba phần base, arm64_v8a và xxhdpi khớp từng tệp. Android Build Tools 36.0.0, `aapt2 dump badging` xác nhận `com.booking`, mã 32257 trên cả ba phần, phiên bản 71.8.1 trên base. `apksigner verify --print-certs` cho cùng chứng thư ký APK `6ac8c8a9e6f36e14e52a0a0515a36b7066e720a1b0c8a1b059e0781750a87199`. Danh tính nhà phát hành **UNVERIFIED** vì chưa đối chiếu chứng thư với nguồn độc lập được phép.
- Dùng `aapt2 dump resources` trên base lọc tên tài nguyên kiểu id chứa cả cancel và polic, không phân biệt hoa thường. Đổi từng mã tra được thành bốn byte thứ tự thấp trước và tìm trong 1.088 XML dưới các thư mục res/layout của base. Chỉ thấy `manage_booking_room_cancellation_policies` trong `roomcancelpolicies.xml`. Không thấy tham chiếu trực tiếp theo cách này tới `tripManagementCancellationPolicyText` và `tripManagementCancellationPolicyMoreLink`. Việc dò byte không xác định màn hình đang sử dụng hay hành vi lúc chạy.
- Với `aapt2 dump xmltree base.apk --file res/layout/<tên>.xml`, hai bố cục có cả cancel và polic trong tên là `pb_breakdown_cancellation_policy` và `roomcancelpolicies`. Mỗi bố cục có hai TextView cao theo nội dung, không khai báo trực tiếp `maxLines`, `singleLine` hoặc `ellipsize`. Bố cục thứ hai còn có thành phần thuộc nhóm postbooking. Không sửa màn hình quản lý đặt phòng hoặc kiểu chữ dùng chung. Chưa xác định điểm XML riêng đáp ứng đề xuất.

## Tiêu chí mở lại

1. **MANUAL_TEST_REQUIRED** sau khi xác minh nguồn. Trên máy thử riêng, dùng màn hình công khai trước đặt phòng. So sánh hai phương án cùng loại phòng với điều kiện hủy khác nhau. Kiểm tra đường mở chi tiết sẵn có và TalkBack. Thử phông 100% và 200%, chiều rộng 320 và 411 dp, một ngôn ngữ chữ dài và một ngôn ngữ viết từ phải sang trái nếu có. Không đăng nhập, nhập dữ liệu khách, giữ phòng, đặt, thanh toán hoặc hủy. Nếu điều khoản đã đọc đủ bằng cách có sẵn thì dừng đề xuất.
2. Chỉ triển khai khi tái hiện được cắt chữ, xác nhận đúng thành phần riêng và vùng cha cuộn được. Ca thử XML tự tạo phải từ chối thiếu hoặc trùng đích, thành phần dùng chung, vùng cha cố định và biến thể chưa rõ. Áp dụng lần hai không đổi kết quả. Nếu dữ liệu do mã ứng dụng dựng lúc chạy thì đánh giá lại đặc tả.
3. So sánh bản gốc, đối chứng ký lại và ứng viên với cùng điều kiện hiển thị. Tất cả chữ gốc phải đọc được, kể cả mốc giờ và múi giờ nếu có. Không che giá, tiền tệ, thuế, liên kết, nút hoặc đổi thứ tự tiêu điểm. Nếu đề nghị phòng thay đổi giữa lượt thì loại phép so. Chỉ lưu cấu hình và kết quả quan sát đã lọc.

Không chạy ứng dụng hoặc tạo bản vá trong đợt này. Kiểm thử Morphe cho APP-06 **NOT_APPLICABLE**.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.booking.com](https://www.booking.com/.well-known/assetlinks.json) khớp 1/1 chứng thư quan sát trên 3 phần APK của `com.booking`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
