# Truy vết hai cây mã 1.x · 19/12/2026 UTC

[Chỉ mục bổ sung](history/lineage.jsonl) giữ khóa ghép branch và path từ [hồ sơ ban đầu](history/files.jsonl). Từ bản sao Git đủ lịch sử và thẻ, chạy `python engineering/v2/verify_history.py`. Chương trình chỉ đọc Git, không biên dịch, nhập hoặc chạy mã cũ. Tùy chọn `--output` tạo một tệp mới để đối chiếu trước khi duyệt.

| Kiểm tra | Kết quả |
|---|---|
| Hai cây Git bảo toàn | 1.909 lượt trên dev và 2.706 lượt trên main, so đường dẫn, mã đối tượng, số byte và SHA-256 |
| Lịch sử | 1.583 commit và 378 thẻ đã lưu, nối đủ 373 bản phát hành với nhật ký đính chính theo ID, thẻ và SHA-256 mô tả gốc |
| Trùng nguyên tệp | 65 lượt có mã đối tượng khớp ít nhất một cây trong [24 cây đối chiếu](history/trees.json) |
| Dữ liệu tự sinh | 496 lượt gói nén và 2 danh mục. Mỗi gói khớp mã băm, độ dài nén, độ dài giải nén và toàn bộ chuỗi JSON rút gọn từ tệp ngôn ngữ tương ứng |
| Nguồn dẫn xuất | Giữ phân loại sơ bộ 419 lượt từ hồ sơ ban đầu. Cần rà soát mức độ sử dụng theo từng tác giả |
| Phụ thuộc | 2 lượt trình bao Gradle |
| Chưa xác minh | 3.696 lượt. Có lịch sử xuất hiện trong kho vẫn chưa đủ chứng minh tác giả |
| Khẳng định cần đọc trong ngữ cảnh | 490 lượt có dòng trùng mẫu tìm kiếm. Bao gồm trích dẫn, mã kiểm tra và cả lời đính chính |
| Locket | Trên cả hai nhánh, 7/7 khối Creative FX và 9/12 khối camera chỉ đánh dấu áp dụng. Không kết luận ba khối còn lại hoạt động hay không |

`firstPath` và `firstSnapshot` lần lượt là commit đầu tiên thấy đường dẫn và cặp đường dẫn với nội dung hiện tại khi duyệt ngược thứ tự tô pô từ từng đầu nhánh. So sánh hợp nhất theo cha thứ nhất, không suy diễn quan hệ đổi tên. Trật tự này không chứng minh thời điểm một tác giả bên ngoài tạo tệp. `matchingTrees` chỉ ra kho để tra mã đối tượng trong trees.json. `registrationOnly` đo phần thân trực tiếp, không đánh giá hành vi gián tiếp trong phần mở rộng. `claimReviewLines` đánh dấu dòng cần xem, không phải số lần vi phạm.

Đối chiếu ngoại tuyến dùng bản ghi sau khi đã [đọc lại từ GitHub](02-reconciliation.md). Không thực hiện yêu cầu sửa mô tả. Không chuyển mã hoặc gói ngôn ngữ 1.x vào thư mục triển khai.

## Trạng thái ứng dụng

[Báo cáo mới](../../v2/docs/REBUILD_REPORT.md) thay thế kết quả thử ban đầu. Dựng chuẩn UTC cho SHA-256 `2f1e702859d591cdbe9371932f5d5c6ba48498ea16c5098795e8def423a19948`. [Đối chứng Locket](../../v2/engineering/02-widget-launcher.md) thực hiện được thao tác thay đổi kích thước. Zalo vẫn tự thoát. [Báo cáo #343](https://github.com/k4z3x0r/kazexor-patches/issues/343) phản ánh các điều khiển Aurora phiên bản 1.x trên Android 17. Chưa tái hiện trong môi trường này. Không đóng vấn đề cũ dựa vào việc loại bỏ tính năng.
