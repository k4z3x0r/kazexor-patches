# Thử bước chuẩn bị phát hành của v2 · 19/12/2026 UTC

[Bản sửa đề xuất](prepare-v2.patch) dành cho [phần bổ trợ hiện có](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/scripts/release-bundle.mjs), đối tượng Git `22608c6ebdc62d1e77e2cc2d269ced5c22d8de2b`. Giữ chuỗi tác giả trong lịch sử của dự án. Bản sửa chỉ thay prepare. Quy trình đang hoạt động trên main và dev chưa thay đổi.

Bước cũ đặt lại phiên bản của JSON bằng tay và gọi công cụ tài liệu đời 1.x. Bản thử yêu cầu kiểm tra đầu nhánh trước khi ghi, kênh phù hợp với phiên bản, dựng cả DEX và danh mục, so phiên bản sinh từ gói rồi tạo và kiểm tra tài liệu cùng hồ sơ nguồn. Giữ kiểm tra đầu nhánh lần hai. Khi triển khai cần áp dụng bản sửa trên tệp thực, rà soát chữ ký và các điều kiện phát hành trước khi cho phép ghi.

## Tái hiện trên bản sao Git đủ lịch sử

```sh
python engineering/v2/prepare_test.py
```

[Trình thử](prepare_test.py) xuất cây v2 vào thư mục trống, lấy riêng phần bổ trợ từ bản sao dev và áp dụng diff ngoài cây ứng viên. Cấu hình chỉ truyền môi trường cần cho bộ công cụ, chỉ cho phép Git qua file. Trên Windows cần Git for Windows trong Program Files. [Bài thử Node](test_prepare.mjs) gọi hàm prepare thực, không gọi publish hoặc success. Các lần ghi Git chỉ diễn ra trong thư mục tạm, không truyền khóa thử hoặc khóa sản xuất. Gradle có thể tải phụ thuộc đã ghim.

Kết quả cục bộ trên Java 21 và Node 26.15.0 đạt. Lệnh từ chối sai SHA, sai kênh và phiên bản không hợp lệ trước khi thay tệp. Với dữ liệu đúng, README, PATCHES và patches-list.json không đổi, gói MPP khớp SHA-256 `2f1e702859d591cdbe9371932f5d5c6ba48498ea16c5098795e8def423a19948`. Khi đầu nhánh cục bộ di chuyển, phần bổ trợ từ chối. Không tạo thẻ hoặc patches-bundle.json.

Đây là kiểm thử tích hợp trước khi chuyển cây. Bước nghiệm thu chạy riêng và phải đạt trước khi cho phép phát hành. Mã băm trên thuộc lần thử đầu tiên. [Bước kiểm tra ký bổ sung](11-signing.md) chạy sau khi hoàn thành prepare trên gói mới và dùng khóa tạm trong bản sao riêng. Chưa xác nhận triển khai thực trên dev hoặc main.
