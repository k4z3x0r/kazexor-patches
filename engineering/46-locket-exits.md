# Đếm bản ghi thoát của Locket trên Android 15

Ngày 19/12/2026 UTC. Nhóm 04 và 06. Tại 62045c17, bộ đo thời gian khởi động so tên nguyên nhân theo một số mẫu cố định. Mẫu thực tế `reason=4 (APP CRASH(EXCEPTION))` không khớp. Đã so hai cách đọc trên cùng đầu ra của `dumpsys activity exit-info com.locket.Locket` trên Xiaomi đã root, không mở lại ứng dụng hoặc thay đổi dữ liệu.

| Phép đối chiếu | Kết quả |
|---|---|
| Hồ sơ thoát còn lưu | 5, tất cả có mã 4 |
| Biểu thức cũ trong measure_locket.py | 0 |
| Bộ đọc tại 297c264d | 5 |

Đây là các lần lỗi khi [khôi phục ứng dụng chính thức](44-locket-widget-xiaomi.md). Không quy các lỗi đó cho APK vá. Không ghi nhật ký gốc, định danh máy hay nội dung mô tả.

Công cụ dùng mã 4, 5 và 6 theo [ApplicationExitInfo của Android](https://developer.android.com/reference/android/app/ApplicationExitInfo). Phép theo dõi kéo dài so cả thời điểm, tiến trình, PID và mã trong bộ nhớ để phát hiện thay thế bản ghi có cùng lý do. Không dùng riêng thứ tự danh sách. Nếu gặp bản ghi không tách được, dừng phép đo. Các bộ đếm phải là số nguyên, không nhận giá trị boolean.

Giữ nguyên số đo cũ. Giá trị 0 trong perf-stock và perf-patched là kết quả của bộ đọc trước, chưa đủ chứng minh không có sự cố. Không có nhật ký gốc của hai lượt đó để phân tích lại. Cần đo lại trên môi trường thử riêng trước khi dùng số đếm này cho nghiệm thu. Kiểm tra trước đăng nhập không thay thế phiên dài sau đăng nhập. Không thay MPP hay kết quả xác thực.
