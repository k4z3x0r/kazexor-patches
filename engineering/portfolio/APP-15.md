# APP-15 · Facebook · Keep search results selectable

**BLOCKED** cho triển khai và phân phối. R-15, nhánh `codex/v2-app-15`, thư mục `task-app-15`, mốc `cdbfb406`, ngày 19/12/2026 UTC. [Đề xuất](README.md) tách vùng nhấn của kết quả và nút phụ cần đo trên bản gốc trước khi quyết định sửa.

## Đối chiếu nhu cầu

[Báo cáo #322](https://github.com/k4z3x0r/kazexor-patches/issues/322) mô tả tìm thấy người dùng nhưng không mở được hồ sơ. Dù chọn danh mục sự cố ứng dụng, người báo không đưa bằng chứng tiến trình đã thoát. Môi trường là Android 17 API 37, Facebook 591.1.0.61.56, gói đổi tên com.facebook.katana.x0r, mã phiên bản 2147483647, bộ vá 1.158.0. Bản tại máy chỉ trùng tên phiên bản.

Đã đọc đủ năm bình luận. [Phản hồi đầu](https://github.com/k4z3x0r/kazexor-patches/issues/322#issuecomment-7839436577) nêu giả thuyết xử lý chạm và tìm kiếm của bản cũ cùng thay đổi trên nhánh dev. Hai bình luận tiếp trao đổi cách lấy bản thử. [Phản hồi thứ tư](https://github.com/k4z3x0r/kazexor-patches/issues/322#issuecomment-7862557432) và [thứ năm](https://github.com/k4z3x0r/kazexor-patches/issues/322#issuecomment-7866801423) vẫn báo lỗi, chưa xác định được bộ cài và cấu hình thử lại. Không kết luận đã sửa #322 hoặc nguyên nhân là nút phụ chồng lên tên. Không đọc mã triển khai cũ.

[Meta giải thích cách xếp kết quả](https://about.fb.com/news/2018/11/inside-feed-how-search-works/) có tính đến hoạt động và tìm kiếm trước đây. Cần theo dõi cùng hồ sơ thử thay vì dựa vào thứ tự hàng. [Trang ứng dụng](https://play.google.com/store/apps/details?id=com.facebook.katana) xác nhận sản phẩm. Hai nguồn này không chứng minh lỗi thao tác trên phiên bản đang xét.

## Kiểm tra tệp

- **PASS** đối chiếu [sổ đầu vào](local-inputs.json). Sáu phần gồm base, xxhdpi, heliumcore, heliumiab, heliumiabexp và i18n_vi_VN đều khớp SHA-256. Dùng Android Build Tools 36.0.0, `aapt2 dump badging` ghi com.facebook.katana và mã 708120029 ở cả sáu phần. `apksigner verify --print-certs` xác nhận chữ ký từng phần, băm chứng thư ứng dụng e3f9e1e0… ở API 24–32 và 911d6044… từ API 33. Không tính chứng thư dấu nguồn là người ký ứng dụng. **UNVERIFIED** cho nhà phát hành vì chưa đối chiếu độc lập cả hai chứng thư.
- Đếm tên mục ZIP kết thúc bằng .xml được 3.436 ở base, 3.926 ở xxhdpi và một ở mỗi phần còn lại. Với hai phần có resources.arsc, `aapt2 dump resources` hiển thị `(name removed)` cho cả 66 mục layout ở base, cả hai mục layout ở xxhdpi và 8.713 trong 8.739 mục id ở base. Các tên chung còn lại như label và separator không đủ xác định một hàng hồ sơ. Chưa chứng minh bố cục được tạo từ XML hoặc có điểm thay đổi riêng. Không sửa đệm dùng chung hay dùng mã tài nguyên cố định.

## Nghiệm thu khi có đủ điều kiện

1. **MANUAL_TEST_REQUIRED** sau khi xác nhận nguồn. Trên máy thử không root, ưu tiên API 37 và tiếng Anh theo #322. Dùng tài khoản thử được phép và hai hồ sơ mẫu có tên ngắn, dài. Đối chiếu danh sách chung và bộ lọc người dùng ở cỡ chữ 100% và 200%. Không lưu truy vấn, ảnh, tên hoặc định danh hồ sơ.
2. Với mỗi trường hợp, thử ba lần ở tâm tên, ảnh đại diện và phần trống trong hàng đã xác định an toàn. Kiểm tra đúng hồ sơ mở một lần, quay lại đúng danh sách và không có lời mời phát sinh. Không kích hoạt nút kết bạn. Đo ranh giới nút phụ và thứ tự tiêu điểm trợ năng riêng. Nếu không mở được ở cả tâm hàng, phân biệt lỗi điều hướng, tải dữ liệu và xử lý chạm trước khi đề xuất đổi bố cục. Dừng phương án tăng đệm nếu không đo được sự chồng lấn hoặc bản gốc không tái hiện.
3. Khi có điểm tác động riêng, đối chiếu bản gốc, đối chứng chỉ đóng gói ký lại và ứng viên. Kiểm thử âm phải từ chối mục thiếu, trùng hoặc dùng chung với kết quả trang và nhóm. Kiểm tra áp dụng hai lần không đổi thêm, bỏ chọn khôi phục bố cục, thao tác cuộn và tiêu điểm vẫn hoạt động. Không thay đổi xếp hạng, mạng hoặc trạng thái quan hệ bạn bè. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**. Chưa chạy ứng dụng.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.facebook.com](https://www.facebook.com/.well-known/assetlinks.json) khớp 2/2 chứng thư quan sát trên 6 phần APK của `com.facebook.katana`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
