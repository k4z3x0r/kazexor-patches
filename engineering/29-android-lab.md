# Mốc 29 — Đối chiếu phòng thử Android, 2026-12-19 15:08 UTC

Agent 02 dùng nhánh `codex/v2-lab` tại `87826ed54221b2aaeab5b7e88460748cc01d99fb`. Windows 11 Pro 10.0.26200 x64, Temurin 21.0.13.1+2, Gradle 9.9.3, Android SDK Build Tools 36.0.0, ADB 37.0.3, Emulator 37.3.10.0. ADB chỉ thấy một máy ảo, không có điện thoại thử riêng. Không cài ứng dụng, truy cập tài khoản, đọc khóa hay ký lại tệp.

## Tái lập trên PowerShell

Dùng thư mục dựng mới, bộ APK chia tách được chủ dự án cung cấp và thư mục tạm có phân biệt chữ hoa thường. Báo cáo phải chưa tồn tại. Các đường dẫn bên dưới tính từ worktree chuyên trách.

```powershell
$env:JAVA_TOOL_OPTIONS = '-Duser.timezone=UTC'
.\gradlew.bat clean buildAndroid :patches:checkAndroidApi :patches:test :patches:generatePatchesList --offline --rerun-tasks --no-build-cache --dependency-verification strict --no-daemon
New-Item -ItemType Directory -Path build/lab-case
fsutil file setCaseSensitiveInfo build/lab-case enable
$tools = "$env:ANDROID_HOME/build-tools/36.0.0"
python scripts/validate_stock.py ../../zaxor-patches/apks $tools ../inputs/cli.jar build/lab-validate.json --workspace build/lab-case
python scripts/compare_apks.py ../inputs $tools build/lab-comparison.json --zalo-patched ../inputs/case/zalo-test.apk
Get-FileHash build/lab-validate.json,engineering/validation.json,build/lab-comparison.json,engineering/apk-comparison.json
```

## Kết quả

- PASS — 5/5 kiểm thử tài nguyên, kiểm tra API và dựng MPP. SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`. Dựng lại với `buildAndroid --offline --rerun-tasks --no-build-cache --dependency-verification strict --no-daemon` ở múi giờ mặc định cũng cho cùng mã băm. Chưa quy nguyên nhân sai khác tại mốc 27 cho múi giờ.
- PASS — Morphe CLI và 7 phần APK khớp mã băm đã ghim. Xác minh chữ ký, tên gói và phiên bản theo `docs/compatibility/stock.json` cho Locket 2.6.0 (684, 4 phần) và Zalo 26.12.02 (261202901, 3 phần). Bộ Zalo gốc chia tách có sẵn. Morphe `--validate` chạy cả đối chứng và bản vá cho từng ứng dụng. Báo cáo khớp từng byte với `engineering/validation.json`, SHA-256 `eb20ce6505f6f88f7161f0400f907b361ea17db7e7a9fd5ef8abc0f2afba67ad`.
- PASS — Hai cặp APK ký thử có sẵn vượt kiểm tra chữ ký, căn chỉnh và đối chiếu nội dung. Chứng thư thử SHA-256 `5bf0dfb1e337b63a616294f82ffe68d6c6b96e6e5cf05898b4c11b449c03e4c7`. Báo cáo khớp `engineering/apk-comparison.json`, SHA-256 `823bed06b4958213e8a04b887e513d107de29f1e3c3da810a7053bbf92c0be8f`. Mỗi cặp chỉ đổi đúng một XML ngoài chữ ký, giữ nguyên 3 và 7 DEX tương ứng. Dùng `../inputs/case/zalo-test.apk` (905497dc…), loại `../inputs/zalo-test.apk` (f708d5e3…) khỏi bộ thử vì khác mã băm.
- BLOCKED — Zalo còn lỗi thoát khi khởi động. MANUAL_TEST_REQUIRED — Locket cần máy thử riêng và phiên đăng nhập được phép. Mốc này chỉ xác minh tệp, chưa đánh giá lại hành vi khi chạy.
