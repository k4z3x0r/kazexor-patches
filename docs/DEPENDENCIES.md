# Phụ thuộc

| Thành phần | Phiên bản | Phạm vi và căn cứ |
|---|---|---|
| Gradle | 9.9.3 | Trình bao Apache-2.0, đối chiếu SHA-256 với [Gradle](https://services.gradle.org/distributions/gradle-9.9.3-wrapper.jar.sha256) |
| Morphe Patcher | 2.9.0 | API do môi trường cung cấp, GPLv3 và NOTICE |
| Phần bổ trợ Morphe | 2.3.1 | Dựng gói, GPLv3 và điều khoản tên |
| Gson | 2.15.0 | Trình tạo danh mục, Apache-2.0 theo POM |
| Animal Sniffer | 2.0.1 | [Phần bổ trợ MIT](https://github.com/xvik/gradle-animalsniffer-plugin/blob/master/LICENSE) |
| Gummy Bears | 0.16.0 | Chữ ký API 26, Apache-2.0 theo POM |
| Kotlin Test JUnit và JUnit | 2.4.21 và 4.13.2 | Kiểm thử, Apache-2.0 và EPL-1.0 theo POM |
| Morphe Desktop | 2.7.0 | [Tệp công cụ](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.7.0) dùng ngoài gói, đối chiếu SHA-256 với GitHub |

Java 21, Android Build Tools 36.0.0 và Python 3.13 dùng cục bộ. [Danh sách băm](../gradle/verification-metadata.xml) được tạo từ lần phân giải ban đầu rồi kiểm tra lại ở chế độ nghiêm ngặt. Đây là mốc phát hiện thay đổi, chưa xác thực chữ ký PGP từng phụ thuộc hay giấy phép của mọi thành phần bắc cầu. Không tự động chấp nhận mã băm mới trong CI.

## Đối chiếu theo tệp

[Bằng chứng](dependency-evidence.json) ghi 229 tọa độ Gradle và 398 tệp đã ghim. Trong đó có 163 JAR và một tệp chữ ký API. Với 164 tọa độ chứa mã hoặc chữ ký API, lưu tên giấy phép do nhà cung cấp khai báo, URL và chuỗi POM cha hoặc văn bản của phần bổ trợ Morphe. 65 tọa độ còn lại chỉ chứa siêu dữ liệu. Ghi SHA-256 cho 89 thông báo nhúng tìm thấy theo tên LICENSE, NOTICE hoặc COPYING. Cách dò theo tên có thể bỏ sót văn bản đặt tên khác.

Có 34 POM dùng để đọc giấy phép mà Gradle chọn tệp .module thay cho POM trong danh sách xác minh. SHA-256 của các POM bổ sung nằm trong hồ sơ riêng. CI tái tạo hồ sơ từ bộ nhớ đệm sau khi dựng và so sánh toàn bộ, gồm cả chuỗi kế thừa. Không xem một khai báo trong POM là kết luận pháp lý.

```sh
python scripts/dependency_evidence.py --cache "$HOME/.gradle/caches/modules-2/files-2.1"
```

Dùng tùy chọn `--output` kèm đường dẫn ngoài hồ sơ để rà soát một lần phân giải mới. Xác minh nguồn từng thay đổi trước khi cập nhật hồ sơ và mã băm. Không đưa các tệp JAR dùng để dựng vào gói phát hành.

Khi Linux không yêu cầu đủ các tệp từng phân giải trên Windows, CI dùng `--complete-from-central` sau bước dựng nghiêm ngặt. Chỉ tải tệp thiếu từ Maven Central vào thư mục tạm, đối chiếu SHA-256 đã ghim trước khi đọc, không thực thi và không ghi vào Gradle. Nếu tệp đã có nhưng khác mã băm, quy trình dừng ngay. [Lần chạy phát hiện khác biệt](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50421394762/job/155572319948) thiếu kotlin-build-tools-api-2.4.0.jar.
