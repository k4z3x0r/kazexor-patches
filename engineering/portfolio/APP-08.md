# APP-08 · Brave Beta trên Android

R-08 · `com.brave.browser_beta` · `BLOCKED` ngoài danh mục v2. [Sổ gói](inventory.json) ghi nhận 21 danh mục phát hành từ `v1.76.0` đến `v1.92.0`. Chưa có APK gốc đã xác minh cho gói này.

## Bằng chứng và giới hạn

[Google Play](https://play.google.com/store/apps/details?id=com.brave.browser_beta) xác nhận gói Beta của Brave Software. [Brave](https://brave.com/download/) phân biệt Beta với Nightly và bản ổn định. Cần kiểm tra riêng từng kênh.
[Chính sách trình duyệt](https://brave.com/privacy/browser/) cho biết Brave trên Android dựa vào Safe Browsing của hệ điều hành. Tài liệu này không xác định thành phần nào dựng hộp thoại tải xuống.
[Báo cáo #39](https://github.com/k4z3x0r/kazexor-patches/issues/39) ghi nhận kiểm tra tương thích Beta 1.102.61. Khả năng cảnh báo bị cắt khi xoay ngang vẫn là giả thuyết (`UNVERIFIED`).

## Đề xuất có điều kiện · Preserve the full download warning

Chỉ khi bản gốc che mất một phần cảnh báo, thử cho riêng phần nội dung cuộn dọc trong vùng còn lại trên màn hình ngang. Giữ nguyên văn bản, biểu tượng, thứ tự nút, tiêu điểm và hành vi hủy. Mọi quyết định bảo mật và luồng tải xuống giữ nguyên.
Loại đề xuất nếu đã đọc được toàn bộ bằng thao tác sẵn có hoặc nếu hộp thoại do hệ thống dựng, tạo động, dùng chung hay thiếu bố cục XML riêng có thể nhận diện duy nhất. Chỉ cân nhắc thay đổi tĩnh, tắt mặc định.

## Phép thử trên máy riêng · MANUAL_TEST_REQUIRED

1. Ghi phiên bản Android, kích thước cửa sổ, tỷ lệ chữ, phiên bản Beta, chứng thư và mã băm từng phần APK. So sánh bản gốc, bản chỉ ký lại và ứng viên trên cùng máy không root.
2. Dùng tệp vô hại có tên dài trên máy chủ thử nghiệm riêng. Nếu không xuất hiện cảnh báo trước khi tải, ghi chưa tái hiện. Không hạ mức bảo vệ hay dùng tệp nguy hiểm.
3. Thử cửa sổ hẹp, chữ mặc định và 200%, sáng và tối, tiếng Việt và ngôn ngữ viết từ phải sang trái. Xoay dọc sang ngang khi đang đọc và khi nút Hủy có tiêu điểm. Dùng TalkBack đọc đến từ cuối cùng, kiểm tra nút Hủy vẫn tới được theo đúng thứ tự và không bị mất tiêu điểm khi xoay.
4. Chọn Hủy. Xác nhận hộp thoại đóng, không tạo tệp đích hay tác vụ tải mới. Kiểm tra hộp thoại tải thông thường giữ nguyên. Dừng nếu bản chỉ ký lại thay đổi hành vi.
5. Trên mẫu XML tự tạo, kiểm tra lần áp dụng thứ hai không tạo thêm vùng cuộn. Từ chối trước khi ghi nếu sai gói, phiên bản, chứng thư, thiếu hoặc trùng cấu trúc. Kiểm tra mọi tài nguyên khác không đổi.

Biên dịch và phân phối ứng viên thuộc trạng thái `NOT_APPLICABLE` ở bước lập hồ sơ này. Chưa có kết quả chạy trên thiết bị.
