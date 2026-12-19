# Nghiệm thu trên điện thoại thử riêng

Ngày 19/12/2026 UTC. **REAL_DEVICE_TEST_REQUIRED**. Chưa có số đo từ điện thoại thử riêng. Chỉ thấy máy chính 22081212G có cả hai ứng dụng. Không dùng máy đó để cài hoặc gỡ ứng dụng. Các kết quả [Android 14](12-zalo-android14.md), [Android 15](09-zalo-case.md) và [phiên Locket 30 phút](11-locket-observation.md) đều đến từ máy ảo.

## Điều kiện đầu vào

* Chỉ chọn thiết bị được xác nhận là điện thoại thử độc lập. Khi có nhiều thiết bị, chỉ định đích từng lệnh. Không ghi mã định danh thiết bị, tài khoản, nội dung trò chuyện, ảnh hoặc địa chỉ mạng vào hồ sơ.
* Kiểm tra model, API, ABI ARM64, bản dựng Android, quyền của trình lệnh, trạng thái khởi động đã xác minh và trình khởi chạy. Không suy ra máy chưa từng được can thiệp chỉ từ UID của ADB. Nếu môi trường có đặc quyền thì ghi nhận giới hạn và không dùng kết quả để xác nhận tương thích máy thường.
* Đối chiếu chứng thư, SHA-256 và căn chỉnh từng tệp với [bộ gốc](../docs/compatibility/stock.json), [bản ký thử](runtime.json) và [đối chứng chỉ ký lại](zalo-split.json). Hai thay đổi là tài nguyên tĩnh. Không thêm mã đổi tên gói, quyền hoặc công tắc trong ứng dụng.
* Kiểm tra riêng hai tên gói, kể cả dữ liệu gói đã gỡ. Nếu có bản đang dùng, giữ nguyên. Không tự động cài đè, xóa dữ liệu hoặc gỡ. Với tên gói trùng bản gốc, chỉ chuyển giữa các bộ thử sau khi xác nhận đó là dữ liệu thử có thể bỏ và mã băm vẫn đúng.

## Zalo

1. Trên bộ gốc, xác nhận có thể mở ổn định. Sau khi người giữ máy tự đăng nhập tài khoản thử, xác nhận gợi ý hội thoại bằng văn bản, ảnh và video mẫu trong bảng chia sẻ Android. Nếu không có gợi ý ngay từ đầu, ghi chưa đủ đối chứng.
2. Trên bản chỉ ký lại và bản đã vá, mở từ biểu tượng, lấy mẫu tiến trình và tiền cảnh ở giây 3, 7 và 15 tính từ khi lệnh mở trả về, ghi thời gian thực tế theo đồng hồ đơn điệu. Kiểm tra lý do thoát. Dừng thử chức năng nếu tiến trình thoát hoặc khởi động lặp. Không xử lý bằng cách giả mạo chữ ký hoặc thay cơ chế xác minh.
3. Khi bản vá mở ổn định, lặp lại với cùng loại dữ liệu và trình chia sẻ. Ghi riêng gợi ý do ứng dụng khai báo và gợi ý do hệ thống lưu. Kiểm tra chia sẻ thông thường vẫn vào giao diện chọn người nhận, hủy trước khi gửi. Không gửi cho người ngoài.
4. Bỏ chọn bản vá khi dựng lại từ bộ gốc, kiểm tra phục hồi khai báo và đường chia sẻ. So với [phạm vi XML](05-apk-comparison.md). Ghi rõ kết quả từng loại dữ liệu.

## Locket

1. Người giữ máy đăng nhập bằng tài khoản thử. Dùng ảnh thử không chứa người, có dấu ở tâm và bốn cạnh. Đối chiếu cùng ảnh trên bộ gốc và bản vá.
2. Kiểm tra thêm widget ở 2 × 2, thu theo từng trục, thu cả hai, mở bằng cách nhấn, quay về màn hình chính và phóng lại. Đối chiếu [số đo Pixel Launcher](02-widget-launcher.md) theo số ô vì kích thước pixel phụ thuộc màn hình.
3. Kiểm tra duy trì tỷ lệ, vùng tâm, cách cắt mép và khả năng nhận ảnh thử tiếp theo ở từng kích thước. Lặp sau khi khởi động lại. Ghi riêng giới hạn trình khởi chạy nếu nó không cho thu nhỏ.
4. So thời gian mở, PSS, số lần thoát, ANR, pin và chênh lệch bộ đếm mạng theo UID trong các phiên tương ứng cùng thời lượng, điều kiện mạng, màn hình và mức sử dụng. Không suy ra tiêu hao pin thực từ mô hình máy ảo. Bỏ chọn và dựng lại để kiểm tra hoàn tác.

