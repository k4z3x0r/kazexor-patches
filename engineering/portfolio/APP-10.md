# APP-10 · InShot · Keep export dimensions visible

R-10 · `codex/v2-app-10` · `task-app-10` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.camerasideas.instashot) xác nhận `com.camerasideas.instashot` cho phép tùy chỉnh độ phân giải xuất. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) có dòng phiên bản 2.262.1562. Đối chiếu các vấn đề và bình luận theo trang chưa cho thấy lỗi cắt nhãn. [23 danh mục đã phát hành](inventory.json) không xác nhận tương thích hiện nay. Thiếu [APK gốc](local-inputs.json).

## Đối chiếu con số với tệp thật

- [Đề xuất](README.md) chỉ áp dụng nếu bộ chọn gốc hiển thị cả hai chiều. Trên thiết bị thử riêng và bản gốc đã xác minh, dùng đoạn phim tự tạo có dấu định hướng ở góc. Thử khung ngang 16:9, dọc 9:16 và vuông với tùy chọn có sẵn. Không thêm độ phân giải, thay hạn mức hay mở khóa tùy chọn.
- Ghi riêng hai chiều, tỷ lệ, hướng và cỡ chữ 100% hoặc 200%. So khung hình hiển thị sau khi áp dụng thông tin xoay của tệp với lựa chọn trước khi xuất. Kiểm tra dấu ở góc để phân biệt đổi chiều với cắt hình. Hủy xuất phải giữ nguyên dự án thử.
- Nếu số chỉ bị che ở cửa sổ hẹp, thử bố cục XML dành riêng trên mẫu tự tạo. Từ chối kiểu dùng chung, giá trị có một chiều, hàng lặp mơ hồ hoặc nhãn do bộ kết xuất tự vẽ. Hai lần áp dụng phải giữ nguyên mã lựa chọn và cùng bố cục. So sánh bản gốc, đối chứng ký lại và ứng viên. Dừng nếu bản gốc đã hiển thị đầy đủ.
