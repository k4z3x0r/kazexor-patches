# APP-44 · Tinder · Distinguish report and dismiss

**BLOCKED** cho triển khai và phân phối. R-44, nhánh `codex/v2-app-44`, thư mục `task-app-44`, mốc `04069570`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét khoảng cách giữa thao tác đóng và báo cáo khi mở bảng tùy chọn từ Discovery. Chưa có bằng chứng hai vùng chạm nằm sát nhau trên thiết bị.

## Căn cứ và giới hạn

Theo [hướng dẫn báo cáo của Tinder](https://www.help.tinder.com/hc/en-us/articles/115003822043-Reporting-profiles-and-content), người dùng có thể báo cáo từ trình đơn ba chấm trong Discovery, từ trò chuyện và từ cuối hồ sơ. Tài liệu không xác định kích thước, vị trí nút đóng hoặc dạng hiển thị trên 17.47.0. [Hủy ghép đôi](https://www.help.tinder.com/hc/en-us/articles/115003360106-Unmatching-someone) là thao tác vĩnh viễn. Loại khỏi phạm vi mọi màn hình trò chuyện, hủy ghép đôi, chặn, chọn lý do và gửi báo cáo. Không thêm bước xác nhận cản trở quyền báo cáo.

Đã tra vấn đề và bình luận chứa Tinder ở kho dự án. [#21](https://github.com/k4z3x0r/kazexor-patches/issues/21) cùng sáu bình luận nói về đăng nhập trên các bản cũ. Không dùng việc đóng mục này làm bằng chứng đăng nhập thành công. [#247](https://github.com/k4z3x0r/kazexor-patches/issues/247) liên quan ngôn ngữ, [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) liệt kê ứng dụng. [#259](https://github.com/k4z3x0r/kazexor-patches/issues/259), [#272](https://github.com/k4z3x0r/kazexor-patches/issues/272) và [#319](https://github.com/k4z3x0r/kazexor-patches/issues/319) liệt kê mã gói trong báo cáo tự động. Chưa thấy báo cáo tái hiện bấm nhầm khi đóng trong các mục này.

## Đối chiếu tĩnh

- **PASS** khi so SHA-256 từng tệp với [hồ sơ đầu vào](local-inputs.json). Android Build Tools 36.0.0, `aapt2 dump badging` xác nhận `com.tinder`, mã 17470025 ở cả bốn phần base, arm64_v8a, vi, xxhdpi và 17.47.0 ở base. `apksigner verify --print-certs` xác nhận cả bốn chữ ký và cùng dấu vân tay SHA-256 `8ab14fd750b820574d20c35441ea14a9b5d1959a31040cec12b46bb290f4da1b`. Danh tính nhà phát hành **UNVERIFIED** vì thiếu nguồn độc lập xác nhận chứng thư.
- Dùng `aapt2 dump resources` trên base, lọc 187 tên id chứa report, dismiss, close, cancel hoặc unmatch không phân biệt hoa thường. Tìm mã tài nguyên dạng bốn byte thứ tự thấp trước trong 1.189 XML thuộc res/layout và các biến thể. Đối chiếu cấu trúc bằng `aapt2 dump xmltree base.apk --file res/layout/<tên>.xml`.
- Trong `dialog_censor_menu` có `report_button` và các lựa chọn hủy ghép đôi, chưa tìm thấy nút đóng riêng theo bộ lọc. Trong `user_reporting_modal_layout_view` có hình đóng và ba danh sách thành phần, chưa xác định khoảng cách thực khi danh sách được điền. Trong `bothers_you_unmatch_fragment` có nút đóng cùng `unmatch_cta` và `unmatch_report_cta`. Loại bố cục này vì có thao tác hủy ghép đôi. Không suy ra màn hình đang dùng chỉ từ tên tệp hoặc tham chiếu. Không có căn cứ sửa khoảng cách dùng chung.

## Điều kiện mở lại

1. Xác minh chứng thư và có môi trường thử được phép với hồ sơ tổng hợp. Không truy cập hồ sơ người dùng thật. Đo vị trí và kích thước vùng chạm, kể cả phần mở rộng ngoài biểu tượng, trên máy riêng không root với cỡ chữ 100% và 200%, tiếng Việt và tiếng Anh. Nếu thiếu một trong hai thao tác trên cùng bảng hoặc không tái hiện khó khăn, dừng đề xuất.
2. Trên mẫu giao diện ngoại tuyến có bộ đếm sự kiện, kiểm tra tâm và các mép của vùng đóng, phím quay lại và điều hướng TalkBack. Mỗi lần đóng phải phát đúng một sự kiện đóng, không phát sự kiện báo cáo, hủy ghép đôi, chặn hay tương tác hồ sơ. Hai vùng chạm phải tách rời. Giữ nhãn, thứ tự tiêu điểm và khả năng tiếp cận thao tác báo cáo. Chỉ thử sự kiện báo cáo trên mẫu ngoại tuyến, không gửi báo cáo thật.
3. Chỉ thiết kế bản vá khi xác nhận tài nguyên riêng cho đúng bảng. Kiểm thử âm phải từ chối cấu trúc thiếu, trùng, dùng chung với màn hình hủy ghép đôi hoặc danh sách tạo động chưa xác minh. So bản gốc, đối chứng ký lại và bản vá trên cùng ma trận. Kiểm tra áp dụng hai lần không làm tăng khoảng cách lần nữa và bỏ chọn phục hồi bố cục gốc.

**MANUAL_TEST_REQUIRED** cho hành vi. Chưa chạy Tinder, truy cập hồ sơ, đăng nhập hay thay đổi dữ liệu. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc khảo sát.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của tinder.com](https://tinder.com/.well-known/assetlinks.json) khớp 1/1 chứng thư quan sát trên 4 phần APK của `com.tinder`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
