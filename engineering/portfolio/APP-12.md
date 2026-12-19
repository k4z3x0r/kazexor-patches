# APP-12 · 1.1.1.1 với WARP · Clarify connection status

**BLOCKED** cho triển khai và phân phối. R-12, nhánh `codex/v2-app-12`, thư mục `task-app-12`, mốc `8197792f`, ngày 19/12/2026 UTC. [Đề xuất](README.md) tăng độ tương phản của dòng trạng thái vẫn là giả thuyết. Chưa có số đo cho thấy dòng này khó đọc.

## Phân loại báo cáo

- [#349](https://github.com/k4z3x0r/kazexor-patches/issues/349) nêu WARP 6.38.11, gói vá 1.154.0, Android 17 API 37 ARM64 và giao diện tiếng Anh. Chưa có bước tái hiện, triệu chứng, lỗi được ghi hay bình luận. Không thể kết luận ứng dụng tự thoát, hiển thị sai hoặc thiếu tương phản. Cần thao tác đầu tiên gặp lỗi, kết quả thực tế và kết quả mong đợi trên bản gốc cùng phiên bản. Không cần thông tin tài khoản hay lưu lượng mạng.
- [#282](https://github.com/k4z3x0r/kazexor-patches/issues/282) có tiêu đề và trường ứng dụng ghi WARP, nhưng phần mô tả, [phản hồi đầu](https://github.com/k4z3x0r/kazexor-patches/issues/282#issuecomment-7808753860) và [phản hồi tiếp](https://github.com/k4z3x0r/kazexor-patches/issues/282#issuecomment-7824788405) nói về tải ảnh từ thư viện của Locket 2.5.2 và hành vi sau khi mở lại. Loại khỏi bằng chứng lỗi WARP. Chưa xác nhận nguyên nhân của Locket. Không tải tệp đính kèm, không thay đổi hai báo cáo.

## Dữ liệu và ranh giới

**PASS** cho đối chiếu SHA-256 của bốn tệp APK tại máy với [sổ đầu vào](local-inputs.json) của `com.cloudflare.onedotonedotonedotone` 6.38.12 (5722). Đã so từng tên và băm của bản cơ sở, ARM64, tiếng Việt và xxhdpi. **UNVERIFIED** cho danh tính bên phát hành. [Trang sản phẩm](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) không chứng thực bộ tệp này. Phiên bản cục bộ cũng khác #349.

[Hướng dẫn Android của Cloudflare](https://developers.cloudflare.com/warp-client/get-started/android/) phân biệt WARP dành cho cá nhân với Cloudflare One, mô tả chế độ chỉ mã hóa DNS và bước cài hồ sơ VPN. Việc chọn chế độ chưa chứng minh kết nối đã hoạt động. Không sửa quyền, dịch vụ, cấu hình VPN, DNS, tuyến mạng, tài khoản hay thuê bao. Chưa chạy ứng dụng, cấp quyền, đọc mã bản vá cũ hoặc thay đổi mạng.

## Điều kiện mở lại

1. Xác nhận nguồn bộ cài và chứng thư trước khi thử trên điện thoại riêng không root. Điều tra #349 riêng khi có mô tả tái hiện và phiên bản phù hợp. Khi chỉ có 6.38.12, ghi kết quả riêng cho 6.38.12.
2. **MANUAL_TEST_REQUIRED**. Trên máy thử chưa có hồ sơ VPN, đo ba lần mở nguội. Ghi trạng thái tiền cảnh sau 3, 7, 15 và 65 giây, số lần thoát hoặc ANR và nhãn trạng thái. Chủ máy thử tự quyết định việc chấp thuận điều khoản. Nếu đến được hộp thoại cấp quyền VPN, chọn từ chối. Kiểm tra nhãn ngắt kết nối khi quay lại và sau khi mở lại. Dừng nếu ứng dụng yêu cầu cài hồ sơ để tiếp tục. Không suy rộng sang trạng thái đã kết nối.
3. Đo độ tương phản chữ và nền tại nhãn ngắt kết nối trong hai chủ đề, tiếng Việt và tiếng Anh, phông 100% và 200%. Mục tiêu thiết kế là ít nhất 4,5 trên 1, không cắt chữ, không đổi nội dung hoặc màu cảnh báo. Nếu bản gốc đáp ứng hoặc có cài đặt tương đương, dừng đề xuất.
4. Chỉ xét sửa XML khi xác định được tài nguyên riêng cho đúng nhãn và mọi biến thể. Từ chối trường hợp thiếu, trùng, dùng chung với lỗi hoặc áp màu khi chạy. Khi có ứng viên, so bản gốc, đối chứng ký lại và bản vá theo cùng quy trình. Kiểm tra áp dụng lần hai không đổi thêm, chỉ XML dự kiến khác ngoài chữ ký, bỏ chọn khôi phục giao diện gốc. Kiểm thử bản vá và Morphe hiện **NOT_APPLICABLE**.

## Rà soát bổ sung

[#353](https://github.com/k4z3x0r/kazexor-patches/issues/353) ghi 6.38.12 (5722), trùng phiên bản và mã của bộ tại máy. Phần mô tả vẫn là mẫu, chưa có bình luận tại thời điểm kiểm tra. Chưa xác định yêu cầu thay đổi trạng thái kết nối. Không dùng thông tin phiên bản làm chứng cứ danh tính ký.
