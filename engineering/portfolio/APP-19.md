# APP-19 · Google Photos · Protect photo selection targets

**BLOCKED** cho triển khai và phân phối. R-19, nhánh `codex/v2-app-19`, thư mục `task-app-19`, mốc `cdbfb406`, ngày 19/12/2026 UTC. Dừng [đề xuất](README.md) tăng vùng chạm cho tới khi đo được thiếu hụt trên bản gốc.

## Hành vi và báo cáo cộng đồng

[Hướng dẫn của Google Photos](https://support.google.com/photos/answer/6220402?co=GENIE.Platform%3DAndroid&hl=en-en) mô tả nhấn giữ ảnh đầu, sau đó chạm từng ảnh hoặc kéo để chọn liên tiếp trên lưới ảnh, trong tìm kiếm và album. Chưa có căn cứ cho rằng dấu kiểm là vùng chạm duy nhất. [Khuyến nghị của Android](https://developer.android.com/guide/topics/ui/accessibility/apps) đặt mục tiêu ít nhất 48 × 48 dp cho vùng tương tác.

Đã đọc [#317](https://github.com/k4z3x0r/kazexor-patches/issues/317) và cả bốn bình luận. Báo cáo thuộc gói 1.158.0 trên Google Photos 8.4.0.1038368332, Android 17 API 37, Samsung SM-S938B không root. Thanh cài đặt nổi che nút dưới màn hình sao lưu thư mục thiết bị. Phản hồi đầu nêu thay đổi ở #320, hai phản hồi tiếp nói về thông báo cập nhật và yêu cầu xác nhận. [Người báo xác nhận hết chồng lấn](https://github.com/k4z3x0r/kazexor-patches/issues/317#issuecomment-7849269010). Vấn đề vẫn mở lúc đối chiếu. Chỉ dùng tình huống này để kiểm tra không thêm lớp nổi. Không suy ra lỗi chọn ảnh hoặc tuyên bố v2 đã sửa #317.

## Đối chiếu tệp

- **PASS** cho đối chiếu [sổ đầu vào](local-inputs.json). SHA-256 của base, arm64_v8a, en, vi và xxhdpi đều khớp. Android Build Tools 36.0.0, `aapt2 dump badging` xác nhận cùng gói `com.google.android.apps.photos` và mã 52841733. Bản cơ sở ghi 8.4.0.1038368332. `apksigner verify --print-certs` xác minh cả năm phần. Mỗi phần có dấu vân tay 3d7a1223… cho API 24–32 và 5aad2bee… từ API 33. [Khai báo của photos.google.com](https://photos.google.com/.well-known/assetlinks.json) khớp đầy đủ dấu vân tay thứ nhất, chưa khớp dấu thứ hai. Giữ **UNVERIFIED** cho nhà phát hành. Không tính chứng thư dấu nguồn là khóa ký ứng dụng.
- `aapt2 dump resources` trên từng phần có bảng tài nguyên cho thấy `dimen/photos_photoadapteritem_checkmark_touch_size` mặc định 48 dp và `dimen/photos_photoadapteritem_checkmark_inset` 4 dp trong base. Không thấy giá trị thay thế theo hai tên này ở en, vi hoặc xxhdpi. Tra mã của hai mục từ chính bảng base, dò riêng từng dãy bốn byte theo thứ tự thấp trước trong 4.824 tệp XML của năm phần (4.812 + 1 + 1 + 1 + 9). Không thấy tham chiếu trực tiếp. Tên và trị số chưa chứng minh vùng nhận chạm thực tế, cách dùng khi chạy hay kích thước hữu hiệu sau bố trí. Không tự trừ phần đệm khỏi 48 dp.

## Điều kiện mở lại

1. **MANUAL_TEST_REQUIRED**. Sau khi xác minh nguồn, dùng máy thử riêng không root, hai ảnh giả đánh số cạnh nhau, không sao lưu hoặc đồng bộ. So lưới dọc và ngang ở mức phóng lớn và nhỏ. Đo riêng vùng nhận chạm và vùng lấy tiêu điểm trợ năng. Kiểm tra chạm tâm mở đúng ảnh ngoài chế độ chọn, nhấn giữ vào chế độ chọn, chọn và bỏ chọn từng ô, kéo qua hai ô, xoay ngang, thoát rồi mở một ảnh. Không xóa, gửi hay chỉnh sửa ảnh.
2. Dừng đề xuất nếu vùng thực đã đạt 48 × 48 dp, không chạm nhầm và không có lỗi trợ năng. Chỉ mở lại nếu tái hiện được sai lệch, xác định đúng cấu hình và chứng minh không tác động ô kế bên. Từ chối sửa XML khi không có tham chiếu riêng, tài nguyên dùng chung, cách nhận chạm do mã chạy quyết định hoặc ô không đủ chỗ.
3. Khi có ứng viên, so bản gốc, đối chứng ký lại và bản vá. Kiểm tra không thay số cột, vùng cuộn hoặc thao tác kéo. Mở cài đặt sao lưu thư mục trên máy thử nếu sẵn có, xác nhận không có lớp nổi che nút dưới rồi thoát không đổi lựa chọn. Kiểm tra bỏ chọn khi dựng lại phục hồi hành vi gốc. Kiểm thử bản vá và Morphe **NOT_APPLICABLE** ở mốc này.

Chưa chạy ứng dụng hoặc truy cập thư viện ảnh. Không đọc mã triển khai cũ, không thay đổi danh mục hay dữ liệu thiết bị.

## Kiểm tra lịch sử ký

[Đối chiếu lịch sử](../48-signing-lineage.md) xác nhận cả 5 phần dùng cùng chuỗi 2 chứng thư từ `3d7a1223019a` đến `5aad2bee6db9`. apksigner xác minh v3 và v3.1 trên từng tệp. Khai báo web chỉ khớp khóa đầu, nên giữ UNVERIFIED cho phép so trực tiếp và BLOCKED cho tính năng.
