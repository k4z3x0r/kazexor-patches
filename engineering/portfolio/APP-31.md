# APP-31 · Candy Crush Saga · Distinguish exit from resume

R-31 · `codex/v2-app-31` · `task-app-31` · `c4106b29`. **BLOCKED** cho triển khai. [Sổ đầu vào](local-inputs.json) chưa có `com.king.candycrushsaga` của [King](https://play.google.com/store/apps/details?id=com.king.candycrushsaga).

[22 danh mục phát hành](inventory.json) và [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) có thông tin lịch sử, gồm phiên bản 1.342.2.4 trong báo cáo theo dõi. Bình luận lưu trữ báo cáo không xác nhận bấm nhầm. [Trao đổi trên diễn đàn King](https://community.king.com/en/candy-crush-saga/discussion/comment/1265854) từng ghi nhận việc thoát màn có thể mất lượt. Đây là lý do chỉ đo đường tiếp tục chơi, chưa xác nhận quy tắc của bản hiện tại.

## Thử hộp tạm dừng

1. Trên thiết bị riêng và ván thử, kiểm tra hộp tạm dừng có thực sự chứa cả hai nút hay không. Đo khoảng cách giữa hai vùng chạm ở cỡ chữ nhỏ và lớn, không xác nhận thoát. Dừng [đề xuất](README.md) nếu không có nguy cơ chồng lấn hoặc giao diện do trò chơi tự vẽ.
2. Chỉ xét khoảng cách dọc của cặp nút riêng. Thử mẫu tổng hợp có bản dịch dài, chiều cao thấp và một nút bị ẩn. Từ chối nếu dùng chung với hộp mua hàng, che nút đóng hay thay đổi thứ tự tiêu điểm. Mô phỏng xác nhận thoát trên mẫu, giữ cả hai đường hủy và xác nhận.
3. **MANUAL_TEST_REQUIRED**. So sánh bản gốc, ký lại và ứng viên cùng màn chơi thử. Ba lần tạm dừng và tiếp tục phải quay về đúng bàn, không mất lượt, dùng vật phẩm hoặc mở cửa hàng. Giữ nguyên cảnh báo và cơ chế tính lượt. Chưa chạy trò chơi.
