# APP-40 · Reddit · Improve comment depth guides

**BLOCKED** cho triển khai và phân phối. R-40, nhánh `codex/v2-app-40`, thư mục `task-app-40`, ngày 19/12/2026 UTC. Mốc `dd4dd31af69ce1da205edd2491d8261d6b6e3c78`. Đối chiếu [đề xuất](README.md) và [bộ đầu vào](local-inputs.json) bằng tài nguyên Android tĩnh. Không đọc mã bản vá cũ, cài ứng dụng, đăng nhập hay đổi dữ liệu.

## Đầu vào

**PASS** cho phép so chứng thư và mã băm. Bốn tệp khớp chính xác danh sách và SHA-256 của APP-40, cùng gói `com.reddit.frontpage` và mã phiên bản 2650080. Tệp base ghi 2026.50.0, API tối thiểu 32, API đích 36. Ba phần bổ sung không ghi tên phiên bản. Cả bốn vượt xác minh chữ ký của Android Build Tools 36.0.0 với đúng một chứng thư SHA-256 `970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f`. Giá trị này khớp khai báo [Digital Asset Links của Reddit](https://www.reddit.com/.well-known/assetlinks.json) tại mục android_app có đúng tên gói và quan hệ `delegate_permission/common.handle_all_urls`. Dùng đúng mục bản chính vì bản alpha có cùng chứng thư. Ghi nhận này bổ sung cho trạng thái UNVERIFIED trong lần kiểm kê ban đầu. Nguồn tải ban đầu, tính đầy đủ khi cài và quyền phân phối vẫn chưa được chứng minh.

Đọc phân trang danh sách vấn đề mở và đóng, tìm Reddit trong tiêu đề và nội dung, đọc các bình luận liên quan. #249 chỉ liệt kê ứng dụng. #259, #272, #319 là báo cáo tự động. Chưa có bằng chứng từ các mục đó về việc khó phân biệt vạch bình luận hoặc thiếu tùy chọn tương đương. Giá trị giả định là giúp theo dõi nhánh cha khi đọc chuỗi phản hồi dài. Cần kiểm tra trên giao diện thật trước khi giữ đề xuất.

## Đối chiếu cấu trúc

- Bảng tài nguyên base có 17.063 mục, gồm 346 layout. `array/rdt_comment_indent` chứa 10 màu ở cấu hình mặc định và 10 màu ở cấu hình night. `style/RedditTheme.RedditBase` gán mảng này qua `attr/rdt_comment_indent_colors`. Các phần cấu hình tiếng Việt và xxhdpi không định nghĩa lại chúng. Phần ARM64 không có bảng tài nguyên.
- Tệp `res/drawable/ama_comment_indent_bg.xml` dùng hai lớp hình với `color/ama_comment_bg` và `color/ama_comment_highlight`. Lớp thứ hai rộng 16 dp. Chưa chứng minh drawable chuyên biệt đó điều khiển các vạch trong luồng bình luận thông thường. Loại khỏi phạm vi.
- Đã lấy mã tài nguyên theo tên tại thời điểm đọc cho mảng, thuộc tính, drawable trên và hai ID `indent_indicator`, `indent_last_line_guideline`. Tìm từng mã dưới dạng số nguyên bốn byte thứ tự nhỏ trước trong 1.980 mục res/ kết thúc bằng .xml của bốn APK, gồm 1.976 ở base và 4 ở xxhdpi. Không tìm thấy tham chiếu trực tiếp theo phép dò này. Kết quả không loại trừ việc truy cập gián tiếp qua chủ đề hoặc khi chạy. Không thể kết luận ứng dụng dùng công nghệ giao diện cụ thể nào chỉ từ bảng này.
- Chưa tìm thấy XML có thể sửa riêng cho một cây bình luận. Không sửa màu toàn chủ đề, thay bảng resources.arsc hoặc suy đoán vị trí móc. Giữ APP-40 ngoài danh mục v2.

## Nghiệm thu đề xuất

1. Trên máy thử độc lập, dùng bài mẫu được phép có ba cấp phản hồi và hai nhánh ngang hàng. Ghi nhận tùy chọn có sẵn, độ tương phản thực giữa vạch và nền từng cấp ở giao diện sáng và tối. Ngừng đề xuất nếu đã có cách tương đương hoặc không chứng minh được vấn đề. Chưa có số đo màn hình.
2. Chỉ mở triển khai khi chứng minh được điểm tác động riêng cho vạch và xác minh đủ biến thể. Với mẫu tự tạo, từ chối cấu hình thiếu, sai số cấp, kiểu dữ liệu khác, tham chiếu dùng chung hoặc mục trùng. Đảm bảo áp dụng lần hai không đổi kết quả. Nếu phải chuyển sang thay đổi lúc chạy, cần đặc tả mới về vòng đời, trạng thái mặc định tắt và cách hoàn tác.
3. Kiểm tra cả bản gốc, đối chứng ký lại và ứng viên. Đặt mục tiêu thiết kế tối thiểu 3 trên 1 giữa vạch và nền, giữ thứ tự cấp, chiều rộng, vị trí và vùng chạm. Thử phông 100% và 200%, hai hướng chữ và hai chủ đề. Thu một nhánh rồi mở lại, xác nhận nhánh bên cạnh, trạng thái cuộn và tiêu điểm trợ năng không đổi. Kiểm tra riêng màn hình AMA và danh sách bài viết không bị tác động. Không thao tác bình chọn hoặc gửi bình luận. **MANUAL_TEST_REQUIRED** cho hành vi. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc chỉ khảo sát này.

## Tái lập

Chạy `apksigner verify --print-certs` và `aapt2 dump badging` với từng phần trong thư mục reddit. Tính SHA-256 từ nguyên tệp, đối chiếu từng tên trong local-inputs.json. Với từng APK chứa resources.arsc, chạy `aapt2 dump resources`, đối chiếu tên và các cấu hình ở trên. Dùng `aapt2 dump xmltree base.apk --file res/drawable/ama_comment_indent_bg.xml` để xác nhận hai lớp. Chỉ đọc nội dung XML trong ZIP, quy đổi mã vừa tra bằng `int(value, 16).to_bytes(4, "little")` rồi so từng dãy byte. Không ghi APK hoặc dữ liệu người dùng vào kho.

## Lượt thử máy ảo riêng ngày 19/12/2026 UTC

[Bản ghi đã lọc](APP-40-stock-api35.json) bổ sung sau mốc khảo sát tài nguyên, không thay đổi quyết định cách ly. AVD Pixel 6 Google Play mới, Android 15 API 35, x86_64 có dịch ARM64, 2 lõi, yêu cầu 2.560 MiB, không dùng snapshot, tắt camera. Chỉ định riêng cổng 5582. Kiểm tra đúng tên AVD, hoàn tất khởi động, quyền shell thông thường, ro.debuggable bằng 0 và không có gói kể cả trạng thái đã gỡ. ADB có lúc ngoại tuyến khi khởi động. Đã kiểm tra lại trước khi cài.

**PASS** khi cài bản gốc bằng `adb install-multiple --no-incremental`. Đã so SHA-256 của bốn phần lấy từ đường dẫn do `pm path` trả về với bộ đầu vào. Lệnh mở đầu tiên theo MAIN/LAUNCHER với `-p com.reddit.frontpage` trả mã 1. Khi kiểm tra lại không có PID chính và không có hồ sơ thoát của gói. Chưa xác định nguyên nhân lệnh lỗi. Không suy ra ứng dụng đã tự thoát hoặc coi đây là lần mở thành công.

**PASS** cho lần mở chỉ định thành phần `com.reddit.frontpage/launcher.default` do Android phân giải. Sau khi xác nhận lại mã băm, `am start -W` báo thành công. Tính từ khi lệnh trả về, tiến trình chính còn chạy và Reddit ở tiền cảnh tại 3, 7, 15 và 65 giây. Không có bản ghi thoát của gói sau mẫu cuối. Xác minh lại đủ bốn mã băm, gỡ bộ thử, xác nhận gói vắng mặt và tắt AVD.

**MANUAL_TEST_REQUIRED** để kiểm tra thực tế giao diện, cây bình luận, thiết lập có sẵn và độ tương phản. Không đăng nhập, thu ảnh, lưu nội dung màn hình hoặc dùng thiết bị cá nhân. Phép đo tiến trình không chứng minh ứng dụng đã tải xong nội dung hay bản vá sẽ hoạt động.
