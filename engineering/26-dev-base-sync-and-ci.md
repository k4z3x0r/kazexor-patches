# Engineering Checkpoint — đồng bộ dev và CI của ứng viên

- Ngày: 2026-12-19 UTC.
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), nháp từ `rebuild/v2` tới `dev`.
- Commit ứng viên được CI xác minh: `29de1bf8854b709217f28ebaed46276bed60b02d`.
- Phạm vi: hòa nhập cập nhật mới của `dev` vào nhánh ứng viên, giải quyết xung đột metadata, chạy lại cổng CI. Không merge PR, không sửa `main`/`dev`, không phát hành.

## Đồng bộ nhánh

- `dev` tiến lên `81ef0785e3deccbd193e1d60cc9b2107e59fbc9e` sau PR #351; PR #347 ban đầu chuyển sang trạng thái xung đột.
- Merge-base là `44bcdff60483feb17b792cd5dc67a91586cc6ab5`. Xung đột duy nhất là xóa/sửa `docs/compatibility/version-sources.json`.
- Giữ bản trên `dev`: danh sách nguồn Google Play của đúng Locket và Zalo, không kéo lại ứng dụng khác. Merge commit thường `29de1bf8` làm PR trở lại `MERGEABLE`.

## CI và kiểm tra

- CI của merge commit: build, tests, Android API, provenance, tái lập MPP, kiểm tra phát hành và xác minh lịch sử **PASS**; liên kết tài liệu **PASS**; CodeQL Java/Kotlin, Python và Actions **PASS**.
- Lượt đầu của job thử chuẩn bị phát hành gặp HTTP `429 Too Many Requests` từ Maven Central khi tải `com.google.guava:guava:33.8.0-jre`. Chỉ job đó được chạy lại; lượt lại **PASS**. Không sửa hoặc bỏ cổng.
- Sau đó PR #347 được GitHub báo **OPEN / DRAFT / CLEAN / MERGEABLE**, head `29de1bf8854b709217f28ebaed46276bed60b02d`; chưa có review hay quyết định review.
- Kiểm tra cục bộ sau hòa nhập: `scripts/check_docs.py` PASS (43 Markdown và danh mục); `scripts/provenance_attribution_gate.py --strict` PASS (229 thành phần Gradle, 398 tệp đã ghim); `scripts/test_gate.py` PASS (78/78).

## Blocker còn mở

- ADB chỉ liệt kê Xiaomi chính và emulator; điện thoại thử riêng chưa kết nối. Locket sau đăng nhập vẫn **REAL_DEVICE_TEST_REQUIRED**.
- Zalo 26.12.02 tự thoát cả ở bản điều khiển chỉ ký lại. Chưa có APK stock nguyên vẹn đã xác minh để bắt callsite; nguyên nhân **BLOCKED / UNVERIFIED**.
- Giữ PR ở trạng thái nháp. Không quảng bá vào `dev`/`main` và không phát hành v2.0.0 trước review cùng nghiệm thu runtime.
