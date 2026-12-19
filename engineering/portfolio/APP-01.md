# APP-01 · Lightroom Mobile · Keep crop ratios readable

**BLOCKED** cho triển khai và phân phối. R-01, nhánh `codex/v2-app-01`, thư mục `task-app-01`, mốc `e026234d`. [Đề xuất](README.md) chỉ xét nhãn tỷ lệ trong công cụ cắt ảnh đã có trên thiết bị.

## Bằng chứng

- [Google Play](https://play.google.com/store/apps/details?id=com.adobe.lrmobile) liệt kê Lightroom Photo Editor & Video cho `com.adobe.lrmobile`. [Danh mục lịch sử](inventory.json) ghi 21 danh mục phát hành từ v1.76.0 đến v1.92.0. [Sổ đầu vào](local-inputs.json) chưa có bộ APK tương ứng. Phiên bản, chứng thư và cấu trúc giao diện hiện tại đều **UNVERIFIED**.
- [Hướng dẫn Adobe](https://helpx.adobe.com/lightroom/mobile/crop-and-transform/crop-photos.html) phân biệt tỷ lệ thông thường với mẫu kích thước mạng xã hội trong mục Aspect. Chỉ xét danh sách tỷ lệ thông thường. Dừng nếu phải thay đổi cả mẫu mạng xã hội, máy ảnh hoặc trình sửa video.
- Tra tiêu đề và nội dung vấn đề mở lẫn đã đóng theo Lightroom, lrmobile và Adobe. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) ghi phiên bản 12.0.11 qua đợt rà cửa hàng. Cả hai bình luận đều không ghi nhận lỗi nhãn tỷ lệ. Chưa có bằng chứng lỗi ở chữ lớn.

## Điều kiện mở lại

1. **MANUAL_TEST_REQUIRED**. Dùng APK được phép đã xác minh từng phần trên điện thoại thử riêng không root. Mở ảnh lưới tự tạo 1600 × 1200, không có dữ liệu cá nhân. Trên màn hình ngang và dọc, so sánh phông 100% và 200% cho tiếng Việt và một ngôn ngữ viết từ phải sang trái. Ghi số nhãn bị cắt, chồng hoặc không thể chọn, cùng tọa độ bốn cạnh vùng xem. Dừng nếu giao diện gốc đã đáp ứng.
2. Nếu có tỷ lệ 16×9, chọn trên ảnh ngang, xác nhận rồi hoàn tác. Kiểm tra khung cắt trở về trạng thái đầu và TalkBack đọc đúng tỷ lệ được chọn. Nếu không có tùy chọn đó, ghi ca chưa thực hiện, không tự thêm tỷ lệ. So bản gốc, bản chỉ ký lại và ứng viên ở cùng cỡ chữ, hướng màn hình và bước thao tác. Yêu cầu không nhãn nào mất chữ, vùng xem không dịch chuyển giữa các bản và kết quả cắt, hoàn tác giống nhau.
3. Chỉ xét tăng chiều cao nhãn trong phần trống sẵn có khi xác định được XML riêng. Trên mẫu tự tạo, từ chối sai phiên bản, thiếu hoặc trùng khay, tài nguyên dùng chung và bố cục tạo lúc chạy. Kiểm tra áp dụng hai lần cho cùng kết quả, bỏ chọn giữ nguyên đầu vào. Không đổi xử lý ảnh, lưu, đồng bộ hay quyền truy cập. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**.
