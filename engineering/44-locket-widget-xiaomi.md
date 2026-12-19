# Locket widget patch on Xiaomi 22081212G

Date: 2026-12-20
Device: Xiaomi 22081212G, Android 15, ARM64
Environment: rooted test device, `su` returned `uid=0`, SELinux restored to `Enforcing`.

## Artifact

- Patched APK: `../inputs/locket-test.apk`
- SHA-256: `3bbac16af5623f64272cca055a25af1e8a7f6ec2f39045a51894a1bdd2794f12`
- Patch: `Allow a narrower home screen widget`
- Expected change: widget lower bound 110 dp -> 48 dp

## Observations

- Installation: PASS
- Launch of `com.locket.Locket/.MainActivity`: PASS
- Process stability for five seconds: PASS
- Widget receiver `com.locket.Locket/.Widget` with `APPWIDGET_UPDATE`: PASS
- Authentication: NOT_RUN on the patched APK. Previous controlled test recorded Firebase Installations `HTTP 403 ACCESS_DENIED` after credentials submission.
- Camera, synchronization and notification acceptance: NOT_RUN
- This is rooted-device evidence and does not establish non-root compatibility.

## Hoàn tác và giới hạn

Đã gỡ bản thử và cài lại bốn APK chính thức. Khi phục hồi dữ liệu, việc gán nhầm UID và nhãn tệp gây lỗi EACCES và ứng dụng tự đóng. Sau khi sửa quyền sở hữu và nhãn tệp, ứng dụng mở lại được với SELinux Enforcing. Đã tạm chuyển SELinux sang Permissive khi sao lưu và giải nén. Ứng dụng hiển thị màn hình đăng nhập. Chưa xác định nguyên nhân mất phiên. Đã dọn bản sao tạm trên điện thoại và máy tính.

**BLOCKED**. Chỉ xác nhận đăng ký bộ nhận. Chưa đo kích thước trên trình khởi chạy Xiaomi. [Lượt xác thực riêng](43-locket-auth.md) ghi nhận HTTP 403 của Firebase Installations và lỗi App Check. Chưa chứng minh nguyên nhân duy nhất.
