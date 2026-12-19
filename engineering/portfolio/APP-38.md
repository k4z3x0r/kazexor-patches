# APP-38 · Picsart · Keep brush size labels clear

R-38 · `codex/v2-app-38` · `task-app-38` · `c4106b29`. **BLOCKED** cho `com.picsart.studio` do [thiếu APK](local-inputs.json). [Lịch sử](inventory.json) có 22 danh mục.

[Trang Android](https://play.google.com/store/apps/details?id=com.picsart.studio) xác định đúng sản phẩm. [Bài hướng dẫn vẽ cũ của Picsart](https://picsart.com/blog/step-by-step-tutorial-how-to-draw-lighthouse-with-picsart/) đề cập cọ và độ mờ, chưa chứng minh có nhãn số cỡ cọ trên Android hiện hành. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) ghi phiên bản 31.2.6, các bình luận lưu trữ báo cáo không cho biết ngón tay có che nhãn hay không.

## Phép đo trên ảnh tự tạo

- Dùng nền trắng, một loại cọ cơ bản, cùng màu và độ mờ. Trên bản gốc đã xác minh, thử cả hai tay, dừng ở đầu, giữa và cuối thanh. Đếm số vị trí không đọc được trị số khi còn giữ ngón tay. Nếu nhãn đã rõ hoặc không có trị số thì dừng [đề xuất](README.md).
- Chỉ xét đổi vị trí nhãn hiện hữu khi tách được khỏi thanh độ mờ và độ cứng. Thử mẫu số nhiều chữ số, phông 200% và hướng chữ đảo. Không thu hẹp đường trượt, che vùng vẽ hoặc thay giới hạn, bước tăng và cách làm tròn. Từ chối lớp vẽ động.
- **MANUAL_TEST_REQUIRED**. So gốc, ký lại và ứng viên trên điện thoại riêng. Đọc được cả ba mức khi kéo, nét thử cùng mức có cùng độ rộng như gốc, hoàn tác xóa đúng nét cuối. Không dùng ảnh thật hoặc tải ảnh lên. Chưa có kết quả thiết bị.
