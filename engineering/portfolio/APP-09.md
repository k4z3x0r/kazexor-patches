# APP-09 · Brave Nightly · Highlight find toolbar focus

**BLOCKED** cho triển khai và phân phối. R-09, nhánh `codex/v2-app-09`, thư mục `task-app-09`, mốc `76a02aa3`, ngày 19/12/2026 UTC. [Đề xuất](README.md) chỉ xét viền tiêu điểm bàn phím của hai nút chuyển đến kết quả trước và sau khi tìm trong trang. Chưa tái hiện lỗi mất viền.

## Căn cứ và phạm vi

[Google Play](https://play.google.com/store/apps/details?id=com.brave.browser_nightly) xác nhận gói `com.brave.browser_nightly`. [Brave](https://brave.com/download-nightly/) cho biết tính năng thử nghiệm có thể phụ thuộc vào cờ cấu hình và khác giữa Nightly, Beta và Stable. Ghi riêng phiên bản và cấu hình mặc định của Nightly. Không suy rộng kết quả sang kênh khác.

[Hướng dẫn Android](https://developer.android.com/develop/ui/views/touch-and-input/keyboard-input/navigation) dùng phím Tab để kiểm tra từng phần tử nhận tiêu điểm. [Báo cáo Brave #62931](https://github.com/brave/brave-browser/issues/62931) mô tả thanh tìm trong trang mở khi gạt nút vật lý trên OnePlus. Báo cáo này không xác nhận lỗi hiển thị tiêu điểm. Phạm vi đề xuất loại trừ thao tác mở thanh, thanh địa chỉ, tìm kiếm web và màu đánh dấu kết quả trong trang.

Đã rà phân trang các issue mở và đóng theo Brave, mã gói và cụm tìm trong trang bằng tiếng Anh, tiếng Việt. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) cùng hai bình luận chỉ cung cấp lịch sử theo dõi tương thích và lưu trữ. Số liệu của công cụ theo dõi không xác nhận hành vi bàn phím.

## Đầu vào và điều kiện mở lại

[Kiểm kê](inventory.json) ghi nhận 21 thẻ và 21 danh mục phát hành từ `v1.76.0` đến `v1.92.0`. [Danh sách đầu vào](local-inputs.json) chưa có APK đúng gói. **NOT_RUN** cho xác minh chữ ký, kiểm tra tài nguyên và chạy ứng dụng. **NOT_APPLICABLE** cho kiểm định bản vá ở mốc khảo sát.

1. **MANUAL_TEST_REQUIRED**. Khi có APK được phép, đối chiếu nguồn, chữ ký, mã gói, phiên bản và SHA-256. Dùng máy thử riêng không root, bàn phím vật lý và trang HTML cục bộ tự tạo có hai đoạn cách nhau hơn một màn hình. Chọn ba chuỗi cho 0, 1 và 2 kết quả. Không ghi nội dung trang, lịch sử hoặc chuỗi tìm.
2. Chờ bộ đếm ổn định rồi dùng Tab và Shift+Tab qua thanh theo hai chiều. Mỗi lần chuyển tiêu điểm phải giữ chỉ số kết quả và vị trí trang. Với hai kết quả, thử Enter và Space riêng trên từng nút đang bật, kiểm tra mỗi lần chỉ chuyển một bước đúng chiều như bản gốc. Với 0 hoặc 1 kết quả, giữ nguyên trạng thái từng nút, không thêm viền kích hoạt cho nút bị vô hiệu.
3. Thử giao diện sáng và tối, tiếng Việt, tiếng Anh và một ngôn ngữ viết từ phải sang trái. Mục tiêu nội bộ là viền tương phản ít nhất 3:1 với nền liền kề, không bị cắt, không che biểu tượng và biến mất khi rời nút. Giữ nguyên thứ tự tiêu điểm, nhãn TalkBack, phản hồi chạm và nút đóng.
4. Dừng nếu bản gốc đã đạt, nếu nút không nhận tiêu điểm hoặc nếu chỉ tìm thấy tài nguyên dùng chung. Khi tái hiện được lỗi hiển thị, chỉ xét tài nguyên riêng của hai nút. Dùng mẫu tự tạo kiểm tra từ chối sai gói, phiên bản, thiếu hoặc trùng đích. So sánh bản gốc, bản đối chứng ký lại và ứng viên, kiểm tra áp dụng hai lần và khôi phục khi bỏ chọn.
