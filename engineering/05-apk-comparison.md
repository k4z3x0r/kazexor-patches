# Kiểm tra thay đổi ngoài phạm vi XML

Kết quả mới sau [sửa lỗi phân biệt hoa thường](09-zalo-case.md). Đối chứng ngày 19/12/2026 UTC. Dùng đúng [bảy tệp gốc](../docs/compatibility/stock.json) và [Morphe Desktop 2.7.0](validation.json). Với mỗi ứng dụng, gộp các phần theo thứ tự tên tệp, chạy cùng gói MPP với `--exclusive --unsigned --validate` không bật bản vá. Nhật ký ghi nhận áp dụng 0 bản vá. Nhóm thử bật đúng một bản vá. Cả hai nhóm đều căn chỉnh bằng `zipalign -p 4`, ký bằng cùng chứng chỉ thử và xác minh lại bằng `apksigner verify`. Giữ khóa bên ngoài kho mã.

| Kiểm tra | Locket | Zalo |
|---|---:|---:|
| Số mục trong mỗi APK đã ký | 2.228 | 10.971 |
| DEX giữ nguyên | 3/3 | 7/7 |
| Tệp kê khai Android | Trùng | Trùng |
| Mã tài nguyên giữ nguyên | 3.281/3.281 | 39.643/39.643 |
| Tên tài nguyên thay đổi | 0 | 0 |
| Bảng resources.arsc | Trùng | Trùng |
| Thay đổi giới hạn trong XML mục tiêu | PASS | PASS |

[Chi tiết theo mã băm](apk-comparison.json) và [công cụ đối chiếu](../scripts/compare_apks.py). Công cụ so nội dung giải nén của từng mục, loại riêng ba tệp chữ ký và kê khai JAR. Nó kiểm tra danh sách tệp, SHA-256 chứng chỉ, phiên bản, tên gói, XML và bảng tài nguyên qua aapt2. Không đọc dữ liệu người dùng. Dùng bốn APK ký thử đặt tên `locket-control.apk`, `locket-test.apk`, `zalo-control.apk` và `zalo-test.apk` trong thư mục riêng.

```sh
python scripts/compare_apks.py THU_MUC_APK_DA_KY BUILD_TOOLS KET_QUA_MOI.json --zalo-patched ZALO_DA_KY_MOI.apk
```

## Zalo trước khi sửa

Có 132 dòng khác biệt trong bản xuất bảng tài nguyên, gồm 42 khai báo đổi tên và 90 dòng tham chiếu. Thử nghiệm riêng dùng API [resourceXml](https://github.com/MorpheApp/morphe-patcher/blob/b9720eab53db7363d446299af4f37131d8c556fa/src/main/kotlin/app/morphe/patcher/xml/ResourceXml.kt) cho cùng SHA-256 bảng đầu ra như cách dùng document. [Mã xử lý tài nguyên của Morphe](https://github.com/MorpheApp/morphe-patcher/blob/b9720eab53db7363d446299af4f37131d8c556fa/src/main/kotlin/app/morphe/patcher/resource/coder/ArsclibResourceCoder.kt) có bước kiểm tra tên. Cần kiểm chứng riêng tác động với các tra cứu theo tên. Không đưa mã thử nghiệm thứ hai vào gói.

Ở lần thử cũ, kiểm tra XML mục tiêu đạt nhưng kiểm tra giới hạn thay đổi thất bại. Lần thử mới chỉ còn thay đổi XML và vẫn tự thoát. Chưa chứng minh thay đổi bảng là nguyên nhân tự thoát. [Bộ đối chứng chỉ ký lại từng phần](runtime.json) cũng tự thoát. Kiểm tra tĩnh này không thay thế kiểm tra khởi động, chia sẻ thường hay gợi ý sau đăng nhập.
