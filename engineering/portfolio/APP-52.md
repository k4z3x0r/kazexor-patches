# APP-52 · TikTok Lite · Make data saver status explicit

**BLOCKED** cho triển khai và phân phối. R-52, nhánh `codex/v2-app-52`, thư mục `task-app-52`, ngày 19/12/2026 UTC, mốc `76a02aa3`. [Đề xuất](README.md) chỉ xét việc đọc đúng trạng thái tiết kiệm dữ liệu bằng TalkBack.

## Xác định đúng phiên bản

- [Sổ lịch sử](inventory.json) ghi `com.zhiliaoapp.musically.go` trong 21 danh mục đã phát hành, từ v1.76.0 đến v1.92.0. Đọc được [trang Google Play theo thị trường Tây Ban Nha](https://play.google.com/store/apps/details?gl=ES&id=com.zhiliaoapp.musically.go) cho đúng mã này. Tiêu đề *TikTok Lite - Faster TikTok*, nhà phát hành TikTok Pte. Ltd. Phần mô tả nêu riêng chế độ tiết kiệm dữ liệu và chế độ ngoại tuyến. Chưa xác nhận có công tắc riêng, vị trí điều khiển hoặc lỗi đọc trạng thái.
- [TikTok thông thường](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically) dùng `com.zhiliaoapp.musically` thuộc APP-51. Không suy ra khả năng tương thích từ tên hiển thị, nhà phát hành chung hoặc một biến thể Lite khác. [Sổ đầu vào](local-inputs.json) chưa có bộ APK cho APP-52. Chứng thư, phiên bản và bố cục thực tế **UNVERIFIED**.
- Đã lọc danh sách vấn đề mở và đóng theo trang với TikTok, musically.go và tiết kiệm dữ liệu, đối chiếu [#88](https://github.com/k4z3x0r/kazexor-patches/issues/88), [#170](https://github.com/k4z3x0r/kazexor-patches/issues/170), [#219](https://github.com/k4z3x0r/kazexor-patches/issues/219), [#269](https://github.com/k4z3x0r/kazexor-patches/issues/269) cùng bình luận. Các kết quả khớp tên tính năng chia sẻ của Locket, chưa cung cấp tình huống tái hiện lỗi trợ năng trên TikTok Lite.

## Tiêu chí mở lại

1. Xác minh nguồn được phép, đúng mã gói, phiên bản, chứng thư theo API và SHA-256 từng phần. Dùng máy thử riêng không root. Phân biệt chế độ tiết kiệm dữ liệu của Android với tùy chọn trong ứng dụng. Giữ nguyên thiết lập hệ thống. Nếu tính năng tự động, thiếu công tắc hoặc đã được đọc đúng, dừng đề xuất.
2. Theo [hướng dẫn thử trợ năng Android](https://developer.android.com/guide/topics/ui/accessibility/testing), dùng TalkBack vuốt tới điều khiển theo cả hai chiều và khám phá bằng chạm. Ghi riêng tên, vai trò và trạng thái nghe được khi lấy tiêu điểm. Thử hai trạng thái bằng tiếng Việt và tiếng Anh với phông 100% và 200%. Mỗi lần kích hoạt chỉ đổi trạng thái một lần, không đọc lặp, không chuyển tiêu điểm sang chế độ ngoại tuyến. Ra khỏi màn hình rồi quay lại, đối chiếu lời đọc với trạng thái hiển thị. Khôi phục lựa chọn ban đầu.
3. Chỉ xem xét XML khi xác định được nhãn riêng gắn với đúng công tắc và trạng thái được cập nhật tự nhiên. Với mẫu tự tạo, từ chối thiếu nhãn, nhiều đích, tài nguyên dùng chung, chuỗi bật hoặc tắt cố định và gói APP-51. Kiểm tra áp dụng lần hai không đổi kết quả. Nếu giao diện được tạo lúc chạy, dừng hướng XML và lập yêu cầu riêng.
4. Khi có ứng viên, lặp trên bản gốc, đối chứng ký lại và bản vá. Giữ nguyên giá trị mặc định, quy tắc lưu, quyền và hành vi mạng. Không phát nội dung cá nhân, không ghi địa chỉ mạng hoặc số liệu tài khoản. Không dùng kết quả đọc nhãn để tuyên bố giảm dung lượng mạng.

**MANUAL_TEST_REQUIRED** cho hành vi. Chưa tải hoặc chạy APK. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** trong đợt khảo sát.
