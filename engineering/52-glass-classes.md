# Định nghĩa lớp LiquidGlassView trong các bản phát hành 1.x

Ngày 19/12/2026 UTC. **PASS** cho đối chiếu định danh lớp trong 374 MPP, gồm [373 gói ban đầu](44-binary-mit.md) và [bản bổ sung](45-dev-followup.md). **MANUAL_TEST_REQUIRED** cho quyết định ghi công, giấy phép và phạm vi phân phối. Không thay đổi thẻ, tệp phát hành hoặc mô tả công khai.

[Sổ theo từng thẻ](glass-classes.tsv) ghép commit, đối tượng Git của LiquidGlassView.java, băm MPP, băm extensions/zalo.mpe và danh sách lớp cấp cao trong gói giao diện tương ứng. Có 139 băm MPE riêng biệt. Mọi gói đều chứa định nghĩa lớp LiquidGlassView trong đúng không gian tên app/zaxor/extension/zalo/navigation/liquidglass. Không tính chuỗi tham chiếu, lớp lồng hoặc lớp trùng tên trong gói con.

| Phạm vi | Bản phát hành | Kết quả cần đọc cùng sổ nguồn |
|---|---:|---|
| MIT_REVIEW | 248 | Có lớp ở cả 248 bản, thuộc 94 băm MPE. Không loại bản nào khỏi diện rà chỉ vì cho rằng lớp không được đóng gói. |
| CREDIT_REVIEW | 125 | Có lớp ở cả 125 bản. Trong đó 122 bản dùng tên BackdropCapture trong cùng gói và 3 bản dùng PrismBackdropSampler. |
| FOLLOWUP | 1 | Có lớp ở v1.159.1-dev.1. Duyệt riêng cùng dự thảo đính chính danh mục. |

Trong 248 bản MIT_REVIEW, bốn đối tượng nguồn có tiền tố 14641b27d, eccdf3446, 243bd7b56 và 6830596a1 lần lượt ứng với 144, 94, 8 và 2 bản. Cả bốn nhóm có cùng bốn tên lớp cấp cao. [Rà văn bản nguồn](35-mit-review.md) không tìm thấy toàn văn tham chiếu ở những cây này. Dấu dòng bản quyền tại 71 tệp threads.mpe trong lần quét trước không phải bằng chứng về nội dung zalo.mpe.

Riêng commit 00b34dad3c37d0a324b696e29cb7e8a52a77df35, đọc 1.909 mục blob bằng git ls-tree và git cat-file, áp dụng phép chuẩn hóa của binary_mit.py. Một tệp chứa đồng thời dòng bản quyền và phần cấp phép tham chiếu, chính là LiquidGlassView.java. Có 29 dòng đáng kể trùng lần nhập theo hàm significant của compare_sources.py. [Kiểm tra MPP bổ sung](v2/dev_followup.py) không tìm thấy toàn văn tham chiếu trong gói. Phân biệt kết quả cây Git và gói đã phân phối.

## Phạm vi và tái kiểm

[Công cụ](v2/glass_classes.py) kiểm tra kích thước và SHA-256 từng MPP trước khi đọc đúng một mục extensions/zalo.mpe. Xác minh SHA-256 của MPE và đọc khai báo lớp bằng dexdump của Android Build Tools 36.0.0 trong thư mục tạm. Không thực thi mã từ MPP. Không suy ra tác giả, mức tương đồng của thân hàm, việc lớp có được gọi hay quyền sử dụng từ tên lớp. Cần đối chiếu các thành phần thực tế và văn bản đi kèm trước khi quyết định phân phối.

CI kiểm tra băm sổ, quan hệ giữa các hàng với dữ liệu đầu vào và [bốn kiểm thử](v2/test_glass_classes.py). Chỉ lệnh có --scan mới đọc lại các gói. Ba đối số lần lượt là thư mục 373 MPP, thư mục bản bổ sung và đường dẫn dexdump.

```powershell
python -X utf8 engineering/v2/glass_classes.py
python -X utf8 engineering/v2/test_glass_classes.py
python -X utf8 engineering/v2/glass_classes.py --scan ../audit/binary-notices-cache ../audit "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\dexdump.exe"
```
