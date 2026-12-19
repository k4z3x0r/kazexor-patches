# APP-51 · TikTok · Improve caption editor spacing

R-51 · `codex/v2-app-51` · `task-app-51` · mốc `c4106b29`. **BLOCKED**. [TikTok](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically) dùng `com.zhiliaoapp.musically`, riêng với APP-52. [Lịch sử](inventory.json) ghi 27 danh mục đã phát hành. Chưa có [bộ APK](local-inputs.json).

## Chỉnh chữ và chỉnh thời điểm

[TikTok xác nhận](https://newsroom.tiktok.com/auto-captions-on-tiktok?lang=en-GB) người tạo có thể sửa nội dung phụ đề tự động. Chưa có bằng chứng rằng bản Android đang xét cho chỉnh mốc thời gian theo từng dòng. Loại trường mô tả bài đăng, lớp chữ trang trí và phụ đề khi xem.

Các kết quả [#88](https://github.com/k4z3x0r/kazexor-patches/issues/88), [#170](https://github.com/k4z3x0r/kazexor-patches/issues/170), [#219](https://github.com/k4z3x0r/kazexor-patches/issues/219) và [#269](https://github.com/k4z3x0r/kazexor-patches/issues/269) nhắc TikTok trong cấu hình Locket. Không có bằng chứng qua các báo cáo này rằng hai dòng phụ đề đè lên nhau.

## Thử nghiệm đề xuất

Dùng video tổng hợp có hai cụm lời cách nhau bằng khoảng lặng và chỉ báo khung hình. Nếu cần tải nội dung lên dịch vụ chưa được phép hoặc không có bảng thời điểm theo dòng, dừng. Khi bàn phím mở và phông ở 200%, sửa dòng thứ nhất cho xuống dòng, sau đó chọn dòng thứ hai. Kiểm tra không bị che dấu tiếng Việt, không đặt nhầm con trỏ và vẫn cuộn tới dòng cuối.

Trên mẫu tự tạo chỉ cho phép thay khoảng cách dòng trong vùng soạn. Từ chối kiểu chữ dùng chung với lớp phụ đề xuất ra video. So từng cặp thời điểm vào và ra trước, sau khi chỉ sửa chữ, kiểm tra cùng khung hình lúc xem trước rồi hủy, không đăng. Chưa triển khai [đề xuất](README.md) hoặc thử trên máy.
