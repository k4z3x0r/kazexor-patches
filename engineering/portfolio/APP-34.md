# APP-34 · Netflix di động · Keep subtitle previews readable

**BLOCKED** cho triển khai và phân phối. R-34, nhánh `codex/v2-app-34`, thư mục `task-app-34`, mốc `cdbfb406`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét khả năng đọc mẫu trong màn hình chỉnh phụ đề trên điện thoại Android. Phải xác nhận màn hình có vùng xem trước riêng và có hiện tượng che chữ trước khi quyết định sửa. Netflix cho TV thuộc APP-35.

## Hành vi cần giữ

[Netflix hướng dẫn chỉnh phụ đề trên Android](https://help.netflix.com/en/node/100267) qua My Netflix, tên hồ sơ, Manage Profiles, chọn hồ sơ và Subtitle Appearance. Các thay đổi tự lưu và chỉ áp dụng trên thiết bị Android di động. Không giả định nút quay lại sẽ hủy thay đổi. Khôi phục mặc định cũng có thể làm mất lựa chọn trước đó. Hướng dẫn không chứng minh giao diện có mẫu bị cắt chữ.

Đã đọc danh sách vấn đề mở và đóng theo trang, lọc Netflix, subtitle và phụ đề, đối chiếu nội dung cùng bình luận. [#47](https://github.com/k4z3x0r/kazexor-patches/issues/47) liên quan truyền hình ảnh và chụp màn hình. [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) chỉ liệt kê Netflix trong kế hoạch chung. [#259](https://github.com/k4z3x0r/kazexor-patches/issues/259), [#272](https://github.com/k4z3x0r/kazexor-patches/issues/272) và [#319](https://github.com/k4z3x0r/kazexor-patches/issues/319) chứa tên gói trong danh sách theo dõi. Không tìm thấy bằng chứng tái hiện lỗi xem trước ở các mục này.

## Đối chiếu bộ cài

- **PASS** khi so với [sổ đầu vào](local-inputs.json). Bốn SHA-256 khớp từng tệp. Android Build Tools 36.0.0, `aapt2 dump badging` xác nhận `com.netflix.mediaclient` mã 74920 trên cả bốn phần, bản cơ sở 9.96.1 build 16 74920. Mỗi lần chạy `apksigner verify --print-certs` cho chứng thư 36386359… ở API 24–32 và 86e17577… từ API 33. Sổ chỉ ghi nhận chứng thư đầu khớp [khai báo của Netflix](https://www.netflix.com/.well-known/assetlinks.json). Giữ **UNVERIFIED** cho danh tính nhà phát hành của cả bộ.
- Đọc `aapt2 dump resources` trên base.apk. Cả 655 mục layout, 742 mục style, 841 mục dimen và 1.466 trong 1.498 mục id có tên chỉ gồm chữ số. Không tên nào trong bốn nhóm chứa subtitle hoặc caption. Các thuộc tính như castSubtitleTextAppearance hay textAppearanceSearchResultSubtitle không định danh mẫu chỉnh phụ đề.
- Quét nội dung giải nén của 5.513 tệp XML, gồm 5.508 trong base, một trong arm64_v8a, hai trong vi và hai trong xxhdpi. Không thấy chuỗi subtitle hoặc caption khi so chuỗi byte ASCII và UTF-16LE không phân biệt hoa thường. Phép dò không nhận ra tham chiếu số hoặc bố cục dựng khi chạy. Chưa đủ căn cứ sửa khoảng đệm, kiểu chữ hoặc thuộc tính dùng chung.

## Điều kiện mở lại

1. Xác minh nguồn và chứng thư cho phiên bản Android đích. **MANUAL_TEST_REQUIRED** trên máy thử riêng không root, hồ sơ thử được phép. Ghi nhận màn hình và vùng mẫu có tồn tại hay không. Nếu không có mẫu hoặc không tái hiện lỗi thì dừng đề xuất.
2. Giữ nguyên mọi tùy chọn Netflix. Trên thiết bị thử, lần lượt đặt cỡ chữ hệ thống 100% và 200%, kiểm tra dọc và ngang khi ứng dụng cho phép xoay. Đối chiếu phần chữ bị cắt, vùng chồng lấn giữa mẫu và điều khiển, khả năng cuộn đến mục cuối và thứ tự tiêu điểm. Trả cỡ chữ hệ thống về giá trị ban đầu. Không dùng lệnh đặt lại hồ sơ hoặc lưu ảnh màn hình.
3. Chỉ mở triển khai khi xác nhận được bố cục riêng cho mẫu. Thử âm với cấu trúc thiếu, trùng, biến thể ngang chưa xác minh và tài nguyên dùng chung. So bản gốc, đối chứng ký lại và ứng viên. Yêu cầu đọc đủ chữ, điều khiển vẫn dễ chạm, không đổi lựa chọn, không thay giao diện phát, áp dụng lần hai không đổi thêm và bỏ chọn phục hồi XML gốc.

Chưa cài, chạy Netflix, truy cập hồ sơ hay thử phát nội dung. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc khảo sát.

## Kiểm tra lịch sử ký

[Đối chiếu lịch sử](../48-signing-lineage.md) xác nhận cả 4 phần dùng cùng chuỗi 3 chứng thư từ `363863596ea9` đến `86e17577ebe9`. apksigner xác minh v3 và v3.1 trên từng tệp. Khai báo web chỉ khớp khóa đầu, nên giữ UNVERIFIED cho phép so trực tiếp và BLOCKED cho tính năng.
