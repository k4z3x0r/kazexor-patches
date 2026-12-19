# Zalo 26.12.02 trên Android 15 với hai nhóm đối chứng

Mốc 19/12/2026 UTC, mã nguồn 87826ed54221b2aaeab5b7e88460748cc01d99fb. [Bản ghi đã lọc](zalo-api35-four-arms.json) liên kết SHA-256 của MPP, APK thực sự cài và hai chứng thư. Thử một lượt mỗi bộ, không đăng nhập.

## Kết quả

| Bộ cài | Mẫu ở tiền cảnh | Lý do thoát và mã | Số dấu System.exit mã 0 | Khởi động |
|---|---|---|---|---|
| stock | 3/3 | Không | 0 | PASS |
| control | 0/3 | EXIT_SELF 0 | 1 | FAIL |
| mergedControl | 0/3 | EXIT_SELF 0 | 1 | FAIL |
| patched | 0/3 | EXIT_SELF 0 | 1 | FAIL |

**BLOCKED.** Android đã nhận lệnh mở. Sai khác xuất hiện ngay ở bộ tách chỉ căn chỉnh và ký lại, trước khi gộp hoặc áp dụng XML. Cả hai bộ gộp cũng tự thoát. Không cần thay đổi tài nguyên để tái hiện lỗi. Không có dấu lỗi Java nghiêm trọng, tín hiệu chết mã máy, lỗi khởi tạo DatabaseChatHelper, SecurityException hay lỗi liên kết trong các dòng lọc theo PID. Không suy ra ứng dụng đã kiểm tra chữ ký cụ thể nào hoặc xác định hàm gọi thoát. Chưa thể thử mục chia sẻ, chưa nghiệm thu trên điện thoại.

## Quy trình tái hiện

1. Tạo AVD Pixel 6 riêng, ảnh Google Play API 35 x86_64 có dịch ARM64, 3 GiB RAM, 2 lõi, khởi động mới không dùng snapshot. Xác nhận tên AVD, API 35, UID trình lệnh 2000, ro.debuggable bằng 0 và không có gói com.zing.zalo kể cả dữ liệu còn sót lại. Chỉ thao tác trên AVD đó.
2. Dùng [kiểm tra đầu vào](../scripts/observe_zalo.py) cho ba bộ chính. Với đối chứng gộp bổ sung, đối chiếu [mã băm APK đã gộp](apk-comparison.json), xác minh chứng thư thử bằng apksigner và căn chỉnh bằng zipalign -c -p 4. Cài lần lượt bản gốc, bộ tách ký lại, đối chứng gộp, bản gộp đã vá. Sau mỗi lần cài, kiểm tra SHA-256 tại tất cả đường dẫn do pm path trả về.
3. Chờ 30 giây sau khi xác minh bộ cài. Kiểm tra không còn hồ sơ thoát của tiến trình chính, xóa bộ đệm logcat của máy ảo thử, mở activity mà hệ thống phân giải cho MAIN/LAUNCHER bằng am start -W. Lấy mẫu pidof và topResumedActivity ở giây 3, 7 và 15 tính từ khi lệnh trả về, không cộng dồn các khoảng chờ.
4. Đọc dumpsys activity exit-info cho gói thử. Chỉ đếm dấu hiệu từ các PID chính xuất hiện trong mẫu hoặc trong hồ sơ thoát, không giữ PID hay dòng nhật ký. Xác nhận lại tên AVD và mã băm đã cài trước khi gỡ đúng bộ thử. Dùng cùng AVD theo thứ tự trên, có thể có ảnh hưởng của thứ tự hoặc bộ đệm hệ thống.
5. So SHA-256 của từng mục ZIP sau giải nén, bỏ riêng META-INF/MANIFEST.MF, META-INF/V2-LOCAL.RSA, META-INF/V2-LOCAL.SF và stamp-cert-sha256. Không có khác biệt nội dung ở 10.299, 41 và 632 mục của ba phần gốc so với ba phần ký lại. Trong 10.968 mục đối chiếu của hai APK gộp, chỉ res/xml/sharing_shortcut.xml khác nhau. Phép so này không xác nhận mọi thuộc tính đóng gói hoặc nguồn tải ban đầu.

## Đối chiếu hồ sơ trước

Trường installed_apk_sha256 thứ hai trong [một bản ghi cũ](zalo-api35-exit-path-retest.json) chỉ có 48 ký tự. Không dùng chuỗi đó để xác minh. Mã SHA-256 đầy đủ của phần ARM64 đã ký thử là b64323d7921e953f145860f1b71e31ce952740aff1130e79a44beb2f6cc242da, đối chiếu với [bộ tách](zalo-split.json) và bản cài mới. Giữ bản ghi cũ để truy vết. Dùng activity phân giải thực tế của mỗi lượt, không suy diễn từ tên ghi trong hồ sơ cũ.

## Độ tin cậy của chẩn đoán

Một lần lấy mẫu bộ tách ký lại bị loại vì công cụ đo ban đầu không lấy được PID. Android đặt pid trước process nên thao tác cắt chuỗi ở process có thể làm mất PID hoặc gán PID của bản ghi tiếp theo. Đã gỡ bộ thử sau khi xác nhận mã băm, cài lại, quan sát đủ từ đầu và dùng ranh giới ApplicationExitInfo. Bản gốc cài theo mặc định ADB, các bộ ký thử được đo với --no-incremental. Khác biệt phương thức cài cần được tính đến khi diễn giải quan hệ nhân quả.

Đã sửa [bộ đọc chẩn đoán](../scripts/observe_zalo_isolated.py) trong 2cbf1b70. Ba [kiểm thử](../scripts/test_zalo_exit.py) đạt, bao gồm tiến trình phụ, thiếu trường và nhiều bản ghi. Kiểm tra bổ sung trực tiếp trên hồ sơ thoát API 35 trả về một PID, một EXIT_SELF và một dấu gọi System.exit. Không lưu log thô. Bộ đọc dùng cho đối chiếu này không thay đổi điều kiện API 34 của lệnh capture trong kho.

Đã xác nhận gói thử không còn trên máy ảo sau lượt cuối, sau đó dừng và xóa đúng AVD mới của phiên này.
