# APP-30 · Subway Surfers · Enlarge the pause target

**BLOCKED** · R-30 · `codex/v2-app-30` · `task-app-30` · `c4106b29`. Chưa có [APK gốc](local-inputs.json) cho `com.kiloo.subwaysurf`.

[Trang trò chơi](https://play.google.com/store/apps/details?id=com.kiloo.subwaysurf) ghi SYBO Games. [Hướng dẫn SYBO](https://sybo.helpshift.com/hc/en/5-subway-surfers/faq/205-basics/) nêu thao tác vuốt ngang, vuốt dọc và chạm hai lần. Không có thông tin về vùng nhận chạm tạm dừng. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) và bình luận chỉ cho biết dữ liệu theo dõi phiên bản 3.72.20 đã được lưu trữ. [22 danh mục cũ](inventory.json) không xác nhận lỗi chạm.

## Điều kiện dừng và nghiệm thu

- Trước khi cân nhắc [đề xuất](README.md), đo trên điện thoại riêng bằng thao tác tay với bản gốc đã xác minh. Chạm giữa nút và sát bốn cạnh, lặp ba lần mỗi điểm ở hai tỷ lệ màn hình. Ghi số lần trượt và vị trí tương đối. Dừng nếu đã đủ dễ chạm, không có phần trống an toàn hoặc nút thuộc bề mặt kết xuất trò chơi.
- Chỉ xét vùng đệm của điều khiển Android độc lập. Trên mẫu có vùng chơi sát cạnh, từ chối mọi mở rộng chồng lấn. Không can thiệp xử lý cử chỉ, thời gian, điểm, vật phẩm hay kết quả chơi.
- **MANUAL_TEST_REQUIRED**. So với bản gốc và đối chứng ký lại, số lần chạm trượt phải giảm. Mỗi lượt tạm dừng và tiếp tục giữ đúng trạng thái theo bản gốc. Vuốt đi ngang và dọc ngay ngoài viền không được gây tạm dừng. Không dùng tài khoản cá nhân hay tiêu vật phẩm. Chưa thử trò chơi.
