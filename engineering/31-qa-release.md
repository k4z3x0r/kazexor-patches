# QA 06 · Kiểm tra trước khi ký

Ngày 19/12/2026 UTC. Cây cục bộ được rà tại `756fabd4c18b9e037b85b506d60096f66324a77d`. Kết luận phát hành **BLOCKED** theo [nghiệm thu](runtime.json). Không chạy tác vụ phát hành, truy cập khóa, cài APK hay sửa GitHub.

## Phạm vi bằng chứng

- [PR 347](https://github.com/k4z3x0r/kazexor-patches/pull/347) ở thời điểm kiểm tra vẫn nháp, từ `87826ed54221b2aaeab5b7e88460748cc01d99fb` sang `81ef0785e3deccbd193e1d60cc9b2107e59fbc9e`. Có 12 kết quả thành công, hai kiểm tra dành riêng cho thăng cấp bỏ qua đúng phạm vi. [CI nhánh](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50500328444), [CI PR](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50500337066) và [CodeQL](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50500337024) chỉ chứng minh mốc từ xa đó. Đọc phân trang thấy 56 vấn đề mở, loại PR khỏi số đếm.
- **PASS** khi chạy Python trong `engineering/v2/` với chín tệp `verify_history.py`, `release_pointer.py`, `language_sources.py`, `release_inventory.py`, `asset_contents.py`, `packed_claims.py`, `claim_context.py`, `notice_review.py`, `compare_sources.py`. Kiểm tra chỉ mục cũ gồm 373 MPP và 4.471 lượt MPE. Không tải lại gói lịch sử.
- **PASS** cho `python scripts/dependency_evidence.py --cache "$HOME/.gradle/caches/modules-2/files-2.1"` với 229 thành phần và 398 tệp, gồm đối chiếu tệp, POM, điều kiện giấy phép và thông báo nhúng. **PASS** cho 48 tài liệu và danh mục qua `scripts/check_docs.py`, hai kiểm thử `scripts/test_npm_security_gate.py`. Các kiểm thử này không thay cho quét lỗ hổng trực tuyến hay kết quả Gradle của nhóm 02.

## Kiểm soát bổ sung

[Quy trình phát hành](../.github/workflows/release.yml) yêu cầu bốn công việc CI và ba công việc CodeQL đạt trước bước được cung cấp khóa ký. Kiểm tra chính xác kho, nhánh và SHA, nguồn kích hoạt, đường dẫn quy trình, lượt chạy mới nhất và từng công việc. Không dùng kết quả PR thay cho đầu nhánh phát hành. Nếu CodeQL bỏ qua thay đổi chỉ có tài liệu, chạy thủ công trên chính nhánh và SHA cần duyệt. Chờ tối đa 30 phút khi chưa có kết quả, từ chối nếu thiếu bằng chứng.

Đã phân tích YAML, trích đúng đoạn Python trước bước phát hành, kiểm tra quyền đọc Actions và chạy với phản hồi API giả lập trong bộ nhớ. **PASS** cho 15 tình huống gồm một bộ đạt và 14 bộ bị từ chối khi sai SHA, nhánh, kho, sự kiện, đường dẫn, lượt bị hủy, thiếu công việc, bị bỏ qua, thiếu trang, sai SHA công việc, trùng công việc, lượt mới hơn thất bại, chờ quá hạn hoặc nhánh đã đổi. Kiểm tra đọc riêng ba công việc [CodeQL cũ](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50452934274) trên SHA `32a2238afe7a7b22f590322a14a243acf37f4a95` thành công. Chưa chạy quy trình phát hành thật. Thành công của công việc phân tích không chứng minh mọi cảnh báo đã được xử lý.

## Rủi ro cần chốt ở mốc tiếp theo

Tại cây được rà, [bài thử chuẩn bị](v2/prepare_test.py) áp dụng một bản sửa lên phần bổ trợ lưu trữ. [Phần bổ trợ đang dùng](../scripts/release-bundle.mjs) có thể đổi phiên bản rồi dựng lại sau kiểm tra trước phát hành. Phải thử đúng mã đang chạy, ràng buộc phiên bản và đối chiếu nội dung gói cuối với ứng viên đã nghiệm thu trước khi công bố. Ngoài ra, tra cứu mã đang hoạt động chỉ thấy `@mradex77/google-play-scraper` trong hai tệp khai báo npm. Cần rà việc loại phụ thuộc không dùng khi cập nhật khóa phiên bản.
