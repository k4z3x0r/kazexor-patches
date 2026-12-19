# Quy tắc đóng góp KazeXor Patches v2

## Phạm vi đang hoạt động

- Mã bản vá đang hoạt động chỉ nằm trong `patches/src/main`. Gói hiện hỗ trợ hai ứng dụng và hai thay đổi tài nguyên tĩnh như ghi trong `patches-list.json`.
- Hồ sơ 1.x được giữ ở `engineering/v2/` và `engineering/archive/legacy-1x/` để kiểm tra lịch sử. Đây không phải mã sản phẩm hay nguồn thiết kế cho v2.
- Dự án đã tiếp xúc với mã và hồ sơ 1.x; không tự nhận chứng nhận độc lập sạch. Không chuyển các bản vá, dấu vân tay, móc DEX, tài nguyên hay giao diện 1.x sang danh mục mới.
- Chỉ mở rộng ứng dụng hoặc tính năng khi có mục tiêu cụ thể, APK gốc được xác minh, ranh giới bảo mật và tiêu chí nghiệm thu đo được.

## Nguồn gốc và giấy phép

- Giữ nguyên giấy phép, bản quyền, thông báo và nguồn trích dẫn. Ghi chính xác nguồn, commit, mã băm, người đóng góp, giấy phép, phụ thuộc và bằng chứng trong `docs/provenance-registry.json`.
- Dùng phân loại `UNVERIFIED` khi chưa đủ bằng chứng. Không gán công sức cho người khác, không tuyên bố Morphe bảo trợ, và không thêm hạn chế GPL riêng cho KazeXor.
- Trước khi giữ lại mã phát sinh từ bên thứ ba, rà từng tệp và giấy phép. Các phần đã xác minh được liệt kê trong `NOTICE`, `THIRD_PARTY_NOTICES.md` và `docs/UPSTREAM.md`.

## Nhánh, kiểm thử và phát hành

- Phát triển trên nhánh ngắn hạn nhắm vào `dev`. Không commit trực tiếp lên `main`, không viết lại lịch sử công khai, không di chuyển hay thay thẻ cũ.
- Lưu từng mốc có ý nghĩa dưới `engineering/`. Không lưu nhật ký thô, dữ liệu tài khoản, APK thử hoặc khóa ký.
- Dùng Gradle wrapper đã ghim, dependency verification nghiêm ngặt, kiểm thử, kiểm tra API Android, trình xác minh DEX, cổng provenance và `Morphe --validate` với đúng APK stock được phép.
- Báo đúng `PASS`, `FAIL`, `BLOCKED`, `NOT_RUN`, `NOT_APPLICABLE`, `MANUAL_TEST_REQUIRED` hoặc `REAL_DEVICE_TEST_REQUIRED`. Không biến kết quả môi trường giả lập thành xác nhận trên máy thật.
- Zalo 26.12.02 hiện bị chặn phát hành: gói ký thử tự thoát trên AVD API 34/35. Không đổi nhánh thoát phỏng đoán hoặc phát hành cho tới khi có nguyên nhân tái hiện, bản dựng khớp hồ sơ đã kiểm thử và nghiệm thu tính năng.
- Chỉ phát hành bản phát triển khi toàn bộ cổng bắt buộc đạt. Bản ổn định cần PR `dev` sang `main`, ít nhất 24 giờ kiểm chứng bản phát triển, so SHA đầu nhánh kỳ vọng và xác nhận chủ dự án trước khi công bố.

## Riêng tư và vận hành cộng đồng

- Không yêu cầu mật khẩu, mã xác nhận, nội dung tin nhắn hay thông tin định danh thiết bị. Chẩn đoán phải lọc dữ liệu và được lưu ngoại tuyến.
- Không tự gửi thư hoặc tin nhắn cho maintainer, không tự đóng issue. Chỉ thay đổi metadata phát hành lịch sử theo phạm vi đã được chủ dự án xác nhận.
- Tên bản vá phải mô tả hành vi thật. Danh mục và tài liệu được sinh bằng quy trình chính thức; số lượng phải khớp nội dung gói.
