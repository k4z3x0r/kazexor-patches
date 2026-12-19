# Báo cáo thử nghiệm 2.0.0-dev.1 · 19/12/2026 UTC

**BLOCKED** — ứng viên hiện ở `rebuild/v2`; PR #347 vẫn mở dạng nháp tới `dev`. Cây mã ứng viên đã chuyển sang v2 và loại mã vá legacy khỏi phạm vi hoạt động của ứng viên. Hai nhánh công khai `main` và `dev` vẫn chưa được thay thế; chưa có bản phát hành v2.0.0. Các phiên bản 1.x giữ lịch sử riêng trong hồ sơ đã gắn nhãn lưu trữ.

## Kết quả đối chiếu mới nhất

[Locket trên Xiaomi](../engineering/43-locket-auth.md) đăng nhập thành công trên bộ gốc. Dịch vụ từ chối xác thực trên bản ký thử. [Đối chứng Zalo giữ căn chỉnh](../engineering/41-zalo-preserved.md) vẫn tự thoát.

[Xem bảng công việc](../engineering/29-master.md) và [kiểm kê mã nguồn](../engineering/30-tree-audit.md). Đã tìm thấy và [xác minh đủ bảy phần APK gốc](../engineering/29-android-lab.md). Nhận định thiếu bộ Zalo ở mốc cũ đã được thay thế. Bốn lượt thử [Zalo trên Android 15](../engineering/32-zalo-four-arms.md) xác nhận bản chỉ ký lại đã tự thoát. [Locket trên hai máy ảo mới](../engineering/32-locket-acceptance.md) đạt kiểm tra widget trước đăng nhập. Chưa thể xác nhận 56 gói khác trong [danh mục lịch sử](../engineering/portfolio/README.md). Giữ chặn công bố.

## Ảnh chụp lịch sử trước đợt xác minh mới

Mục này ghi trạng thái ứng viên và GitHub đã xác minh tại commit `650977e9c1f389f91917040aee956a0497f472b5` (19/12/2026 UTC), trước đồng bộ tài liệu kiểm toán bên dưới. Các lần CI gần commit này ở bên dưới.

