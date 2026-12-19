# Zalo · Phân biệt hoa thường khi xử lý tài nguyên

Ngày 19/12/2026 UTC. **PASS khi kiểm tra phạm vi XML, FAIL khi khởi động sau ký.** Hai kết quả độc lập.

## Đối chứng

[Bản thử trước](https://github.com/k4z3x0r/kazexor-patches/blob/ffad85586ab47c9be93f771f3ac989a306ddfd0d/v2/engineering/apk-comparison.json) đổi 42 tên trong bảng Zalo. Đối chiếu theo mã cho thấy cả 42 thuộc 21 cặp chỉ khác chữ hoa và chữ thường, gồm ADD và add. [Bộ mã hóa của Patcher 2.9.0](https://github.com/MorpheApp/morphe-patcher/blob/b9720eab53db7363d446299af4f37131d8c556fa/src/main/kotlin/app/morphe/patcher/resource/coder/ArsclibResourceCoder.kt) dùng TableIdentifier của ARSCLib. Hàm khởi tạo lấy chế độ so tên từ phép thử trên thư mục tạm.

Để cô lập nguyên nhân, biên dịch riêng nguồn Patcher tại b9720eab53db7363d446299af4f37131d8c556fa. Bản nguyên trạng tái hiện 42 thay đổi. Thử riêng chế độ phân biệt hoa thường của TableIdentifier trước khi nạp bảng, giữ bước kiểm tra tên. Số đổi tên về 0. Không tích hợp hoặc phân phối bản công cụ thử nghiệm. Chạy lại bằng Morphe Desktop 2.7.0 nguyên bản, đặt JAR và java.io.tmpdir trong một thư mục NTFS thử riêng phân biệt hoa thường. APK chưa ký trùng từng byte với kết quả thử trên cả hai ứng dụng.

## Biện pháp trong gói

[Bản vá](../patches/src/main/kotlin/io/kazexor/Sharing.kt) tra hai tên ID sau khi mở XML và trước thao tác xóa. Nếu một tên biến mất hoặc hai mã trùng nhau, bản vá báo lỗi. Mẫu này phát hiện lỗi đã tái hiện, không chứng minh mọi tên đều đúng. [Công cụ kiểm tra](../scripts/validate_stock.py) gộp lại từng bộ gốc, chạy riêng 0 và 1 bản vá với --validate, so từng mục giải nén và yêu cầu duy nhất XML đích thay đổi. [Đối chiếu sau ký](apk-comparison.json) kiểm tra lại các mã và tên với aapt2. Điều kiện áp dụng là chọn riêng từng bản vá của gói này.

| Môi trường của CLI chính thức | Zalo | Locket |
|---|---|---|
| NTFS mặc định, gói cũ | 42 tên thay đổi | 0 |
| NTFS mặc định, gói mới | Mã thoát 1, không tạo APK | Không thử lại ở chế độ này |
| NTFS phân biệt hoa thường, gói mới | 0 tên đổi trong 39.643 mã | 0 tên đổi trong 3.281 mã |

Trên Windows có thể tạo thư mục thử **mới và trống** rồi bật thuộc tính riêng của thư mục đó. Không thay thuộc tính thư mục dự án, thư mục người dùng hoặc thư mục tạm toàn hệ thống. Trên hệ thống đã phân biệt hoa thường, chỉ cần chỉ định thư mục sẵn có. Nếu hệ thống không cho phép, dừng phép thử tại đây.

```powershell
New-Item -ItemType Directory -Path .\kx-case-test -ErrorAction Stop
fsutil.exe file setCaseSensitiveInfo .\kx-case-test enable
python scripts/validate_stock.py THU_MUC_APK BUILD_TOOLS MORPHE_CLI_JAR KET_QUA_MOI.json --workspace .\kx-case-test
```

[Biên bản CLI](validation.json) lưu mã băm gói mới, đầu vào, đối chứng chưa ký, đầu ra, bảng và XML. Locket giữ nguyên mã băm APK chưa ký nên các phép đo trên APK ký thử đó vẫn áp dụng. Không thay khóa. Gói cũ và mới cho cùng APK Zalo chưa ký trong môi trường phân biệt hoa thường. Đã ký chính đầu ra này bằng khóa thử, xác nhận zipalign, apksigner và SHA-256 trên máy sau khi cài. Ngoài siêu dữ liệu ký, các mục trước và sau ký trùng nhau.

## Khởi động

[Hai lần mở](zalo-case.json) trên Pixel 6 ảo mới, Android 15 API 35, bản user, ro.debuggable bằng 0, UID trình lệnh 2000, WHPX, 3.072 MiB, không đăng nhập. Cả hai lệnh am start -W trả ok. Sau mỗi lần mở, chờ lần lượt thêm 3, 7 và 15 giây. Không lần nào có tiến trình hoặc màn hình ở tiền cảnh. Đọc lại dumpsys activity exit-info sau hai lần mở cho thấy bốn bản ghi EXIT_SELF status=0 của tiến trình chính. Không suy ra số lần mở từ số bản ghi. Đã dọn máy ảo tạm sau khi lưu kết quả.

[Đối chứng ba bộ tách](06-zalo-split.md) cũng tái hiện tự thoát khi chỉ ký lại. Chưa đủ căn cứ xác định điều kiện bên trong ứng dụng. Chưa xác minh chia sẻ sau đăng nhập hoặc khởi động trên thiết bị ARM64 riêng. Giữ chặn phát hành.
