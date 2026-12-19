# APP-02 · Alight Motion · Separate keyframe controls

R-02 · `codex/v2-app-02` · `task-app-02` · mốc `e026234d` · 19/12/2026 UTC. **BLOCKED** cho triển khai và phân phối.

## Căn cứ

[Google Play](https://play.google.com/store/apps/details?id=com.alightcreative.motion) xác nhận Alight Motion với mã gói `com.alightcreative.motion` và tính năng tạo điểm khóa. [Hướng dẫn của Alight Motion](https://support.alightmotion.com/hc/en-us/articles/10536934703889-Animation-Easing-Curves) phân biệt điểm khóa của thuộc tính đang chọn với điểm của thuộc tính khác trên cùng lớp. Hướng dẫn không xác nhận hai nút thêm và xóa cùng hiện trên Android. Nếu một nút đổi chức năng theo vị trí con trỏ, dừng [đề xuất](README.md) giãn hai nút.

[Sổ lịch sử](inventory.json) có 21 danh mục phát hành từ v1.76.0 đến v1.92.0. [Sổ APK](local-inputs.json) chưa có gói này. **UNVERIFIED** cho phiên bản, chứng thư và cấu trúc tài nguyên. Đã rà phân trang các vấn đề mở, đã đóng và bình luận trên GitHub. Không tìm thấy phản ánh nhắc tên Alight Motion hoặc mã gói. Chưa tái hiện thao tác xóa nhầm.

## Điều kiện kiểm thử

1. **MANUAL_TEST_REQUIRED** trên máy riêng không root với APK gốc đã xác minh. Dùng dự án cục bộ tự tạo, một hình vuông với hai điểm vị trí ở khung 0 và 20, một điểm góc xoay ở khung 10. Chọn vị trí tại khung 10. Kiểm tra trạng thái hành động trước và sau khi thêm điểm. Chỉ xét tiếp nếu có hai nút riêng cùng hiện và vùng chạm thực tế gây nhầm lẫn.
2. Tại chiều rộng 320 dp và 411 dp, cỡ chữ 100% và 200%, đo vùng chạm từng nút, thử tâm và sát mép chung. Yêu cầu mỗi vùng tối thiểu 48 × 48 dp, không giao nhau, không che dòng thời gian. TalkBack đọc đúng nhãn và trạng thái. Thêm rồi xóa tại khung 10 phải đưa số điểm vị trí từ 2 lên 3 rồi về 2, giữ hai đầu mút và điểm góc xoay. Mở lại dự án để kiểm tra. Không nhập, xuất hay tải lên dữ liệu cá nhân.
3. Chỉ xét chỉnh khoảng cách trong XML riêng khi xác định được duy nhất cặp nút. Trên mẫu tự tạo, từ chối bố cục dùng chung, nút đổi trạng thái, thiếu hoặc trùng nút, sai gói hay phiên bản. Áp dụng lần hai phải giữ nguyên kết quả. Đối chiếu bản gốc, bản chỉ ký lại và ứng viên theo cùng kịch bản trước khi đề nghị tích hợp. Kiểm thử bản vá hiện **NOT_APPLICABLE**.
