# Zalo 26.12.02 · Khởi động khi không có mạng mặc định

Ngày 19/12/2026 UTC, tại fa18f12c. **BLOCKED** cho phát hành. [Bốn bộ cài, 12 mẫu](zalo-api35-offline.json) cho thấy không cần mạng mặc định để tái hiện tự thoát trên máy thử. Không xác định được điều kiện nội bộ dẫn đến thoát. Không suy ra ứng dụng đã kiểm tra chứng thư hay máy chủ đã từ chối yêu cầu.

| Thứ tự | Bộ cài | Tiến trình và tiền cảnh | Hồ sơ thoát | Dấu System.exit |
|---|---|---|---|---|
| 1 | Ba phần gốc | 3/3 | Không có | 0 |
| 2 | Ba phần ký thử giữ vị trí dữ liệu | 0/3 | EXIT_SELF 0 | 1 |
| 3 | Gộp, ký thử, không bật bản vá | 0/3 | EXIT_SELF 0 | 1 |
| 4 | Gộp, ký thử, có bản vá XML | 0/3 | EXIT_SELF 0 | 1 |

## Cách đo

1. Tạo AVD Pixel 6 mới, Google Play API 35 x86_64 có hỗ trợ ARM64, RAM 3072 MiB, tắt camera và snapshot. Kiểm tra đúng tên AVD, UID shell 2000, ro.debuggable=0 và Android đã khởi động xong. Không đăng nhập.
2. Bật chế độ máy bay, tắt Wi-Fi và dữ liệu di động trước khi cài. Kiểm tra `cmd connectivity airplane-mode` trả về `enabled`, `dumpsys connectivity` báo `Active default network: none`. Trong `ip -4 route show table all` và `ip -6 route show table all`, từ chối tuyến mặc định trừ thiết bị ảo dummy0. Lần kiểm tra ban đầu dừng trước khi cài vì có dummy0. Kiểm tra lại các điều kiện trước mỗi lần cài, trước mỗi lần mở và tại cả ba mốc lấy mẫu. Đây là các mẫu trạng thái hệ thống, không phải bản ghi lưu lượng liên tục.
3. Kiểm tra gói chưa tồn tại kể cả dữ liệu đã gỡ. So chữ ký, căn chỉnh và SHA-256 với [gốc](../docs/compatibility/stock.json), [bản giữ vị trí dữ liệu](41-zalo-preserved.md) và [hai bộ gộp](apk-comparison.json). Cài từng bộ bằng ADB với `--no-incremental`, chờ 30 giây, đối chiếu băm trên máy. Yêu cầu số hồ sơ thoát ban đầu bằng 0.
4. Mở SplashActivity bằng `am start -W`, kiểm tra trạng thái tiến trình và tiền cảnh sau 3, 7, 15 giây kể từ khi lệnh trả về. Dùng quy trình [đo API 35](32-zalo-four-arms.md) với bước kiểm tra mạng bổ sung trong trình chạy cục bộ. Chỉ giữ loại sự kiện và tên loại ngoại lệ theo PID. Kiểm tra lại băm, gỡ đúng bộ thử trước lượt tiếp theo. Đã xác nhận gói không còn và xóa AVD riêng sau lượt cuối.

Bản gốc xuất hiện tên ngoại lệ NullPointerException, UnknownHostException và JSONException trong nhật ký lọc, không có hồ sơ thoát ở cửa sổ đo. PASS chỉ áp dụng cho khởi động trong 15 giây. Ba bản ký thử đều vắng mặt từ mẫu đầu và có một hồ sơ tự thoát. Mỗi bộ chỉ mở một lần. Chưa thử chia sẻ hay nghiệm thu máy thật. [Lượt trước](34-zalo-reverse.md) có thứ tự khác, không dùng làm phép đo mạng trực tuyến đồng thời.
