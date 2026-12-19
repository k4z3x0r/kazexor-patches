# Zalo 26.12.02 · đảo thứ tự và dùng cùng cách cài

**BLOCKED**. Ngày 19/12/2026 UTC, trên một AVD Pixel 6 Google Play API 35 mới, thử một lượt mỗi bộ và không đăng nhập. Xem [kết quả đã lọc](zalo-api35-reverse.json). Dùng bộ đọc chẩn đoán tại dd8c28a4. Không sửa ứng dụng hay can thiệp cơ chế bảo mật.

| Thứ tự | Bộ cài | Tiền cảnh sau 3, 7, 15 giây | Thoát | Kết quả |
|---|---|---|---|---|
| 1 | Ba phần chỉ căn chỉnh và ký lại | 0/3 | Một EXIT_SELF 0, UNKNOWN | FAIL |
| 2 | Ba phần gốc | 3/3 | Không | PASS |

Dùng adb install-multiple --no-incremental cho cả hai lượt. Xác minh phiên bản bằng aapt2, chữ ký và căn chỉnh bằng apksigner và zipalign, đối chiếu SHA-256 trước và sau trên các đường dẫn pm path. Không có dữ liệu gói khi bắt đầu mỗi lượt. Chờ 30 giây sau khi xác minh cài đặt, hồ sơ thoát ban đầu trống. Mở SplashActivity từ MAIN/LAUNCHER bằng am start -W. Tính thời gian lấy mẫu từ khi lệnh trả về. Lọc theo PID chính khi còn chạy hoặc PID do ApplicationExitInfo ghi, chỉ giữ danh mục và số lần. Gỡ bộ thử sau khi kiểm tra lại mã băm. Có gián đoạn ADB khi máy ảo khởi động và khi kiểm tra sau gỡ lần cuối. Đã kết nối lại đúng AVD, xác nhận gói vắng mặt lúc 15:31 UTC rồi dừng và xóa AVD.

## Khác biệt quan sát được

Cùng sáu cảnh báo thiếu tệp .dm và hai cảnh báo Entry not found theo cùng thứ tự xuất hiện trong cả hai lượt. Các cảnh báo này không phân biệt được hai kết quả. Trong 19 nhóm dấu hiệu đã chọn, chỉ nhóm System.exit mã 0 khác nhau. Dấu này xuất hiện một lần ở bản ký lại sau tám cảnh báo trên. Không có dấu lỗi Java nghiêm trọng, lỗi liên kết, lỗi cơ sở dữ liệu hoặc chữ ký không khớp theo bộ lọc. Không thể kết luận các nhánh tương ứng chưa chạy.

Kết quả tái hiện khi đã giữ nguyên cách cài và đảo thứ tự, trước khi gộp tệp hoặc áp dụng XML. Đối chiếu 10.972 mục ZIP giải nén có cùng nội dung và phương thức nén sau khi loại bốn đường dẫn siêu dữ liệu ký. Vị trí tiêu đề cục bộ đã đổi ở 10.290 mục base, gồm bảy DEX, và 630 mục xxhdpi. Vì thế chưa thể tách ảnh hưởng của căn chỉnh, cấu trúc ZIP, thay đổi dấu nguồn và chứng thư chỉ từ cặp này. Chưa xác định được hàm gọi thoát hoặc nguyên nhân nội bộ. Kết quả không xác nhận khả năng chạy trên điện thoại thật.
