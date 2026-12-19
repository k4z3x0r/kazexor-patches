# APP-33 · Nghiệm thu Locket 2.6.0 (684)

Ngày 19/12/2026 UTC, mã nguồn gốc của phiên thử `87826ed54221b2aaeab5b7e88460748cc01d99fb`. Gói `com.locket.Locket` giữ nguyên tên. Đầu vào là [bốn phần APK gốc](../docs/compatibility/stock.json), [MPP đã xác minh](validation.json) và [APK đã ký thử](apk-comparison.json). Đã so SHA-256 từng tệp tại máy thử. Bản vá chỉ hạ hai ngưỡng đổi kích thước trong `res/xml/locket_widget_info.xml`. Giữ nguyên lưới ban đầu 2 × 2 và cả ba DEX.

## Phạm vi kiểm tra

Mỗi biến thể có AVD và thư mục dữ liệu mới riêng. Dùng Pixel 6, Android 15 API 35, Google Play x86_64 hỗ trợ ARM64, 1080 × 2400, 420 dpi, hai lõi và 2.560 MiB RAM. Máy ảo tắt camera và không có tài khoản. Không cài đè ứng dụng hay truy cập dữ liệu điện thoại. Không thu ảnh màn hình, số điện thoại hay nhật ký thô.

Trước khi cài, đối chiếu tên máy ảo, phiên bản hệ thống, ABI, kích thước và mật độ màn hình, kiểm tra không có gói kể cả trạng thái đã gỡ, so mã băm các tệp đầu vào. Cài bốn phần gốc cùng lúc hoặc một APK thử, đợi 10 giây, mở MainActivity. Lấy mẫu tiền cảnh sau khoảng 3, 7 và 15 giây tính từ lúc lệnh mở trả về. Đọc thông tin thoát của riêng Locket để đếm lỗi và ANR. Trở về màn hình chính, chạy [kịch bản kiểm thử](../scripts/test_widget_launcher.py) theo [quy trình Pixel Launcher](02-widget-launcher.md). Kịch bản đối chiếu SHA-256 của tệp đã cài trước khi tương tác.

## Điều kiện còn thiếu

| Hạng mục | Trạng thái | Phép kiểm tra còn lại trên máy thử riêng |
|---|---|---|
| Đăng nhập | MANUAL_TEST_REQUIRED | Chủ tài khoản thử tự xác thực trên từng biến thể, đóng và mở lại để kiểm tra phiên. Không ghi thông tin đăng nhập. |
| Điều hướng | MANUAL_TEST_REQUIRED | Sau đăng nhập, mở luồng ảnh, quay lại, chuyển ứng dụng và mở bằng widget. Đối chiếu màn hình đích với bản gốc. |
| Camera | MANUAL_TEST_REQUIRED | Thử từ chối rồi cấp quyền, xem trước và chụp mẫu không chứa người, hủy, xác nhận không gửi ngoài ý muốn. |
| Đồng bộ ảnh và cập nhật widget | MANUAL_TEST_REQUIRED | Dùng hai tài khoản thử đã được phép. So thứ tự hai ảnh đánh dấu tâm và bốn cạnh, tỷ lệ, cắt mép và nhận ảnh tiếp theo ở từng kích thước, lặp sau khởi động lại. |
| Thông báo | MANUAL_TEST_REQUIRED | Đối chiếu khi cho phép và khi tắt quyền, ứng dụng ở nền, mở thông báo đúng một lần và kiểm tra đích. |
| Độ ổn định và hoàn tác | MANUAL_TEST_REQUIRED | Lặp chu kỳ trên máy thật không root, đối chiếu phiên dài, pin, mạng, lỗi và ANR. Dựng lại từ bộ gốc khi bỏ chọn, xác minh giới hạn kích thước ban đầu. |

[Phiên quan sát 30 phút trước](11-locket-observation.md) không đăng nhập. Không dùng kết quả đó để xác nhận hoạt động sau đăng nhập, tải ảnh hoặc độ ổn định dài hạn trên điện thoại. Không dùng chênh lệch thời gian mở giữa APK gốc chia phần và APK thử gộp để quy nguyên nhân cho XML.

