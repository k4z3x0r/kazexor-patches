# So sánh bộ gốc với APK đã gộp

Ngày 19/12/2026 UTC, tại 607f3309. **PASS** cho phạm vi đối chiếu tĩnh bên dưới. **BLOCKED** cho phát hành. [Phép thử trước](05-apk-comparison.md) so hai APK cùng được gộp. Lần này đối chiếu thêm [bảy phần gốc](../docs/compatibility/stock.json) với bản gộp không bật bản vá, sau đó kiểm tra lại cùng bản thử. [Kết quả](merge-comparison.json) ngoài mục `merge` khớp toàn bộ [biên bản cũ](apk-comparison.json).

| So sánh gốc → gộp | Locket 2.6.0 | Zalo 26.12.02 |
|---|---:|---:|
| Tên tài nguyên | 3.282 → 3.281 | 39.644 → 39.643 |
| Cặp tài nguyên và cấu hình do aapt2 xuất | 5.147 → 5.146 | 52.674 → 52.673 |
| Cấu hình kiểu cần đối chiếu tên với mã | 6 | 14 |
| Tệp tách riêng khỏi bảng, kê khai và chữ ký JAR | 2.225 → 2.223 | 10.968 → 10.966 |

Cả hai ứng dụng bị loại đúng `res/xml/splits0.xml` và `stamp-cert-sha256` khi gộp. Mỗi bảng chỉ mất một cấu hình của `xml/splits0`. Nội dung giải nén của tất cả tệp còn lại trong nhóm so sánh trùng theo SHA-256. Các tham chiếu kiểu in theo tên thay vì theo mã được đối chiếu với bảng mã, gồm cả kiểu cha và tên thuộc tính. Không ghi giá trị chuỗi vào biên bản. Kết quả chỉ bao phủ biểu diễn do aapt2 xuất, không giả định tương đương nhị phân của hai bảng.

## Chạy lại

Dùng Android Build Tools 36.0.0. Thư mục gốc chứa hai thư mục con `locket` và `zalo` với tên tệp như sổ đầu vào. Chọn đúng Zalo ký thử đã sửa phân biệt hoa thường. Dùng đường dẫn đầu ra chưa tồn tại.

```powershell
python -X utf8 scripts/compare_apks.py ../inputs "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0" comparison-new.json --zalo-patched ../inputs/case/zalo-test.apk --stock-dir ../../zaxor-patches/apks
```

## Đối chiếu kê khai riêng

Đối chiếu thêm bằng `aapt2 dump xmltree APK --file AndroidManifest.xml` giữa base gốc và bản gộp đối chứng. Bỏ số dòng và khai báo không gian tên, giữ quan hệ cha con và thứ tự phần tử, sắp xếp thuộc tính bên trong từng phần tử. Bỏ hai thuộc tính gốc `requiredSplitTypes`, `splitTypes` và năm nút meta-data dưới application có tên `com.android.vending.splits.required`, `com.android.stamp.source`, `com.android.stamp.type`, `com.android.vending.splits`, `com.android.vending.derived.apk.id`. Cả hai cây còn lại đều trùng với bản gộp tương ứng. Phép so cây này thực hiện riêng ngoài lệnh trên.

Chưa thấy mất chuỗi cấu hình đăng nhập trong bảng đã so. Chưa xác định được nguyên nhân [Locket gặp 403](43-locket-auth.md). Không kiểm tra giá trị phía máy chủ, trạng thái tài khoản hoặc dữ liệu cá nhân. [Zalo chỉ ký lại từng phần](15-zalo-api35-control-retest.md) cũng tự thoát. Các khác biệt do gộp không giải thích được mọi lần thoát.
