# Zalo 26.12.02 · Kiểm tra ba bộ APK tách

**FAIL khi khởi động sau ký thử.** Ngày 19/12/2026 UTC, dùng Pixel 6 ảo riêng chạy Android 15 API 35, bản user, ro.debuggable bằng 0, UID của trình lệnh là 2000. Máy chủ x86_64 hỗ trợ arm64-v8a. Không có tài khoản hoặc dữ liệu người dùng. Đây là thử nghiệm chẩn đoán ngoài quy trình phân phối MPP.

| Bộ cài theo thứ tự | Trả về từ lệnh mở | Tiền cảnh và tiến trình | Kết quả |
|---|---|---|---|
| Gốc, ba phần nguyên trạng | ok | 3/3 | PASS |
| Thay riêng XML ở phần nền, ký thử cả ba phần | ok | 0/3 | FAIL · EXIT_SELF status=0 |
| Chỉ căn chỉnh và ký thử ba phần gốc | ok | 0/3 | FAIL · EXIT_SELF status=0 |

[Biên bản có SHA-256 từng tệp đã cài](zalo-split.json). Cài bằng install-multiple, xác nhận ba mã băm từ đường dẫn gói đã cài. Gỡ bản thử trên chính máy ảo này giữa các lượt. Mở bằng am start -W vào SplashActivity. Lần lượt chờ thêm 3, 7 và 15 giây sau khi lệnh trả về. Đọc pidof, topResumedActivity và lý do thoát từ dumpsys activity exit-info. Chỉ kiểm tra trạng thái khởi động ban đầu. Không thử gửi nội dung.

## Kiểm soát thay đổi

[Công cụ](../scripts/isolate_zalo_xml.py) lấy XML do gói v2 tạo đã qua kiểm tra, so mã băm với [đối chứng](apk-comparison.json) rồi đưa riêng tệp đó vào bản sao APK nền gốc. Trước ký, trong 10.300 mục chỉ res/xml/sharing_shortcut.xml thay đổi. Giữ nguyên resources.arsc, AndroidManifest.xml và 7 DEX. Có thể tái hiện với chính tệp ký thử đã ghi trong biên bản. Tệp kết quả phải chưa tồn tại.

```sh
python scripts/isolate_zalo_xml.py BASE_GOC.apk BAN_THU_DA_KY.apk MOI_CHUA_KY.apk AAPT2
```

Cả hai bộ ký thử dùng cùng hai phần phụ, cùng khóa thử ngoài Git, zipalign -p 4 và apksigner. Đã kiểm tra chữ ký, căn chỉnh và so nội dung từng mục sau ký. So với bộ gốc, công cụ ký thay đổi siêu dữ liệu chữ ký được liệt kê tại signingMetadataDelta. Trong các mục còn lại, bộ đối chứng trùng hoàn toàn và bộ thay XML chỉ khác đúng một mục. Không giả định chứng thư thử có cùng quyền với chứng thư nhà phát hành.

## Kết luận và giới hạn

Kết quả tự thoát tái hiện cả khi giữ nguyên bảng tài nguyên, không gộp APK và không thay XML. Chưa xác định điều kiện nội bộ gây thoát. Không kết luận có kiểm tra cụ thể nào từ mã thoát. Chưa có bằng chứng trên điện thoại ARM64 riêng. Không thay cơ chế xác minh ứng dụng.

Thử riêng chế độ fullResourceEncode của Patcher 2.9.0, SHA-256 đầu ra chưa ký `ab9d54c4f5932072da060046af0e01bcd7d93c46733095f1b1d0d1987013edcd`. Đọc lại 39.643 mã tài nguyên, vẫn đổi 42 tên và thay thêm byte của tệp kê khai Android. Không tích hợp phương án này. [Kiểm tra bổ sung](09-zalo-case.md) giải quyết đổi tên trên quy trình MPP và xác nhận lỗi khởi động vẫn còn. Phép thử tách APK không thay thế nghiệm thu của chính MPP.
