# APP-35 · Netflix cho Android TV · Trace remote focus across profiles

**BLOCKED** · R-35 · `codex/v2-app-35` · `task-app-35` · `c4106b29`.

[Netflix trên Google Play](https://play.google.com/store/apps/details?id=com.netflix.ninja) dùng `com.netflix.ninja` trong phạm vi này. [Lịch sử](inventory.json) ghi 22 danh mục. [Sổ APK](local-inputs.json) có bản điện thoại nhưng thiếu bộ này. [#47](https://github.com/k4z3x0r/kazexor-patches/issues/47) và bình luận mô tả danh sách truyền màn hình trống của `com.netflix.mediaclient`. Không chuyển kết quả đó sang bộ chọn hồ sơ trên TV. [Netflix giải thích](https://help.netflix.com/en/node/114781) thời điểm yêu cầu mã PIN có thể khác theo thiết bị. Không lấy việc hiện hộp nhập mã làm thước đo tiêu điểm.

## Đường di chuyển an toàn

- **MANUAL_TEST_REQUIRED** trên TV Android được hỗ trợ với tài khoản thử sẵn có hồ sơ thường và hồ sơ khóa. Từ bộ chọn, dùng phím hướng qua từng ảnh đại diện sáng và tối rồi quay lại. Không nhấn chọn, đọc mã, mở hồ sơ hoặc thay thiết lập. Chỉ lưu số lần mất dấu và độ tương phản của viền với nền liền kề.
- Chỉ xem xét [thay đổi](README.md) nếu tiêu điểm khó phân biệt trên bản gốc đã xác minh. Mẫu tổng hợp phải phân biệt trạng thái đang trỏ với đang dùng, đang khóa và sửa hồ sơ. Từ chối tài nguyên chung với biểu tượng khóa, màu nhãn hoặc điều khiển phát.
- So sánh gốc, ký lại và ứng viên trên cùng màn hình. Mục tiêu viền đang trỏ đạt tối thiểu 3:1 với nền liền kề, không bị cắt và chỉ có một viền tiêu điểm. Không đổi biểu tượng khóa, tên, trình tự hoặc hồ sơ hiện tại. Dừng nếu ký lại ảnh hưởng truy cập. Chưa thử thiết bị.
