# Điều phối tái thiết v2

Mốc gốc 2026-12-19 UTC, [PR 347](https://github.com/k4z3x0r/kazexor-patches/pull/347) từ rebuild/v2 tại 87826ed54221b2aaeab5b7e88460748cc01d99fb sang dev. Trạng thái nháp, có thể hợp nhất về mặt Git. 12 kết quả thành công gồm CodeQL, hai kiểm tra SHA thăng cấp bỏ qua đúng phạm vi. Không suy ra nghiệm thu thiết bị. Đã đọc phân trang 56 issue mở, tách PR. Giữ nguyên cây dev có thay đổi cục bộ.

Mỗi dòng dùng nhánh codex/v2-<tên> tại thư mục task-<tên> cạnh integration. Chỉ 01 tích hợp vào rebuild/v2. Tối đa ba tác vụ phụ đồng thời, dùng lại vị trí khi hoàn tất. Trạng thái phản ánh bằng chứng, kể cả khi đang điều tra.

| ID | Phụ trách / tên | Phụ thuộc | Tiêu chí nghiệm thu | Trạng thái | Bằng chứng và trở ngại |
|---|---|---|---|---|---|
| 01 | Điều phối / coordinator | 02–08 | Đối chiếu nhánh, lập hồ sơ và kiểm tra bản tích hợp | BLOCKED | [Mốc trước](28-current-readiness-and-morphe-review.md), chưa nghiệm thu |
| 02 | Phòng thử / lab | 01 kiểm kê | Tái dựng đúng MPP, xác minh chữ ký và phạm vi thay đổi | PASS | [Dựng và xác minh hai bộ](29-android-lab.md) |
| 03 | Zalo / zalo | 02 | Gốc, đối chứng và bản vá ổn định, xác định lỗi đầu tiên, thử chia sẻ | BLOCKED | [Tự thoát](19-zalo-api35-clean-reproduction.md) |
| 04 | Locket / locket | 02 | Đăng nhập, điều hướng, camera, đồng bộ, widget, thông báo và độ ổn định | MANUAL_TEST_REQUIRED | [Quy trình](13-device-acceptance.md), cần tài khoản thử |
| 05 | Nguồn gốc / audit | 01 kiểm kê | Rà mọi đường dẫn và giấy phép, không còn nguồn chưa rõ trong gói | UNVERIFIED | [Sổ nguồn](../docs/provenance-registry.json) |
| 06 | Chất lượng / qa | 02–05 | Kiểm thử hồi quy, kiểm tra phụ thuộc, bảo mật, cổng phát hành | BLOCKED | [Bằng chứng chạy](runtime.json) |
| 07 | Lịch sử / history | 01 kiểm kê | Ghép mọi tag, commit, release và asset, phân loại thông báo | PASS | [378 thẻ, 373 bản phát hành](history-reconciliation.md), 248 mục cần rà MIT riêng |
| 08 | Danh mục / portfolio | 01 kiểm kê | Đối chiếu từng gói với lịch sử, đặc tả và chủ việc riêng | PASS | [58 đặc tả](portfolio/README.md), 56 gói bị cách ly |
| 09 | Hồ sơ Morphe / coordinator | 01–08 | Báo cáo, thư tiếng Anh chưa gửi, giới hạn, bằng chứng | BLOCKED | Chưa có ứng viên đủ điều kiện |

## Mốc nhánh

Các nhánh từ origin sau fetch, mã rút gọn duy nhất tại thời điểm kiểm tra.
- backup/pre-remediation-dev-6b518e94 6b518e94c73124ceca0a74099032854ef94925e4
- codex/npm-audit 77dcb4369ef1efdaf400228eb7b865b76ce1dece
- codex/npm-audit-stable cdbdd450175ea6a165365f788a9c24f4608b3b13
- codex/v2-audit 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-coordinator 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-history 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-lab 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-locket 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-portfolio 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-qa 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/v2-root-cutover 434682459a668109094c713038be010a921df640
- codex/v2-zalo 87826ed54221b2aaeab5b7e88460748cc01d99fb
- codex/zalo-logic 2920725d4705d719c2c2100e5f2dc6594ed049a4
- dev 277450635dbb46c49cd1d735403ccbc742b256aa
- main cdbdd450175ea6a165365f788a9c24f4608b3b13
- rebuild/v2 87826ed54221b2aaeab5b7e88460748cc01d99fb
- sync-dev 81d66de1f9ac6edef513a2a80de9bc5309440c25
- origin a476c2e29164f793bc5274e04d3301a434c716ee
- origin/backup/pre-v2-dev-d822105c d822105c78cc3ae77fc285e6b88d436bd380d0f0
- origin/backup/pre-v2-main-a476c2e2 a476c2e29164f793bc5274e04d3301a434c716ee
- origin/codex/v2-root-cutover ab9bf43df7c7fa03b738ebdfce6a431536dadaaf
- origin/dev 81ef0785e3deccbd193e1d60cc9b2107e59fbc9e
- origin/fix/version-sources-2apps a31bb5c052e2d65fc872ad4f13ab74748a4423c6
- origin/main a476c2e29164f793bc5274e04d3301a434c716ee
- origin/rebuild/v2 87826ed54221b2aaeab5b7e88460748cc01d99fb