| Hạng mục | Trạng thái hiện tại | Bằng chứng |
|---|---|---|
| PR triển khai | OPEN · DRAFT · CLEAN; `rebuild/v2` → `dev`, chưa có review | [PR #347](https://github.com/k4z3x0r/kazexor-patches/pull/347), đầu PR `650977e9`, đầu `dev` `44bcdff` |
| CI và CodeQL | PASS trên commit `650977e9` | [CI Linux](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50488439315), [CI Windows](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50488445037) và [CodeQL](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50488444981) |
| Cổng provenance phát hành | FAIL đúng theo bằng chứng runtime | `python scripts/provenance_attribution_gate.py --strict` PASS; `--strict --release` từ chối vì Zalo API 34/35, khởi động/tính năng Zalo và nghiệm thu tính năng Locket |
| Zalo 26.12.02 | FAIL · BLOCKED | Bản ký lại không chỉnh sửa tự thoát trên API 34/35; rà tĩnh chưa gắn được `System.exit(0)` quan sát được với một callsite cụ thể. Không thêm hook suy đoán |
| Locket 2.6.0 | MANUAL_TEST_REQUIRED | Thay đổi kích thước widget hoạt động trên Pixel Launcher AVD; chưa nghiệm thu ảnh/đồng bộ sau đăng nhập trên điện thoại thử riêng |
| Thiết bị hiện có | REAL_DEVICE_TEST_REQUIRED | ADB chỉ thấy Xiaomi chính `22081212G` và emulator cũ `emulator-5554`; AVD Zalo sạch dùng để kiểm tra công cụ đã được tắt. Không dùng Xiaomi |
| Chẩn đoán callsite Zalo | BLOCKED · cần APK stock xác minh | Đã cài AOSP API 35 riêng, root được; Frida 17.32.1 chạy và liệt kê tiến trình. Chưa cài ứng dụng do không có bộ split stock đã xác minh. AVD đã tắt; xem [biên bản 24](../engineering/24-zalo-aosp-frida-readiness.md) |
| Thẻ và bản phát hành | Giữ nguyên; chưa có v2.0.0 | `main`=`a476c2e`, `dev`=`44bcdff`; stable mới nhất `v1.159.0`, prerelease được công bố sau đó `v1.159.0-dev.2` |
| Metadata tải bản phát hành | Giữ nguyên chủ ý | `patches-bundle.json` tiếp tục trỏ bản phát hành có thật gần nhất `v1.159.0-dev.2`; không tự tạo URL cho `2.0.0-dev.1` chưa công bố. Danh mục ứng viên vẫn ghi riêng ở `patches-list.json` |
| Đính chính lịch sử | PASS · đã áp dụng và đối chiếu trực tiếp | API hiện trả 373 bản phát hành/373 thẻ riêng biệt; 322/322 mô tả trong sổ di trú trùng SHA-256 sau sửa, không thiếu bản ghi hay lệch nội dung. Có 289 mô tả SIL. Không sửa thẻ hoặc tệp tải; xem [checkpoint 20](../engineering/20-historical-notice-migration-applied.md) |
| Issue Zalo #343 | OPEN | PR #342 và #344 đã gộp ba sửa chữa được maintainer nêu; hai nút mắt và tương phản icon vẫn cần reporter retest |
| Issue Locket #348 | OPEN · chưa tái hiện | Báo cáo Android 16/API 36 ghi 28/48 patch, `hookHits=29`, không có lỗi diagnostics; thiếu bước tái hiện và tên tính năng lỗi |

Không merge, promote `dev` lên `main`, hoặc phát hành v2.0.0 cho tới khi các cổng runtime, nghiệm thu thiết bị, review và quy trình phát hành đạt yêu cầu. Trạng thái này không phải phê duyệt của Morphe.

[Kiểm toán nguồn và phân loại](PROVENANCE_AUDIT.md) · [Tài sản của 373 bản phát hành](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/06-release-assets.md)

## Phạm vi và kết quả

| Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|
| Bảo toàn nhánh | PASS | [Đầu nhánh và bản sao](../engineering/00-preservation.md) |
| Kiểm kê 1.x | PASS | [378 thẻ, 373 bản phát hành, 1.583 commit và hai cây tệp](https://github.com/k4z3x0r/kazexor-patches/tree/494297693543b18b0da69eca481e8f20ffd79575/engineering/v2/history) |
| Rà soát nguồn từng thành phần | BLOCKED | [Chỉ mục mới](https://github.com/k4z3x0r/kazexor-patches/blob/9a510f851d0d3d73534c6245de0011a418c8458d/engineering/v2/08-import-review.md) ghi nhận 145 lượt dẫn xuất sơ bộ. Rà soát thêm tên lớp và dòng chung ở ba mốc giúp thu hẹp còn 113 lượt. Sau đối chiếu dữ liệu ngôn ngữ, mẫu Morphe và các bảng dịch đóng gói còn 2.856 lượt chưa xác minh và 4 lượt có xung đột giấy phép trong 4.615 lượt tệp 1.x |
| Dựng và kiểm thử cục bộ | PASS | Java 21, Gradle 9.9.3, 5 kiểm thử Kotlin, 78 kiểm thử cổng, AnimalSniffer API 26, D8, tạo danh mục chính thức |
| Thư viện khi dựng | PASS | [Đối chiếu 398 tệp](DEPENDENCIES.md), 164 khai báo giấy phép và 89 thông báo nhúng. Phạm vi [rà soát giấy phép](LICENSE_COMPLIANCE.md) còn giới hạn |
| Đính chính lịch sử | PASS | [373 mô tả được đọc lại](https://github.com/k4z3x0r/kazexor-patches/blob/a5a18702b4a9c50e940920adf2b83d639e3b1241/engineering/v2/02-reconciliation.md), giữ nguyên thẻ và tài sản |
| Dựng trên Linux và Windows | PASS | [CI trên commit ứng viên](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50496269879) và hai lượt dựng sạch Windows tạo cùng MPP SHA-256 `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`. Cấu hình Gradle chuẩn hóa múi giờ và line ending của giấy phép nhúng; artifact tải từ CI bằng từng byte với artifact Windows |
| Bước chuẩn bị | PASS | [Chạy hàm prepare trên kho tạm](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50438377644/job/155628419131), ký thử bằng khóa tạm, không công bố |
| Nghiệm thu | FAIL | [CI commit 08fc710a](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50452746195) dựng ứng viên/so sánh, lịch sử, liên kết và chuẩn bị đều PASS; nghiệm thu chặn vì `zalo.api34=FAIL`, `zalo.api35_control=FAIL`, `zalo.launch=FAIL`, `zalo.feature=BLOCKED`, `locket.feature=MANUAL_TEST_REQUIRED`. Bằng chứng paired trên API 35 xác nhận stock PASS và bản ký lại FAIL trên cùng AVD |
| Dựng lại không dùng bộ nhớ đệm | PASS | Hai lần dựng trên cùng máy có cùng SHA-256 như [biên bản](../engineering/validation.json) |
| Morphe Desktop 2.7.0 | PASS | Kiểm tra cả nhật ký và mã thoát. Đọc lại XML nhị phân. 7 DEX Zalo và 3 DEX Locket không đổi |
| DEX trong MPP | PASS | [Android dexdump](../scripts/verify_dex.py) kiểm tra tổng kiểm, 14 lớp, hai đường gọi sửa XML và từ chối bản thử bị đổi một byte |
| Phạm vi sửa tài nguyên | PASS | [Hai APK đối chứng bỏ chọn bản vá](../engineering/05-apk-comparison.md) cho thấy cả hai chỉ đổi XML khi dùng thư mục phân biệt hoa thường. [Đã sửa lỗi 42 tên](../engineering/09-zalo-case.md) và thử lại sau ký |
| Cài đặt máy ảo | PASS | Ký thử riêng, xác minh chữ ký và căn chỉnh. [Môi trường và số đo](../engineering/runtime.json) |
| Locket trên Pixel Launcher | PASS | [Thử đối chứng](../engineering/02-widget-launcher.md) xác nhận kéo 2 × 2 xuống 1 × 1, nhấn mở Locket, giữ kích thước khi quay về và khôi phục 2 × 2. Bản gốc giữ nguyên 2 × 2 |
| Locket sau đăng nhập | MANUAL_TEST_REQUIRED | Chưa thử đồng bộ và cắt xén ảnh của tài khoản thử. Cần xác minh riêng trên máy thật |
| Locket trước đăng nhập | PASS | [Theo dõi 30 phút](../engineering/11-locket-observation.md) trên máy ảo riêng. 61 mẫu, 15 lần mở lại, cùng tiến trình và không có bản ghi thoát mới |
| Zalo | FAIL | Bản gốc mở được. [Bản vá sau sửa bảng](../engineering/zalo-case.json) tự thoát hai lần. [Đối chứng ba bộ APK tách](../engineering/06-zalo-split.md) tái hiện lỗi cả khi chỉ ký lại và khi chỉ sửa XML, giữ nguyên bảng tài nguyên. Đọc được một nút shortcuts và không có share-target trên máy ảo. Chưa kết luận nguyên nhân nội bộ |
| Thiết bị thật | REAL_DEVICE_TEST_REQUIRED | Máy 22081212G, API 35, ARM64, có cả hai gói chính. Không cài đè hoặc dùng tài khoản thật |
| Zalo trên Android 14/15 | FAIL | [API 34](../engineering/12-zalo-android14.md): bản gốc ổn định, nhóm ký lại và nhóm đã vá có bản ghi tự thoát. [API 35](../engineering/15-zalo-api35-control-retest.md): cặp stock/control trên cùng AVD cho kết quả 3/3 PASS/FAIL tương ứng; gói ký lại ghi `EXIT_SELF`. Chưa xác định lý do nội bộ; phát hành vẫn bị chặn |
| Kiểm tra pin và lưu lượng | REAL_DEVICE_TEST_REQUIRED | [Mẫu đo Locket](../engineering/04-locket-samples.md) chỉ ghi bộ đếm khi chưa đăng nhập trên máy ảo. Cần đánh giá tác động thực tế |
| ANR dài hạn, hồi quy sau đăng nhập | NOT_RUN | Cần thử dài hơn trên máy riêng |
| Cài đặt trong ứng dụng, bản địa hóa giao diện, mở rộng chạy nền | NOT_APPLICABLE | Bản thử chỉ sửa XML, không cài mã chạy, công tắc, lớp phủ hoặc mã bản địa |
| Phát hành | BLOCKED | Cần nghiệm thu, duyệt nguồn, CI và phê duyệt chủ kho |

## Quyết định kỹ thuật

Mỗi ứng dụng có một khai báo Kotlin, một cấu trúc XML cần khớp và một thay đổi có giới hạn. [Yêu cầu trước triển khai](../engineering/01-requirements.md) gắn với [kiểm thử](../patches/src/test/kotlin/io/kazexor/ResourceTest.kt) và [đối chiếu APK](../scripts/validate_stock.py). Các bản vá 1.x, dấu nhận diện cũ, Aurora, Creative FX và camera đều nằm ngoài gói thử. Không khẳng định tương đương tính năng 1.x.

Hai lỗi từng phát hiện khi dựng gồm thiếu minSdk dù CLI trả 0 và dấu thời gian thay đổi trong chỉ mục lớp. Đã khai báo API 29/32, kiểm tra dòng lỗi, chuẩn hóa chỉ mục trước D8 và trước bước ký. Kiểm tra riêng trên ba máy ảo dữ liệu trống cho gói đã vá, bản gốc và bản gốc chỉ ký lại. Các lần thử khởi động dùng APK có cùng SHA-256 trước khi ký với đầu ra cuối. Khóa thử chỉ có trên máy, giới hạn quyền truy cập. Không truy cập khóa thật.

## Tích hợp và phục hồi

[Kiểm tra quy trình phát hành](../engineering/03-release-review.md) ghi kết quả của từng công việc CI, phạm vi các bước kiểm tra 1.x và quy trình khôi phục. Đã chuẩn bị mẫu báo lỗi cùng biểu ngữ cho cây thử, chưa chuyển mẫu sang nhánh mặc định. [Kiểm tra danh mục](../engineering/08-catalog.md) so bản dựng với README và PATCHES, giữ nguyên cảnh báo nghiệm thu.

[CI dev tại thời điểm chụp](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50411724279) thất bại do tài liệu danh mục cũ và thiếu báo cáo npm sau khi tác vụ dừng. Không dùng kết quả dựng của dev làm bằng chứng cho v2. [Theo dõi CI thử nghiệm](https://github.com/k4z3x0r/kazexor-patches/actions/workflows/v2-verification.yml). Kiểm tra phát hành cục bộ bằng `python scripts/provenance_attribution_gate.py --strict --release` phải từ chối khi chưa nghiệm thu. Không tự sinh URL tải hoặc patches-bundle.json cho phiên bản chưa xuất bản.

[Kiểm tra đích HTTPS và phụ thuộc](../engineering/10-ci-links.md) chạy riêng với kiểm tra tài liệu ngoại tuyến. Chưa chuyển cây gốc, chưa mở yêu cầu hợp nhất triển khai, chưa sửa cơ chế ký hay bảo vệ nhánh. Khi đủ điều kiện, cần soát diff thay thế, quy trình phát hành, xác minh dev và quan sát trước khi duyệt main. Có thể đảo từng commit qua yêu cầu hợp nhất mới. Không di chuyển thẻ hoặc ép đẩy nhánh. Xem [lộ trình](../ROADMAP.md).
