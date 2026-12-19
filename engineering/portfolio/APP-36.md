# APP-36 · KineMaster · Make layer lock state visible

R-36 · `codex/v2-app-36` · `task-app-36` · `c4106b29`. **BLOCKED**. [21 danh mục phát hành](inventory.json) cho [KineMaster](https://play.google.com/store/apps/details?id=com.nexstreaming.app.kinemasterfree), mã `com.nexstreaming.app.kinemasterfree`. Không có [APK tương ứng](local-inputs.json).

## Phải phân biệt hai chức năng

[Tài liệu theo dõi chuyển động](https://www.kinemaster.com/features/ai-tracking) mô tả gắn một lớp vào đối tượng đang chuyển động. Điều này chưa chứng minh hàng lớp có khóa ngăn chỉnh sửa thủ công. Lọc vấn đề mở, đóng và bình luận theo KineMaster chưa tìm thấy báo cáo nhầm trạng thái khóa. Nếu không có điều khiển khóa chỉnh sửa riêng, bỏ [đề xuất](README.md).

- **MANUAL_TEST_REQUIRED** trên bản gốc đã xác minh. Tạo dự án ngoại tuyến có hai lớp chữ phân biệt được. Quan sát trạng thái khóa và chọn độc lập. Chỉ tiếp tục nếu người thử không phân biệt được lớp bị khóa khi chuyển tiêu điểm.
- Dựng mẫu bốn tổ hợp khóa và chọn. Chỉ xét viền XML khi ứng dụng có sẵn trạng thái khóa riêng. Từ chối cách nhận diện dựa trên màu, tên lớp, trạng thái vô hiệu hóa hoặc công cụ theo dõi. Viền không được lọt vào khung hình xem trước.
- So sánh bản gốc, ký lại và ứng viên. Khóa lớp đầu, chọn lớp thứ hai rồi quay lại. Chỉ lớp đầu có dấu khóa, mở đúng lớp đó thì dấu biến mất. Vị trí, thời gian, nội dung và khả năng sửa từng lớp giữ đúng hành vi gốc. Chưa kiểm tra trên thiết bị.
