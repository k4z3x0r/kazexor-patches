# Zalo 26.12.02 · Đối chứng giữ vị trí dữ liệu

**BLOCKED**. Ngày 19/12/2026 UTC, mã đo tại ad583166. [Biên bản](zalo-api34-preserved.json) loại trừ việc dịch chuyển các mục ZIP chung như một điều kiện cần để tái hiện hiện tượng tự thoát. Chưa xác định nguyên nhân nội bộ hoặc chứng minh chỉ chứng thư gây ra lỗi.

## Chuẩn bị và kiểm tra

1. Kiểm tra ba phần gốc theo [sổ đầu vào](../docs/compatibility/stock.json). Dùng Build Tools 36.0.0, căn chỉnh bằng `zipalign -p 4` vào thư mục thử riêng rồi ký bằng khóa thử cục bộ. Không thay tệp gốc. Lượt ký mặc định tái tạo đúng ba SHA-256 đã cài ở [lượt trước](zalo-api34-timed.json).
2. Trên bản sao của cùng đầu vào đã căn chỉnh, ký bằng cùng khóa thử với tùy chọn `apksigner sign --alignment-preserved true`. Xác minh từng tệp bằng `apksigner verify --print-certs` và `zipalign -c -p 4`. Giữ nguyên mã gói. Không thay XML, DEX, thư viện hoặc nhánh xử lý trong ứng dụng.
3. Đối chiếu danh sách từng mục ZIP, từ chối tên trùng. So nội dung giải nén, phương thức nén và vị trí tiêu đề cục bộ từng mục chung. Mục cuối bản gốc là stamp-cert-sha256. So trực tiếp từ byte đầu đến ngay trước tiêu đề mục này với cùng phạm vi trên bản ký thử, lưu thêm SHA-256 của hai đoạn. Các đoạn trùng từng byte. Không tuyên bố hai APK trùng toàn bộ. Bản ký thử thiếu mục dấu nguồn và có thêm ba mục ký trong META-INF. Khối ký và phần cuối kho nén nằm ngoài phép so đoạn đầu.

| Phần | Mục chung | Đổi vị trí khi ký mặc định | Đổi vị trí khi giữ căn chỉnh | Byte đầu trùng |
|---|---:|---:|---:|---:|
| base | 10.299 | 10.290 | 0 | 76.094.305 |
| arm64-v8a | 41 | 0 | 0 | 70.685.392 |
| xxhdpi | 632 | 630 | 0 | 2.730.736 |

## Kết quả trên máy ảo mới

Cài ba phần bằng install-multiple trên AVD Pixel 6 Google Play Android 14 mới. Xác minh SHA-256 từng tệp đã cài, chờ ổn định 30 giây, kiểm tra không có hồ sơ thoát ban đầu. Dùng [bộ đo](../scripts/observe_zalo_isolated.py) với danh sách băm của bộ mới, mở một lần. Bắt đầu truy vấn sau 3.000, 7.006 và 15.000 ms. Cả ba lần đều có tiến trình và hoạt động tiền cảnh. Android vẫn ghi 16 bản ghi EXIT_SELF mã 0. Bộ lọc theo PID đếm 18 dòng System.exit. Hai số lấy từ hai nguồn ở thời điểm khác nhau, không phải số thao tác mở ứng dụng. Xác minh lại băm, gỡ bộ thử và tắt máy ảo đó.

Trong [phép đo trước](40-timed-observations.md), ứng dụng gốc không có bản ghi thoát, đối chứng mặc định và ứng viên đều có 16. Cả hai cách ký thử tái hiện lỗi trước khi có thể nghiệm thu bảng chia sẻ. Chưa tách riêng thay đổi chứng thư, dấu nguồn và phần cuối tệp. Không thay kiểm tra bảo mật. Không áp dụng kết luận cho máy thật hoặc phiên bản khác.
