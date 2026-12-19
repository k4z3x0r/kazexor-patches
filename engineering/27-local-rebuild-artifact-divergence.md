# Engineering Checkpoint — lệch artifact dựng sạch trên Windows

- Thời điểm: 2026-12-19 13:32 UTC.
- Kho: `k4z3x0r/kazexor-patches`.
- Nhánh ứng viên: `rebuild/v2`; HEAD `83f235888ee4abc8190a1d6c9b4ee36e371c5c45`.
- PR: [#347](https://github.com/k4z3x0r/kazexor-patches/pull/347), mở dạng nháp vào `dev`, `MERGEABLE`, chưa có review.
- Không chỉnh sửa `main`, `dev`, tag hay lịch sử phát hành. Cây Git vẫn chỉ có `?? v2/` chưa theo dõi; giữ nguyên.

## Làm mới GitHub và issue

- Đọc PR #347 và toàn bộ check rollup trên HEAD hiện tại. CI và CodeQL đều `SUCCESS`; bước expected-SHA bị `SKIPPED` đúng vì PR không phải quảng bá `dev -> main`. Chưa review.
- Tải lại issue đang mở qua `gh issue list --limit 500`: 56 issue.
- #348: người báo cáo xác nhận mọi tính năng trên Locket 2.6.0 (684), bản Morphe, Android 16; 28/48 bản vá, `hookHits=29`, không có lỗi crash chẩn đoán. Chưa chỉ ra tính năng hoặc thao tác cụ thể. Chưa đủ để quy nguyên nhân cho ứng viên v2.
- #329: mô tả Locket Gold không hoạt động trên 2.6.0, 16/48; bình luận trước đã yêu cầu cập nhật pre-release và kiểm tra lại nhưng chưa có kết quả mới. Vẫn chưa đủ bằng chứng về ứng viên v2.
- #343: báo cáo Zalo 26.12.02 về dịch/đánh dấu, menu hội thoại, monogram và hai nút mắt. Chủ kho ghi ba nhóm sửa đã lên `dev`; hai nút mắt/độ tương phản còn cần người báo cáo xác minh. Ứng viên v2 chỉ giữ hai sửa XML và không được coi là đã nghiệm thu các hành vi runtime này.
- Không đăng bình luận, đóng issue hoặc thay đổi mô tả GitHub. Đợt sửa 322 mô tả lịch sử đã ghi ở checkpoint 20; không tạo đợt công khai mới.

## Kiểm tra cục bộ mới

- `python scripts/check_docs.py`: `PASS`, 44 Markdown cùng danh mục.
- `python scripts/provenance_attribution_gate.py --strict`: ban đầu `PASS` trước khi chạy build mới, hash artifact hiện hành khi ấy là `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.
- `./gradlew buildAndroid checkAndroidApi --no-daemon`: `BUILD SUCCESSFUL`.
- Sau build Android, artifact local có SHA-256 `45a9090f80854807a6fb7a68a2eb32d5360eec811d61f3bd45068d0cf3b97dfb`. Hai lượt `clean buildAndroid :patches:checkAndroidApi :patches:test :patches:generatePatchesList --no-build-cache --rerun-tasks` liên tiếp tạo cùng hash này.
- Từ thời điểm artifact local khác hash được chứng nhận trong `engineering/validation.json`, `provenance_attribution_gate.py --strict` chặn đúng với `Untested binary`; `scripts/test_gate.py` có 78 ca và cả 78 dừng ở cùng mismatch hash. Không cập nhật hồ sơ runtime để chấp nhận artifact mới.
- `npm ci`: thành công, 194 gói được cài, 0 lỗ hổng theo npm.
- `npm test`: `PASS`, 8/8 kiểm thử.
- `python scripts/npm_security_gate.py --out build/npm-security.json`: `PASS`, critical/high/moderate/low đều 0.
- `python engineering/v2/verify_history.py`: mã thoát 0; 2.856 `UNVERIFIED`, 1.186 `GENERATED`, 493 `UPSTREAM_DERIVED`, 68 `VERBATIM_UPSTREAM`, 8 `THIRD_PARTY_DEPENDENCY`, 4 `LICENSE_CONFLICT`. Không nâng các hồ sơ `UNVERIFIED` thành kết luận nguồn gốc.
- GitHub Actions trên cùng HEAD `83f235…` báo `PASS: prepared MPP 0dc48d…`, `Ran 78 tests` và chạy lại build để xác minh cùng byte trên runner Linux. Không có Actions artifact để tải về khôi phục bản MPP đó.

## Kết quả runtime và phát hành

- Lệnh ADB trực tiếp từ Android SDK: chỉ thấy Xiaomi chính `22081212G` và `emulator-5554`. Điện thoại thử riêng chưa kết nối; Locket sau đăng nhập vẫn `REAL_DEVICE_TEST_REQUIRED`.
- Chưa có APK stock Zalo 26.12.02 nguyên vẹn, xác minh chữ ký. Lỗi thoát sau ký lại vẫn `BLOCKED / UNVERIFIED`.
- Phân tích lệch `0dc48d…` (Linux CI, artifact có runtime evidence) và `45a909…` (Windows, hai lần dựng sạch) chưa xác định khác biệt byte/công cụ gốc. Trạng thái: `BLOCKED`; cần giải thích/reconcile khác biệt môi trường trước khi tuyên bố tính tái lập đa nền tảng hoặc phát hành.
- Không merge PR, quảng bá `dev -> main`, phát hành, hay thay đổi signing key.

## Bước tiếp theo

1. Điều tra byte-level chênh lệch MPP giữa Windows và Linux mà không đổi hash/runtime evidence để làm xanh cổng.
2. Khi điện thoại thử riêng hiện trong ADB, thực hiện nghiệm thu Locket bằng tài khoản và ảnh thử riêng.
3. Tiếp tục Zalo khi có APK stock đúng phiên bản với chữ ký/hash đã xác minh.
4. Giữ PR #347 ở nháp đến khi lệch artifact được giải thích, review và các cổng runtime bắt buộc đạt.

## Theo dõi — đã khắc phục lệch artifact Windows/Linux

- Thời điểm xác minh: 2026-12-19 13:57 UTC; mã nguồn đang có thay đổi chưa đẩy sau HEAD `62d8ece7422d6f60121bb09cb312cbd5814e61a6`.
- Tải artifact MPP từ PR-run `50494142697`, ID `17312570761`, SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`.
- So từng entry giữa MPP Windows và MPP CI xác định hai khác biệt: tệp giấy phép bị checkout CRLF thay vì LF; timestamp của `classes.dex` bị tạo theo múi giờ `Asia/Bangkok` thay vì UTC. Nội dung DEX và các lớp `.class` vốn đã khớp.
- Sửa `patches/build.gradle.kts` để chuẩn hóa `LICENSE` và `NOTICE` nhúng thành LF; sửa `settings.gradle.kts` để đặt cả thuộc tính lẫn cache múi giờ mặc định của JVM về UTC trước khi chạy tác vụ. Chỉ đặt `user.timezone` trong `gradle.properties` không đủ vì cache múi giờ đã được JVM khởi tạo; dòng thử nghiệm đó đã được gỡ.
- Cập nhật SHA-256 của hai nguồn dẫn xuất trong `docs/provenance-registry.json`.
- Dựng sạch Windows không đặt `JAVA_TOOL_OPTIONS`, hai lượt độc lập (`clean buildAndroid ... --no-build-cache`, lượt hai có `--rerun-tasks`) đều sinh đúng SHA-256 đã kiểm chứng `0dc48d…`.
- Cổng provenance: `PASS`, 229 thành phần Gradle, 398 tệp đã ghim. `scripts/test_gate.py`: `PASS`, 78/78. `scripts/check_docs.py`: `PASS`, 45 Markdown và danh mục.
- CI sau khi đẩy sửa trên commit `5a2f3171a3c4ece5a95da57d412a83ef9bfaff05`: PR-run [50495899113](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50495899113) và push-run [50495892336](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50495892336) đều `SUCCESS` cho build/provenance/tests/reproducibility, historical records, release preparation và documentation links; CodeQL Java/Kotlin, Python và Actions đều `SUCCESS`. Expected-SHA promotion bị `SKIPPED` vì đây không phải PR `dev -> main`.
- PR artifact `17312419893` có digest `0dc48d…`; sau khi tải xuống, toàn bộ byte bằng artifact Windows. Artifact chỉ được giữ một ngày để phục vụ đối chiếu.
- PR #347 vẫn `OPEN / DRAFT / MERGEABLE`, chưa có review. Không merge hay phát hành.
- Blocker runtime vẫn giữ nguyên: điện thoại thử chưa kết nối; APK stock Zalo 26.12.02 có chữ ký hợp lệ chưa có; Zalo/Locket sau đăng nhập chưa nghiệm thu. Không merge hoặc phát hành.
