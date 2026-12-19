# APP-42 · SoundCloud · Keep waveform time labels apart

**BLOCKED** cho triển khai và phân phối. R-42, nhánh `codex/v2-app-42`, thư mục `task-app-42`, mốc `04069570`, ngày 19/12/2026 UTC. Dừng [đề xuất thêm khoảng cách](README.md) vì bố cục gốc đã tách hai nhãn. Chưa quan sát thấy lỗi chồng chữ.

## Nhu cầu và đầu vào

[Hướng dẫn SoundCloud cho Android](https://help.soundcloud.com/hc/en-us/articles/360007834253-Comments-on-Mobile-iOS-Android) mô tả cách mở trình phát toàn màn hình từ thanh phát thu nhỏ và thao tác theo thời điểm. Chưa có bằng chứng hai nhãn bị cắt. Đã đọc danh sách issue mở có phân trang, tìm SoundCloud và waveform trong tiêu đề, nội dung và bình luận ở mọi trạng thái. #12 nói về tích hợp nhạc của Locket, #247 về ngôn ngữ, #249 về danh mục, #259, #272 và #319 về việc sử dụng lại mã. Không thấy báo cáo cụ thể cho đề xuất này.

**PASS** khi đối chiếu hai phần với [sổ đầu vào](local-inputs.json). Dùng SHA-256, `apksigner verify --print-certs` và `aapt2 dump badging` của Build Tools 36.0.0. Cả hai phần có mã gói com.soundcloud.android, mã phiên bản 384070, mức API tối thiểu 32 và cùng chứng thư aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2. Phần chính ghi 2026.12.04-release, phần bổ sung là config.arm64_v8a. Không dùng [yêu cầu chung của dịch vụ](https://help.soundcloud.com/hc/en-us/articles/115003564308-Technical-requirements) để hạ mức API cho bộ này. **UNVERIFIED** cho danh tính nhà phát hành. Chưa đọc được [khai báo liên kết](https://soundcloud.com/.well-known/assetlinks.json) để đối chiếu độc lập.

## Kết quả đọc XML

Dùng `aapt2 dump resources` xác định mã tài nguyên từ bộ đang kiểm tra, tìm chuỗi bốn byte theo thứ tự thấp trước trong 2.779 tệp XML của base.apk rồi kiểm tra cấu trúc bằng `aapt2 dump xmltree`. Kết quả dò byte chỉ gợi ý nơi tham chiếu.

- Sáu biến thể player_track_page và player_track_page_tablet cho màn hình thường, ngang, chữ từ phải sang trái và máy tính bảng đều khai báo một TimestampView và một WaveformView. Không tìm thấy tham chiếu XML trực tiếp tới layout/timestamp_layout. Cần xác nhận bố cục thực tế khi chạy.
- SHA-256 của `res/layout/timestamp_layout.xml` sau giải nén là c724dfec420b17df6a69a8b04dd6c115f21d9c02b6cb7fe76251a2be823e144d. Trong RelativeLayout cao 20 dp, timestamp_progress nằm bên trái, timestamp_duration bên phải vạch giữa rộng 1 dp, cao 12 dp. Mỗi bên dùng paddingHorizontal bằng spacing_xs, mặc định 8 dp. Nhãn xem trước timestamp_preview là phần tử riêng. Không suy ra kích thước hiển thị thật từ các con số này.
- Mã của spacing_xs xuất hiện trong 103 XML, gồm cả giao diện thêm vào danh sách phát. Không thay kích thước chung. Tăng đệm có thể làm hẹp chỗ cho thời lượng. Chiều cao cố định là giả thuyết cần đo riêng nếu chữ lớn bị cắt theo chiều dọc.

## Điều kiện mở lại

**MANUAL_TEST_REQUIRED** sau khi xác minh nguồn. Trên máy thử riêng, dùng bản ghi được phép dài trên một giờ và một bản ngắn. Dừng ở sát mốc 59 phút 59 giây, qua một giờ và gần cuối. Kiểm tra khi kéo, thả và trở về từ thanh phát thu nhỏ. Ghi riêng nhãn đã phát, tổng thời lượng hoặc thời lượng còn lại theo đúng cách bản gốc hiển thị. Đo khoảng trống hai phía vạch, phần chữ vượt khung và độ khớp với vị trí phát. Không gửi bình luận, không lưu thông tin tài khoản hay âm thanh.

Thử phông 100% và 200%, hai hướng chữ, dọc và ngang. Dừng nếu không tái hiện. Khi có lỗi, chỉ xét thay đổi cục bộ nếu nhận diện riêng được đúng cặp nhãn và vạch, từ chối khi thiếu hoặc trùng. So bản gốc, đối chứng ký lại và ứng viên. Yêu cầu đọc đủ ký số, không đè vạch, giữ nguyên cách làm tròn, vùng kéo, nhãn xem trước và thứ tự đọc trợ năng. Kiểm tra áp dụng lần hai không đổi và bỏ chọn khôi phục giao diện gốc. Chưa chạy ứng dụng hoặc dùng mã bản vá cũ. Kiểm thử bản vá và Morphe **NOT_APPLICABLE**.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của soundcloud.com](https://soundcloud.com/.well-known/assetlinks.json) khớp 1/1 chứng thư quan sát trên 2 phần APK của `com.soundcloud.android`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
