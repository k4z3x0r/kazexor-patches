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
