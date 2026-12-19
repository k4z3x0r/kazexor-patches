# APP-32 · CapCut · Separate split and delete tools

**BLOCKED** · R-32 · `codex/v2-app-32` · `task-app-32` · `c4106b29`. [Google Play](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) xác nhận `com.lemon.lvoverseas`. [68 danh mục phát hành](inventory.json) từ v1.67.0 đến v1.153.0-dev.14. Chưa có [bộ gốc đã xác minh](local-inputs.json).

## Phân loại bằng chứng

[CapCut hướng dẫn](https://www.capcut.com/resource/how-to-edit-a-video-on-your-phone) đặt đầu phát, chia đoạn rồi chọn phần cần xóa trên điện thoại. Không xác nhận hai nút nằm cạnh nhau ở mọi chế độ. [#46](https://github.com/k4z3x0r/kazexor-patches/issues/46) và [#60](https://github.com/k4z3x0r/kazexor-patches/issues/60) liên quan kết nối và tải tài nguyên. [#25](https://github.com/k4z3x0r/kazexor-patches/issues/25) liên quan cảnh báo bảo mật. Đã đối chiếu bình luận, không dùng các báo cáo đó làm bằng chứng xóa nhầm hoặc kết luận lỗi đã hết. Không thay cảnh báo, mạng hay quyền truy cập.

## Nghiệm thu dự kiến

- Chọn đoạn tự quay ngoại tuyến có số khung hình, một đường âm thanh và điểm đánh dấu giữa đoạn. Kiểm tra riêng lúc chọn và bỏ chọn video, khi cuộn thanh công cụ và khi chữ lớn. Bỏ [đề xuất](README.md) nếu hai nút không kề nhau hoặc không có vùng chạm khó phân biệt.
- Chỉ tăng khoảng trống giữa đúng hai thao tác trong bố cục riêng. Mẫu có công cụ xen giữa, danh sách thay đổi động hoặc thanh dùng chung với âm thanh phải bị từ chối. Bảo toàn thứ tự, chiều cuộn và khả năng tiếp cận mục cuối.
- **MANUAL_TEST_REQUIRED** trên máy riêng với gốc, ký lại và ứng viên. Chia tại điểm đánh dấu được đúng hai đoạn liền nhau, tổng thời lượng và đồng bộ âm thanh giữ nguyên. Hoàn tác trả về một đoạn, đối chiếu khung đầu, cuối và hai phía điểm cắt. Không xóa tệp nguồn, tải lên hay xuất bản. Chưa có số đo thực tế.
