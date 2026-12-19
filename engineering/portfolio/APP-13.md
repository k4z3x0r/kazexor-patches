# APP-13 · Discord · Separate mute and disconnect

R-13 · `codex/v2-app-13` · `task-app-13` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.discord) nhận diện `com.discord`. [Discord](https://support.discord.com/hc/en-us/articles/360045138471-Discord-Voice-and-Video-Troubleshooting-Guide) phân biệt trạng thái tắt mic và tắt âm thanh. Tài liệu chưa xác nhận hai nút tắt mic và rời cuộc gọi luôn cùng hiện ở thanh thu gọn. [Sổ đầu vào](local-inputs.json) thiếu bộ gốc để đo.

## Ranh giới kiểm thử cuộc gọi

Các báo cáo và bình luận [#26](https://github.com/k4z3x0r/kazexor-patches/issues/26) nói về dừng ứng dụng sau khi vá, [#42](https://github.com/k4z3x0r/kazexor-patches/issues/42), [#43](https://github.com/k4z3x0r/kazexor-patches/issues/43) và [#44](https://github.com/k4z3x0r/kazexor-patches/issues/44) về kết nối, [#48](https://github.com/k4z3x0r/kazexor-patches/issues/48) về tùy chỉnh giao diện. Chưa báo cáo nào trong nhóm xác nhận lỗi chạm nhầm. Không khôi phục bộ cũ trong [42 danh mục lịch sử](inventory.json).

1. [Đề xuất](README.md) cần thiết bị riêng, tài khoản thử, kênh thoại trống được phép và mạng ổn định. Không gọi người khác, ghi âm, ghi tên kênh hoặc thay quyền. Dừng khi gặp lỗi kết nối hoặc thiếu một trong hai nút.
2. Đo vùng nhận chạm thực ở màn hình hẹp, hai hướng chữ và cỡ hiển thị lớn. Thử tâm và mép trong từng nút. Tắt mic phải giữ kết nối và đổi đúng chỉ báo mic. Rời kênh chỉ xảy ra khi chọn rời. TalkBack đi riêng từng nút theo đúng thứ tự.
3. Chỉ xét khoảng cách XML khi tái hiện vùng chạm chồng nhau. Từ chối thanh dùng chung, nút động, hoặc bố cục đẩy hành động khác ra ngoài. Kiểm thử lặp trên mẫu tự tạo phải giữ nguyên liên kết hành động và kích thước vùng chạm. So sánh bản gốc, đối chứng ký lại và ứng viên trước khi xét hỗ trợ.
