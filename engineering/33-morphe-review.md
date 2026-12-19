# Hồ sơ xét duyệt KazeXor Patches v2

**BLOCKED · 19/12/2026 UTC.** Tài liệu để chủ dự án rà soát. Chưa gửi cho Morphe. Chưa có xác nhận đưa dự án trở lại danh sách. Chưa có gói v2 đủ điều kiện phân phối.

## Phạm vi thay đổi

[PR nháp 347](https://github.com/k4z3x0r/kazexor-patches/pull/347) nhắm vào dev. Mốc đầu 87826ed5, [mã tích hợp đã kiểm tra](https://github.com/k4z3x0r/kazexor-patches/commit/a2c8d5a76f4c3df23f4aa862cf2dd3cffedb62d1). Cây ứng viên dùng mô-đun patches. Hai biến đổi XML tĩnh đều thử nghiệm, không chọn mặc định. Không đóng gói mã mở rộng, móc DEX hoặc dữ liệu ngôn ngữ 1.x. Các đối tượng Git cũ, thẻ, mô tả và tài sản lịch sử vẫn được giữ lại.

| Vấn đề | Biện pháp và bằng chứng | Việc chưa xong |
|---|---|---|
| Nguồn lịch sử, ghi nhận thiếu, điều kiện bổ sung | [Rà nguồn](../docs/PROVENANCE_AUDIT.md), [nguồn trung gian](../docs/UPSTREAM.md), [thông báo](../NOTICE), [giấy phép](../LICENSE), [bên thứ ba](../THIRD_PARTY_NOTICES.md). Giữ giới hạn tên dự án của Morphe. Không thêm điều kiện riêng cho KazeXor. | Chưa xác minh toàn bộ quyền của lịch sử. 4 mục xung đột dữ liệu SIL ở hồ sơ cũ không được đưa vào gói thử. |
| Phạm vi sản phẩm 1.x không rõ | [58 mã gói và đặc tả](portfolio/README.md), [phân công riêng](portfolio/inventory.json), [đầu vào](portfolio/local-inputs.json). Cổng 756fabd4 đối chiếu từng gói với thẻ lịch sử. | 56 gói ngoài danh mục, chưa tái triển khai. Cần kiểm chứng nhu cầu, nguồn, kiểm thử và lợi ích độc lập theo từng gói. |
| Nguồn công cụ, cấu hình và tài sản | [Kiểm kê từng tệp](30-tree-audit.md), [sổ nguồn](../docs/provenance-registry.json). Mốc 70191dab bổ sung tám tệp mẫu còn thiếu. Mốc 487e635e ngừng xử lý issue bằng dịch vụ ngoài trên nhánh ứng viên. | Ở mốc đầu còn 23/46 mục chưa xác minh. Đợt bổ sung đã rà từng mục, ghi nhận 22 nguồn dự án và 1 chuyển thể cấu hình. Chưa có duyệt pháp lý. Hai PNG cũ ngoài MPP chưa đủ hồ sơ nguồn. Không dùng kết quả băm thay đánh giá tác giả. |
| Công bố sai gói sau khi kiểm tra | [Kiểm tra quy trình](31-qa-release.md), mốc a01fa000 và d3c0e08f. So đúng SHA, phiên bản, danh mục, từng mục ZIP và danh tính công khai. [Trạng thái và hoàn tác](RELEASE_STATE.json) đã đối chiếu stable v1.159.0 và dev v1.159.0-dev.2. | Chưa ký sản xuất. Cần xác nhận khóa công khai được phê duyệt trước phát hành. Không thay khóa. |
| Thông báo lịch sử | [Bảng 378 thẻ](history-reconciliation.tsv), [phân loại và dự thảo](history-reconciliation.md). 373 bản phát hành khớp ID và băm tài sản GitHub. 322 mô tả khớp lần sửa thứ hai và 51 khớp lần đầu. Năm thẻ không có release. | 248 bản cần rà thêm [thông báo MIT](35-mit-review.md). Không tải lại toàn bộ gói trong lần này. Chủ dự án duyệt trước khi sửa thông báo. |

## Mã và bằng chứng

- [Yêu cầu](01-requirements.md) và [kiểm thử Kotlin](../patches/src/test/kotlin/io/kazexor/ResourceTest.kt) mô tả hai thay đổi giới hạn. Không xác nhận độc lập về quyền tác giả. [Đối chiếu phòng thử](29-android-lab.md) xác nhận SHA-256 MPP `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`, 7 phần APK, hai lượt Morphe validate theo ứng dụng và 10 DEX không đổi.
- [Zalo 26.12.02](32-zalo-four-arms.md) **FAIL**. Mốc 2cbf1b70 sửa lỗi liên kết PID. Mốc dd8c28a4 ghi 3/3 mẫu gốc chạy, 0/3 ở từng bộ ký lại, gộp đối chứng và gộp đã vá. Đã thấy System.exit mã 0. Chưa xác định nguyên nhân nội bộ và chưa thử hành vi chia sẻ. Không can thiệp cơ chế bảo vệ.
- [Locket 2.6.0](32-locket-acceptance.md) **MANUAL_TEST_REQUIRED**. Mốc a4f7bf63 xác nhận cài đặt, mở ứng dụng và co giãn widget trước đăng nhập trên Pixel Launcher API 35. Chưa xác nhận tài khoản, điều hướng sau đăng nhập, camera, ảnh, thông báo hoặc độ ổn định trên máy thật.
- Điện thoại 22081212G, API 35 ARM64 đã kết nối, chủ máy báo có root. Hai gói trùng ứng dụng đang có. Chỉ kiểm tra thuộc tính hệ thống và sự hiện diện của hai gói. Không cài đè, gỡ, đọc dữ liệu ứng dụng hay đăng nhập. [Quy trình máy riêng](13-device-acceptance.md) còn bắt buộc.
- [Phụ thuộc Gradle](../docs/dependency-evidence.json) đối chiếu 229 thành phần, 398 tệp. Đã loại bộ đọc Google Play không dùng. npm ci cài 192 gói, kiểm toán không báo lỗ hổng. Đạt 5 kiểm thử Kotlin, kiểm tra API, 14 lớp DEX, 87 kiểm thử Python của cổng, 2 kiểm thử bảo mật npm và 8 kiểm thử Node. Thử phát hành dùng Git cục bộ và khóa tạm, không gọi công bố. Cổng phát hành vẫn từ chối theo lỗi Android.
- [CI và CodeQL trước thay đổi](31-qa-release.md) chỉ áp dụng cho 87826ed5. Xem [kiểm tra của PR hiện hành](https://github.com/k4z3x0r/kazexor-patches/pull/347/checks) theo đúng SHA. Không lấy kết quả của commit trước làm bằng chứng cho commit sau.

## Cập nhật sau đợt kiểm tra ngày 19/12/2026

Mốc dd4dd31a đạt [CI nhánh](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50504764258), [CI yêu cầu tích hợp](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50504770423) và [CodeQL](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50504770304). Tệp thử 49.033 byte khớp mã băm MPP ở trên. Tra cứu riêng từng mốc sau đó.

Tại 99949ea8, 91 kiểm thử Python đạt, gồm kiểm tra lần lượt hai tình huống của [biên bản Widget](reviews/widget-test.json). Nếu chỉ đổi mã và cập nhật mã băm, biên bản nguồn cũ phải bị từ chối. Giả lập cập nhật cả biên bản trong thư mục tạm, cổng vẫn phải bắt được việc mất lời gọi thay đổi XML. Kiểm tra nguồn nghiêm ngặt đạt. Kiểm tra phát hành từ chối vì các lỗi và phép thử Android còn thiếu. Tám ca Node và hai ca bảo mật npm đạt. Đã thử chuẩn bị gói bằng khóa tạm, không truy cập khóa sản xuất.

[Phép thử đảo thứ tự Zalo](34-zalo-reverse.md) loại trừ khác biệt về thứ tự và cách gọi cài đặt trong lần đo này. Chưa tách riêng tác động của cấu trúc ZIP và chữ ký. [Đợt kiểm tra ba ứng dụng gốc](portfolio/README.md) chỉ bổ sung chứng cứ khảo sát. Không thêm bản vá khi chưa xác nhận nhu cầu và vị trí tác động riêng.

## Bổ sung về Locket sau 04069570

[Đối chứng đăng nhập](37-locket-login.md) xác nhận chỉ việc đổi thuộc tính package trong cặp thử đã đủ tái hiện lỗi trước biểu mẫu. Bản vá dùng tên gói gốc hiển thị ô email. Chưa xác nhận đăng nhập. Bản sao cài cạnh ứng dụng chính chỉ là thử nghiệm và không đủ điều kiện phân phối. [Phép đo widget bản sao](38-locket-lab-widget.md) không thay đổi kết luận này. Lượt chạy lại Morphe trả đúng băm của [hồ sơ kiểm chứng](validation.json). Không thay mã bản vá và danh mục.

## Hồ sơ đầu vào sau cdbfb406

[Đối chiếu APK](39-portfolio-inputs.md) bổ sung kiểm chứng cục bộ 62 phần của 18 ứng dụng và kiểm tra hồi quy trên ba hồ sơ khởi động. Sổ hiện có 47 tệp nguồn, gồm công cụ kiểm tra đầu vào mới. Mốc 46 tệp ở trên phản ánh các lần rà trước. Không tăng số lượng bản vá. 40 gói còn lại chưa có bộ cài, 56 gói vẫn ngoài danh mục.

## Phạm vi đã đánh giá sau 76a02aa3

Cả 58 mã gói có đánh giá riêng. [Danh mục](portfolio/README.md) liên kết 56 hồ sơ bị loại và hai thử nghiệm. Chưa có đầu vào cho 40 gói. Trong 18 bộ có tệp, chỉ 5 bộ đủ căn cứ đối chiếu nhà phát hành. Đã sửa cách đo Android 14, [thử lại trên ba máy ảo](40-timed-observations.md) và giữ hồ sơ trước để đối chiếu. Trạng thái phát hành **BLOCKED**. Thư xin xem xét lại chưa gửi.

## Bổ sung sau ad583166

[Đối chứng giữ căn chỉnh](41-zalo-preserved.md) vẫn tự thoát khi 149.510.433 byte đầu cộng trên ba phần giống hệt bản gốc. Không cần dịch chuyển mục ZIP để tái hiện. Chưa xác minh nguyên nhân nội bộ. Cổng nghiệm thu máy riêng hiện từ chối biên bản chỉ ghi băm hoặc nhãn trạng thái.

## Kiểm tra trên Xiaomi sau 1bffc022

[Biểu mẫu Locket trên điện thoại và đối chứng Zalo API 35](42-phone-entry.md). Đã thay bản cài Locket theo yêu cầu mới. Bản giữ tên gói gốc mở được biểu mẫu. Chưa xác nhận tài khoản hoặc tương thích máy chưa root. Zalo ký thử vẫn tự thoát dù giữ nguyên vị trí dữ liệu.

## Locket sau b821a9ce

[Đăng nhập thất bại sau bước nhập mật khẩu](43-locket-auth.md) trên bản ký thử. Đã chuyển về bộ chính thức cùng phiên bản trên điện thoại và xác nhận đăng nhập thành công ở bộ này. Giữ chặn phát hành, không lấy kết quả vào biểu mẫu thay cho xác thực.

## Đối chiếu kết quả sau e7c4190a

Cổng kiểm tra đối chiếu [kết quả đăng nhập trên Xiaomi](43-locket-auth.md) ngay cả khi đã tạo lại danh mục. Kết quả bộ gốc không thay cho kết quả ứng viên. Đã thêm kiểm tra chéo bộ Zalo giữ vị trí dữ liệu giữa Android 14 và 15. Không thay MPP hoặc cài ứng dụng trong đợt kiểm tra này.

## Cập nhật sau 18a32ff9

[Thử Locket trên Xiaomi](44-locket-widget-xiaomi.md) xác nhận đăng ký bộ nhận và mở ứng dụng trong năm giây. Chưa đo thao tác co giãn trên máy này. [Lượt đăng nhập riêng](43-locket-auth.md) thất bại trên bản vá. Firebase Installations trả HTTP 403 và App Check cũng bị từ chối. Sau khi cài lại bộ chính thức, phiên đăng nhập không được khôi phục. Chưa xác định nguyên nhân mất phiên.

Đã thêm sổ kiểm toán AndroidX Car App cho 378 thẻ và 373 asset, kèm kiểm tra `--verify-committed` trong CI. Commit `4b0085f5` và checkpoint `18a32ff9` đã đẩy lên `rebuild/v2`. CI run `50518782676` đạt các job lịch sử, build, tài liệu và chuẩn bị phát hành. Cổng `--strict --release` vẫn cố ý từ chối vì Locket authentication và Zalo runtime chưa đạt. Hồ sơ này vẫn là bản nháp, chưa gửi Morphe và chưa phát hành.

## Đồng bộ dev tại e6ee46b9

[Phần bổ sung](45-dev-followup.md) đưa tổng kiểm kê lên 379 thẻ và 374 bản phát hành, gồm [đợt quét MIT ban đầu](44-binary-mit.md) và một gói 1.x mới. Không nhập lại mã sản phẩm cũ. Chưa sửa mô tả công khai. Chưa nghiệm thu hai bản vá v2.

## Đối chiếu chứng thư sau f1166f35

[Kiểm tra lại 62 tệp](47-publisher-links.md) cho kết quả 14/18 bộ khớp đầy đủ danh tính ký. Còn thiếu căn cứ cho WARP, Maps, Photos và Netflix. 56 gói vẫn ngoài danh mục v2. 57 vấn đề đang mở khi rà lại, đã phân loại thêm #353.

## Bằng chứng đổi khóa ký

[Kiểm tra 25 phần APK](48-signing-lineage.md) xác nhận chuỗi chứng thư cho bảy ứng dụng. Maps, Photos và Netflix có chuỗi nối tới khóa cũ đã công bố. Không thay số bộ khớp trực tiếp hoặc mở thêm bản vá.
