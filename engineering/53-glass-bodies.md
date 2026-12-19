# Đối chiếu phần thân phương thức LiquidGlassView

Ngày 19/12/2026 UTC. **PASS** cho phép so văn bản và cú pháp trên 374 bản phát hành. **MANUAL_TEST_REQUIRED** cho đánh giá phạm vi sử dụng và thông báo cần đi kèm. Không thay đổi mã ứng dụng, thẻ hoặc tệp phát hành.

[Đối chiếu DEX](52-glass-classes.md) xác nhận lớp được đóng gói. [Sổ kết quả nguồn](glass-bodies.tsv) tách tiếp phần khai báo và phần thân phương thức trong chín đối tượng Git. Mỗi hàng ứng với một đối tượng và một nhóm duyệt. Đối tượng ae5f6f6a xuất hiện trong ba bản CREDIT_REVIEW và một bản FOLLOWUP nên có hai hàng. Mỗi thẻ được tính một lần.

## Diễn giải 29 dòng

Bốn đối tượng thuộc 248 bản MIT_REVIEW và đối tượng ae5f6f6a đều có **cùng tập 29 dòng khác nhau** khi so với mốc nhập 0ddfa4201cfbf4e9a3bbaa48fc1bbe0068350655 bằng [hàm significant](v2/compare_sources.py). Có 30 vị trí trong tệp lúc nhập vì một điều kiện kiểm tra kích thước lặp hai lần. Khi phân loại tại mốc nhập, 23 dòng bắt đầu bằng public hoặc protected, gồm khai báo lớp, hàm tạo và phương thức. Sáu dòng còn lại gồm hai lời gọi lớp cha, hai điều kiện, một dòng mở khối chọn sự kiện chạm và một dòng thiết lập đường viền. Các vị trí tương ứng trong bản nhập là 134, 245, 272, 289, 296, 305 và 405.

[Phép so cú pháp](v2/GlassBodyAudit.java) phát hiện đúng một thân phương thức trùng hoàn toàn sau khi JDK in lại cây cú pháp ở mỗi bản trong nhóm này. Đó là onLayout, gồm hai câu lệnh cấp ngoài cùng. Phương thức gọi lớp cha rồi yêu cầu vẽ lại khi bố cục thay đổi. Câu lệnh thứ hai ngắn hơn ngưỡng 32 ký tự của phép so dòng. Hai phép đo không thể thay thế nhau.

| Nhóm trong 374 bản | Số bản | Số thân trùng khác nhau trên mỗi bản so với lúc nhập |
|---|---:|---:|
| CREDIT_REVIEW, cùng đối tượng lúc nhập | 109 | 35 |
| CREDIT_REVIEW, ba đối tượng khác còn 146–148 dòng chung | 13 | 32–33 |
| CREDIT_REVIEW, đối tượng ae5f6f6a | 3 | 1 |
| MIT_REVIEW | 248 | 1 |
| FOLLOWUP | 1 | 1 |

## Phạm vi

Chạy `python -X utf8 engineering/v2/glass_bodies.py` với JDK 21 tại kho đầy đủ lịch sử. [Công cụ](v2/glass_bodies.py) lấy đối tượng nguồn theo [danh mục đã kiểm tra](glass-classes.tsv) và [sổ đối chiếu](history-reconciliation.tsv). Chỉ gọi JavacTask.parse với xử lý chú thích tắt. Không biên dịch hoặc thực thi mã lịch sử. Xét cả hàm tạo, phương thức lớp lồng và lớp ẩn danh. Bỏ phần thân trống. So chuỗi in lại của nguyên khối và số câu lệnh cấp ngoài cùng, không dùng tên phương thức làm điều kiện. Kiểm thử tích hợp kiểm tra đổi tên, khoảng trắng, chú thích, thay đổi một lời gọi và đối chiếu với chính đầu vào.

Kết quả không bao phủ các đoạn ngắn trong thân đã sửa, mã chuyển sang tệp khác, đổi tên biến, tương đương hành vi hoặc ánh xạ chính xác từ nguồn sang từng lệnh DEX. Không dùng số dòng hoặc số phương thức làm ngưỡng kết luận quyền tác giả. Giữ [dự thảo bổ sung MIT](35-mit-review.md) để chủ dự án duyệt. Không suy diễn rằng 29 dòng là 29 dòng thuật toán sao chép.

## Câu đề xuất bổ sung cho 248 bản

> Trong tệp LiquidGlassView.java, 23 trong 29 dòng chung khác nhau với bản lúc nhập là khai báo. Khi so toàn bộ thân phương thức sau chuẩn hóa cú pháp, chúng tôi ghi nhận một phần thân trùng gồm hai câu lệnh trong onLayout. Phép so này chỉ áp dụng cho tệp đã nêu và không xác định phạm vi quyền sử dụng mã.
