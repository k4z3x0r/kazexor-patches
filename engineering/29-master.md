# Điều phối tái thiết v2

Mốc gốc 2026-12-19 UTC, [PR 347](https://github.com/k4z3x0r/kazexor-patches/pull/347) từ rebuild/v2 tại 87826ed54221b2aaeab5b7e88460748cc01d99fb sang dev. Trạng thái nháp, có thể hợp nhất về mặt Git. 12 kết quả thành công gồm CodeQL, hai kiểm tra SHA thăng cấp bỏ qua đúng phạm vi. Không suy ra nghiệm thu thiết bị. Đã đọc phân trang 56 issue mở, tách PR. Giữ nguyên cây dev có thay đổi cục bộ.

Mỗi dòng dùng nhánh codex/v2-<tên> tại thư mục task-<tên> cạnh integration. Chỉ 01 tích hợp vào rebuild/v2. Tối đa ba tác vụ phụ đồng thời, dùng lại vị trí khi hoàn tất. Trạng thái phản ánh bằng chứng, kể cả khi đang điều tra.

| ID | Phụ trách / tên | Phụ thuộc | Tiêu chí nghiệm thu | Trạng thái | Bằng chứng và trở ngại |
|---|---|---|---|---|---|
| 01 | Điều phối / coordinator | 02–08 | Đối chiếu nhánh, lập hồ sơ và kiểm tra bản tích hợp | BLOCKED | [Mốc trước](28-current-readiness-and-morphe-review.md), chưa nghiệm thu |
| 02 | Phòng thử / lab | 01 kiểm kê | Tái dựng đúng MPP, xác minh chữ ký và phạm vi thay đổi | PASS | [Dựng và xác minh hai bộ](29-android-lab.md) |
| 03 | Zalo / zalo | 02 | Gốc, đối chứng và bản vá ổn định, xác định lỗi đầu tiên, thử chia sẻ | BLOCKED | [Đối chiếu bốn bộ](32-zalo-four-arms.md) |
| 04 | Locket / locket | 02 | Đăng nhập, điều hướng, camera, đồng bộ, widget, thông báo và độ ổn định | MANUAL_TEST_REQUIRED | [Kết quả máy ảo](32-locket-acceptance.md), cần tài khoản thử và máy riêng |
| 05 | Nguồn gốc / audit | 01 kiểm kê | Rà mọi đường dẫn và giấy phép, không còn nguồn chưa rõ trong gói | BLOCKED | [Rà nguồn](../docs/PROVENANCE_AUDIT.md), 46 mục đã phân loại, còn duyệt phân phối và lịch sử |
| 06 | Chất lượng / qa | 02–05 | Kiểm thử hồi quy, kiểm tra phụ thuộc, bảo mật, cổng phát hành | BLOCKED | [Kiểm tra trước ký](31-qa-release.md), còn lỗi khi chạy |
| 07 | Lịch sử / history | 01 kiểm kê | Ghép mọi tag, commit, release và asset, phân loại thông báo | PASS | [378 thẻ, 373 bản phát hành](history-reconciliation.md), 248 mục cần rà MIT riêng |
| 08 | Danh mục / portfolio | 01 kiểm kê | Đối chiếu từng gói với lịch sử, đặc tả và chủ việc riêng | PASS | [58 đặc tả](portfolio/README.md), 56 gói bị cách ly |
| 09 | Hồ sơ Morphe / coordinator | 01–08 | Báo cáo, thư tiếng Anh chưa gửi, giới hạn, bằng chứng | BLOCKED | [Hồ sơ chủ dự án](33-morphe-review.md), thư nháp lưu riêng, chưa gửi |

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

## Bàn giao sau tích hợp

Mốc a2c8d5a7 có 650 tệp Git. So với kiểm kê 2a97ce6a, có 29 đường dẫn mới hoặc thay đổi. Đối chiếu bằng git diff --name-status 2a97ce6a a2c8d5a7. Tệp mới gồm báo cáo và phép đo, trình xác minh MPP và kiểm thử PID. Hai tệp thử phát hành trong engineering/v2 nay dùng phần bổ trợ của chính cây ứng viên sau khi kiểm tra phạm vi bản sửa lịch sử. Sổ nguồn ghi riêng công cụ đang chạy. Không có thay đổi mã bản vá hoặc danh mục trong đợt này. Đến dd4dd31a chỉ cập nhật tài liệu bàn giao và hồ sơ xét duyệt.

Đã kiểm tra bản dựng, chữ ký thử, phụ thuộc và các hồi quy tại máy. Cổng phát hành vẫn BLOCKED. Cần truy nguyên thoát của Zalo theo cách được hỗ trợ, hoàn tất các phép thử trong [quy trình thiết bị](13-device-acceptance.md) trên máy riêng, duyệt hồ sơ nguồn và xem lại các thông báo lịch sử. Không phân phối thành phần chưa duyệt. Đối chiếu CI theo đúng SHA sau khi đẩy PR. Dùng danh mục APP-01 đến APP-58 trong [hồ sơ từng gói](portfolio/inventory.json) để tiếp tục mà không nhập lại mã cũ.

## Đợt đối chiếu bổ sung sau dd4dd31a

- 05A–05C dùng các nhánh codex/v2-review-product, codex/v2-review-lab và codex/v2-review-tools tại các thư mục task-review tương ứng. Đã ghép 22 mã băm vào biên bản mới. Tệp phát hành còn lại được ghi nhận chuyển thể từ mẫu. Không thay quyết định về khả năng phân phối.
- 03 [đảo thứ tự thử](34-zalo-reverse.md) vẫn tái hiện tự thoát khi chỉ ký lại. 07 [quét lịch sử MIT](35-mit-review.md) kiểm tra mọi đối tượng Git tại 378 thẻ. Không tự sửa mô tả công khai.
- 08 đã mở nhánh và thư mục riêng đúng tên trong sổ cho APP-14, APP-40, APP-43. [Kết quả](portfolio/README.md) giữ cả ba ngoài phân phối, chờ chứng cứ hành vi và giải pháp có phạm vi riêng.

## Mẫu khởi động Android 15

Đã đối chiếu 11 phần của ba bộ gốc, mã gói, phiên bản và dấu vân tay với hồ sơ đầu vào. [Duolingo](portfolio/APP-14-stock-api35.json), [Reddit](portfolio/APP-40-stock-api35.json) và [Spotify](portfolio/APP-43-stock-api35.json) đều giữ tiền cảnh ở bốn mốc đến giây 65 khi mở bằng thành phần đã xác định. Reddit có lần gọi theo tên gói trả mã 1 trước đó. Không chuyển kết quả mở ứng dụng thành nghiệm thu tính năng. [Locket](32-locket-acceptance.md) đã mở lại với camera mô phỏng. Còn chờ chủ tài khoản tự đăng nhập và thử tương tác.

## Thử nghiệm sau 8197792f

[Thử cài song song Locket Lab](36-locket-lab.md) xác nhận khởi động trên máy ảo và điện thoại đã root. Không gỡ hoặc thay thế ứng dụng chính. Biến thể này có mã gói riêng nên không thay thế kết quả nghiệm thu v2. Nhóm 08 đã thực hiện thêm nhiệm vụ APP-06, APP-12 và APP-48 trên ba nhánh và thư mục riêng trong sổ. Xem [giới hạn của từng đề xuất](portfolio/README.md). Cả ba vẫn bị cách ly.

## Đường vào đăng nhập và phạm vi ứng dụng sau 04069570

- 04 và 06 đã xác minh [chín lượt mở biểu mẫu](37-locket-login.md). Giữ mã gói gốc. Tên gói khác tái hiện lỗi trước khi nhập thông tin, kể cả khi còn nguyên bộ lọc đăng nhập. [Hai widget cạnh nhau](38-locket-lab-widget.md) chỉ đạt trong phạm vi thao tác trước đăng nhập. Chưa nghiệm thu tài khoản hoặc máy thường.
- 08 đã mở riêng ba nhánh và thư mục theo sổ cho [Threads](portfolio/APP-28.md), [SoundCloud](portfolio/APP-42.md) và [Tinder](portfolio/APP-44.md). Không có đủ căn cứ để triển khai. SoundCloud đã có đệm ngang và vạch phân cách. Không thêm khoảng đệm khi chưa có phép đo.
- Đã đối chiếu lại 56 vấn đề mở qua phân trang trước khi sửa. [PR 347](https://github.com/k4z3x0r/kazexor-patches/pull/347) vẫn ở trạng thái nháp sang dev. Không hợp nhất hoặc phát hành.

## Đối chiếu đầu vào sau cdbfb406

- 08 đã mở nhánh và thư mục riêng cho APP-15, APP-16, APP-17, APP-18, APP-19, APP-27 và APP-34. Cùng chín hồ sơ trước và hai ứng viên, đã có kết quả riêng cho toàn bộ 18 ứng dụng có APK. Còn 40 gói chưa có tệp đầu vào. Xem [kết quả và phạm vi](39-portfolio-inputs.md).
- 06 thêm kiểm tra chứng thư theo phiên bản Android, tên phần APK, bộ nguồn công khai, phạm vi và tình huống bị lỗi trong ba lượt mở ứng dụng. Kiểm tra tại máy 18 bộ gồm 62 APK đạt. Có 5 bộ khớp đầy đủ hồ sơ nhà phát hành, 13 bộ chưa đủ căn cứ. Kiểm tra tệp không thay thế nghiệm thu tính năng.
- Lần chạy đầu gặp 13 lỗi vì cập nhật tệp kiểm thử giữa lần chạy. Đã đối chiếu mã băm sau khi sửa và chạy lại đủ 101 kiểm thử tại 0e0a86f0, tất cả đạt. Chưa phát hành. Các giới hạn về đăng nhập, Zalo và máy riêng chưa thay đổi.

## Đánh giá 58 gói và đo lại thời gian

- 08 đã hoàn tất 40 hồ sơ còn thiếu theo nhánh và thư mục riêng. [Bảng tác vụ](portfolio/README.md) liên kết 56 đánh giá ngoài danh mục và hai ứng viên hiện có. Không mở thêm hỗ trợ từ thông tin cửa hàng. Còn thiếu đầu vào của 40 gói, 13 bộ khác chưa đủ căn cứ nhà phát hành.
- 03 và 06 đã tái hiện lỗi lấy mẫu cộng dồn, gán nhầm lỗi giữa tiến trình và gộp dòng log lặp. Đã sửa tại 64209bb0. [Đối chứng mới](40-timed-observations.md) giữ riêng hồ sơ ban đầu. Thấy ứng dụng ở tiền cảnh chưa đủ để kết luận ổn định.
- 04 kiểm tra lại mã băm trên máy ảo riêng. Vẫn thiếu nghiệm thu đăng nhập, camera, thông báo, đồng bộ, máy không root và các phép đo thiết bị. Không thay ứng dụng cá nhân. Bản Lab đổi tên vẫn bị loại.

## Bổ sung sau ad583166

03 và 06 đã [đo đối chứng giữ căn chỉnh](41-zalo-preserved.md) ở Android 14. Không mục nào trong 10.972 mục chung đổi vị trí, nhưng có 16 bản ghi tự thoát. 06 bổ sung đối chiếu tất cả phần APK gốc và [quan sát từng bước trên máy thật](13-device-acceptance.md). Không tạo biên bản nghiệm thu khi chưa thử.

## Kiểm tra trên Xiaomi sau 1bffc022

[Biểu mẫu Locket trên điện thoại và đối chứng Zalo API 35](42-phone-entry.md). Đã thay bản cài Locket theo yêu cầu mới. Bản giữ tên gói gốc mở được biểu mẫu. Chưa xác nhận tài khoản hoặc tương thích máy chưa root. Zalo ký thử vẫn tự thoát dù giữ nguyên vị trí dữ liệu.

## Locket sau b821a9ce

[Đăng nhập thất bại sau bước nhập mật khẩu](43-locket-auth.md) trên bản ký thử. Đã chuyển về bộ chính thức cùng phiên bản trên điện thoại và xác nhận đăng nhập thành công ở bộ này. Giữ chặn phát hành, không lấy kết quả vào biểu mẫu thay cho xác thực.

## Đối chiếu kết quả sau e7c4190a

06 đã tái hiện trên bản sao tạm tại e7c4190a việc sửa kết quả xác thực và nghiệm thu của Locket thành PASS rồi sinh lại danh mục. Kiểm tra thông thường từng chấp nhận cặp tài liệu này dù [biên bản điện thoại](43-locket-auth.md) vẫn ghi thất bại. Không có bản phát hành trong phép thử. Từ 530a3a90, cổng đối chiếu riêng băm APK, môi trường thử và kết quả từng bước. Cổng cũng so [đối chứng Android 15](zalo-api35-preserved.json) với đúng ba phần ký thử ở Android 14. Năm ca thử trọng điểm đạt, gồm kiểm tra thay đổi bảng tài nguyên độc lập.

## Mốc sau 4b0085f5

[Thử Locket trên Xiaomi](44-locket-widget-xiaomi.md) xác nhận đăng ký bộ nhận và mở ứng dụng trong năm giây. Chưa đo thao tác co giãn trên máy này. [Lượt đăng nhập riêng](43-locket-auth.md) thất bại trên bản vá. Firebase Installations trả HTTP 403 và App Check cũng bị từ chối. Sau khi cài lại bộ chính thức, phiên đăng nhập không được khôi phục. Chưa xác định nguyên nhân mất phiên.

Đã đối chiếu thêm thông báo AndroidX Car App tại 378 thẻ và 373 asset phát hành. [Sổ đối chiếu](v2/history/car-notices.tsv) được kiểm tra bằng `car_notices.py --verify-committed` trong job lịch sử của CI. Commit tích hợp `4b0085f5` đã đẩy lên `rebuild/v2`, CI run `50518782676` đạt toàn bộ job bắt buộc. Cổng phát hành vẫn giữ `BLOCKED` do Locket authentication và Zalo runtime chưa đạt.

## Đồng bộ dev tại e6ee46b9

[Phần bổ sung](45-dev-followup.md) đưa tổng kiểm kê lên 379 thẻ và 374 bản phát hành, gồm [đợt quét MIT ban đầu](44-binary-mit.md) và một gói 1.x mới. Không nhập lại mã sản phẩm cũ. Chưa sửa mô tả công khai. Chưa nghiệm thu hai bản vá v2.

## Đếm sự cố Locket sau 62045c17

04 và 06 đã tái hiện [lỗi bỏ sót năm bản ghi khi khôi phục bộ chính thức](46-locket-exits.md). Đã sửa công cụ đo ở 297c264d. Không nâng trạng thái các lượt cũ. Xác thực trên bản vá vẫn FAIL và nghiệm thu thiết bị vẫn BLOCKED.

## Đối chiếu chứng thư sau f1166f35

[Kiểm tra lại 62 tệp](47-publisher-links.md) cho kết quả 14/18 bộ khớp đầy đủ danh tính ký. Còn thiếu căn cứ cho WARP, Maps, Photos và Netflix. 56 gói vẫn ngoài danh mục v2. 57 vấn đề đang mở khi rà lại, đã phân loại thêm #353.

## Bằng chứng đổi khóa ký

[Kiểm tra 25 phần APK](48-signing-lineage.md) xác nhận chuỗi chứng thư cho bảy ứng dụng. Maps, Photos và Netflix có chuỗi nối tới khóa cũ đã công bố. Không thay số bộ khớp trực tiếp hoặc mở thêm bản vá.

## Facebook Lite trước đăng nhập

[APP-16](portfolio/APP-16.md) đã đo 24 lần mở nguội ngoại tuyến và sáu lần có mạng trên Android 15. Dừng đề xuất sửa bố cục trên 543.0.0.6.108 vì nút không bị che. Hộp thoại chỉ hiển thị tiếng Anh trong phép thử. Vẫn cần nghiệm thu riêng cho #240 trên phiên bản được báo cáo.

## Đối chứng số liệu trước phát hành

Từ f24010c8, [nghiệm thu thiết bị](13-device-acceptance.md) yêu cầu các cặp số đo trên bản gốc và bản vá của cả hai ứng dụng. Kiểm thử dùng dữ liệu tổng hợp tách biệt. Chưa có cặp số đo đủ điều kiện trên máy thật không root. Giữ **BLOCKED** cho phát hành.

## So sánh trước và sau gộp APK

[Đối chiếu bảy phần gốc](49-merge-comparison.md) xác nhận cả hai bảng chỉ mất cấu hình danh sách phần APK. Không phát hiện thay đổi giá trị kiểu sau đối chiếu mã. Chưa giải quyết lỗi xác thực Locket hoặc khởi động Zalo.

## So sánh ba bản Locket

[Đối chứng bổ sung](50-widget-control.md) trên bản gộp không bật bản vá giữ kích thước 452 × 588 px như bản gốc. Chỉ bản vá thu còn 205 × 273 px. Kết quả giới hạn ở Pixel Launcher trước đăng nhập.

## Zalo trên API 35 khi không có mạng mặc định

[Đo bốn bộ cài](51-zalo-offline.md) ghi nhận bản gốc ở tiền cảnh cả ba mốc. Cả ba bộ ký thử có EXIT_SELF 0 kể cả khi không gộp và không vá. Giữ **BLOCKED** cho khởi động và chia sẻ.

## Phạm vi lớp giao diện trong các gói lịch sử

[Quét khai báo DEX](52-glass-classes.md) xác nhận 374/374 gói có lớp LiquidGlassView trong phần mở rộng Zalo. Nhóm cần rà MIT gồm 248 bản, 94 băm MPE. Giữ nguyên phạm vi chờ duyệt. Chưa đăng các đính chính.

## Phạm vi 29 dòng trùng

[So cú pháp chín đối tượng Git](53-glass-bodies.md) phân loại 23 dòng khai báo trong tập 29 dòng và xác nhận một thân onLayout trùng tại 248 bản MIT_REVIEW. Đã bổ sung câu giải thích để duyệt, chưa đăng. Phạm vi rà giấy phép không đổi.