## Báo cáo cộng đồng

Đã đọc lại các issue Locket đang mở và bình luận qua API phân trang. #348 và #329 phản ánh gói 1.x, chưa có bước tái hiện lỗi đổi kích thước của v2. #297 liên quan đăng nhập ở gói đổi tên. #321 và #278 liên quan ảnh từ thư viện. #291 và #269 về huy hiệu và nhạc. Không dùng thao tác mở ứng dụng từ widget để kết luận các lỗi này đã được xử lý. Không đóng issue hoặc đăng phản hồi.

## Dấu vết yêu cầu và triển khai

Mốc `494297693543b18b0da69eca481e8f20ffd79575` đã ghi yêu cầu hạ 110 dp xuống 48 dp, giữ lưới 2 × 2 trong [đặc tả đã lưu](v2/01-requirements.md). Lệnh `git merge-base --is-ancestor 49429769 12c478eb` trả 0. Mốc `12c478eba398819098578961c4ab5aa1e0eca26e` thêm Widget.kt dưới v2/patches. Lệnh `git show -M --summary 0dcbfca1` ghi nhận di chuyển nguyên tệp vào patches. Blob Git `085159173a78a83cd2cc2ee3e95c401ab5aedc91` ở mốc thêm tệp và mốc thử giống nhau. SHA-256 của [tệp đang thử](../patches/src/main/kotlin/io/kazexor/Widget.kt) là `490c7990fb282d1dd5cffa762150ccb8c35015195ca47b3c12ef68d818316143`, trùng sổ nguồn. Có bằng chứng yêu cầu đứng trước triển khai trong lịch sử Git. Phân loại tác giả vẫn là UNVERIFIED trong khi chờ rà soát độc lập.


## Kết quả đo lại

[Biên bản đã lọc](locket-api35-widget-retest.json) ghi nhận cả hai bộ cài thành công, giữ tiền cảnh cả ba lần lấy mẫu, không phát hiện lỗi tiến trình hay ANR trong bài thử ngắn. Hai tệp kết quả widget mới có SHA-256 trùng từng tệp đã lưu trước đó. Cả hai AVD đã tắt sau khi đo.

| Biến thể | Ban đầu | Kéo ngang | Kéo thêm chiều dọc | Nhấn rồi trở về | Khôi phục |
|---|---|---|---|---|---|
| Gốc | 452 × 588 | 452 × 588 | 452 × 588 | MainActivity, giữ kích thước | 452 × 588 |
| Đã vá | 452 × 588 | 205 × 588 | 205 × 273 | MainActivity, giữ kích thước | 452 × 588 |

Đơn vị là pixel của phần tử widget_image trên Pixel Launcher. **PASS** cho thao tác thay đổi kích thước, mở ứng dụng và phóng lại trước đăng nhập. Toàn bộ nghiệm thu tính năng vẫn **MANUAL_TEST_REQUIRED**. Không phát hành từ kết quả này.

## Mở lại máy ảo có camera mô phỏng

Ngày 19/12/2026 UTC, khởi động lại máy ảo kazexor-widget-35 không nạp ảnh trạng thái, giữ dữ liệu thử, hai lõi, yêu cầu 2.048 MiB RAM, camera sau virtualscene và camera trước emulated. Đối chiếu tên máy, bản dựng và toàn bộ đường dẫn APK đã cài với [hồ sơ bản vá](widget-patched.json). SHA-256 trùng 3bbac16af5623f64272cca055a25af1e8a7f6ec2f39045a51894a1bdd2794f12.

Gọi MainActivity bằng am start -W. **PASS** cho mở lại. Hoạt động tiền cảnh thuộc com.locket.Locket ở giây 3, 7, 15 và 65 tính từ khi lệnh trả về. Không thấy bản ghi thoát do lỗi hoặc ANR trong ApplicationExitInfo của gói. Android có khai báo camera trước và sau. Chưa xác nhận ứng dụng có thể chụp, gửi hoặc nhận ảnh. Đã mở cửa sổ cho chủ tài khoản tự thao tác. Không đọc nội dung màn hình hoặc thông tin đăng nhập.
