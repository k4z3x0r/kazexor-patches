# APP-28 · Threads · Keep reply audience visible

**BLOCKED** cho triển khai và phân phối. R-28, nhánh `codex/v2-app-28`, thư mục `task-app-28`, mốc `04069570`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét cách hiển thị nhãn cho biết ai có thể trả lời khi soạn bài. Chưa tái hiện lỗi cắt nhãn.

## Nhu cầu và giới hạn

[Meta mô tả quyền trả lời và trích dẫn](https://about.fb.com/news/2025/03/new-threads-features-more-personalized-experience-you-control/) dành riêng cho người theo dõi và chức năng phê duyệt phản hồi. [Bài giới thiệu cộng đồng](https://about.fb.com/news/2026/12/new-ways-to-find-start-and-join-communities-on-threads/) còn nêu trường hợp chỉ thành viên được trả lời. Phải phân biệt đối tượng được trả lời với người được xem bài, quyền trích dẫn và duyệt phản hồi. Tài liệu chưa xác nhận các lựa chọn này xuất hiện đồng thời trên phiên bản đang khảo sát.

Đợt rà 56 vấn đề mở và tìm cả vấn đề đã đóng theo Threads, mã gói và cụm “reply audience” chưa tìm thấy báo cáo tái hiện cắt nhãn. [#247](https://github.com/k4z3x0r/kazexor-patches/issues/247) nhắc đến Threads trong trao đổi về ngôn ngữ, [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) liệt kê ứng dụng trong danh sách thay đổi. Không dùng hai mục này để xác nhận lỗi hiển thị.

## Đối chiếu đầu vào

- **PASS** cho đối chiếu cục bộ với [sổ đầu vào](local-inputs.json). SHA-256 của cả ba tệp base, arm64_v8a và xxhdpi trùng từng mục. Android Build Tools 36.0.0, `aapt2 dump badging` cho cùng mã gói `com.instagram.barcelona` và mã phiên bản 512908289, bản cơ sở ghi 459.0.0.50.69. Với từng tệp, `apksigner verify --print-certs` xác minh chữ ký và trả về đúng hai dấu vân tay trong sổ, 5367570b… cho API 24–32 và 8f38da6b… từ API 33. Không tính chứng thư dấu nguồn vào tập người ký ứng dụng. **UNVERIFIED** cho danh tính nhà phát hành do chưa đối chiếu được hai chứng thư với nguồn độc lập của Meta.
- Bảng `aapt2 dump resources` ở bản cơ sở có 2.768 mục layout và 6.595 mục id. Lọc tên theo `reply|replies|audience|composer` không phân biệt hoa thường được 177 mục. Tra mã hiện tại của `id/audience_text` rồi dò bốn byte theo thứ tự thấp trước trong từng tệp có đuôi .xml sau giải nén ở cả ba phần (3.998 + 1 + 613). Không thấy tham chiếu trực tiếp. Phép dò không loại trừ việc gán tài nguyên khi chạy hoặc dùng tên khác. Chưa xác định được nhãn đích hoặc bố cục riêng. Không sửa thuộc tính dùng chung.

## Điều kiện mở lại

1. **MANUAL_TEST_REQUIRED**. Sau khi xác nhận nguồn, dùng máy thử riêng không root và tài khoản thử được phép. Mở trình soạn mới với nội dung tổng hợp, bật rồi ẩn bàn phím, đối chiếu nhãn với mục đang chọn trong bảng quyền trả lời rồi đóng bảng mà không đổi giá trị. Thử riêng bài thường và bài cộng đồng nếu sẵn có. Không tham gia cộng đồng để thử, không đăng bài, hủy bản nháp thử. Chỉ lưu loại màn hình, cỡ chữ, trạng thái bàn phím, số dòng và kết quả đọc đủ nhãn.
2. Lặp ở chiều rộng 320 và 411 dp, phông 100% và 200%, tiếng Việt, tiếng Anh và một ngôn ngữ viết từ phải sang trái, hai chủ đề. Nhãn phải hiển thị đủ phần phân biệt đối tượng, không che nút đăng, không đẩy mục chọn ra ngoài vùng có thể cuộn. TalkBack phải đọc đúng đối tượng và thứ tự tiêu điểm không đổi. Nếu bản gốc đã đạt hoặc có tùy chọn tương đương, dừng đề xuất.
3. Chỉ xét XML khi tái hiện được lỗi và xác nhận riêng nhãn trong từng cấu hình. Dùng mẫu tự tạo kiểm tra từ chối sai gói, chữ ký, phiên bản, bố cục thiếu, trùng, dùng chung với trích dẫn hoặc trường duyệt phản hồi. Kiểm tra áp dụng lần hai không đổi, bỏ chọn khôi phục giao diện, các quyền tương tác vẫn nguyên trên bản gốc, đối chứng ký lại và ứng viên. **NOT_APPLICABLE** cho Morphe và kiểm thử bản vá ở mốc khảo sát này. Không chạy ứng dụng, đăng nhập hoặc sử dụng mã bản vá cũ.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.threads.com](https://www.threads.com/.well-known/assetlinks.json) khớp 2/2 chứng thư quan sát trên 3 phần APK của `com.instagram.barcelona`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
