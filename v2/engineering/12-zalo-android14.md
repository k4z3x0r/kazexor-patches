# Zalo 26.12.02 · Đối chứng Android 14

Ngày 19/12/2026 UTC. **FAIL tiêu chí ổn định khi ký thử** trên API 34. Ba biến thể được chạy lần lượt trên ba AVD riêng đã xóa dữ liệu; mỗi AVD chỉ cài một biến thể. Trước khi cài, hồ sơ thoát của gói Zalo đều rỗng. Sau cài đặt, chờ 30 giây cho máy ổn định rồi mới mở app. Không dùng tài khoản hoặc dữ liệu thật.

| Bộ cài | AVD riêng | Có tiến trình chính | Có màn hình tiền cảnh | Hồ sơ thoát tiến trình chính |
|---|---|---:|---:|---|
| Ba phần gốc | `kazexor-zalo-api34-stock` | 3/3 | 3/3 | 0 · PASS |
| Ba phần gốc chỉ căn chỉnh và ký lại | `kazexor-zalo-api34-control` | 2/3 | 2/3 | 16 lần EXIT_SELF, trạng thái 0 · FAIL |
| APK gộp do Morphe tạo sau sửa bảng tài nguyên, ký thử | `kazexor-zalo-api34-patched` | 3/3 | 3/3 | 16 lần EXIT_SELF, trạng thái 0 · FAIL theo tiêu chí ổn định |

[Biên bản máy riêng](zalo-api34.json) lưu tên AVD, mã băm gói cài, thời gian chờ, mẫu quan sát và xác nhận hồ sơ thoát ban đầu rỗng. Các lần đọc trạng thái màn hình và tiến trình là hai lệnh liên tiếp. Màn hình có thể đang chuyển khi tiến trình đã biến mất. Số hồ sơ thoát là bản ghi lịch sử tiến trình Android, không phải số lần người dùng mở ứng dụng. Bộ lọc chỉ lưu nhóm sự kiện, tên lớp ngoại lệ và số liệu hệ thống; không lưu thông điệp hay nhật ký thô. Phép thử không xác định điều kiện nội bộ gây thoát.

## Tái hiện

Ba AVD Pixel 6 dùng ảnh Google Play Android 14 x86_64 có hỗ trợ arm64-v8a, phiên bản UE1A.230829.036.A4/12096271, WHPX, hai lõi và 2.048 MiB. Mỗi AVD nằm trong thư mục dữ liệu riêng và được xóa trước lượt thử. Đã xác minh bản user, ro.debuggable bằng 0 và trình lệnh UID 2000. [Trình đo cách ly](../scripts/observe_zalo_isolated.py) chỉ chạy trên tên AVD định trước, đối chiếu SHA-256, chứng thư và căn chỉnh trước khi cài. Trình đo yêu cầu không có gói Zalo hay hồ sơ thoát ban đầu, chờ 30 giây sau cài, ghi mẫu ở giây 3, 7 và 15 sau lệnh mở, rồi gỡ đúng bộ thử sau khi xác minh lại mã băm đã cài. Không lưu mã định danh máy hoặc nội dung người dùng.

```sh
python scripts/observe_zalo_isolated.py ADB emulator-5590 THU_MUC_GOC_ZALO THU_MUC_THU BUILD_TOOLS stock KET_QUA_MOI.json --avd kazexor-zalo-api34-stock --settle-seconds 30
```

Chạy riêng từng biến thể với AVD tương ứng và tệp kết quả mới. Thư mục thử chứa split-zalo/control.apk, hai phần phụ đã ký thử cùng tên bản gốc và case/zalo-test.apk. Xem [đối chứng tách](06-zalo-split.md) và [biên bản gộp](09-zalo-case.md).

Biên bản Android 14 cũ dùng chung một AVD qua ba lần cài; các lượt khám phá đầu cũng bắt đầu trước khi máy ổn định. Cả hai bộ số liệu đó đã bị thay bằng phép thử tách biệt có khoảng chờ cố định. Bản stock đạt 3/3 mẫu và không có hồ sơ thoát. Bản chỉ ký lại rớt ở mẫu cuối; bản patched ở tiền cảnh đủ 3/3 nhưng đều có bản ghi thoát tiến trình. Nhật ký đã lọc ghi sự kiện tiến trình kết thúc cho hai gói ký thử, không có ngoại lệ gắn với chúng. Đây là tương quan, chưa chứng minh cơ chế chữ ký hay sửa XML là nguyên nhân. Giữ chặn phát hành; cần kiểm tra trên điện thoại thử độc lập.
