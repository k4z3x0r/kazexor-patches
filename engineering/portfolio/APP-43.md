# APP-43 · Spotify · Kiểm tra tính khả thi của nút phát và tạm dừng

**BLOCKED** · 19/12/2026 UTC · R-43 · Nhánh `codex/v2-app-43`, thư mục `task-app-43`, mốc `dd4dd31af69ce1da205edd2491d8261d6b6e3c78`. Loại phương án đổi màu tĩnh trong [đặc tả ban đầu](README.md). Chưa chứng minh được vấn đề tương phản trên bản gốc hoặc xác định được tài nguyên riêng quyết định màu biểu tượng. Không thêm bản vá, không thay danh mục.

## Đầu vào và giới hạn

**PASS** khi đối chiếu cả bốn phần trong [kiểm kê APK](local-inputs.json) bằng Android Build Tools 36.0.0. Bộ có base, ARM64, tiếng Việt và xxhdpi. Từng SHA-256 trùng kiểm kê. `aapt2 dump badging` cho cùng `com.spotify.music` và mã 149442989. Base ghi 9.2.8.2987, minSdk 24, targetSdk 37. Ba phần bổ sung không ghi tên phiên bản. `apksigner verify --print-certs` trả thành công cả bốn lần. SHA-256 của người ký gói là `6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd`, trùng một trong ba chứng thư Spotify công bố cho đúng gói và quan hệ `delegate_permission/common.handle_all_urls` tại [Digital Asset Links](https://open.spotify.com/.well-known/assetlinks.json). Không dùng chứng thư dấu nguồn hoặc mục debug để thay thế. Kết quả chỉ xác nhận liên hệ tên gói và người ký, chưa chứng minh lịch sử tải, quyền phân phối hay tính tương thích của APK gộp.

## Nhu cầu thực tế

Đã đọc danh sách issue mở phân trang và nhận xét liên quan. Phản hồi sau bản 1.159.0-dev.2 ở [#324](https://github.com/k4z3x0r/kazexor-patches/issues/324) yêu cầu kiểm soát nền chuyển màu theo ảnh bìa. Người báo muốn giữ tương phản ở thẻ và nút. Chưa có số đo chứng minh biểu tượng phát bị chìm trên APK gốc. [#327](https://github.com/k4z3x0r/kazexor-patches/issues/327), [#331](https://github.com/k4z3x0r/kazexor-patches/issues/331) và [#268](https://github.com/k4z3x0r/kazexor-patches/issues/268) nêu vấn đề hoạt động, phát nhạc hoặc trạng thái ngoại tuyến trên gói cũ. Chưa có căn cứ quy lỗi cho màu biểu tượng. Báo cáo về APK nguyên khối không xác nhận bộ tách hiện có.

## Bằng chứng tài nguyên

1. Dùng `aapt2 dump resources` tra theo tên ở các phần có resources.arsc. Phần ARM64 không có bảng này. Đọc các mục XML trực tiếp trong ZIP, gồm 3.795 ở base, một ở ARM64, một ở phần tiếng Việt và bốn ở xxhdpi. Tìm tham chiếu theo mã tra động từ bảng base ở dạng 4 byte thứ tự thấp trước. Dùng `aapt2 dump xmltree` kiểm tra lại từng kết quả của `id/play_pause_button`.
2. Cùng tên nút xuất hiện trong 18 bố cục và một tệp mô tả chuyển động. Có 17 nút dạng `EncoreViewStub` và một `ImageButton` của phòng phát trực tiếp. Hai nút Constraint trong tệp chuyển động chỉ mô tả bố trí. Không nút nào khai báo trực tiếp màu, tint hoặc nguồn biểu tượng. Trong `res/layout/now_playing_bar.xml` dòng 123, nút là `EncoreViewStub` có nền rỗng. SHA-256 của XML nhị phân sau giải nén là `2dc9d81e1d8f5761361df464f0b61d3afbcb109319d327e0a4197e95fb412121`.
3. SHA-256 của `res/color/npb_button_white.xml` là `a37582e6e1d0a6a20327878d87155220cfce4442311ae5e955860ef225cb69c7`. Bộ chọn dùng trắng 30% khi bị vô hiệu hóa, trắng 50% khi nhấn và trắng đục mặc định. Không thấy tham chiếu trực tiếp tới bộ chọn trong 3.801 XML. Các mã màu thành phần xuất hiện lần lượt ở 13, 6 và 154 XML, gồm cả nút đóng. Không đổi các màu dùng chung. Việc không tìm thấy tham chiếu XML không loại trừ cách áp màu khi chạy.

## Khởi động bản gốc trên máy ảo

**PASS** cho một lượt cài và mở bản gốc trên Pixel 6 ảo chạy Android 15 Google Play (API 35, x86_64 dịch ARM64). Cả bốn phần sau cài đặt khớp SHA-256 của đầu vào. Sau khi mở `.MainActivity`, ứng dụng còn chạy và ở tiền cảnh tại các mốc 3, 7, 15 và 65,001 giây. Không ghi nhận lần thoát nào. Đã gỡ và xác nhận gói không còn trên máy ảo.

[Biên bản đã lọc](APP-43-stock-api35.json) chỉ ghi trạng thái tiến trình và tiền cảnh cùng thông tin môi trường, gói và kết quả cài gỡ. Chưa xác nhận giao diện tải xong, khả năng đăng nhập, phát nhạc, độ tương phản hay độ ổn định dài hạn. Đề xuất đổi màu vẫn ở trạng thái **BLOCKED**.

## Điều kiện mở lại

**MANUAL_TEST_REQUIRED** cho đo trên bản gốc ở máy riêng không root. Dùng tài khoản thử được phép, chọn bài có nền bìa sáng, tối và bão hòa từ tìm kiếm và thư viện. Đo tỷ lệ độ chói của phần đặc biểu tượng và nền sát cạnh ở trạng thái phát và tạm dừng. Chỉ ghi tỷ lệ, phiên bản và trạng thái. Không lưu ảnh màn hình hay dữ liệu cá nhân. Nếu mọi mẫu sẵn có đạt ngưỡng đề xuất 3 trên 1, dừng đề xuất này. Nếu có mẫu dưới ngưỡng, trước hết đối chiếu thiết lập sẵn có, cùng thao tác trên đối chứng đóng gói ký lại và dừng nếu không phát được hoặc gặp lỗi đăng nhập.

Chỉ xét lại XML khi xác nhận riêng đường dẫn hiển thị, trạng thái và phạm vi ảnh hưởng. Kiểm thử âm phải từ chối nút dùng chung, nút chưa chứa biểu tượng, màu dùng chung, biến thể máy tính bảng chưa đối chiếu và sai chữ ký. Mục tiêu là đạt tối thiểu 3 trên 1 ở mọi mẫu đang bật mà vẫn phân biệt trạng thái nhấn và vô hiệu hóa, không đổi ảnh bìa, nền, phát nhạc, thuê bao, quyền hay phiên đăng nhập. Một đề xuất xử lý nền động cần đặc tả và nghiệm thu riêng. Chưa thử trên máy thật, đăng nhập tài khoản hoặc chạy Morphe cho ứng dụng này.
