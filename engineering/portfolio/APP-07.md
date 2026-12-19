# APP-07 · Brave Browser · Separate close and switch tabs

**BLOCKED** cho triển khai và phân phối. R-07, nhánh `codex/v2-app-07`, thư mục `task-app-07`, mốc `76a02aa3`. [Đề xuất](README.md) chỉ xét vùng chạm trên thẻ thu nhỏ của tab thường, không nhóm, trong lưới chuyển tab Android. Chưa tái hiện lỗi đóng nhầm.

## Căn cứ

[Google Play](https://play.google.com/store/apps/details?id=com.brave.browser) liệt kê Brave Private Web Browser, VPN của Brave Software cho `com.brave.browser`. [Sổ danh mục](inventory.json) ghi 21 thẻ và 21 danh mục đã phát hành từ v1.76.0 đến v1.92.0 của dự án. [Sổ đầu vào](local-inputs.json) chưa có APK tương ứng. Chưa xác minh phiên bản ứng dụng, chứng thư hay cấu trúc giao diện.

Đã rà phân trang các vấn đề mở và đóng theo Brave và tên gói. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) nêu Beta và Nightly. Hai bình luận nói về dọn danh sách theo dõi và lưu trữ đợt rà soát cũ. Không có bằng chứng về đóng nhầm trên kênh ổn định.

[Báo cáo Brave #24366](https://github.com/brave/brave-browser/issues/24366) mô tả khác biệt giữa lưới có hình xem trước và danh sách có nút đóng. [#60359](https://github.com/brave/brave-browser/issues/60359) đề cập trình đơn nhấn giữ trên thanh công cụ. Cả hai đều không xác nhận vùng chạm chồng lấn. Chưa biết bản ổn định hiện có tùy chọn tương đương hay không.

## Điều kiện tiếp tục

1. **MANUAL_TEST_REQUIRED**. Xác minh bộ cài gốc được phép dùng, tên gói, phiên bản, chữ ký và mã băm từng phần. Trên máy thử riêng không root, dùng hồ sơ trống, tắt đồng bộ. Kiểm tra tùy chọn chuyển tab và trợ năng sẵn có. Loại đề xuất nếu tùy chọn gốc giải quyết được hoặc không tái hiện được lỗi.
2. Mở ba trang thử cục bộ A, B, C. Trong lưới, chọn B, C, A từ giữa hình rồi lặp lại sát từng cạnh ngoài nút đóng. Ghi đích chạm, tab hiện hành và số tab sau từng thao tác. Mỗi lượt phải chọn đúng và còn ba tab. Chạm giữa nút đóng của B phải chỉ đóng B, còn A và C. Khôi phục bộ ba trước mỗi lượt. Kiểm tra cả hai hướng màn hình, chữ lớn, bố cục từ phải sang trái và TalkBack.
3. Chỉ tiếp tục nếu xác định được duy nhất thành phần gây lỗi. Dừng khi thành phần dùng chung với tab riêng tư mà không phân tách được. So sánh bản gốc, đối chứng ký lại và ứng viên cùng cấu hình. Yêu cầu hai vùng chạm tách biệt, giữ kích thước hữu dụng của nút đóng, nhãn và thứ tự tiêu điểm. Kiểm tra vuốt đóng, kéo nhóm, danh sách và bố cục riêng tư giữ nguyên. Chỉ lưu kết quả đã lọc, không thu lịch sử, địa chỉ trang hay ảnh tab.

**NOT_RUN** cho thử nghiệm thiết bị. **NOT_APPLICABLE** cho Morphe validate vì chưa có phép biến đổi. Không tải hoặc chạy ứng dụng trong đợt rà soát này.
