# Kiểm tra đích HTTPS và tải phụ thuộc · 19/12/2026 UTC

Ở [lượt chạy trước](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50432021576) và [lượt kiểm tra sau sửa Zalo](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50433587251), Maven Central trả HTTP 429 trong lần đầu chạy công việc dựng. Lần thứ hai liên quan đến truy vấn com.android.application qua Gradle Plugin Portal. [Cấu hình](../settings.gradle.kts) loại nhóm com.android và androidx khỏi truy vấn đến cổng đó, giữ Google Maven, không thay mã băm hoặc nguồn bản vá. Cấu hình công việc dựng giới hạn bốn tiến trình làm việc. Thử lại toàn bộ lệnh tối đa hai lần sau 30 và 60 giây khi nhật ký Gradle ghi rõ lỗi HTTP 429. Các lỗi khác vẫn kết thúc tác vụ. Không áp dụng cơ chế này cho kiểm thử nghiệm thu hoặc công bố.

[Trình kiểm tra](../scripts/check_docs.py) ngoại tuyến kiểm đường dẫn, tiêu đề đích và nội dung sinh tự động. Chạy thêm lệnh sau để kiểm tra các liên kết HTTPS nội tuyến trong tệp Markdown.

```sh
python scripts/check_docs.py --online
```

Chỉ gửi HEAD qua HTTPS tới tên miền công khai đã duyệt. Không gửi cookie hoặc thông tin đăng nhập. Kiểm tra lại từng bước chuyển hướng. Từ chối tên miền lạ, cổng tùy chỉnh, thông tin người dùng, vòng lặp, lỗi HTTP và đích không trả 200. Đã kiểm thử chuyển hướng hợp lệ, đích không tồn tại, vòng lặp và chuyển ra ngoài danh sách. Kết quả phản ánh khả năng truy cập tại thời điểm chạy, không chứng nhận tính chính xác của nội dung hoặc phát hiện trang lỗi trả mã 200. Đối chiếu giấy phép và mã nguồn dùng hồ sơ riêng.

Lệnh kiểm tra nghiêm ngặt không tự truy cập mạng khi rà soát kho tạm. Công việc links chạy riêng và là điều kiện để chạy bước nghiệm thu.
