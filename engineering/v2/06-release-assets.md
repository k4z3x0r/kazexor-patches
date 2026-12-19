# Kiểm tra tài sản phát hành 1.x · 19/12/2026 UTC

Đã đọc 373 tệp MPP từ 373 bản phát hành trên GitHub, tổng cộng 8.357.700.579 byte. Cả 373 khớp SHA-256 và kích thước do GitHub công bố, khớp trường Version với thẻ và qua kiểm tra CRC từng mục ZIP. Năm thẻ còn lại không có bản phát hành trong ảnh chụp. Không thay hoặc chạy các tệp.

[Chỉ mục nhị phân](history/assets.jsonl) dùng cùng khóa thẻ và commit như [chỉ mục lịch sử](history/tags.jsonl). Có 4.471 lượt tệp MPE, 4.093 mã băm khác nhau và 58 đường dẫn phân biệt. Không dùng số tệp mở rộng để đếm ứng dụng hoặc tính năng. Có 113 gói chứa đường dẫn `car-app-ports/LICENSE.androidx-car-app.txt`. Bộ lọc tên LICENSE, NOTICE và COPYING không thấy đường dẫn phù hợp trong 260 gói kia. Việc này không xác định nội dung từng MPE, tình trạng tuân thủ giấy phép hoặc tác giả.

[Trình kiểm tra](release_inventory.py) mặc định chỉ so chỉ mục ngoại tuyến, bao gồm mã băm chuẩn hóa của toàn bộ kết quả. Dùng thư mục mới trống để kiểm tra độc lập qua mạng. Công cụ sử dụng lại các biên bản đã có trong thư mục đích nếu tiếp tục sau gián đoạn. Cần Python 3.12 và curl. Chỉ gửi yêu cầu tải xuống công khai.

```sh
python engineering/v2/release_inventory.py
python engineering/v2/release_inventory.py --download-to /path/to/empty-directory
```

[Đính chính](02-reconciliation.md) áp dụng cho mô tả, không thay đổi byte của tài sản đã xuất bản. Không dùng dấu kiểm toàn vẹn để xác nhận nguồn gốc hoặc an toàn thực thi.
