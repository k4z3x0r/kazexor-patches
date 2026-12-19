# Đối chiếu APK cục bộ theo phiên bản Android

Ngày 19/12/2026 UTC. Mốc đầu vào cdbfb406. Công cụ 934ac027 và kiểm tra bổ sung 6c2e837c. Tất cả tệp APK nằm ngoài Git. Không có bước tải, cài đặt, chụp màn hình hoặc đọc dữ liệu cá nhân trong phép đối chiếu này.

## Tái lập

Dùng Python 3.12 trở lên và Android SDK Build Tools 36.0.0. Chạy từ gốc kho, đối số đầu là thư mục các bộ cài đã được phép kiểm tra. [Công cụ](../scripts/verify_portfolio_apks.py) đối chiếu [danh sách đầu vào](portfolio/local-inputs.json) và [sổ quan sát](portfolio/verified-inputs.json) trước khi dùng aapt2 và apksigner. Không tự cập nhật băm khi một tệp khác dự kiến.

```powershell
python -X utf8 scripts/verify_portfolio_apks.py ../../zaxor-patches/apks "$env:ANDROID_HOME/build-tools/36.0.0"
```

Đối chiếu chính xác tên từng phần, SHA-256, mã gói, mã phiên bản, tên phiên bản ở base, tên split và tập người ký theo API. Mỗi bộ phải có một base. Trên CI không có APK, cổng nghiêm ngặt chỉ đối chiếu dữ liệu đã ghim, sổ nhiệm vụ, nguồn và mẫu chạy. Xác minh chữ ký từ tệp thật chỉ thực hiện tại máy có bộ cài.

## Kết quả và phạm vi

- **PASS** cho nhận dạng 62 tệp thuộc 18 bộ. Mười một bộ trả về một người ký theo dạng #1. Bảy bộ còn lại trả về hai khoảng, API 24–32 và từ API 33. Không đưa chứng thư dấu nguồn vào danh sách người ký ứng dụng.
- Trong bảy bộ có hai khoảng, Facebook, Messenger và Threads chưa có bằng chứng nhà phát hành tương ứng. Bốn bộ Maps, Photos, Instagram và Netflix chỉ khớp chứng thư API 24–32 trong lần kiểm tra khai báo công khai. Không suy rộng kết quả sang API 35. Không kết luận tệp giả mạo từ dữ liệu thiếu.
- **PASS** theo hồ sơ nhà phát hành đã ghim cho Duolingo, Reddit, Spotify và hai bộ thử Locket, Zalo. Mười ba bộ còn lại **UNVERIFIED**. Việc so trùng chứng thư không xác nhận quyền phân phối, tính năng hoặc độ an toàn của mọi đường chạy.
- [Duolingo](portfolio/APP-14-stock-api35.json), [Reddit](portfolio/APP-40-stock-api35.json) và [Spotify](portfolio/APP-43-stock-api35.json) có bốn mẫu từ 3 đến 65 giây trên máy ảo. Cổng giữ riêng lần gọi theo gói bị lỗi của Reddit và trạng thái chưa thử bài học của Duolingo. Cấm dùng trường đếm khác che bản ghi thoát. Không đưa ba ứng dụng vào danh mục.

## Đối chiếu từng ứng dụng có bộ cài

[Booking](portfolio/APP-06.md), [WARP](portfolio/APP-12.md), [Duolingo](portfolio/APP-14.md), [Facebook](portfolio/APP-15.md), [Facebook Lite](portfolio/APP-16.md), [Messenger](portfolio/APP-17.md), [Maps](portfolio/APP-18.md), [Photos](portfolio/APP-19.md), [Instagram](portfolio/APP-27.md), [Threads](portfolio/APP-28.md), [Locket](37-locket-login.md), [Netflix](portfolio/APP-34.md), [Reddit](portfolio/APP-40.md), [SoundCloud](portfolio/APP-42.md), [Spotify](portfolio/APP-43.md), [Tinder](portfolio/APP-44.md), [Waze](portfolio/APP-48.md) và [Zalo](34-zalo-reverse.md). Còn 40 gói trong [danh sách lịch sử](portfolio/inventory.json) chưa có bộ đầu vào. Giữ từng quyết định độc lập.
