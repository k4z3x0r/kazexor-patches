# Engineering Checkpoint — hiện trạng cổng phát hành và issue

- Thời điểm: 2026-12-19 UTC.
- Kho: `k4z3x0r/kazexor-patches`.
- Nhánh ứng viên: `rebuild/v2`; commit ứng viên được xác minh tại mốc báo cáo là `6fa9c0397bc17fb7d63bef2914273a88e45b8651`.
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), nháp tới `dev`.
- Phạm vi: đọc trạng thái PR/CI, làm mới issue công khai và kiểm tra danh sách thiết bị ADB. Không cài ứng dụng, không đọc dữ liệu trên điện thoại, không thay đổi mô tả phát hành.

## PR và CI

- Tại mốc xác minh, PR #347 là **OPEN / DRAFT / CLEAN**, chưa có review hay bình luận; đầu PR là `6fa9c0397bc17fb7d63bef2914273a88e45b8651`.
- Các lượt CI gần nhất trên commit này thành công: biên dịch, provenance, kiểm thử và tính tái lập; liên kết tài liệu; chuẩn bị phát hành an toàn; hồ sơ provenance/phát hành lịch sử; CodeQL cho Java/Kotlin, Python và Actions.
- Cổng kiểm tra expected-SHA promotion bị bỏ qua đúng như thiết kế vì PR chưa phải PR quảng bá vào `main`.
- Kết quả CI xanh không vượt qua cổng nghiệm thu runtime Zalo/Locket bên dưới.

## Issue được làm mới

- **#348 — Locket 2.6.0, Android 16:** người báo cáo ghi 28/48 bản vá được áp dụng, `hookHits=29`, không có lỗi trong Aurora Diagnostics. Không có bước tái hiện hoặc tên tính năng lỗi. Nguyên nhân và liên quan tới ứng viên v2: **BLOCKED / UNVERIFIED**; không suy từ số lượng hook.
- **#329 — Locket:** vẫn mở; thông tin hiện có chưa xác định tính năng hay lỗi cụ thể. Chưa đủ để kết luận về ứng viên v2.
- **#343 — Zalo 26.12.02:** maintainer ghi các sửa lỗi cho dịch/đánh dấu, menu hội thoại và monogram đã vào `dev`; hai nút mắt và độ tương phản vẫn chờ xác minh người báo cáo. PR v2 không giữ lại legacy chat hooks.
- Issue mới **#350** là Messenger, nằm ngoài phạm vi Zalo/Locket đã chọn.
- Danh sách issue mở được tải lại qua phân trang GitHub; không đóng issue và không gửi bình luận.

## Thiết bị và cổng phát hành

- `adb devices -l` chỉ thấy Xiaomi chính (`22081212G`) và `emulator-5554`. Điện thoại thử riêng chưa xuất hiện; không sử dụng hai thiết bị này cho kiểm thử ứng dụng.
- Nghiệm thu Locket cần điện thoại thử riêng để kiểm tra đăng nhập và widget sau đăng nhập. Hiện vẫn **MANUAL_TEST_REQUIRED / REAL_DEVICE_TEST_REQUIRED**.
- Zalo 26.12.02 tiếp tục tự thoát sau ký/đóng gói lại, kể cả bản điều khiển chỉ ký lại. Chưa có APK stock nguyên vẹn đã xác minh để bắt callsite. Nguyên nhân vẫn **BLOCKED / UNVERIFIED**; không thêm hook suy đoán và không gỡ chặn.
- Không merge PR #347, không quảng bá `dev` sang `main`, và không phát hành v2.0.0 khi hai cổng runtime chưa đạt.

## Phân loại giấy phép và provenance

- Đối chiếu nguồn lịch sử `ZaloMicroGSupport.java` đã xác nhận SHA-256 của lần nhập là `8f2047c380d242740d4640ccd2e3ce2b2352d33d59563acbb52440bc870bd3cc`. Hồ sơ ghi nhận tương đồng với Nezumi-2711 và zeldrisho nhưng không xem số dòng trùng là kết luận tác quyền từng dòng.
- Tệp Nezumi tại commit `8b5a37aa6c43b665c11714dd3f717542e7c5755a` có thông báo dẫn xuất từ zeldrisho; commit đối chiếu `b10f5c8b596df1b3f9a0cb5ff917c6bcaf79aff1` là mốc đo trực tiếp được ghi trong hồ sơ. Cả hai nguồn có văn bản GPLv3 ở commit đã ghim. Không suy rộng giấy phép của từng tệp từ nhãn kho.
- Không thay đổi `lineage.jsonl`: tiêu chí máy sinh không cho phép tự nâng một nguồn thành kết luận đơn nhất khi phép đo chỉ là tương đồng. Ghi nhận nguồn trung gian đã có trong `engineering/v2/history/README.md` và `comparison.json`.

## Lịch sử phát hành

- Đợt đính chính mô tả đã áp dụng và đối chiếu từ trước trong [checkpoint 20](20-historical-notice-migration-applied.md): 322 mô tả thay đổi; 373 bản phát hành vẫn còn; toàn bộ 322 mã băm mô tả và dấu vân tay tài sản được xác minh. Checkpoint này không tạo đợt sửa công khai mới.

## Xác minh cục bộ sau checkpoint

- `python scripts/check_docs.py`: **PASS**, 43 tệp Markdown và danh mục sinh.
- `python scripts/provenance_attribution_gate.py --strict`: **PASS**; 229 thành phần Gradle, 398 tệp đã ghim, MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.
- `python scripts/test_gate.py`: **PASS**, 78/78 kiểm thử.
- `python engineering/v2/verify_history.py`: **PASS** (mã thoát 0); phân loại lịch sử gồm 2.856 UNVERIFIED, 1.186 GENERATED, 493 UPSTREAM_DERIVED, 68 VERBATIM_UPSTREAM, 8 THIRD_PARTY_DEPENDENCY và 4 LICENSE_CONFLICT. Phân loại UNVERIFIED vẫn được giữ nguyên; lệnh không chứng minh tác giả độc lập.
- CI/CodeQL trên HEAD ứng viên `6fa9c0397bc17fb7d63bef2914273a88e45b8651` đã thành công theo kết quả GitHub Actions đọc trực tiếp trong phiên này. Các kiểm tra cục bộ tài liệu/provenance ở trên chạy trên cùng nội dung checkpoint; commit chỉ cập nhật checkpoint này được đẩy sau mốc xác minh CI.

## Bước tiếp theo

Tiếp tục kiểm tra provenance và chất lượng tĩnh trong nhánh ứng viên. Khi điện thoại thử riêng xuất hiện trong ADB, làm nghiệm thu Locket trên thiết bị đó. Chỉ tiếp tục bắt callsite Zalo khi có APK stock hợp lệ và đã xác minh. Giữ PR ở trạng thái nháp cho đến khi có review và bằng chứng runtime.
