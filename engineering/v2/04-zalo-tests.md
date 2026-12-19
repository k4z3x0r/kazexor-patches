# Ghi nhận bổ sung cho bộ kiểm thử Zalo 1.x

Ghi nhận [Nezumi-2711 và những người đóng góp](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f/extensions/extension/src/test/java/app/template/extension/zalo) cho 25 tệp kiểm thử Zalo trong [lần nhập 05/12/2026 UTC](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2cc676d002cdfe096ace9eda07d65f0579). Bản đối chiếu có trước lần nhập hơn 11 giờ. Giữ [thông báo gốc](history/nezumi-20261205-NOTICE.txt), gồm ghi nhận zeldrisho và QWEA0/pandadog. [Giấy phép của cây nguồn](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/LICENSE) là văn bản GPLv3. Chưa suy rộng quyền dùng phiên bản mới hơn cho từng tệp.

[Chỉ mục](history/zalo-test-origins.json) ghi đường dẫn và mã đối tượng ở hai kho. Đã kiểm tra các mã đối tượng với cây Git của nguồn. Sau chuyển tên gói app.template.extension sang app.zaxor.extension và chuẩn hóa xuống dòng, 19 tệp khớp toàn bộ. Sáu tệp còn lại có các đoạn khớp theo thứ tự như sau.

| Tệp | Dòng khớp | Dòng ở nguồn | Dòng lúc nhập |
|---|---:|---:|---:|
| AttributionTest.java | 117 | 120 | 120 |
| ExportSummaryTest.java | 141 | 151 | 151 |
| LogLineTest.java | 73 | 74 | 74 |
| PatchTest.java | 82 | 85 | 85 |
| SettingsLabelTest.java | 61 | 63 | 68 |
| RolledDeadlineTest.java | 45 | 46 | 46 |

Mỗi tệp có mặt trên 378 thẻ và hai đầu nhánh đã lưu. Trong trường tags, khóa số là vị trí từ 0 trong danh sách files và giá trị là mã đối tượng khác phiên bản nhập. Khóa vắng mặt có nghĩa là giữ nguyên. Cả main và dev đều có 9 tệp sửa tiếp sau lần nhập. Các bản sửa này vẫn giữ 42–213 dòng mỗi tệp từ lần nhập.

Đã chuyển 50 lượt tệp từ UNVERIFIED sang UPSTREAM_DERIVED trong [chỉ mục truy vết](history/lineage.jsonl). Tổng mới là 469 lượt dẫn xuất, 498 lượt tự sinh, 2 lượt phụ thuộc và 3.646 lượt chưa đủ căn cứ. Trong 469 lượt dẫn xuất có 419 lượt còn dựa vào phân loại sơ bộ. [Báo cáo trước](03-lineage.md) lưu số liệu lúc chưa rà bộ kiểm thử.

[Trình đối chiếu](test_origins.py) chạy ngoại tuyến với lịch sử Git đầy đủ. Để kiểm chứng cả nguồn, dùng tùy chọn `--archive` với [gói nguồn đã ghim commit](https://codeload.github.com/Nezumi-2711/morphe-patches/zip/10a2e2032c0407a5118af7db40b1a570fe12828f). Không giải nén hoặc chạy bộ kiểm thử bên ngoài. Các tệp này chỉ thuộc cây 1.x. Chưa xác nhận chúng được đóng vào bất kỳ gói nhị phân nào. Không thay nội dung lịch sử, mô tả công khai hoặc tệp phát hành trong lần rà soát này.
