# APP-22 · YouTube VR · Improve headset menu contrast

**BLOCKED** cho triển khai và phân phối. R-22, nhánh `codex/v2-app-22`, thư mục `task-app-22`, ngày 19/12/2026 UTC, mốc `76a02aa3`. [Đề xuất](README.md) chỉ xét nhãn tĩnh của trình đơn chọn môi trường trên kính Quest. Chưa có bằng chứng nhãn thiếu tương phản.

## Căn cứ và giới hạn

[Sổ lịch sử](inventory.json) ghi `com.google.android.apps.youtube.vr.oculus` trong 28 danh mục đã phát hành, từ v1.70.0 đến v1.92.0. [Hướng dẫn YouTube VR](https://support.google.com/youtube/answer/7205134?hl=en) liệt kê Meta Quest 2, Quest Pro và Quest 3, đồng thời mô tả hai chế độ hiển thị trên Quest. Hướng dẫn không công bố mã gói Android hoặc dấu vân tay người ký. Tìm theo đúng mã gói trong nguồn công khai Google và Meta chưa cho kết quả xác nhận. **UNVERIFIED** cho mã gói hiện hành và chứng thư. Không suy rộng sang PICO 4, Apple Vision Pro, YouTube trên điện thoại hoặc Android TV.

Đã rà tiêu đề, nội dung các vấn đề mở và đóng cùng bình luận công khai qua phân trang với các cụm YouTube VR, youtube.vr.oculus, Meta Quest và Oculus Quest. Không tìm thấy báo cáo khớp trong phạm vi đó. Không có APP-22 trong [sổ đầu vào](local-inputs.json). Chưa tải APK, kiểm tra XML, chạy ứng dụng hoặc dùng tài khoản.

## Điều kiện mở lại

1. Đối chiếu bộ cài hợp lệ từ kênh chính thức trên kính thử riêng với mã gói, phiên bản, từng phần APK, SHA-256 và chứng thư nhà phát hành. Ghi mẫu kính, phiên bản hệ thống và loại tay điều khiển. Dừng nếu chưa xác nhận kênh hoặc thiết bị.
2. **MANUAL_TEST_REQUIRED** trên kính thật. Tại màn hình chính của chế độ nhập vai, mở trình đơn Environments. Thử riêng Light, Dark và Auto. YouTube mô tả Auto dùng nền sáng khi duyệt và nền tối khi xem. Dùng video mẫu được phép, quay về màn hình chính và kiểm tra lại nhãn sau lần chuyển nền. So sánh với tình huống chọn sẵn nền sáng hoặc tối. Không cấp quyền dữ liệu không gian, không thử Mixed Reality, không thu hình phòng hoặc chuyển động đầu.
3. Đo tương phản chữ thường với nền sát nhãn ở trạng thái nghỉ, trỏ vào và đang chọn. Mục tiêu thiết kế là 4,5 trên 1. Ghi riêng từng mắt khi có phép đo phù hợp. Ảnh phản chiếu một mắt không xác nhận cả hai mắt. Kiểm tra trực tiếp nhãn ở giữa và rìa vùng nhìn, căn giữa lại bằng tay điều khiển rồi di chuyển con trỏ ra ngoài mà không nhấn. Không được kích hoạt lựa chọn. Chọn một lần chỉ đổi một lần. Chuyển sang chế độ bảng rồi trở lại để kiểm tra không phát sinh lớp phủ, mất tiêu điểm hoặc thay đổi màu video. Khôi phục môi trường ban đầu.
4. Dừng đề xuất nếu bản gốc đạt mục tiêu, tùy chọn sẵn có giải quyết đủ nhu cầu, hoặc nhãn được vẽ động trên bề mặt dùng chung. Chỉ xem xét XML khi xác định được tài nguyên riêng cho nhãn cùng mọi biến thể sáng tối. Kiểm thử từ chối mục thiếu, trùng, dùng chung hoặc không phân giải được. So bản gốc, đối chứng ký lại, bản vá và lần dựng bỏ chọn trên cùng kính. Yêu cầu chỉ XML dự kiến đổi, áp dụng lại không đổi thêm, giữ nguyên vùng trỏ, bố cục hai mắt và nội dung phát. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**.
