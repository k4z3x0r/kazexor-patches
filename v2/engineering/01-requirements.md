# Tiêu chí trước khi triển khai

Hai thay đổi tài nguyên tĩnh, mặc định bỏ chọn. Chọn riêng trong Morphe, áp dụng lại từ bộ gốc để hoàn tác. Không thêm quyền, dịch vụ, mã chạy nền, nhật ký cá nhân hoặc mạng. Không dùng lại tính năng cũ chỉ vì có tên trong danh mục.

## Zalo 26.12.02 (261202901)

Mục tiêu riêng tư khi mở bảng chia sẻ Android. Bản gốc khai báo đúng một đích chia sẻ hội thoại trong res/xml/sharing_shortcut.xml. Chỉ bỏ khai báo đó nếu lớp đích, nhóm danh mục và kiểu dữ liệu khớp. Duy trì lối chia sẻ thông thường và mọi lối tắt khác. Không sửa dịch vụ chọn người nhận kiểu cũ. Kiểm thử với văn bản, ảnh, video, tài khoản thử có lịch sử liên hệ, đối chiếu trước/sau khi hệ thống làm mới gợi ý. Không hứa xóa bộ nhớ đệm hay ẩn mọi gợi ý của hãng máy.

### Kiểm tra hồi quy khi xử lý chữ hoa và chữ thường

Sau khi mở tài nguyên và trước khi sửa XML, kiểm tra hai tên ID gốc khác nhau chỉ ở chữ hoa và chữ thường. Từ chối nếu thiếu một tên hoặc hai tên cùng mã. Thử trên hai hệ thống tệp, kiểm lỗi rõ ràng và không có APK đầu ra khi công cụ đổi tên. Khi thành công, so từng mục với bộ bỏ chọn và yêu cầu toàn bộ bảng tài nguyên trùng từng byte. Tách tiêu chí này khỏi khởi động sau ký.

## Locket Widget 2.6.0 (684)

Giúp bố trí widget trong cột hẹp. Tài nguyên res/xml/locket_widget_info.xml cho phép đổi cỡ hai trục nhưng giới hạn 110 dp mỗi chiều. Hạ ngưỡng kéo về 48 dp trên cả hai trục, giữ kích thước khi thêm là 2 × 2, chu kỳ cập nhật, bố cục, ảnh xem trước. Từ chối tài nguyên khác mẫu. Đo bằng trình khởi chạy hỗ trợ thay đổi kích thước, kiểm tra kéo nhỏ rồi phóng lại, hiển thị ảnh thử, nhấn mở và kiểm tra cắt xén. Trình khởi chạy quyết định số ô.

## Điều kiện chặn

Kiểm thử đúng mẫu, sai lớp hoặc kích thước, khai báo trùng và áp dụng hai lần. Xác minh gói, phiên bản, chữ ký và SHA-256 từng phần trước khi chạy CLI. Đọc lại tài nguyên nhị phân trong APK đầu ra. Không cài đè ứng dụng chính. Chặn phát hành nếu chưa đủ bằng chứng thiết bị, giấy phép, CI hoặc phê duyệt.
