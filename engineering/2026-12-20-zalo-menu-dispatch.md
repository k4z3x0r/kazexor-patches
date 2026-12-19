# Zalo 26.12.02 — đường nhấn trực tiếp trong menu tin nhắn

Liên quan #314 và một phần #343. Bản gốc 261202901 có hai đường nhận thao tác. Khi nhấn trực tiếp, đối số cuối là nguồn hành động dạng chuỗi. Đường này bỏ qua hàm nhận phiên trò chuyện đã được nối trước đó. Bản sửa đọc trường phiên theo kiểu lấy từ hàm dựng menu. Giữ xử lý gốc cho mã không nhận diện và để bên gọi tự đóng menu đúng một lần.

- PASS — Gradle kiểm thử Zalo, patches, buildAndroid và checkAndroidApi. Kiểm thử hồi quy dùng dữ liệu tổng hợp.
- PASS — Morphe đối chiếu đủ 60 tên mặc định với danh mục. Kiểm tra DEX sau vá thấy đúng một lời gọi handleRowClick và một handleClick trong MessageContextMenuView.
- PASS khởi động — thêm Side-by-side app clone, 61 bản vá. Chữ ký thử v3 hợp lệ. Trên 22081212G API 35, khởi động nguội 1344 ms, cùng tiến trình qua sáu lần lấy mẫu cách nhau 5 giây. Đã đối chiếu SHA-256 trước khi gỡ bản thử.
- MANUAL_TEST_REQUIRED — thử dịch và đánh dấu trong hội thoại thử nghiệm, kiểm tra màu sáng/tối, thao tác gốc và việc đóng menu trên MagicOS Android 17. Không dùng tài khoản cá nhân. Các lỗi menu hội thoại, chữ đầu và biểu tượng trên tiêu đề trong #343 vẫn mở.
- NOT_RUN — chưa thử đường nhấn này trên 26.12.01.