Lưu biên bản mới kèm phiên bản, mã băm, thời điểm, điều kiện và kết quả từng bước. Giữ các phép đo máy ảo trước đây. Không sửa kết quả thất bại cũ thành thành công. Mỗi kết luận mới phải truy được tới lượt thử thực tế và đúng gói.

## Bằng chứng bắt buộc khi phát hành

Chỉ tạo tệp `engineering/device-acceptance.json` sau khi thử. Ghim SHA-256 của tệp và hai biên bản `engineering/reviews/locket-device.md`, `engineering/reviews/zalo-device.md` vào `pinned`. Mỗi biên bản phải nêu ngày giờ, model, bản dựng, trình khởi chạy, điều kiện thử, SHA-256 của APK đã vá, kết quả từng bước và giới hạn. Không đưa số sê-ri, nội dung tài khoản, ảnh hay nhật ký gốc vào kho.

- Trường `bundle`, `testCertificateSHA256` phải khớp hồ sơ xác minh và chứng thư thử. Ghi `physical`, `rooted` dạng boolean, `api` dạng số nguyên và `abi` theo thiết bị. Ghi thêm bốn chuỗi không rỗng `model`, `build`, `launcher` và `testedUtc` (UTC dạng YYYY-MM-DDTHH:MM:SSZ). Chỉ chấp nhận máy thật ARM64 không root đáp ứng mức API tối thiểu của cả hai ứng dụng.
- Trong `apps`, mỗi mục `locket` và `zalo` ghi băm `stock` (base gốc), bảng `stockParts` ánh xạ tên tất cả các phần gốc sang SHA-256 theo [bộ đã kiểm tra](../docs/compatibility/stock.json), `control` (đối chứng đã ký), `patched` (bản vá đã ký) cùng bảng `checks`. Tên phép thử lấy từ `DEVICE_CASES` trong [cổng phát hành](../scripts/provenance_attribution_gate.py). Thiếu bước hoặc có trạng thái khác PASS đều chặn phát hành.
- Với Locket, thử thêm điều hướng qua lại, cấp và từ chối quyền camera, chụp mẫu, đồng bộ giữa hai tài khoản thử được phép, nhận thông báo khi chạy nền và khi tắt quyền. Không dùng tài khoản hay ảnh cá nhân. Đối chiếu ảnh mới sau khi đổi cỡ và mở lại ứng dụng.
- Mỗi biên bản Markdown ghi nguyên văn bốn giá trị nhận diện lượt thử và băm bản vá. Ghi từng phép thử đúng một lần trên dòng riêng theo dạng `- camera — mô tả điều đã quan sát`, thay tên và nội dung bằng dữ liệu thật. Không dùng riêng nhãn trạng thái làm quan sát.
- Cổng kiểm tra liên kết và độ đầy đủ của hồ sơ. Người duyệt phải đối chiếu các quan sát với lượt chạy thực tế. Không tự tạo chứng từ từ trạng thái tổng hợp.

### Số đo đi kèm từng ứng dụng

Trong mỗi mục ứng dụng, thêm bảng `measurements` gồm đúng hai phiên `stock` và `patched` trên các APK đã khai báo. Ghi cùng thời lượng quan sát `durationMs`, thời gian mở nguội `coldStartMs` tính trong phiên và bộ nhớ `pssKiB` tại cùng mốc. Ba số nguyên này phải dương, thời gian mở ngắn hơn phiên. Ghi chênh lệch byte nhận và gửi theo UID (`rxBytes`, `txBytes`), phần trăm pin đầu và cuối phiên không sạc (`batteryStartPct`, `batteryEndPct`), số lỗi làm ứng dụng đóng (`crashes`) và số lần không phản hồi (`anrs`). Các bộ đếm là số nguyên không âm. Nếu thiếu số đo, không điền số 0 thay thế.

Pin phải trong 0–100% và không tăng. Khi có lỗi hoặc ANR, giữ biên bản để điều tra và dừng phát hành. Ghi điều kiện, cách lấy mẫu và giới hạn độ phân giải pin trong biên bản. Người duyệt đánh giá thời lượng, mức tiêu hao và chênh lệch giữa hai phiên. Cổng chỉ xác nhận cấu trúc và tính nhất quán của số liệu.
