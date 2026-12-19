# APP-47 · VSCO · Highlight the selected preset

R-47, nhánh `codex/v2-app-47`, thư mục `task-app-47`, mốc `c4106b29`. **BLOCKED**. Gói [VSCO trên Android](https://play.google.com/store/apps/details?id=com.vsco.cam) là `com.vsco.cam`, có ở [21 danh mục phát hành](inventory.json). Chưa có [APK tương ứng](local-inputs.json). Tìm theo VSCO trong vấn đề và bình luận chưa thấy mô tả mất dấu lựa chọn.

## Trạng thái cần phân biệt

[VSCO mô tả bộ lọc](https://support.vsco.co/en/articles/12698476-using-and-managing-presets) có thể được đánh dấu yêu thích và được đề xuất cho ảnh đang mở. [Hướng dẫn sử dụng](https://support.vsco.co/en/articles/12698393-how-to-use-vsco) mô tả chạm để áp dụng. Chỉ xét bộ lọc đang áp dụng cho ảnh trong trình chỉnh sửa. Loại khỏi phạm vi mục yêu thích, đề xuất, quyền thành viên, màn hình chụp và video.

## Kiểm thử phân biệt

- Với ảnh màu tự tạo và hai bộ lọc dùng được, chuyển từ ảnh gốc sang A, sang B, cuộn cả hai ra khỏi màn hình rồi quay lại. Chỉ B còn viền lựa chọn. Khôi phục bản gốc, kiểm tra không còn viền trên A và B, không xuất hoặc chia sẻ ảnh.
- Ghi nhận chỉ dấu sẵn có trên nền ảnh rất tối và rất sáng. Nếu đã nhận biết được bằng hình dạng hoặc đường viền rõ ràng, dừng [đề xuất](README.md). Không suy ra lỗi từ ảnh quảng bá.
- Mẫu kiểm thử tự tạo phải phủ tổ hợp yêu thích nhưng chưa chọn, đã chọn nhưng chưa yêu thích, khóa và đang chọn. Từ chối thuộc tính vẽ chung với lớp xuất ảnh hoặc dấu khóa. Không thay cường độ, quyền truy cập, kích thước ô và vị trí khi cuộn. Chưa chạy thử hoặc tạo bản phân phối.
