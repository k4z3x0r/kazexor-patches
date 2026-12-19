# APP-16 · Facebook Lite · Fit offline retry controls

**BLOCKED** cho triển khai và phân phối. R-16, nhánh `codex/v2-app-16`, thư mục `task-app-16`, mốc `cdbfb406`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét trường hợp thông báo mất mạng che nút thử lại trên màn hình hẹp. Chưa tái hiện lỗi đó.

## Tách hai tình huống

[Meta trên Google Play](https://play.google.com/store/apps/details?id=com.facebook.lite) giới thiệu Facebook Lite cho điều kiện mạng 2G. Kết nối chậm và mất kết nối hoàn toàn cần hai phép thử riêng. Trang giới thiệu không xác nhận có nút thử lại cố định khi khởi động ngoại tuyến.

Đã đọc [#240](https://github.com/k4z3x0r/kazexor-patches/issues/240) và năm bình luận. Báo cáo mô tả tự thoát sau khi vào tài khoản trên OPPO A5i, Android 14 không root, phiên bản 542.0.0.7.103 (517801931), gói 1.152.0, tên sau vá `com.facebook.lite.x0r`. Chẩn đoán ghi các tính năng tạm dừng và không có lỗi nội bộ. [Phân tích ban đầu](https://github.com/k4z3x0r/kazexor-patches/issues/240#issuecomment-7734572312) quy lỗi cho khai báo bản sao nhưng phần bằng chứng của người báo không kèm vết ngăn xếp xác minh nguyên nhân. Sau thông báo phát hành 1.153.0 và mở lại vấn đề, [người báo xác nhận chạy được khi bỏ bản gốc](https://github.com/k4z3x0r/kazexor-patches/issues/240#issuecomment-7794664576). [Phản hồi cuối](https://github.com/k4z3x0r/kazexor-patches/issues/240#issuecomment-7796444243) hướng dẫn chọn bản sao. Chưa có xác nhận thử thành công khi hai bản cùng tồn tại. Không dùng #240 làm bằng chứng lỗi bố cục ngoại tuyến. Vẫn giữ phép thử sau đăng nhập riêng.

## Đối chiếu tài nguyên

- **PASS** cho đối chiếu với [sổ đầu vào](local-inputs.json). Bộ cục bộ chỉ có base.apk, SHA-256 `1a9a02e0250dec0c0ce02b4129fca427e238708e1ddf179a0eb5035d542d887c`. Android Build Tools 36.0.0, `aapt2 dump badging` và `dump xmltree` xác nhận `com.facebook.lite`, 543.0.0.6.108 (517902009), API tối thiểu 26, API đích 36. `apksigner verify --print-certs` đạt và dấu vân tay trùng sổ. **UNVERIFIED** cho nguồn chứng thư nhà phát hành. Phiên bản khác #240.
- Trong 863 mục có tên của `aapt2 dump resources`, có 69 bố cục và 354 mã thành phần. Không có tên khớp `retry|offline|error_view|network_error|connection_error|reconnect|try_again` khi bỏ phân biệt hoa thường. Với sáu mã thành phần có chữ `error`, tra mã từ bảng của chính APK, dò từng dãy bốn byte theo thứ tự thấp trước trong 127 tệp XML sau giải nén, rồi đối chiếu bố cục bằng `aapt2 dump xmltree`.
- Bốn mã `error_component`, `error_icon`, `error_message_description` và `error_message_title` chỉ xuất hiện trong `res/em.xml` thuộc `checkout_activity`. Mã `error_text` chỉ có trong `res/es.xml` thuộc `small_app_widget_layout`. Không thấy tham chiếu XML trực tiếp tới `browser_lite_error_screen_stub`. Không sửa thanh toán, widget hoặc trình duyệt. Chưa tìm được bố cục dành riêng cho lỗi mạng lúc mở ứng dụng. Phép dò không loại trừ giao diện sinh khi chạy.

## Điều kiện mở lại

1. Xác minh nguồn đầu vào, dùng máy thử riêng không root. Với từng phiên bản, đo ba lần mở nguội khi trực tuyến, mạng chậm và mất mạng. Ở chiều rộng 320 và 360 dp, phông 100% và 200%, tiếng Việt và tiếng Anh, xác nhận toàn bộ thông báo đọc được, nút không chồng chữ, tiêu điểm trợ năng tới được nút. Khi nối lại mạng, chạm một lần và kiểm tra không lặp thao tác hoặc tạo hai màn hình. Nếu không có nút hoặc bố cục gốc đã đáp ứng, dừng đề xuất.
2. Chỉ viết phép sửa khi xác định một bố cục riêng cho đúng trạng thái, không dùng chung với các màn hình trên. Kiểm thử từ chối bố cục thiếu, trùng, sai quan hệ cha con và tài nguyên dùng chung. Áp dụng lần hai không đổi thêm. Đối chiếu ba bộ gốc, ký lại không vá và đã vá, kiểm tra lưới trực tuyến không đổi và bỏ chọn khôi phục bản gốc.
3. Với #240, cần đúng phiên bản và tài khoản thử do chủ máy tự xác thực. Kiểm tra tiền cảnh và lý do thoát sau đăng nhập, khi mở lại và khi trở về từ nền. Không gỡ bản cá nhân hoặc suy ra tương thích bản sao từ thử nghiệm mã gói gốc. **MANUAL_TEST_REQUIRED** cho hành vi. Chưa chạy ứng dụng. Thử bản vá và Morphe **NOT_APPLICABLE** tại mốc khảo sát.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.facebook.com](https://www.facebook.com/.well-known/assetlinks.json) khớp 1/1 chứng thư quan sát trên 1 phần APK của `com.facebook.lite`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.

## Kiểm tra ngoại tuyến ngày 19/12/2026 UTC

**PASS** cho phép đo vị trí trên bản gốc 543.0.0.6.108. **BLOCKED** cho đề xuất bản vá. Dừng đề xuất trên phiên bản này vì chưa tái hiện được nút bị che. Không mở rộng kết luận sang #240.

Dùng AVD Pixel 5 riêng, Android 15 API 35 Google Play x86_64 có hỗ trợ ARM64, ro.debuggable=0, UID shell 2000. Đối chiếu lại SHA-256 APK với mốc trên trước khi cài. Không đăng nhập. Tắt Wi-Fi và dữ liệu di động, bật chế độ máy bay. Trước mỗi lần mở, xác nhận Android không có mạng mặc định. Dùng am start -S -W, kiểm tra LaunchState COLD, chờ thêm 5 giây rồi đọc cây giao diện của đúng gói. Giữ dữ liệu ứng dụng giữa các lần mở.

| Chiều rộng | Cỡ chữ | Số lần mở nguội | Khoảng cách từ cuối khung mô tả đến đầu nút | Chiều cao nút |
|---|---|---|---|---|
| 320 dp | 100% | 6 | 24 dp | 48 dp |
| 320 dp | 200% | 6 | 24 dp | 63 dp |
| 360 dp | 100% | 6 | 24 dp | 48 dp |
| 360 dp | 200% | 6 | 24 dp | 63 dp |

Màn hình cao 640 dp, mật độ 320 dpi. Mỗi hàng gồm ba lượt đặt vi-VN và ba lượt en-US bằng dịch vụ locale của Android. Cả 24 lượt đều hiện “Connect to a network” bằng tiếng Anh và chỉ có một nút “OK”. Khung tiêu đề, mô tả và nút đều nằm trong màn hình và không chồng nhau. Đã kiểm tra hình ảnh ở 320 dp, 200%. Nút có thuộc tính clickable và focusable. Chưa kiểm tra TalkBack, chữ tiếng Việt thực tế hoặc khả năng đọc từng ký tự ở mọi cấu hình.

Ở 360 dp, 100%, en-US, bật lại mạng khi hộp thoại đang mở. Sau 10 giây đã thấy “Log in” và “Create new account” mà chưa cần chạm nút. Tiếp tục ba lượt mở nguội với giới hạn EDGE của trình giả lập (473.600 bit/s mỗi chiều, không thêm độ trễ) và ba lượt bỏ giới hạn. Cả sáu lượt có mạng mặc định, ứng dụng ở tiền cảnh và hiện hai nhãn đăng nhập, tạo tài khoản khi lấy mẫu sau 6 giây. Không đo thông lượng thực, không xóa bộ nhớ đệm, không kiểm tra mạng chậm trên các kích thước khác. Chưa xác nhận số yêu cầu nội bộ. Không có nút thử lại riêng để kiểm tra thao tác lặp.
