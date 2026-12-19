# Kiểm tra trước khi chuyển cây mã

## Phạm vi

Bản thử 2.0.0-dev.1 là kết quả dựng cục bộ có đối chứng trên GitHub. Hai mục trong danh mục chỉ phục vụ kỹ thuật. Không có URL phân phối, chữ ký phát hành hoặc chứng thực nguồn gốc của v2. Các tệp danh mục và tài liệu thử dưới thư mục v2 không thay thế siêu dữ liệu công khai của nhánh đang phát hành.

## Quy trình hiện có

* [CI 1.x](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/.github/workflows/ci.yml) gọi các bộ kiểm tra cho danh mục nhiều ứng dụng, giao diện chung, bản dịch, móc mã, dịch vụ tiếp nhận phản hồi và npm. Các lệnh phụ thuộc vào đường dẫn của cây cũ. Không dùng nhãn đạt của một công việc để suy ra các phép thử khác đã chạy.
* [Phát hành 1.x](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/.github/workflows/release.yml) có thể chạy khi đẩy vào dev hoặc main. [Cấu hình](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/.releaserc) dùng semantic-release. [Mã tạo liên kết cũ](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/scripts/release-bundle.mjs) khởi tạo signature_download_url rỗng. Phải xác minh cách xử lý chữ ký thật trước khi dùng bất kỳ liên kết mới nào. Không suy ra tình trạng khóa từ trường rỗng.
* [Mẫu chính thức](https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/README.md) hướng dẫn dùng quy trình phát hành sẵn có, sinh siêu dữ liệu tự động và giữ lịch sử hợp nhất. Chưa kích hoạt quy trình phát hành trên nhánh thử.

## Trình tự bắt buộc

1. Giải quyết lỗi khởi động Zalo bằng môi trường được hỗ trợ. Nếu không có bản chạy được, loại khỏi danh mục phân phối, cập nhật phạm vi được duyệt và thử lại toàn bộ gói mới. Xác minh ảnh Locket bằng tài khoản thử và máy riêng. Không hạ tiêu chí để công bố gói hiện tại.
2. Duyệt nguồn, điều kiện phân phối và tất cả thông báo. Kiểm tra lại SHA-256 của chính tệp sẽ ký. Xác minh từng thay đổi trong cây thay thế, gồm tệp ẩn, mẫu báo lỗi, thẻ nguồn, tài liệu, quy trình và đường dẫn sinh danh mục. Chạy kiểm tra trên một bản sao đầy đủ. Cây tích hợp cục bộ đang dùng chế độ lấy một phần tệp, vì vậy danh sách thư mục trên đĩa không phản ánh toàn bộ các tệp Git.
3. Mở yêu cầu hợp nhất từ rebuild/v2 vào dev sau khi đạt các điều kiện trên. Soát cài đặt bảo vệ cùng chủ kho. Giữ bước nghiệm thu độc lập và duyệt mọi tác vụ từ xa không thể hoàn tác. Dùng quy trình phát hành đã xét duyệt, kiểm tra chính xác đầu nhánh, thẻ, chữ ký, chứng thực, mã băm, liên kết tải, nội dung MPP và danh mục sau phát hành.
4. Theo dõi bản dev 24–48 giờ. Chỉ xét yêu cầu hợp nhất dev vào main khi có bằng chứng và chủ kho đồng ý. Kiểm tra lại đầu nhánh ngay trước hợp nhất, không gộp mất lịch sử. Sau công bố, tải tệp phát hành để xác nhận mã băm và đối chiếu chứng thực, chạy thử lại phiên bản thật.
5. Nếu phát hiện sai lệch, dừng tiến trình và giữ thẻ cùng bằng chứng. Khôi phục bằng commit đảo qua yêu cầu hợp nhất mới. Ghi sự cố, phiên bản bị ảnh hưởng và kết quả kiểm tra vào biên bản. Không chuyển thẻ cũ sang nội dung mới.

## Mốc đã kiểm tra

Tại [0e97cb2d](https://github.com/k4z3x0r/kazexor-patches/commit/0e97cb2da3f2cadaed2e0dcd223dbfc50475d4c0), [lịch sử](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50422343108/job/155575448261) và [bản dựng](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50422343108/job/155575447973) đạt. Tệp Kotlin tải lại có 60.351.320 byte, không chuyển hướng và khớp SHA-256. Chưa xác định vì sao lần tải trước khác. [Nghiệm thu](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50422343108/job/155576125371) thất bại vì Zalo tự thoát và hai ứng dụng còn thiếu bằng chứng tính năng.
