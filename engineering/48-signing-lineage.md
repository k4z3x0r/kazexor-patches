# Đối chiếu lịch sử ký theo từng phần APK

Ngày 19/12/2026 UTC. Tại 6d425eb8, cả 25 tệp của 7 ứng dụng có hai khoảng API đều qua xác minh v3 và v3.1 bằng Android Build Tools 36.0.0. Mỗi phần có cùng lịch sử với base của ứng dụng tương ứng. Các tiền tố dưới đây dùng để đọc nhanh, [bản ghi đầy đủ](portfolio/verified-inputs.json) lưu SHA-256 của từng phần và toàn bộ chứng thư.

| Mã | Gói | Số APK | Thứ tự chứng thư từ cũ tới mới |
|---|---|---:|---|
| APP-15 | com.facebook.katana | 6 | e3f9e1e0cf99 → 911d60444608 |
| APP-17 | com.facebook.orca | 1 | e3f9e1e0cf99 → 911d60444608 |
| APP-18 | com.google.android.apps.maps | 4 | f0fd6c5b410f → 7ce83c1b71f3 |
| APP-19 | com.google.android.apps.photos | 5 | 3d7a1223019a → 5aad2bee6db9 |
| APP-27 | com.instagram.android | 2 | 5f3e50f43558 → 3a10c50c18ba |
| APP-28 | com.instagram.barcelona | 3 | 5367570bad48 → 8f38da6b4dc3 |
| APP-34 | com.netflix.mediaclient | 4 | 363863596ea9 → 280bf00d987a → 86e17577ebe9 |

[Quy trình đối chiếu](../scripts/verify_portfolio_apks.py) yêu cầu lệnh `apksigner verify --verbose --print-certs` thành công trước khi đọc `apksigner lineage --in APK --print-certs`. Đầu chuỗi phải khớp chứng thư API 24–32 và có trong [khai báo của nhà phát hành](portfolio/publisher-links.json). Cuối chuỗi phải khớp chứng thư API 33 trở lên. Các khoảng này mô tả chữ ký, không xác nhận phiên bản Android tối thiểu để chạy ứng dụng. Kiểm tra riêng từng phần, không lấy chứng thư đóng dấu nguồn thay cho người ký. CI kiểm tra bản ghi ghim, không có APK để xác minh lại chữ ký.

Bốn bộ Meta đã khớp trực tiếp cả hai chứng thư. Maps, Photos và Netflix có bằng chứng liên tục từ khóa đã công bố đến khóa mới. Riêng Netflix còn có một khóa trung gian không hiện trong hai dòng người ký theo API. Giữ nguyên phép so trực tiếp [14/18](47-publisher-links.md) vì ba website chưa liệt kê đủ khóa. WARP chỉ có một người ký quan sát được và chưa có nguồn đối chiếu. Không thay quyết định phân phối hoặc kết quả nghiệm thu thiết bị.
