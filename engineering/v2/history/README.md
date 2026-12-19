# Đính chính lịch sử KazeXor 1.x

Mốc kiểm kê 18–19/12/2026 UTC. Tài liệu này thay cho các tuyên bố trước đây về mức độ nguyên gốc. Không thay thế bất kỳ tệp nhị phân, bản phát hành hoặc thẻ nào.

## Ghi nhận bổ sung

* [Bảng đối chiếu bổ sung](../14-packed-notices.md) ghi nhận thêm 64 bản có khẳng định về quy trình trong NOTICE. Dự án rút các khẳng định tuyệt đối không có chứng cứ đó, kể cả trong dữ liệu đóng gói. Giữ nguyên ghi nhận tác giả, bản quyền và điều khoản áp dụng.

* [Nguồn mẫu Morphe và liên kết tải](../13-template-and-pointers.md) xác nhận 42 tệp ở commit đầu. Đã phân loại thêm 50 lượt và ghi nhận sai lệch danh mục ở cả hai nhánh lưu trữ.

* [Dữ liệu ngôn ngữ](../10-language-data.md) ghi nhận Unicode CLDR và IANA, bổ sung nguyên văn [Unicode-3.0](Unicode-3.0.txt) và khoanh vùng dữ liệu SIL tại 292 thẻ. [Bằng chứng điều khoản SIL hiện hành](sil-terms-source.json) xác minh trang chính thức HTTP 200, không kết luận về việc tuân thủ trong từng bản phát hành cũ.

* [Đối chiếu tại lần nhập](../08-import-review.md) bổ sung Nezumi-2711 là nguồn trung gian của LiquidGlassView.java, giữ nguyên ghi nhận QWEA0 và pandadog cùng giấy phép MIT.

