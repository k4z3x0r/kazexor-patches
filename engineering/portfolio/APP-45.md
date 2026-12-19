# APP-45 · Truecaller · Clarify blocked call indicators

R-45 · `codex/v2-app-45` · `task-app-45` · mốc `c4106b29`. **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.truecaller) định danh `com.truecaller`. [22 danh mục lịch sử](inventory.json) có gói này. [Sổ APK](local-inputs.json) chưa có mẫu, chưa xác minh phiên bản, chứng thư hay cách dựng hàng nhật ký.

## Phân biệt cuộc gọi nhỡ và bị chặn

[Trợ giúp Truecaller](https://support.truecaller.com/support/solutions/articles/81000392307-where-is-the-call-log-list-of-recent-calls-and-how-do-i-see-only-outgoing-calls-etc-) mô tả hai bộ lọc riêng. [Hướng dẫn về cảnh báo cuộc gọi rác](https://support.truecaller.com/support/solutions/articles/81000392431-spam-call-detected-but-wasn-t-blocked-why-) cho thấy một cảnh báo chưa đủ để kết luận cuộc gọi bị chặn. Khi rà vấn đề mở, đóng và bình luận theo Truecaller, chưa thấy báo cáo xác nhận lỗi tương phản.

## Phép thử quyết định

1. Trên máy riêng với hai đường dây thử và cấu hình chặn thử có sẵn, tạo một cuộc gọi nhỡ, một cuộc bị chặn. Đối chiếu từng hàng trong danh sách tổng hợp với hai bộ lọc gốc. Không đổi ứng dụng gọi mặc định, danh bạ, quy tắc hay quyền. Không xuất số, ảnh màn hình hoặc nhật ký.
2. Đo nhãn chữ thường ở cả hai giao diện sáng và tối. [Đề xuất](README.md) chỉ còn giá trị nếu nhãn bị chặn dưới 4,5 trên 1 và có tài nguyên riêng. Nếu chỉ có biểu tượng, dừng để đánh giá lại tiêu chí.
3. Trên mẫu tự tạo, yêu cầu chỉ màu chữ của trạng thái bị chặn thay đổi, đạt ít nhất 4,5 trên 1. Từ chối màu dùng chung với cuộc gọi nhỡ, cảnh báo rác hoặc cuộc gọi đi. Không đổi thứ tự, nội dung trợ năng và kết quả lọc. Chưa thực hiện phép đo hoặc biên dịch bản vá.
