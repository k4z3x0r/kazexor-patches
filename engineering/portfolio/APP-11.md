# APP-11 · Chess.com · Enlarge move history text

R-11 · `codex/v2-app-11` · `task-app-11` · **BLOCKED**. [Google Play](https://play.google.com/store/apps/details?id=com.chess) nhận diện `com.chess`. [Sổ lịch sử](inventory.json) có 73 thẻ và 72 danh mục phát hành. [Hướng dẫn Chess.com](https://support.chess.com/en/articles/10328363-how-do-i-use-game-review-on-the-app) phân biệt danh sách nước đi dưới bàn cờ với biến do máy tính đề xuất trong lời huấn luyện viên. [Phạm vi](README.md) chỉ xét danh sách nước đã đi trong ván kết thúc.

## Tách lỗi dừng ứng dụng khỏi khả năng đọc

Đã đối chiếu các báo cáo và bình luận [#7](https://github.com/k4z3x0r/kazexor-patches/issues/7), [#8](https://github.com/k4z3x0r/kazexor-patches/issues/8), [#18](https://github.com/k4z3x0r/kazexor-patches/issues/18) và [#45](https://github.com/k4z3x0r/kazexor-patches/issues/45). Chúng phản ánh lỗi khi xem lại hoặc phân tích trên thế hệ trước. Chưa có bằng chứng chữ nhỏ là nguyên nhân. Không dùng kết quả khắc phục lịch sử để nghiệm thu v2.

- Thiếu [APK gốc](local-inputs.json). Khi có bản xác minh, mở ván thử đã hoàn tất, vào xem lại, đi đến nước cuối rồi quay về đầu. Nếu ứng dụng dừng, ưu tiên ghi loại lỗi đã lọc và bước tái hiện trước khi nghiên cứu cỡ chữ. Không tác động ván trực tiếp, đồng hồ hoặc tính toán phân tích.
- So cỡ chữ 100% và 200% với ký hiệu nhập thành dài, phong cấp và chiếu hết. Đọc đủ hậu tố, chọn đúng ô, kiểm tra thế cờ trước và sau từng bước. Ký hiệu trong lời huấn luyện viên phải giữ nguyên.
- Chỉ xét kiểu chữ XML riêng của lịch sử nếu ứng dụng chưa co giãn đúng. Từ chối kiểu dùng chung với bàn cờ, mất kiểu cho một bên hoặc chữ tự vẽ. Trên mẫu tự tạo, áp dụng lần hai không tăng kích cỡ lần nữa. Cần đối chiếu bản gốc, bản ký lại và ứng viên trên cùng ván.
