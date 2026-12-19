# APP-39 · Pinterest · Reveal board names before saving

**BLOCKED** · R-39 · `codex/v2-app-39` · `task-app-39` · `c4106b29`. [Google Play](https://play.google.com/store/apps/details?id=com.pinterest) định danh `com.pinterest`. [Sổ lịch sử](inventory.json) ghi 21 danh mục phát hành. [Đầu vào](local-inputs.json) chưa có bộ APK này.

[Hướng dẫn lưu ghim](https://help.pinterest.com/en/article/save-pins-on-pinterest) mô tả chọn bảng đích. [Tài liệu về bảng riêng tư](https://help.pinterest.com/en/article/secret-boards) giới hạn người xem ở chủ bảng và người được mời. Không suy ra mọi hàng đều có biểu tượng khóa hoặc chạm vào hàng chỉ mở bản xem trước. Lọc Pinterest trong vấn đề mở, đóng và bình luận chưa thấy báo cáo chọn sai bảng do mất hậu tố.

## Thử mà không lưu ghim

1. **MANUAL_TEST_REQUIRED** trên thiết bị riêng với hai bảng thử sẵn có, cùng tiền tố dài nhưng khác phần cuối và quyền xem. Mở bộ chọn trên bản gốc đã kiểm tra, chỉ cuộn rồi quay lại. Nếu thao tác mở có thể tự lưu, dừng thử trực tiếp. Không chọn bảng, tạo bảng, mời người khác hoặc thay quyền.
2. Chỉ xét [đề xuất](README.md) khi một dòng thực sự che phần phân biệt và hai dòng giải quyết được. Mẫu ngoại tuyến gồm tên ngắn, tên dài, hàng có chỉ báo riêng tư, hàng tạo bảng và mục con. Từ chối khi chiều cao cố định cắt dòng hai hoặc tài nguyên được dùng cho danh sách khác.
3. So sánh gốc, ký lại và ứng viên khi chữ lớn và màn hình hẹp. Phải đọc được hai hậu tố, giữ nguyên dấu riêng tư, vị trí tương đối và thứ tự TalkBack. Cuộn đi rồi trở lại không được mang nhãn hoặc biểu tượng của hàng khác. Hủy phải giữ nguyên số ghim của cả hai bảng. Chưa chạy ứng dụng.
