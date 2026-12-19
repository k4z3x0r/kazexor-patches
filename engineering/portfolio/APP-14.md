# APP-14 · Duolingo 6.109.5 (2520)

**BLOCKED** cho đề xuất *Make lesson prompts fit*. Rà soát R-14 ngày 19/12/2026 UTC tại `dd4dd31af69ce1da205edd2491d8261d6b6e3c78`, nhánh `codex/v2-app-14`, thư mục `task-app-14`. Chưa thay đổi ứng dụng, danh mục hoặc mã sản phẩm. Chỉ đọc phần khai báo, chữ ký và tài nguyên tĩnh từ bộ APK có sẵn.

## Đầu vào và cách đối chiếu

**PASS** cho danh tính ký của ba phần tại [APP-14](local-inputs.json). Tính SHA-256 riêng cho `base.apk`, `split_config.arm64_v8a.apk`, `split_config.xxhdpi.apk` rồi so từng giá trị với chỉ mục. Dùng Android Build Tools 36.0.0, chạy `apksigner verify --print-certs` và `aapt2 dump badging` cho mỗi phần. Cả ba cùng tên `com.duolingo`, mã phiên bản 2520, API tối thiểu 32 và một chứng thư ký ứng dụng. Base ghi 6.109.5, API đích 36. Hai phần cấu hình không ghi tên phiên bản.

