# Zalo · xác minh AOSP và công cụ Frida

- Thời điểm: 2026-12-19 UTC.
- Nhánh ứng viên: `rebuild/v2`.
- Mục tiêu: xác minh có thể quan sát tiến trình trong môi trường chẩn đoán riêng hay không. Không cài hoặc khởi chạy Zalo/Locket trong lượt này.

## Môi trường

- Cài ảnh SDK `system-images;android-35;default;x86_64`; tạo AVD riêng `xor-api35-zalo-aosp-diagnostic`.
- Dấu vân tay AVD: `Android/sdk_phone64_x86_64/emu64x:15/AE3A.240806.019/12368160:userdebug/test-keys`; `ro.debuggable=1`.
- `adb root` trả về UID 0. AVD được khởi động bằng dữ liệu sạch (`-wipe-data`) trên serial `emulator-5580`; AVD đã tắt sau khi kiểm tra.
- Kho chính thức Frida ghi bản mới nhất là 17.32.1. Tệp `frida-server-17.32.1-android-x86_64.xz` lấy từ trang phát hành chính thức, kích thước 45,684,704 byte, SHA-256 `8f3ae0a4218fb02122ff5a193597d65c301538010ecceaa30b6e2a342c6dd2bb`.
- Máy chủ sau giải nén báo phiên bản `17.32.1`, được chạy trên AVD bằng root. `frida-ps -D emulator-5580` liệt kê tiến trình. Không có gói `com.zing.zalo` hoặc `com.locket.Locket` trong AVD.

## Kết quả và giới hạn

- Khả năng root và Frida trên AVD chẩn đoán: **PASS**.
- Bắt callsite thoát Zalo: **BLOCKED** vì lượt này không có bộ APK stock Zalo nguyên vẹn đã xác minh.
- `audit/framework-study/baseline-zalo.apk` khai báo đúng package `com.zing.zalo`, version `26.12.02` / `261202901`, nhưng `apksigner verify --print-certs` trả `DOES NOT VERIFY` và thiếu `META-INF/MANIFEST.MF`. Không cài hoặc dùng tệp này làm bằng chứng stock.
- Ảnh AOSP không có Google Play; mọi kiểm tra sau này trên ảnh này chỉ có giá trị chẩn đoán và không chứng minh tương thích trên bản Android người dùng.
- AVD riêng đã tắt; sau khi thoát, `adb devices -l` chỉ còn các thiết bị đã tồn tại trước đó. Không dùng Xiaomi chính hoặc emulator cũ.
- Không thay đổi hook, không bỏ qua kiểm tra chữ ký, không kết luận nguyên nhân tự thoát và không gỡ chặn phát hành.

## Tiếp tục

Cần bộ split APK stock có chữ ký được xác minh và băm khớp hồ sơ đã ủy quyền. Khi có, cài chỉ trên AVD AOSP riêng, thu dấu vết callsite `System.exit(0)` bằng Frida, lưu kết quả chẩn đoán tách biệt với kiểm thử non-root, rồi đối chiếu lại trên cấu hình Google Play/non-root nếu mục tiêu là tuyên bố tương thích phát hành.
