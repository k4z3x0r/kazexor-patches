# Đối chiếu chữ ký gói và chứng thực GitHub · 19/12/2026 UTC

## Hai tệp phát hành 1.x đã kiểm tra lại

Tải từng MPP từ bản phát hành, kiểm tra SHA-256 so với [chỉ mục](history/assets.jsonl), chạy gh attestation verify với đúng kho và đọc thông tin chứng thực. Sau đó gọi [PatchBundleSignature.verify của Morphe Patcher 2.9.0](https://github.com/MorpheApp/morphe-patcher/blob/b9720eab53db7363d446299af4f37131d8c556fa/src/main/kotlin/app/morphe/patcher/patch/PatchBundleSignature.kt) trên tệp nguyên trạng. Không nạp hoặc thực thi mã của gói.

| Phiên bản | Nguồn trong chứng thực | Commit của thẻ | Xác minh GitHub | Chữ ký Morphe nhúng |
|---|---|---|---|---|
| [v1.159.0](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50327665350/attempts/1) | 17c4f686d2405ce0531754a70f55adc955b59bd5 | 57aeaf17dec61022dcf3099da92ddb46eab7b31e | PASS | Không có |
| [v1.159.0-dev.2](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50356991897/attempts/1) | 4d4af7f2f17496b99eb0e77701290c395f0876e3 | 43feb719bb816d85c3803d4846b7e1b59f36135b | PASS | Không có |

Ở cả hai mốc, commit nguồn là cha trực tiếp của commit thẻ. Các đường dẫn khác biệt là CHANGELOG.md, PATCHES.md, README.md, gradle.properties và patches-list.json. Ghi lại cả hai SHA khi xác minh phát hành. Chưa suy rộng sang các tệp còn lại.

Tại lần kiểm tra, GitHub trả về 0 bí mật ở cấp kho và 0 môi trường triển khai. Hai nhánh lưu trữ không có morphe-signing.pub, bản mô tả ở dev thiếu public_key. Không xác nhận có hay không có khóa lưu ở nơi khác. Không thay đổi cấu hình bí mật, không tạo danh tính ký phát hành và không coi chứng thực GitHub là chữ ký nhúng.

## Kiểm thử riêng bằng khóa dùng một lần

[Trình thử](prepare_test.py) dựng gói không ký từ nguồn đã kiểm tra. Sau [bước chuẩn bị](09-prepare.md), kiểm tra mã băm ba JAR cần dùng từ bộ nhớ đệm. [Bài thử Java](BundleSigningTest.java) chỉ chạy trong bản sao tạm với remote cục bộ. Bài thử tạo một khóa ngẫu nhiên trong bộ nhớ, ký bản sao của đúng gói chưa ký bằng API chính thức, xác minh lại và dùng khóa công khai tương ứng trong thư mục tạm. Tạo lại từ đầu bằng [phần bổ trợ Gradle chính thức](https://github.com/MorpheApp/morphe-patches-gradle-plugin/blob/v2.3.1/src/main/kotlin/app/morphe/patches/gradle/BundleSigning.kt), không dùng mạng. Chỉ tiến trình dựng thử và tiến trình con nhận khóa tạm qua biến môi trường. Không ghi tệp khóa bí mật hoặc xuất nội dung khóa. Không gọi bước công bố.

Lần thử Windows với Java 21 tại 19a8e32a đạt. Hai tệp ký bằng hai đường xử lý trùng từng byte, xác minh đúng khóa công khai và danh mục giữ nguyên. SHA-256 trước ký là `0dc48d1d7261bb498dec585fc8cc3df5026fc4137266cf25a6e3a6f4f83c9b65`. SHA-256 của riêng lần ký tạm là `80c6c3c59672c44c13639ae78220ecae9abca599d34196e3f475c8714caf219e`. Thư mục tạm đã được dọn. Mã băm sau ký khác giữa các lần thử do khóa dùng một lần. Không dùng giá trị này trong hồ sơ phát hành.

## Điều kiện còn thiếu

Cần xác minh danh tính ký do chủ kho kiểm soát trước khi cho phép ký sản xuất. Kiểm tra chặt trên gói chưa ký đã nghiệm thu, sau đó xác minh bản ký từ đúng gói đó, chứng thư nguồn GitHub và tệp tải về. Không chuyển khóa thử sang quy trình phát hành. Chưa thay hàm publish, success hoặc cấu hình phát hành trên dev và main.
