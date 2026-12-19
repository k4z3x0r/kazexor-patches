# APP-27 · Instagram · Separate draft discard actions

**BLOCKED** cho triển khai và phân phối. R-27, nhánh `codex/v2-app-27`, thư mục `task-app-27`, mốc `cdbfb406`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét bảng xác nhận khi rời trình soạn bài ảnh thông thường trên điện thoại.

## Căn cứ

[Hướng dẫn của Meta](https://business-auth.facebook.com/business/learn/lessons/make-ig-posts) mô tả cách chỉnh ảnh, nhập chú thích, quay lại rồi đóng trình soạn để lưu bản nháp và mở lại từ thư viện khi tạo bài. Tài liệu chưa xác nhận vị trí hai nút hoặc lỗi chạm nhầm trên phiên bản đang xét. [#205](https://github.com/k4z3x0r/kazexor-patches/issues/205) vẫn mở. Nội dung và 19 bình luận gồm yêu cầu về Instants, giao diện, quảng cáo và lối vào cài đặt. Không tìm thấy báo cáo cụ thể về thao tác lưu hoặc bỏ bản nháp bài ảnh. Không dùng báo cáo đó làm căn cứ sửa lỗi này.

## Đối chiếu tĩnh

- **PASS** cho đối chiếu [sổ đầu vào](local-inputs.json). Cả hai tệp khớp SHA-256. Android Build Tools 36.0.0, `aapt2 dump badging` xác nhận `com.instagram.android` mã 386514807, bản cơ sở 459.1.0.56.68 và phần config.xxhdpi. Trên cả hai tệp, `apksigner verify --print-certs` xác nhận 5f3e50f4… cho API 24–32 và 3a10c50c… cho API 33 trở lên. [Khai báo liên kết](https://www.instagram.com/.well-known/assetlinks.json) theo biên bản đã ghim chỉ khớp chứng thư đầu. Giữ **UNVERIFIED** cho nhà phát hành của toàn bộ bộ cài.
- `aapt2 dump resources` trên bản cơ sở trả 6.013 mục layout. Trong đó 5.922 mục có giá trị chuỗi bắt đầu bằng `L|`, chỉ 91 mục trỏ tới đường dẫn XML. Cả `layout/discard_media_drafts_popup` và `layout/promote_save_draft_bottom_sheet_view` thuộc nhóm chuỗi. Không đồng nhất hộp xóa bản nháp đã lưu hay giao diện quảng bá với thao tác rời trình soạn bài.
- Từ bảng cơ sở, lọc 20 tên id theo `discard|save.*draft|draft.*save`, đổi mã từng mục thành bốn byte theo thứ tự thấp trước. Không thấy chuỗi byte tương ứng trong 5.293 XML của bản cơ sở và 1.254 XML của phần xxhdpi sau giải nén. Kết quả không loại trừ cách dựng giao diện lúc chạy hoặc dùng tài nguyên khác. Chưa xác định được bố cục riêng có cả hai thao tác. Không đổi kiểu nút hoặc khoảng đệm dùng chung.

## Điều kiện mở lại

1. **MANUAL_TEST_REQUIRED**. Sau khi xác minh đủ đầu vào, dùng máy riêng không root, tài khoản thử được phép và hai ảnh tổng hợp có nhãn A và B. Lưu A sau khi thêm chú thích, mở lại để kiểm tra ảnh và chữ. Rời trình soạn B, xác nhận lưu và bỏ có cùng xuất hiện hay không. Chỉ thử bỏ B nếu chưa đăng và không ảnh hưởng A. Không chạm nút chia sẻ. Không mở nội dung cá nhân.
2. Đo khung chạm, khoảng cách gần nhất, thứ tự tiêu điểm và trạng thái mặc định ở phông 100% và 200%, tiếng Việt và tiếng Anh. Dùng bàn phím mở rồi đóng, kiểm tra quay lại và hủy. Dừng đề xuất nếu hai thao tác không cùng xuất hiện, đã đủ tách biệt hoặc chưa tái hiện được lỗi.
3. Chỉ xét sửa XML khi tách được chính xác bảng đích. Từ chối mẫu thiếu nút, trùng nút, bố cục dùng chung, biến thể chưa biết. Kiểm tra áp dụng hai lần cho kết quả như nhau và bỏ chọn khôi phục bản gốc. So bản gốc, đối chứng ký lại và bản vá trên cùng kịch bản. Không đổi sự kiện, mặc định, nội dung nháp A, màn quản lý bản nháp, quảng bá, Reels hay Stories. **NOT_APPLICABLE** cho thử bản vá ở mốc khảo sát này. Không chạy Instagram hoặc đọc dữ liệu người dùng.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.instagram.com](https://www.instagram.com/.well-known/assetlinks.json) khớp 2/2 chứng thư quan sát trên 2 phần APK của `com.instagram.android`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
