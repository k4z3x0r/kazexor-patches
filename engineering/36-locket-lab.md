# APP-33 · Thử cài song song Locket Lab

Ngày 19/12/2026 UTC. **PASS** cho cài song song và một lượt mở trên mỗi máy. **MANUAL_TEST_REQUIRED** cho chức năng sau đăng nhập. Đây là biến thể đóng gói cục bộ phục vụ kiểm tra, không phải bản vá thứ ba, không có trong MPP và không thay hồ sơ nghiệm thu của ứng viên gốc.

## Đầu vào và giới hạn

- Nguồn v2 tại 8197792f, [bản thử Locket](32-locket-acceptance.md) 2.6.0 (684), SHA-256 đầu vào 3bbac16af5623f64272cca055a25af1e8a7f6ec2f39045a51894a1bdd2794f12. Đặt mã gói io.kaze.LocketLab và nhãn Locket Lab. Đổi tên bí danh khởi chạy, vùng tên nhà cung cấp và quyền nội bộ. Không đăng ký tiếp nhận hành động VIEW thông thường, tắt tự xác minh liên kết trên biến thể. Không thay mã DEX, quyền hệ thống hoặc logic đăng nhập.
- Biến thể đầu đổi nhầm tên lớp thực thi. Máy ảo báo APP CRASH(EXCEPTION), ClassNotFoundException khi khởi tạo AlarmReceiver. Chỉ gỡ biến thể thử trên máy ảo sau xác nhận mã băm. Sửa bằng cách giữ nguyên tên lớp AppEntry, Widget, WidgetRefreshReceiver và AlarmReceiver. Không cài biến thể lỗi lên điện thoại.
- Biến thể sửa có SHA-256 6b04d146fd5c91a8c1879f7a78179a2d14572fb0b583f850d344a02cf25f6b45. Trong 2.097 mục ngoài META-INF, chỉ AndroidManifest.xml khác đầu vào. Dùng zipalign -p 4 và apksigner với khóa thử cục bộ. Kiểm tra căn chỉnh và chữ ký đạt. SHA-256 chứng thư 5bf0dfb1e337b63a616294f82ffe68d6c6b96e6e5cf05898b4c11b449c03e4c7. Không lưu APK hoặc vật liệu ký trong Git.

## Kết quả

Trên Pixel 6 ảo API 35 đã có bộ gốc đối chứng, xác nhận đủ bốn mã băm gốc. Sau đó thử trên Xiaomi 22081212G, Android 15 API 35 arm64-v8a, chủ máy xác nhận có root và yêu cầu cài bản sao. Không dùng quyền root trong phép thử. Không suy rộng sang điện thoại chưa root.

Trước mỗi lần cài, xác nhận bản chính có mặt và chưa có gói thử kể cả dữ liệu còn lại. Cài mới cho người dùng Android hiện hành, không yêu cầu thay thế hoặc tự cấp quyền. Đối chiếu mã băm APK đã cài, kiểm tra đường dẫn bộ chính không đổi. Mở thành phần MAIN/LAUNCHER do hệ thống phân giải. Trên cả hai máy, sau khi am start -W trả về, tiến trình còn chạy và hoạt động tiền cảnh thuộc bản sao ở giây 3, 7, 15 và 65. Không có bản ghi thoát của gói thử ở cuối lượt. Xác nhận lại đường dẫn bộ chính và băm bản sao. Máy ảo đã tắt. Giữ bản sao trên Xiaomi theo yêu cầu.

Không thao tác tài khoản cá nhân. Chưa thử đăng nhập, phím tắt, đổi biểu tượng, widget của bản sao, chụp, đồng bộ ảnh, thông báo hoặc pin. Các dịch vụ phụ thuộc mã gói, liên kết hoặc chứng thư có thể hoạt động khác. Không đưa kết quả này vào cổng phát hành thay cho thử nghiệm bản gốc trên máy riêng.

## Điều tra sau lần mở đầu tiên

[Thử hai widget cạnh nhau](38-locket-lab-widget.md) đạt trên Pixel Launcher trước đăng nhập. [Kiểm tra đường vào biểu mẫu](37-locket-login.md) phát hiện lỗi chặn trên bản đổi mã gói. Không coi lần mở 65 giây là nghiệm thu đăng nhập. Dừng phương án cài bản sao đổi mã gói để sử dụng tài khoản.
