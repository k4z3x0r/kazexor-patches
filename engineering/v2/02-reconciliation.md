# Đối chiếu sau khi cập nhật · 19/12/2026 UTC

## Bản phát hành lịch sử

Đã cập nhật đủ 373 mô tả theo chỉ đạo chủ kho. [Nhật ký có mã băm trước và sau](history/corrections.jsonl) ghi từng ID, thẻ, thời điểm và kết quả đọc lại. Đây là trạng thái mới hơn các khuyến nghị ban đầu trong [hồ sơ trước khi sửa](history/README.md) và [danh mục gốc](history/tags.jsonl).

Đối chiếu vòng hai qua API có phân trang xác nhận đủ 373 mô tả có đoạn đính chính và giữ nguyên toàn bộ nội dung gốc bên dưới. Không có yêu cầu ghi xung đột. Thẻ, tên, kiểu phát hành, thời điểm tạo và công bố, commit đích, ID, tên, kích thước, URL và digest của 373 tài sản đều giữ nguyên. Kiểm tra lại 378 tham chiếu Git từ xa trùng toàn bộ cặp thẻ và SHA. Không tải lại từng tệp lịch sử để băm độc lập. Bản ổn định mới nhất vẫn là v1.159.0.

Nếu cần đảo một đính chính, so sánh SHA-256 mô tả hiện tại với trường after. Tách đúng đoạn mở đầu đã thêm và kiểm tra phần gốc khớp before. Chỉ cập nhật trường body sau khi được chủ kho duyệt. Không ghi đè chỉnh sửa đồng thời.

## So sánh nguồn

[Đối chiếu 24 cây Git công khai](history/trees.json) theo commit tìm được 26 mã đối tượng trùng trên 65 dòng của hai cây main và dev. Bao gồm mẫu dựng, thông báo, tài nguyên ứng dụng và 15 đường dẫn biểu tượng Zalo trong ba bộ glitch, nature, pixel. Có đối tượng trùng với cây Nezumi-2711 và bearinmindcat. Trùng tuyệt đối không tự xác định ai đã tạo trước. Không mang các biểu tượng đó sang v2. Không tìm được đối tượng Kotlin, Java hoặc C++ trùng nguyên vẹn trong phạm vi này. Kiểm tra theo dòng ở [báo cáo Zalo](history/comparison.json) cho thấy vì sao không thể suy ra tính nguyên gốc từ việc khác mã băm.

## Bản thử

Mã thử ở [v2](../../v2/README.md), tách khỏi danh mục phân phối 1.x. Kiểm thử tại máy với bộ nhớ đệm mới đã phát hiện thêm 7 tệp mô tả phụ thuộc so với lần dựng ban đầu. Đối chiếu độc lập cả bảy SHA-256 với Maven Central trước khi bổ sung vào danh sách kiểm tra. Giữ toàn bộ mã băm trước đó. [Lần CI đầu](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50417908663) dừng khi thiếu 5 trong 7 tệp ở bước phân giải phụ thuộc.

Kết quả dựng lặp tại máy cho cùng gói SHA-256 `2659d491a512a6083c85fc2c58f342113c7f76312ce3bea7f5ebc86c9dee1c94`. Zalo tự thoát sau khi ký thử, kể cả ở nhóm đối chứng chỉ ký lại. Locket còn cần kiểm thử tương tác. Không đủ điều kiện thay cây hoạt động, hợp nhất hay công bố v2. Xem [báo cáo](../../v2/docs/REBUILD_REPORT.md).
