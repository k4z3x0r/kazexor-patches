# Zalo 26.12.02 · Đối chứng Android 14

Ngày 19/12/2026 UTC. **FAIL khi khởi động sau ký thử** trên API 34. Ba biến thể được chạy lần lượt trên ba AVD mới, mỗi AVD chỉ cài một biến thể. Trước khi cài, hồ sơ thoát của gói Zalo trên từng AVD đều rỗng. Không dùng tài khoản hoặc dữ liệu thật.

| Bộ cài | AVD riêng | Có tiến trình chính | Có màn hình tiền cảnh | Hồ sơ thoát tiến trình chính |
|---|---|---:|---:|---|
| Ba phần gốc | `kazexor-zalo-api34-stock` | 3/3 | 3/3 | 0 · PASS |
| Ba phần gốc chỉ căn chỉnh và ký lại | `kazexor-zalo-api34-control` | 1/3 | 3/3 | 13 lần EXIT_SELF, trạng thái 0 · FAIL |
| APK gộp do Morphe tạo sau sửa bảng tài nguyên, ký thử | `kazexor-zalo-api34-patched` | 1/3 | 3/3 | 16 lần EXIT_SELF, trạng thái 0 · FAIL |

[Biên bản máy riêng](zalo-api34.json) lưu tên AVD, mã băm gói cài, mẫu quan sát và xác nhận hồ sơ thoát ban đầu rỗng. Các lần đọc trạng thái màn hình và tiến trình là hai lệnh liên tiếp. Màn hình có thể đang chuyển khi tiến trình đã biến mất. Số hồ sơ thoát là số bản ghi Android, không phải số lần người dùng mở ứng dụng. Phép thử không xác định điều kiện nội bộ gây thoát.

## Tái hiện

Ba AVD Pixel 6 dùng ảnh Google Play Android 14 x86_64 có hỗ trợ arm64-v8a, phiên bản UE1A.230829.036.A4/12096271, WHPX, hai lõi và 2.048 MiB. Mỗi AVD nằm trong thư mục dữ liệu riêng. Đã xác minh bản user, ro.debuggable bằng 0 và trình lệnh UID 2000. [Trình đo cách ly](../scripts/observe_zalo_isolated.py) chỉ chạy trên tên AVD định trước, đối chiếu SHA-256, chứng thư và căn chỉnh trước khi cài. Trình đo yêu cầu không có gói Zalo hay hồ sơ thoát ban đầu, rồi gỡ đúng bộ thử sau khi xác minh lại mã băm đã cài. Không lưu mã định danh máy hoặc nội dung người dùng.

```sh
python scripts/observe_zalo_isolated.py ADB emulator-5590 THU_MUC_GOC_ZALO THU_MUC_THU BUILD_TOOLS stock KET_QUA_MOI.json --avd kazexor-zalo-api34-stock
```

Chạy riêng từng biến thể với AVD tương ứng và tệp kết quả mới. Thư mục thử chứa split-zalo/control.apk, hai phần phụ đã ký thử cùng tên bản gốc và case/zalo-test.apk. Xem [đối chứng tách](06-zalo-split.md) và [biên bản gộp](09-zalo-case.md).

Biên bản Android 14 cũ dùng chung một AVD qua ba lần cài. Vì `dumpsys activity exit-info` có thể giữ lịch sử tiến trình giữa các lần cài, các số đếm thoát của biên bản cũ bị thay thế. Phép thử tách biệt mới xác nhận stock ổn định trong cửa sổ quan sát, còn cả control chỉ ký lại lẫn gói patched đều mất tiến trình và có bản ghi thoát. Không đủ căn cứ quy lỗi cho riêng sửa XML hoặc khẳng định hỗ trợ thiết bị ARM64. Giữ chặn phát hành; cần kiểm tra trên điện thoại thử độc lập sau khi thiết bị đó được kết nối.