* Với `DriveBackupMicroGPatch.kt` và `ZaloMicroGSupport.java`, ghi nhận **Nezumi-2711** là nguồn trung gian quan trọng bên cạnh **zeldrisho** đã ghi ở lần nhập [efc20d2c](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2cc676d002cdfe096ace9eda07d65f0579). Tại [Nezumi-2711 ngày 02/12](https://github.com/Nezumi-2711/morphe-patches/tree/b10f5c8b596df1b3f9a0cb5ff917c6bcaf79aff1), tệp cùng tên trùng lần lượt 200/211 và 18/31 dòng được chọn của bản nhập. So sánh với [zeldrisho](https://github.com/zeldrisho/morphe-patches/tree/7503e6fe0ae1147cbefa50466392f2f57f3c4a87) ở phiên bản khác thời điểm không loại trừ nguồn trước đó. Xem [số liệu và mã đối tượng](comparison.json). Đếm tập dòng duy nhất sau khi bỏ khoảng trắng hai đầu, dài ít nhất 32 ký tự, bỏ dòng bắt đầu bằng ký hiệu chú thích, import, package hoặc @. Kiểm tra mã đối tượng Git của từng nguồn trước khi đếm. Đây là bằng chứng tương đồng, không phải phép xác định bản quyền từng dòng.
* Với `CapCameraPhotoResolutionPatch.kt`, khôi phục ghi nhận cảm hứng cho [toidicakhia](https://github.com/toidicakhia/morphe-app-patches/tree/d7bef8e20202db7e930a3a9f2de481f7b140a549) theo [lần nhập](https://github.com/k4z3x0r/kazexor-patches/commit/0f6faa4f610e5add0f8efb16bcde31866f9fe7bf). Ghi nhận này biến mất trước khi tệp bị xóa ở `7fc19aeb`. Số dòng trùng ít, chưa đủ để phân loại là bản sao. Xem thêm [lịch sử Locket của RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches/tree/e06358319609defb765e98fba2b85e7d6976c00c).
* Giữ nguyên ghi nhận [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android/blob/09006632f03cd07eb5341a27b16175eee0fcd1ab/LICENSE), MIT, Copyright (c) 2025-2026 pandadog. Giấy phép gốc nằm trong [tệp đi kèm](pandadog-MIT.txt). Xem thêm [NOTICE nhánh main](https://github.com/k4z3x0r/kazexor-patches/blob/a476c2e29164f793bc5274e04d3301a434c716ee/NOTICE) và [ghi nhận ở dev](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/THIRD_PARTY_NOTICES.md) cho các tác giả khác. Các kho Zalo và Locket nêu trên có văn bản GPLv3, chưa suy rộng quyền dùng phiên bản sau cho từng tệp.
* `AuroraHubRecovery.java` dòng 19 ở dev có khẳng định không đủ bằng chứng. Không tiếp tục sử dụng khẳng định này. Điều khoản riêng của KazeXor từng có trong NOTICE đã được gỡ ở [c6c4d59e](https://github.com/k4z3x0r/kazexor-patches/commit/c6c4d59ee50ab2bf85d8904b4d318a21aaf6a351). Việc gỡ bỏ không xóa các điều kiện hợp lệ từ nguồn khác.
* Tại dev, 7/7 khối thực thi Creative FX và 9/12 khối camera chỉ gọi hàm đánh dấu áp dụng khi đối chiếu trực tiếp phần thân. Chưa chứng minh hiệu ứng cuối trên thiết bị, kể cả ba khối còn lại. Không đưa các tính năng này vào v2. Các báo cáo #243, #269, #278, #297, #311, #312, #314, #318, #321, #325, #329 vẫn cần kiểm chứng riêng. Không kết luận đã sửa bằng việc loại bỏ mô-đun.

## Cách đọc hồ sơ

Cập nhật sau kiểm kê ban đầu gồm [đối chiếu 373 MPP](../06-release-assets.md), [biểu tượng và trạng thái kiểm thử cũ](../07-generated-and-icons.md) cùng [phân loại mới nhất](lineage.jsonl). Các số liệu dưới đây là ảnh chụp lúc kiểm kê ban đầu.

[Danh sách thẻ](tags.jsonl) có 378 dòng, 373 bản phát hành và 373 tham chiếu tài sản. Năm thẻ không có bản phát hành gồm v1.11.0, v1.47.0, v1.98.0-dev.1, v1.106.1-dev.1 và v1.154.0-dev.5. Dữ liệu phạm vi lấy từ danh mục đúng commit, chưa xác minh lại từng gói lịch sử. Mã băm tài sản do GitHub cung cấp. Mã băm mô tả tính trên UTF-8 của nội dung trả về. Soát tất cả thẻ, kể cả trước 1.97 và sau 1.158.0-dev.5. Không dùng khoảng phiên bản làm bằng chứng.

[Danh sách tệp](files.jsonl) có 2.706 dòng main và 1.909 dòng dev. Trong đó 419 dòng có cả dẫn xuất ở đầu tệp và đăng ký cũ, 2 trình bao Gradle đã đối chiếu, 2 danh mục tự sinh và 4.192 dòng chưa xác minh. Phân loại sơ bộ theo phiên bản tệp, không công nhận tác giả theo tiêu đề. [Lịch sử](commits.tsv) chứa 1.583 commit có thể đi tới từ hai nhánh và thẻ, gồm cây, cha và thời điểm. Tên tác giả vẫn nằm ở commit gốc. [Chỉ mục vấn đề](issue-index.jsonl) không sao chép nội dung người dùng.

## Mẫu đính chính theo từng bản phát hành

**Cập nhật ngày 19/12/2026 UTC** — Đã sửa và đọc lại 373/373 mô tả. [Nhật ký](corrections.jsonl) và [đối chiếu sau cập nhật](../02-reconciliation.md) ghi kết quả theo ID. Phần dưới lưu tiêu chí lựa chọn trước khi sửa.

Trường `correction` chọn các đoạn dưới đây. Đối chiếu lại mã băm mô tả và ngữ cảnh trước khi ghép. Giữ nguyên mô tả ban đầu bên dưới, không thay tệp. Có 41 mô tả khớp từ khóa, một số có thể là thông báo đính chính. Có 248 bản phát hành với tiêu đề điều khoản riêng trong NOTICE. Không tự kết luận vi phạm từ kết quả khớp chữ.

- **A** — Bản lịch sử này có tài liệu hoặc mã từng mô tả mức độ độc lập vượt quá bằng chứng hiện có. Chúng tôi rút các khẳng định tuyệt đối về tác giả và quy trình phát triển. Vui lòng đối chiếu bản ghi nguồn theo thẻ.
- **B** — Dự án không yêu cầu người nhận tuân thủ các hạn chế riêng từng mang tên KazeXor ở mục 7(b) và 7(c). Vẫn giữ giấy phép và thông báo áp dụng của từng nguồn.
- **C** — Bổ sung ghi nhận Nezumi-2711 cùng zeldrisho cho phần tích hợp sao lưu Zalo. Khi có tệp giới hạn độ phân giải Locket thuộc diện rà soát, ghi nhận thêm toidicakhia theo lịch sử nguồn. Xem hồ sơ theo thẻ để xác định tệp cụ thể.
- **D** — Đây là bản lịch sử. Chưa kiểm định lại toàn bộ nguồn, tính năng hoặc khả năng tương thích trên thiết bị hiện tại.

Không coi bản thử v2 là bản thay thế đã phát hành.
