# Locket 2.6.0 · Khởi động và bộ đếm hệ thống

**Cần điều tra thêm.** Trung vị thời gian khởi động lạnh của bản thử cao hơn bản gốc trong đợt này. Không đủ dữ liệu để quy nguyên nhân cho thay đổi XML hoặc kết luận hiệu năng tương đương.

| Chỉ số | [Bản gốc](perf-stock.json) | [Bản thử](perf-patched.json) |
|---|---:|---:|
| Thời gian ba lần khởi động lạnh (ms) | 4.607, 3.318, 2.217 | 7.172, 7.490, 3.599 |
| Trung vị khởi động (ms) | 3.318 | 7.172 |
| Trung vị bộ nhớ PSS (KiB) | 80.397 | 92.066 |
| Cửa sổ đo (giây) | 97,10 | 112,97 |
| Dữ liệu nhận theo UID (byte) | 59.807 | 77.838 |
| Dữ liệu gửi theo UID (byte) | 32.884 | 38.765 |
| Lần kiểm tra tiền cảnh sau khi mở lại | 12/12 | 12/12 |
| Bản ghi thoát do lỗi hoặc ANR mà bộ lọc phát hiện | 0 | 0 |

Ngày 19/12/2026 UTC. Hai máy ảo Pixel 6 trống, Android 15 API 35, 3.072 MiB và hai lõi mỗi máy, dùng cùng ảnh hệ thống có hỗ trợ ARM64. Hai lượt đo chạy lần lượt trên Windows. Không đăng nhập hoặc thêm widget trong bài thử khởi động. Bản gốc dùng bốn phần APK. Bản thử được gộp và ký riêng. Trạng thái khởi động trước đó và áp lực bộ nhớ máy chủ không được giữ đồng nhất. Cần lặp lại theo thứ tự đảo và dùng nhóm đối chứng gộp, ký lại nhưng không sửa XML để tách ảnh hưởng của cách đóng gói.

[Kịch bản đo](../scripts/measure_locket.py) kiểm tra tên máy, mã băm ứng dụng đã cài và ảnh hệ thống. Mở ứng dụng trước khi chạy trên máy ảo mới chuyên dùng để thử. Công cụ đặt lại thống kê pin trên máy ảo, buộc dừng và khởi động ba lần, đợi năm giây trước mỗi lần đọc PSS rồi về màn hình chính. Sau đó đưa ứng dụng trở lại tiền cảnh tối thiểu 60 giây. Lấy số liệu mạng từ các bộ đếm UID không gắn thẻ để tránh cộng trùng. Không thu gói tin, tên máy chủ hay dữ liệu tài khoản.

```sh
python scripts/measure_locket.py /path/to/adb emulator-5586 stock perf-stock.json
python scripts/measure_locket.py /path/to/adb emulator-5588 patched perf-patched.json
```

Hai cửa sổ đo dài khác nhau. Lưu lượng là tổng của ứng dụng và chưa xác định được nguyên nhân chênh lệch. Cả hai giá trị mô phỏng tiêu thụ pin đều là 0,0 mAh. Phép đo này không đủ độ phân giải để kết luận mức tiêu thụ thực. Hệ thống có thể không ghi sự cố không làm tiến trình thoát. Không dùng các mẫu ngắn để xác nhận độ ổn định dài hạn.

## Đo lại trên cùng máy ảo

[Sáu lượt đo](paired.json) dùng [hai gói gộp có cùng chữ ký thử](05-apk-comparison.md). Thứ tự là thử, đối chứng, đối chứng, thử, đối chứng, thử. [Kịch bản](../scripts/paired_locket.py) cài lại APK, mở một lần, về màn hình chính rồi buộc dừng để đo khởi động lạnh. Đọc PSS sau năm giây. Tất cả sáu lần đều xác nhận màn hình chính của ứng dụng ở tiền cảnh.

| Chỉ số | Đối chứng | Đã vá |
|---|---:|---:|
| Khởi động lạnh (ms) | 1.623, 1.628, 1.672 | 1.697, 1.466, 1.963 |
| Trung vị (ms) | 1.628 | 1.697 |
| Trung vị PSS (KiB) | 85.772 | 85.893 |

Chênh lệch trung vị còn 69 ms và 121 KiB. Máy chủ đồng thời kiểm tra tệp phát hành. Dữ liệu ứng dụng không được đặt lại giữa các lần cài. Ba mẫu mỗi nhóm chưa đủ để xác định tác động hay loại trừ hồi quy.

[Theo dõi riêng](../scripts/soak_locket.py) trước sáu lượt đo cho [21 mẫu trong 604,55 giây](soak-patched.json), PSS 80.296–84.129 KiB, năm lượt về màn hình chính và trở lại, cùng tiến trình, không thêm bản ghi thoát. Chưa đánh giá ANR dài hạn, nhận ảnh và đồng bộ sau đăng nhập.
