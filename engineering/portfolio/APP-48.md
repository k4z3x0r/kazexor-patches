# APP-48 · Waze · Make route alternatives readable

**BLOCKED** cho triển khai và phân phối. R-48, nhánh `codex/v2-app-48`, thư mục `task-app-48`, ngày 19/12/2026 UTC, mốc 8197792f. [Đề xuất](README.md) cần chứng minh giờ đến bị cắt hoặc bị phí đường che trên thẻ tuyến thay thế trước khi bắt đầu dẫn đường.

## Nhu cầu và phạm vi

Waze đã có [danh sách tuyến thay thế](https://support.google.com/waze/answer/6262424?hl=en) và [so sánh phí ước tính](https://support.google.com/waze/answer/9370512?hl=en). Trên điện thoại có thể mở danh sách và vuốt lên trước khi bắt đầu hành trình. Phí có thể phụ thuộc loại xe, thẻ và thời điểm. Một số tuyến chỉ báo phí thay đổi. [Hướng dẫn về làn ưu tiên](https://support.google.com/waze/answer/7490936) cũng mô tả thao tác chọn theo giờ đến. Phải giữ nguyên cả vùng chạm và thông tin về điều kiện sử dụng tuyến.

Đã rà danh sách issue mở theo trang và tìm Waze trên cả hai trạng thái. [#249](https://github.com/k4z3x0r/kazexor-patches/issues/249) liệt kê ứng dụng, #247 bàn về ngôn ngữ, #259, #272 và #319 đề cập danh sách mã gói. Không thấy bằng chứng tái hiện lỗi này trong các mục và bình luận đã rà. Chưa có cơ sở xác nhận nhu cầu từ cộng đồng.

## Đối chiếu cục bộ

- **PASS** cho tính nhất quán với [sổ đầu vào](local-inputs.json). Đã đối chiếu SHA-256, chạy `apksigner verify --print-certs` và `aapt2 dump badging` với cả năm phần của com.waze 5.30.0.0 (1030761), gồm base, ARM64, en, vi và xxhdpi. Cả năm khớp dấu vân tay trong sổ. Nguồn chứng thư nhà phát hành vẫn **UNVERIFIED**. Không cài hoặc chạy ứng dụng, không dùng vị trí và không đọc mã bản vá cũ.
- Dùng `aapt2 dump resources` trên base, tra tên `layout/trip_overview_route_card`, rồi đọc `aapt2 dump xmltree base.apk --file res/tto.xml` và quy đổi từng tham chiếu về tên. Chỉ dùng đường dẫn này để tái lập quan sát trên bộ đã băm. Các trường `routeDurationText` và `routeDistanceText` mô tả thời lượng và quãng đường. Không thấy trường riêng xác định đồng thời giờ đến và phí trong cây này. Còn có vùng nhãn, các phần tử Flow, RouteCardOptionsView và hai ComposeView. Không thể suy ra cách bố trí thực tế từ tên. Không sửa ngưỡng dòng, chiều rộng chung hoặc mã tính tuyến.

## Tiêu chí mở lại

1. **MANUAL_TEST_REQUIRED** sau khi xác minh nguồn và có thiết bị thử riêng. Chỉ thử khi đứng yên trên điện thoại, dùng hành trình mẫu được phép, không dùng địa chỉ cá nhân. Xem ít nhất hai tuyến trước khi điều hướng. So màn hình hẹp ở cỡ chữ 100% và 200%, tiếng Việt và tiếng Anh, dạng thu gọn và đã vuốt mở. Nếu chỉ có thời lượng, ghi thiếu đối chứng giờ đến. Nếu đã đọc đủ sau thao tác có sẵn và không chứng minh được bất tiện còn lại, dừng đề xuất.
2. Phân biệt phí có số tiền, phí thay đổi và tuyến không có phí. Không suy diễn thiếu giá là lỗi. Chỉ ghi loại mẫu, số lần chữ bị cắt, đè hoặc mất vùng chạm. Không lưu hình bản đồ, địa chỉ, tọa độ hay tài khoản. Thoát trước bước bắt đầu hành trình. Không thử trên ô tô, không báo sự cố và không chỉnh tùy chọn tuyến.
3. Chỉ mở triển khai khi xác định được vùng hiển thị riêng và lỗi lặp lại. Trên cùng dữ liệu mẫu cố định, so bản gốc, đối chứng ký lại và ứng viên. Mọi nhãn đã có phải đọc đủ, không đè nhau, giữ nguyên thứ tự tuyến, giá trị, cảnh báo, vùng chạm và thứ tự đọc trợ năng. Nếu dữ liệu trực tiếp thay đổi giữa hai lượt, không kết luận về xếp hạng. Từ chối cấu trúc thiếu, dùng chung hoặc trùng. Kiểm tra áp dụng hai lần không đổi thêm và dựng lại khi bỏ chọn khôi phục bố cục. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc khảo sát.

## Đối chiếu bổ sung ngày 19/12/2026 UTC

**PASS** cho danh tính ký. [Khai báo của www.waze.com](https://www.waze.com/.well-known/assetlinks.json) khớp 1/1 chứng thư quan sát trên 5 phần APK của `com.waze`. Kết quả này cập nhật riêng phần xác minh nhà phát hành ở trên. [Phạm vi phép đo](../47-publisher-links.md) chưa xác nhận nguồn tải, quyền phân phối hay hành vi khi chạy. Giữ **BLOCKED** cho bản vá.
