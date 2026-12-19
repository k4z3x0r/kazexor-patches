# APP-58 · Twitch · Separate chat and stream volume

**BLOCKED** · R-58 · `codex/v2-app-58` · `task-app-58` · mốc `c4106b29`. [Twitch trên Google Play](https://play.google.com/store/apps/details?id=tv.twitch.android.app) dùng `tv.twitch.android.app`. [Lịch sử](inventory.json) có 22 danh mục phát hành. Chưa có [APK tương ứng](local-inputs.json). Rà vấn đề và bình luận theo Twitch chưa thấy báo cáo chạm nhầm âm lượng.

## Tách chức năng theo giao diện

[Hướng dẫn trò chuyện của Twitch](https://help.twitch.tv/s/article/chat-basics?language=en_US) xác nhận có trò chuyện trên ứng dụng di động. [Màn hình điều hành](https://help.twitch.tv/s/article/mod-view?language=en_US) có công cụ riêng. Chỉ xét người xem thông thường trên điện thoại nằm ngang. Chưa xác nhận có nút âm lượng của ứng dụng ngay cạnh nút trò chuyện. Thanh âm lượng Android xuất hiện sau khi bấm phím cứng nằm ngoài phạm vi.

## Tiêu chí kiểm tra

1. Trên thiết bị riêng mở luồng thử được phép, không truyền sang thiết bị khác. Quan sát lớp điều khiển khi hiện và sau khi tự ẩn. Nếu âm lượng chỉ do hệ thống quản lý hoặc hai nút không cùng xuất hiện, loại [đề xuất](README.md).
2. Thử ở mức tắt tiếng và mức thấp, cả hai hướng ngang. Mỗi lần mở và đóng trò chuyện, so riêng trạng thái tắt tiếng của trình phát, mức âm lượng phương tiện và trạng thái phát trước và sau. Không nhập tin nhắn, lưu tên người xem hoặc ghi nội dung phát.
3. Chỉ khi tái hiện được vùng chạm giao nhau, dựng mẫu ngoại tuyến có hai bộ đếm độc lập. Chạm giữa nút trò chuyện phải chỉ đổi một trạng thái, khoảng trống phải không kích hoạt nút nào. Từ chối bố cục dùng chung với chế độ điều hành hoặc cửa sổ nổi. Không đổi luồng, phím âm lượng hay hành vi tự ẩn. Chưa thử trên máy.
