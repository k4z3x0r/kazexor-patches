# Nguồn mẫu Morphe và đối chiếu liên kết tải 1.x

Ngày 19/12/2026 UTC. Kho KazeXor ghi nhận kho mẫu MorpheApp/morphe-patches-template và thời điểm tạo 02/12/2026 lúc 12:11:14 UTC. [Commit đầu](https://github.com/k4z3x0r/kazexor-patches/commit/2426574f8aa2cfee277dcc0afa6a5ff82ef64045) lúc 12:11:21 UTC có cùng mã cây Git `8c74d5577efa705273e35a043c27c2cd51eb3b24` với [mẫu ngày 01/12](https://github.com/MorpheApp/morphe-patches-template/tree/2ec9a267f653095ecc41b9058766f904ad86c51e). Đã đối chiếu đường dẫn, mã đối tượng và thuộc tính của 42 tệp với cây tải từ GitHub. Ghi nhận Morphe là nguồn trung gian, bảo lưu tác giả riêng của công cụ, văn bản giấy phép và tài sản. Không kết luận quyền dùng lại biểu tượng từ việc trùng đối tượng. Mẫu dùng cho thư mục v2 thuộc mốc khác.

## Dấu vết ở mỗi đầu nhánh

[Chỉ mục](history/template-origins.json) ghi đủ 42 đường dẫn. Có tám đường dẫn không còn tại chỗ cũ, 13 nguyên trạng và 21 đã đổi. Trong 13 tệp nguyên trạng có bốn tệp trình bao Gradle, đối chiếu riêng [mã băm JAR 9.9.3](https://services.gradle.org/distributions/gradle-9.9.3-wrapper.jar.sha256). Giữ ghi nhận Apache-2.0 của Gradle. Chín tệp khác gồm LICENSE, các biểu tượng, cấu hình và công cụ phân loại vấn đề.

Với 11 tệp đã sửa có dấu vết rõ, [trình kiểm tra](template_origins.py) xác nhận các cặp số dòng do git blame truy về commit đầu, giống từng byte và còn ít nhất 24 byte sau khi bỏ khoảng trắng hai đầu. Ví dụ 200 dòng của công cụ sinh tài liệu, 53 dòng cấu hình bản vá Gradle, 14 dòng NOTICE. Chỉ áp dụng trên danh sách đã xem cụ thể. Không suy ra tác giả từ một dòng cấu hình phổ biến. Ghi nhận nguồn mẫu trong lịch sử, không nhập mã cũ vào v2.

Hai đầu ra package-lock.json và patches-bundle.json được phân loại GENERATED. Đã so các phụ thuộc trực tiếp, yêu cầu Node và 195 mục trong bảng packages của tệp khóa, đối chiếu liên kết tải, mô tả với đầu CHANGELOG và mã ghi tệp tại commit công bố. Không xác nhận từng phụ thuộc bắc cầu từ tệp khóa. Tám đường dẫn đã đổi còn lại giữ phân loại trước đây, kể cả patches-list.json. Không suy ra nguồn của các tệp ngắn trùng tên ở kho khác.

Thay đổi 52 lượt tệp trên hai nhánh, gồm hai lượt bổ sung căn cứ cho JAR đã nhận diện. Trong 4.615 lượt hiện có 3.064 UNVERIFIED, 978 GENERATED, 493 UPSTREAM_DERIVED, 68 VERBATIM_UPSTREAM, 8 THIRD_PARTY_DEPENDENCY và 4 LICENSE_CONFLICT. Còn 113 lượt dẫn xuất sơ bộ.

## Kiểm tra liên kết tải

[Trình kiểm tra sau công bố](release_pointer.py) so đúng kênh, thẻ, phiên bản Gradle, toàn bộ byte danh mục với thẻ, trạng thái, mã commit và liên kết MPP. Chế độ --live đọc thông tin GitHub và băm tệp đã tải. Không chạy mã trong MPP. Yêu cầu bản sao Git đủ lịch sử và đã tải thẻ. Không dùng tại thời điểm chuẩn bị khi liên kết công khai vẫn phải chỉ phiên bản trước.

| Cây được kiểm | Kết quả |
|---|---|
| [Công bố ổn định](https://github.com/k4z3x0r/kazexor-patches/commit/ef22f7080dc7b5d7fc989199d8fb94431e6ad3de) | PASS với v1.159.0, SHA-256 MPP `ccfdcdca997fc664c22c11bc37744340394a0d35368c1dba0b834db155e5715b` |
| [Công bố thử](https://github.com/k4z3x0r/kazexor-patches/commit/edf1cfd549dc16ba209ba60e3d339ffe5399b456) | PASS với v1.159.0-dev.2, SHA-256 MPP `208c3e5ad3afd8a508c8811deabc03418d6e45e9306ff627c24293c31de83428` |
| [main lưu trữ](https://github.com/k4z3x0r/kazexor-patches/commit/a476c2e29164f793bc5274e04d3301a434c716ee) | FAIL khi so với v1.159.0. Hợp nhất #333 nhận liên kết dev.2 từ cha thứ hai. Cha thứ nhất giữ 1.159.0. Gradle và danh mục cũng ở dev.2, trạng thái ổn định còn ở 1.158.0 |
| [dev lưu trữ](https://github.com/k4z3x0r/kazexor-patches/commit/d822105c78cc3ae77fc285e6b88d436bd380d0f0) | FAIL khi so với v1.159.0-dev.2. Danh mục đã thu hẹp còn 115 mục, danh mục tại thẻ có 794 mục. Liên kết vẫn chỉ MPP của thẻ này |

So sánh số mục dựa trên danh mục Git, chưa đếm lại số bản vá thực thi bên trong MPP 1.x. Quy trình CI chạy hai trường hợp khớp, hai trường hợp phải bị từ chối và năm thay đổi đơn lẻ trên mỗi kênh. Các giá trị dự thảo và kênh ở phép thử ngoại tuyến là dữ liệu kiểm thử. Đã chạy riêng hai lần --live với thông tin thực. Không cập nhật nhánh công bố, thẻ hoặc tài sản.

```sh
python engineering/v2/verify_history.py
python engineering/v2/template_origins.py --tree CAY_GITHUB_JSON
python engineering/v2/release_pointer.py
python engineering/v2/release_pointer.py --live main ef22f7080dc7b5d7fc989199d8fb94431e6ad3de v1.159.0 patches-1.159.0.mpp
python engineering/v2/release_pointer.py --live dev edf1cfd549dc16ba209ba60e3d339ffe5399b456 v1.159.0-dev.2 patches-1.159.0-dev.2.mpp
```

Cây mẫu đầu vào lấy từ [GitHub Trees](https://api.github.com/repos/MorpheApp/morphe-patches-template/git/trees/2ec9a267f653095ecc41b9058766f904ad86c51e?recursive=1). CI dùng cây gốc được lưu cùng lịch sử và chỉ mục so sánh. Phép kiểm tra liên kết tải là bước độc lập bên cạnh việc xác minh chữ ký, chứng thực, nội dung thực thi và thử thiết bị.
