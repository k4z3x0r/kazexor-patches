# APP-03 · File Manager Plus · Show complete move destinations

**BLOCKED** cho triển khai và phân phối. R-03, nhánh `codex/v2-app-03`, thư mục `task-app-03`, mốc `e026234d`. [Đề xuất](README.md) chỉ xét khả năng phân biệt thư mục đích trước khi di chuyển tệp trong bộ nhớ trong của điện thoại.

## Bằng chứng

- [Google Play](https://play.google.com/store/apps/details?id=com.alphainventor.filemanager) ghi tên File Manager, nhà phát triển File Manager Plus, mã gói `com.alphainventor.filemanager`. Mô tả có thao tác cắt và dán. Tùy chọn trở về thư mục nguồn sau khi dán không chứng minh ứng dụng có hộp xác nhận trước khi di chuyển.
- [Sổ danh mục](inventory.json) ghi 17 thẻ, 16 danh mục có phát hành từ `v1.154.0-dev.6` đến `v1.158.0-dev.5`. Chưa có mẫu trong [sổ đầu vào](local-inputs.json). Phiên bản, chứng thư, bố cục và hiện tượng mất phần cuối đường dẫn đều **UNVERIFIED**.
- Khi rà theo trang các vấn đề mở, đã đóng và bình luận, [#319](https://github.com/k4z3x0r/kazexor-patches/issues/319) liệt kê mã gói trong báo cáo theo dõi. [Bình luận #118](https://github.com/k4z3x0r/kazexor-patches/issues/118#issuecomment-7664677396) hướng dẫn tìm nhật ký Maps bằng trình quản lý tệp. Cả hai đều chưa xác nhận lỗi này.

## Điều kiện thử và dừng

1. **MANUAL_TEST_REQUIRED** trên máy thử riêng không root với APK gốc đã xác minh. Tạo một tệp tổng hợp và hai thư mục trống có cùng tiền tố dài, chỉ khác đoạn cuối `Kho-A` và `Kho-B`. Ghi băm tệp trước khi thử. Không dùng tài liệu cá nhân, bộ nhớ mạng, đám mây hay thiết bị ngoài.
2. Kiểm tra luồng cắt và dán bằng dữ liệu thử riêng cho từng lượt. Nếu ứng dụng thực hiện ngay, không có hộp xác nhận, hoặc đã đọc được trọn đường dẫn thì dừng đề xuất. Không thêm bước xác nhận. Nếu có hộp thoại, kiểm tra ở chiều rộng 320 dp và 411 dp, cỡ chữ 100% và 200%, tiếng Việt và giao diện phải sang trái. Ghi số đích phân biệt đúng trên hai lượt và vị trí bị cắt, không lưu đường dẫn thật.
3. Chỉ xét cho xuống dòng khi XML có đúng một nhãn đích riêng và chứa đủ văn bản trước khi hiển thị. Dừng nếu chuỗi đã bị rút gọn, dùng chung bố cục với thao tác khác hoặc cần thay mã xử lý tệp. Trên mẫu tự tạo, từ chối sai gói, phiên bản, chứng thư, thiếu hoặc trùng nhãn. Áp dụng lần hai phải giữ nguyên kết quả.
4. So sánh bản gốc, bản chỉ ký lại và ứng viên. Yêu cầu đọc đúng 2/2 đích bằng mắt và TalkBack, nhãn nguồn nguyên vẹn, nút hủy và xác nhận luôn thao tác được. Sau khi hủy, tệp nguồn phải còn nguyên băm và cả hai đích vẫn trống. Không thay quyền, thao tác ghi hoặc xử lý trùng tên. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**.
