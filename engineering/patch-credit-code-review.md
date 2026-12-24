# Đối chiếu ghi công ở mức mã / Code-level attribution review

## Tiếng Việt

Mốc mã KazeXor `2a2d1fce`. [Bảng theo bản vá](../docs/PATCH_CREDITS.md) liên kết vị trí khai báo và triển khai từ sổ nguồn. Tại mốc rà soát, 231 bản vá có 596 vị trí trong sổ khớp với dòng mã hiện hành. Danh mục còn có 219 tệp ghi công và ghi chú riêng cho các tệp lịch sử của Locket.

Đối chiếu tĩnh xét 85 bản vá có nguồn ngoài và 10 mốc upstream tải theo SHA, với 232 phép so cặp theo từng bản vá. Có 21 bản chưa thiết lập được cặp tệp theo tiêu chí này. [Kết quả theo tệp và dòng](patch-credit-source-comparison.json) ghi 33 cặp tệp có đoạn trùng, thuộc 28 bản vá. Tệp ứng viên gồm đường dẫn được ghi trực tiếp trong sổ và tệp trùng tên trong các kho được ghi công cho bản vá. So sánh chuẩn hóa khoảng trắng và bỏ dòng ngắn, chú thích, khai báo package, import và annotation. Mỗi cặp lưu đoạn liên tiếp dài nhất từ sáu dòng trở lên sau lọc. Số dòng liên kết tính trên tệp gốc.

Đoạn trùng là bằng chứng đối chiếu văn bản ở cấp tệp. Hướng chuyển mã, phạm vi trong từng tính năng và phần đã viết lại cần thêm bằng chứng. Hàng thiếu đoạn trùng chỉ mô tả tập tệp đã xét. Mục nào chỉ có công lao ở cấp kho sẽ tiếp tục dẫn tới kho hoặc mốc đã ghim. [Ghi chú triển khai](patch-credit-implementation-notes.json) mô tả các điểm tích hợp quan sát được trong mã KazeXor và ghi phần khác biệt khi có căn cứ.

## English

KazeXor baseline `2a2d1fce`. The [patch-by-patch index](../docs/PATCH_CREDITS.en.md) links declaration and implementation sites from the registry. At the review baseline, 231 patches had 596 registry locations confirmed against their current source lines. The index also covers 219 credited files and preserves historical Locket file credits.

The static comparison covers 85 upstream-credited patches and ten SHA-pinned upstream archives, with 232 pair comparisons counted per patch. For 21 patches the candidate rules did not yield a file pair. The [file and line evidence](patch-credit-source-comparison.json) records 33 matching file pairs across 28 patches. Candidates are explicit registry paths and same-basename files in the credited repositories. Comparison normalizes whitespace and omits short lines, comments, package and import declarations, and annotation-prefixed lines. Each pair records its longest matching run of at least six retained lines. The links use line numbers from the original files.

These matches document file-level text overlap. Transfer direction, feature-level authorship and rewritten sections require separate evidence. Rows without a match describe the candidate set examined. Where evidence is at repository level, the credit links to that repository or the pinned revision. The [implementation notes](patch-credit-implementation-notes.json) record KazeXor integration points and supported differences.
