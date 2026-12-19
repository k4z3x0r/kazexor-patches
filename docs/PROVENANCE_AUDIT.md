# Kiểm toán nguồn ngày 19/12/2026 UTC

## Bản thử

[Sổ nguồn](provenance-registry.json) có 46 tệp, gồm 26 VERIFIED_ORIGINAL theo nghĩa hẹp về lịch sử triển khai trong dự án, 8 UPSTREAM_DERIVED, 6 VERBATIM_UPSTREAM, 4 THIRD_PARTY_DEPENDENCY và 2 GENERATED. Từng kết luận áp dụng cho đúng SHA-256. Bốn tệp công cụ giữ [kết luận cũ](../engineering/reviews/release-automation.json). Các biên bản mới gồm [mã sản phẩm và thăm dò](../engineering/reviews/product-origin.json), [phòng thử](../engineering/reviews/lab-origin.json), [công cụ xác minh](../engineering/reviews/tools-origin.json) và [thay đổi sau lần rà đầu](../engineering/reviews/tools-followup.json). Các nhóm rà soát tự động đối chiếu lịch sử, tài nguyên gốc, phép thử và quá trình sửa đổi. Chưa có xác nhận của con người về toàn bộ nguồn hoặc nghĩa vụ pháp lý.

Phần bổ trợ release-bundle.mjs lần đầu được thêm tại e78ff1a3. Mã Node của dự án kế thừa thứ tự thao tác và mẫu thông điệp successCmd trong .releaserc của Morphe. Ghi nhận nguồn cấu hình này thay thế nhận định cũ về tệp đó trong release-automation.json. Giữ biên bản cũ để truy nguyên. Hai bản vá không đổi nội dung. Chứng cứ nguồn không thay đổi kết quả chạy ứng dụng.

* [Mẫu Morphe](https://github.com/MorpheApp/morphe-patches-template/tree/14c57f5ed8013ca20bc8e39b0b5fd558a859331e) cung cấp tệp tạo danh mục và danh sách phiên bản giữ nguyên. Hai tệp Gradle và [trình tạo tài liệu](../.github/scripts/generate_patches_readme.py) đã sửa có ghi nguồn và người sửa.
* Trình bao Gradle đến từ [dev trước v2](https://github.com/k4z3x0r/kazexor-patches/tree/d822105c78cc3ae77fc285e6b88d436bd380d0f0). Ghi nhận riêng [điều kiện phân phối](LICENSE_COMPLIANCE.md) và [đối chiếu tệp khi dựng](DEPENDENCIES.md).
* [Điều kiện kiểm tra](../scripts/provenance_attribution_gate.py) ghim mã băm nguồn mẫu, văn bản giấy phép và thông báo. Nếu thay chúng, chỉ cập nhật hồ sơ tệp sẽ bị từ chối. Người rà soát phải so lại tệp thực tế, đường dẫn, nguồn, quyền sử dụng và nội dung sửa đổi.
* Với kết luận VERIFIED_ORIGINAL, trường review trỏ tới biên bản JSON dưới engineering/reviews có mã băm trong pinned. Trường files ánh xạ đường dẫn tới SHA-256 đã xem, reviewer ghi người rà soát, rationale giải thích bằng chứng, decision ghi kết luận. Công cụ chỉ kiểm tra các trường và liên kết tệp. Cần đối chiếu danh tính và nội dung đánh giá qua lịch sử xét duyệt. Không dùng nhãn tự khai làm chứng cứ.

## Phiên bản 1.x

[Ghi nhận ban đầu](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/history/README.md) bao gồm Nezumi-2711, zeldrisho, toidicakhia, RyuuseiAkira, QWEA0 và pandadog. Đã truy vết [25 tệp kiểm thử](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/04-zalo-tests.md), [một tệp tách từ mã trước lúc nhập](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/05-cross-check.md) và [15 biểu tượng Zalo](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/07-generated-and-icons.md).

Kết quả đối chiếu trên hai nhánh cũ còn 2.856 lượt tệp chưa xác minh và 113 phân loại dẫn xuất sơ bộ sau khi đối chiếu thêm 32 lượt ở ba mốc trong `engineering/v2/12-renamed-sources.md`. Không dùng trường kiểm thử ghi sẵn trong 19 biên bản ứng dụng cũ. [Kiểm kê 373 MPP](https://github.com/k4z3x0r/kazexor-patches/blob/910d8944ee1615043ae6597ff0d0528bf3f77187/engineering/v2/06-release-assets.md) ghi nhận 4.471 lượt MPE. Chưa xác định quyền tái phân phối đối với từng thành phần đời cũ. Không chuyển các thành phần đó vào gói v2.

[Đối chiếu tại lần nhập Zalo](https://github.com/k4z3x0r/kazexor-patches/blob/9a510f851d0d3d73534c6245de0011a418c8458d/engineering/v2/08-import-review.md) bổ sung số liệu cho 274 lượt dẫn xuất. Với LiquidGlassView.java, ghi nhận Nezumi-2711 là nguồn trung gian, giữ ghi nhận QWEA0 và pandadog.

Đã đối chiếu riêng 11 tệp dữ liệu ngôn ngữ ở mỗi nhánh. Chín tệp Unicode CLDR và một tệp IANA ở mỗi nhánh trùng nguồn. Bảng mã SIL và bản tổng hợp đầy đủ ở mỗi nhánh được đánh dấu LICENSE_CONFLICT. Không đưa các bảng này vào ứng viên. Hồ sơ chi tiết tại `engineering/v2/10-language-data.md` ở gốc nhánh tích hợp.

Mẫu Morphe ban đầu và commit đầu của kho có cùng mã cây Git. Đã đối chiếu 42 đường dẫn và các dòng còn giữ trong 11 tệp đã sửa ở mỗi nhánh. Xem `engineering/v2/13-template-and-pointers.md` ở gốc nhánh tích hợp. Thông tin chỉ áp dụng cho nguồn đời 1.x.

Đã truy vết thêm 208 đầu ra ngôn ngữ và đối chiếu các bảng nén với 29 tệp phát hành. Kết quả rà 373 MPP, 378 thẻ và các đề xuất đính chính bổ sung nằm ở `engineering/v2/14-packed-notices.md` của nhánh tích hợp. Không xác nhận tác giả hay chất lượng dịch từ dữ liệu do công cụ tạo.
