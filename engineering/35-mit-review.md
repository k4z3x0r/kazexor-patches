# Đối chiếu toàn văn thông báo MIT trong nguồn 1.x

Ngày 19/12/2026 UTC. [Bảng theo từng thẻ](historical-mit.tsv) bổ sung cho [đối chiếu GitHub](history-reconciliation.md). Đã duyệt 849.250 lượt tệp ở 378 cây nguồn, gồm 18.725 đối tượng Git có nội dung khác nhau. Không chạy mã của các bản cũ. Chạy lại tại kho có đủ lịch sử bằng lệnh sau.

```sh
python engineering/v2/mit_history.py
```

[Công cụ](v2/mit_history.py) dùng git ls-tree và git cat-file, so riêng dòng bản quyền, phần cấp quyền tới hết miễn trừ trách nhiệm và sự hiện diện cùng tệp. Dùng mẫu [pandadog](v2/history/pandadog-MIT.txt), bỏ dấu câu, khoảng trắng, ký hiệu chú thích và chuẩn hóa hoa thường ASCII. Chỉ xét chuỗi có từ khóa pandadog hoặc permission. Không nhận diện mọi biến thể văn bản, bản dịch hoặc dữ liệu nén. Cột tên tệp thông báo trong MPP lấy từ sổ tài sản đã ghim, không phải kết quả quét lại toàn bộ tệp nhị phân.

| Nhóm | Kết quả |
|---|---|
| 125 bản CREDIT_REVIEW | Có tệp chứa cả dòng bản quyền và toàn văn theo phép so trên. Giữ ghi nhận đường dẫn nguồn trung gian. |
| 248 bản MIT_REVIEW | Cả NOTICE và THIRD_PARTY_NOTICES.md ghi dòng bản quyền, không thấy toàn văn khớp trong cây Git. Không thấy đường dẫn thông báo trong chỉ mục MPP tương ứng. |
| 5 thẻ không có release | 2 cây có đủ hai phần trong cùng tệp, 3 cây cần rà tiếp. |

Các kết quả trên không xác nhận mức độ sử dụng mã, không kết luận vi phạm, không cho phép phân phối lại. Bảo lưu lịch sử. Điều tra riêng phạm vi thành phần và thông báo thực tế đi kèm từng tài sản trước khi đề nghị phân phối. Ghi chú trên GitHub không thay thế thông báo cần đi kèm mã hoặc gói.

## Dự thảo bổ sung để chủ dự án xem xét

Với 248 bản MIT_REVIEW, kiểm tra lại ID và băm mô tả trước khi thay đổi. Giữ toàn bộ ghi nhận cũ, bổ sung đoạn về nguồn trung gian và rút khẳng định thay thế hoàn toàn theo [dự thảo trước](history-reconciliation.md), sau đó kèm nguyên văn dưới đây. Chưa gửi hay đăng.

```text
MIT License

Copyright (c) 2025-2026 pandadog

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
