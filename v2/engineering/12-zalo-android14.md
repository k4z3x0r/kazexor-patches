# Zalo 26.12.02 · Đối chứng Android 14

Ngày 19/12/2026 UTC. **FAIL khi khởi động sau ký thử** trên API 34. Cả bản gốc và hai đối chứng đều mở qua hoạt động mà Android chọn cho MAIN và LAUNCHER. Không dùng tài khoản hoặc dữ liệu thật.

| Bộ cài | Có tiến trình chính | Có màn hình tiền cảnh | Bản ghi thoát của tiến trình chính |
|---|---|---|---|
| Ba phần gốc | 3/3 | 3/3 | 0 |
| Ba phần gốc chỉ căn chỉnh và ký lại | 1/3 | 2/3 | 16 lần EXIT_SELF, trạng thái 0 |
| APK gộp do Morphe tạo sau sửa bảng tài nguyên, ký thử | 0/3 | 1/3 | 16 lần EXIT_SELF, trạng thái 0 |

[Biên bản](zalo-api34.json) lưu mã băm của các phần đã cài và từng mẫu. Các lần đọc trạng thái màn hình và tiến trình là hai lệnh liên tiếp. Màn hình có thể đang chuyển khi tiến trình đã biến mất. Không quy đổi số bản ghi hệ thống thành số lần người dùng mở ứng dụng. Phép thử không xác định điều kiện nội bộ gây thoát.

## Tái hiện

Máy ảo trống tên kazexor-zalo-api34, Pixel 6, ảnh Google Play Android 14 x86_64 có hỗ trợ arm64-v8a, phiên bản UE1A.230829.036.A4/12096271, WHPX, hai lõi và 2.048 MiB. Đã xác minh bản user, ro.debuggable bằng 0 và trình lệnh UID 2000. [Trình đo](../scripts/observe_zalo.py) chỉ chạy trên máy ảo có tên định trước, đối chiếu SHA-256, chứng thư và căn chỉnh trước khi cài. Kiểm tra không có gói cũ trước mỗi lần cài và so lại nội dung đã cài trước khi gỡ đúng bộ thử. Không lưu mã định danh máy hoặc nội dung người dùng.

```sh
python scripts/observe_zalo.py ADB emulator-5590 THU_MUC_GOC_ZALO THU_MUC_THU BUILD_TOOLS KET_QUA_MOI.json
```

Thư mục thử chứa split-zalo/control.apk, hai phần phụ đã ký thử cùng tên bản gốc và case/zalo-test.apk. Xem [đối chứng tách](06-zalo-split.md) và [biên bản gộp](09-zalo-case.md). Trước khi ghi nhận, lần chạy chỉ nêu tên gói bị Android từ chối phân giải khi mở. Đã kiểm tra mã băm, gỡ đúng bộ thử rồi bắt đầu lại với tên thành phần trả về từ trình quản lý gói. Lượt đó không được tính vào ba lần thử trên.

Sau khi am start -W trả về, lần lượt chờ thêm 3, 7 và 15 giây, kiểm tra tiền cảnh và tiến trình. Đọc lý do thoát sau lần cuối. Không áp dụng bất kỳ điều chỉnh nào lên quy trình xác minh chữ ký của ứng dụng. Đã gỡ các bộ thử và tắt máy ảo.

Kết quả Android 14 và [Android 15](09-zalo-case.md) đều cho thấy lỗi xuất hiện ngay ở nhóm chỉ ký lại. Không đủ căn cứ quy lỗi cho việc sửa XML hoặc khẳng định hỗ trợ thiết bị ARM64. Giữ chặn phát hành. Cần thiết bị thử độc lập và kênh ký được nhà phát hành hỗ trợ nếu môi trường hợp lệ vẫn từ chối gói ký thử.
