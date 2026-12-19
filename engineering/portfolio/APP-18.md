# APP-18 · Google Maps · Keep distance units together

**BLOCKED** cho triển khai và phân phối. R-18, nhánh `codex/v2-app-18`, thư mục `task-app-18`, ngày 19/12/2026 UTC, mốc `cdbfb406`. [Đề xuất](README.md) chỉ xét khả năng đọc trọn số và đơn vị khoảng cách trên danh sách tuyến xem trước. Chưa tái hiện hiện tượng cắt chữ.

## Hành vi sẵn có và phản hồi

[Hướng dẫn Google Maps trên Android](https://support.google.com/maps/answer/144339/get-directions-amp-show-routes-android?co=GENIE.Platform%3DAndroid&hl=en-GB) mô tả ba lựa chọn tự động, kilômét hoặc dặm. Chọn điểm đi khác vị trí hiện tại để xem trước tuyến. Có thể kéo bảng thông tin tuyến lên để xem danh sách chỉ đường. Không cần thêm bộ đổi đơn vị, thay cách làm tròn hoặc dùng vị trí cá nhân để thực hiện phép thử.

Đã đọc danh sách vấn đề mở theo trang và cả bốn bình luận của hai báo cáo. Cả hai dùng mã gói `com.google.android.apps.maps.x0r` trên Android 17 và còn mở. Không có xác nhận về lỗi cắt đơn vị ở màn hình đề xuất.

- [#250](https://github.com/k4z3x0r/kazexor-patches/issues/250) trên 26.49.00.1032234246 với v1.153.0-dev.3 nêu việc một số mục vẫn dùng hệ mét sau khi chọn hệ Anh, gồm vùng tốc độ trung bình, giới hạn cá nhân và ngưỡng thu phóng. Ba bình luận lần lượt thông báo sửa, phát hành rồi mở lại chờ xác nhận. Chưa xác nhận kết quả của người báo.
- [#285](https://github.com/k4z3x0r/kazexor-patches/issues/285) trên 26.50.01.1037654286 với v1.154.0 mô tả biểu tượng xe lệch xuống góc trái và hiển thị ô vuông. Bình luận duy nhất thông báo sửa trên dev và đề nghị thử lại. Không suy ra lỗi thoát ứng dụng từ nhãn phân loại. Không sử dụng biểu tượng hoặc cách triển khai cũ.

## Bộ cài và vị trí tác động

**PASS** cho đối chiếu [bộ cài cục bộ](local-inputs.json). Kiểm lại SHA-256, chạy `apksigner verify --print-certs` và `aapt2 dump badging` bằng Android Build Tools 36.0.0 trên bốn phần base, arm64_v8a, vi và xxhdpi. Cả bốn khớp mã gói `com.google.android.apps.maps`, mã phiên bản 1068929364 và băm trong sổ. Bản cơ sở ghi 26.50.01.1037654286. Hai chứng thư theo phạm vi API là f0fd6c5b… cho API 24–32 và 7ce83c1b… từ API 33. Bằng chứng [liên kết ứng dụng](https://maps.google.com/.well-known/assetlinks.json) đã lưu trong sổ chỉ đối chiếu được chứng thư đầu. Giữ **UNVERIFIED** cho nhà phát hành của cả bộ.

Tra tên bằng `aapt2 dump resources` trên từng phần có bảng tài nguyên. Trong 594 bố cục và 2.615 mã id ở base có năm id chứa chuỗi distance. Với từng id, tìm bốn byte theo thứ tự thấp trước trong 2.965 tệp XML giải nén, sau đó đối chiếu bằng `aapt2 dump xmltree`. Bảy tệp chứa tham chiếu đều ở base.

- Bốn bố cục step_instruction_content dùng chung `id/distance_text` cho TurnCardStepDistanceTextView, một dòng và dấu lược cuối. Mã này còn nằm trong iconic_landmark_primary_layout trên StrokedTextView. Không sửa chung theo id hoặc bỏ giới hạn dòng ở mọi thẻ chỉ rẽ.
- Hai tệp còn lại là turn_card_layout cho hướng dẫn đi bộ tăng cường và location_sharing_slider_layout cho chia sẻ vị trí. Chưa chứng minh bố cục nào riêng cho nhãn khoảng cách của danh sách tuyến. Phép rà XML không loại trừ khả năng tạo nhãn khi chạy.

## Điều kiện mở lại

1. **MANUAL_TEST_REQUIRED** sau khi xác minh nguồn. Trên điện thoại thử riêng không root, khi đứng yên, không cấp vị trí, dùng hai địa điểm công cộng nhập tay. Chỉ xem trước, không khởi hành. So tuyến ngắn và dài ở ba tùy chọn đơn vị, chữ 100% và 200%, hai hướng màn hình, tiếng Việt và tiếng Anh. Ghi trạng thái cắt chữ, kích thước khung và việc che khuất nút, không lưu hành trình hoặc tài khoản.
2. Dừng nếu bản gốc hiển thị đủ hoặc có lựa chọn tương đương. Chỉ mở triển khai khi xác nhận đúng một nhãn riêng theo từng biến thể. Từ chối tài nguyên thiếu, trùng, dùng chung với chỉ rẽ, mốc tăng cường hoặc chia sẻ vị trí. Không chỉnh trị số, đơn vị, thứ tự tuyến, thông báo tốc độ, quyền hay giao diện dẫn đường.
3. Đối chiếu gốc, đối chứng ký lại và ứng viên theo cùng thiết lập. Số và đơn vị phải đọc trọn, đúng như nhãn đầy đủ của bản gốc, không che thời gian hoặc vùng chạm. Thử đổi đơn vị rồi quay lại, đọc bằng TalkBack và hủy. Kiểm tra áp dụng lần hai không đổi thêm, bỏ chọn khôi phục, mã DEX giữ nguyên. Chưa chạy Maps hay dùng vị trí. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc khảo sát.

## Kiểm tra lịch sử ký

[Đối chiếu lịch sử](../48-signing-lineage.md) xác nhận cả 4 phần dùng cùng chuỗi 2 chứng thư từ `f0fd6c5b410f` đến `7ce83c1b71f3`. apksigner xác minh v3 và v3.1 trên từng tệp. Khai báo web chỉ khớp khóa đầu, nên giữ UNVERIFIED cho phép so trực tiếp và BLOCKED cho tính năng.
