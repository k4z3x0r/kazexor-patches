# Locket 2.6.0 · Lỗi trước màn hình đăng nhập

Ngày 19/12/2026 UTC. **FAIL** cho Locket Lab mang mã gói io.kaze.LocketLab. **PASS** cho đường vào biểu mẫu của bản vá giữ com.locket.Locket. **MANUAL_TEST_REQUIRED** cho xác thực thật. Không có tài khoản thử được sử dụng trong chín lượt dưới đây.

## Tái hiện

Chủ máy Xiaomi 22081212G báo lỗi sau [thử cài song song](36-locket-lab.md). Kiểm tra đúng mã băm bản Lab 2. Hộp thoại của gói này hiển thị “Hiện không thể đăng nhập” và yêu cầu thử lại sau khi kiểm tra Internet. Android có mạng được xác nhận có Internet, ứng dụng có quyền Internet. Nhật ký lọc theo UID không cung cấp mã lỗi xác thực xác định nguyên nhân. Không lưu màn hình, dữ liệu tài khoản hoặc nhật ký thô. Không có bằng chứng dịch vụ cụ thể từ chối yêu cầu.

[Báo cáo #297](https://github.com/k4z3x0r/kazexor-patches/issues/297) và bình luận nêu cùng triệu chứng trên bản 2.5.2 đổi mã gói. Đây là đầu mối chẩn đoán. Chưa thử bản 2.5.2 hoặc thiết bị trong báo cáo. Không đóng vấn đề từ kết quả trên 2.6.0.

## Chín lượt cài mới trên Android 15

[Biên bản theo thứ tự thực hiện](locket-login-entry.json) ghi phiên bản hệ thống, chứng thư thử và băm từng APK. AVD Pixel 6 Google Play x86_64 có hỗ trợ ARM64, hai lõi, 2.048 MiB, không nạp ảnh trạng thái. Lúc khởi động có gián đoạn ADB, đã chờ máy sẵn sàng và xác nhận đúng AVD. Trước mỗi lượt, kiểm tra ứng dụng vắng mặt, cài từ tệp đã đối chiếu băm với tùy chọn --no-incremental, so lại SHA-256 sau cài. Đợi năm giây, mở bằng am start -W. Sau bảy giây, lấy nhãn đã lọc của đúng gói. Chọn Sign in hoặc Retry rồi chờ bốn giây và kiểm tra lại. Không nhập tài khoản, không gửi mã. Trước khi gỡ bộ thử, kiểm tra lại đích và băm. Không thực hiện chuỗi cài gỡ này trên điện thoại.

| Bộ thử | Thay đổi | Quan sát sau thao tác |
|---|---|---|
| patched | Bản v2 thu nhỏ widget, giữ mã gói | Có ô email và lựa chọn dùng số điện thoại |
| control | Gộp, ký thử, không đổi XML widget | Có ô email và lựa chọn dùng số điện thoại |
| lab3 | Sửa lỗi thay toàn bộ hành động VIEW của lab2, khôi phục truy vấn trình duyệt và hai hoạt động Firebase | Vẫn báo lỗi sau Retry |
| stock | Bốn phần gốc | Có ô email và lựa chọn dùng số điện thoại |
| lab2 | Đúng bản sao đã cài trên Xiaomi | Vẫn báo lỗi sau Retry |
| lab4 | Như lab3, đồng bộ tên gói của bảng tài nguyên | Vẫn báo lỗi sau Retry |
| lab5 | Giữ nhãn, bí danh và bộ lọc gốc. Đổi tên gói, ba định danh nhà cung cấp và quyền nội bộ. Hai trường scheme dùng chung chuỗi tên gói cũng thay đổi | Vẫn báo lỗi sau Retry |
| lab6 | Giữ tên gói gốc, chỉ đổi ba định danh nhà cung cấp và quyền nội bộ | Có ô email và lựa chọn dùng số điện thoại |
| lab7 | Chỉ đổi thuộc tính package so với lab6, giữ cả hai trường scheme | Vẫn báo lỗi sau Retry |

Đối chiếu lab6 và lab7 bằng aapt2 dump xmltree trên AndroidManifest.xml cho đúng một thuộc tính khác nhau. Cùng chứng thư thử. Cả 2.228 tên mục ZIP trùng nhau, chỉ tệp khai báo và ba mục chữ ký khác nội dung. Ba DEX giữ nguyên. Thay mã gói đủ để tái hiện trên cặp này. Chưa xác định cơ chế bên trong. Riêng lab3 đã xác nhận bằng cmd package resolve-activity rằng hai hoạt động RecaptchaActivity và GenericIdpActivity được phân giải cho gói thử và liên kết HTTPS của Locket không mở bản sao. Khôi phục các hoạt động đó chưa giải quyết được lỗi.

## Quyết định kỹ thuật

Giữ mã gói gốc của [ứng viên](../patches-list.json). Loại toàn bộ biến thể Lab khỏi phân phối. Bổ sung [kiểm tra đầu ra](../scripts/validate_stock.py) đối chiếu đúng một tệp khai báo với băm bản đã vào được biểu mẫu. Cả lab2–lab7 đều bị từ chối, kể cả lab6 có thay đổi nhà cung cấp ngoài phạm vi. [Cổng kiểm chứng](../scripts/provenance_attribution_gate.py) tách kết quả mở biểu mẫu với đăng nhập thành công. Không lấy kết quả của bản sao thay cho ứng viên. Không giả mạo danh tính gói, không thay kiểm tra đăng nhập.

Đã mở lại bản vá chính trên máy ảo kx-login-35 và xác nhận ô email hiện ra. Việc thử đăng nhập do người giữ tài khoản thử thực hiện. Giữ nguyên cả hai gói trên Xiaomi. Chưa có cách cài đồng thời hai APK khác chữ ký mà vẫn cùng mã gói trên máy đó bằng trình cài thông thường.