SHA-256 chứng thư ứng dụng `1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731` khớp một trong hai giá trị ở [Digital Asset Links của Duolingo](https://www.duolingo.com/.well-known/assetlinks.json) theo đúng namespace android_app, tên gói và quan hệ delegate_permission/common.handle_all_urls. Tách riêng chứng thư Source Stamp khi đọc kết quả. Xác nhận trên chỉ áp dụng cho chứng thư được tên miền công bố. Chưa có biên nhận tải, chưa xác nhận bộ tách phù hợp mọi cấu hình thiết bị hoặc được phép phân phối lại.

## Phạm vi tài nguyên

- `aapt2 dump resources` cho thấy 1.515 tên bố cục trong base. Đếm theo tên đường dẫn ZIP trong res/layout và các biến thể có 1.537 XML. Hai phần cấu hình không có XML bố cục. Phần ARM64 không có resources.arsc.
- Lấy số hiệu của `id/challengeInstruction` và `id/challengeLatexInstructionStub` từ chính bảng tài nguyên, tra theo bốn byte thứ tự thấp trước trong toàn bộ XML bố cục. Chỉ `res/layout/view_challenge_header.xml` khớp. SHA-256 sau giải nén là `61ce50c05295ba285d79ffb2bdd1b23c3a47649a3885792f53bac2a21cbe355e`. Xác nhận lại bằng `aapt2 dump xmltree base.apk --file res/layout/view_challenge_header.xml`.
- Nút gốc merge có chỉ báo, JuicyTextView nhận nhấn và tiêu điểm, cùng MathLatexViewStub. Các ràng buộc trên và dưới tham chiếu trực tiếp lẫn nhau. Kiểu H1 kế thừa Paragraph với chiều cao theo nội dung. Không thấy maxLines, singleLine hoặc ellipsize ở nút văn bản và hai cấp kiểu. Không có căn cứ để bỏ giới hạn dòng. Bọc riêng văn bản bằng vùng cuộn sẽ thay quan hệ giữa các nút mà ràng buộc đang phụ thuộc.
- Có 65 XML chứa chuỗi ChallengeHeader theo UTF-8 hoặc UTF-16LE. Đây là số ứng viên theo chuỗi. Đọc cây XML riêng của fragment_complete_translation, fragment_listen, fragment_gap_fill, fragment_grammar_scroll và fragment_math_expression_build đều thấy ChallengeHeaderView. Các màn dịch, nghe và điền từ có thêm vùng cuộn. Chưa xác định liên kết khi chạy giữa từng kiểu bài và tệp merge. Không sửa H1 dùng chung, không ép giảm cỡ chữ hay thêm vùng cuộn trên toàn ứng dụng.

## Điều kiện tiếp tục

[Issue 296](https://github.com/k4z3x0r/kazexor-patches/issues/296) và bảy bình luận đã đọc. Báo cáo Android 17 có root nêu dừng ở màn tải với các bản 1.x, hồi báo sau đó nêu thoát sau khoảng 10 giây trên lộ trình, rồi có thể duy trì phiên khi thay tùy chọn. Chưa có bằng chứng về nguyên nhân trong v2 hoặc về cắt chữ. Không đánh dấu vấn đề đã xử lý.

1. **MANUAL_TEST_REQUIRED**. Ưu tiên thử gốc và đối chứng ký lại trên máy thử ARM64 riêng không root, cùng phương thức cài và cấu hình. Mở nguội ba lần mỗi bộ. Đo thời gian đến lộ trình, ở đó ít nhất 60 giây và hoàn tất một bài bằng tài khoản thử được phép. Ghi trạng thái tiền cảnh, lý do thoát và ANR đã lọc. Dừng nếu đối chứng lỗi.
2. Trên bản gốc, thử riêng bài dịch, nghe, điền từ và toán ở chiều rộng 320 và 411 dp, cỡ chữ 100%, 150%, 200%, bàn phím đóng và mở. Cần tái hiện được hướng dẫn bị che hoặc nút tiếp tục không thể chạm. Nếu mọi nội dung đều đọc và thao tác được, loại đề xuất.
3. Nếu có lỗi, thu hẹp thay đổi vào đúng biến thể bài bị ảnh hưởng sau khi xác nhận cấu trúc thực tế. Yêu cầu hướng dẫn đọc được đến cuối, nút tiếp tục và vùng trả lời đều dùng được, tiêu điểm và thao tác nhấn giữ nguyên. Từ chối cấu trúc thiếu, trùng hoặc dùng chung không tách được. Kiểm thử cả bố cục không liên quan, hướng phải sang trái và TalkBack. Không thay quyền, hành vi tài khoản, nội dung bài, nhận thưởng hoặc gói dịch vụ.

**NOT_APPLICABLE** cho thử bản vá và Morphe validate ở mốc này vì chưa có phép biến đổi đáp ứng tiêu chí. Không dùng mã 1.x làm hướng dẫn.

## Khởi động gốc ngày 19/12/2026

**PASS** cho một lần mở mới đến màn hình chào. [Biên bản đã lọc](APP-14-stock-api35.json) ghi đúng ba phần gốc sau cài. AVD Pixel 6 mới chạy ẩn với Google Play Android 15 API 35, ABI x86_64 hỗ trợ dịch ARM64, hai lõi, 2.560 MiB RAM, tắt hai camera, không nạp snapshot. Đã kiểm tra riêng tên AVD, phiên bản hệ thống, quyền shell thông thường, ro.debuggable bằng 0 và không có dữ liệu gói trước khi cài. ADB tạm thời ngoại tuyến lúc khởi động AVD, đã xác nhận lại đúng máy trước khi thao tác.

Cài bằng `adb install-multiple --no-incremental`. Kiểm tra SHA-256 của từng tệp đã cài bằng `pm path` và `sha256sum`. Không có bản ghi thoát trước khi mở. Hệ thống phân giải MAIN/LAUNCHER đến `.app.LoginActivity`. Tính từ khi `am start -W` trả về thành công, tiến trình chính và hoạt động ở tiền cảnh đều hiện diện tại 3, 7, 15 và 65 giây. Sau mẫu cuối, không có bản ghi thoát của gói. Đối chiếu cây giao diện trong bộ nhớ với danh sách nhãn cho phép thấy “Get started” và “I already have an account”. Không lưu ảnh, cây giao diện hay nhật ký gốc. Đối chiếu lại mã băm, gỡ gói thử, xác nhận gói vắng mặt và tắt AVD.

**MANUAL_TEST_REQUIRED** cho lộ trình và bài học. Màn hình chào có lựa chọn bắt đầu và đăng nhập nên lượt thử không dừng ở màn tải đầu tiên. Không nhấn chọn, không đăng nhập, không vào lộ trình. Một lượt trên API 35 chưa xác nhận lỗi của gói đã vá trên Android 17 trong #296. Vẫn cần đối chứng ký lại, các lượt lặp và thử cỡ chữ trên máy riêng trước khi quyết định triển khai.
