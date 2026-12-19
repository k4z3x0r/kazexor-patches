# Thử chuyển thư mục gốc và quy tắc phiên bản · 19/12/2026 UTC

Dùng git archive xuất riêng cây v2 từ [eb53ec62](https://github.com/k4z3x0r/kazexor-patches/tree/eb53ec62887bd15d6cdb3aa8787f42f5af1dcba1/v2), gồm 69 tệp tại mốc đó. Dựng với UTC, ngoại tuyến, dùng các thư viện đã có, không dùng lại kết quả tác vụ. Danh mục và MPP khớp bằng chứng. [Kiểm kê](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50428985016/job/155597429133) và [dựng lại Linux](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50428985016/job/155597428993) đạt. [Nghiệm thu](https://github.com/k4z3x0r/kazexor-patches/actions/runs/50428985016/job/155598001057) chặn gói thử.

Bản so sánh đường dẫn thuần túy với dev sẽ bỏ 1.884 đường dẫn, thêm 44, đổi 20 và giữ 5 tệp nguyên trạng. Với main, tương ứng 2.681, 44, 20 và 5. Không áp dụng bản so sánh này vì sẽ thiếu hồ sơ lịch sử, quy tắc dự án và hạ tầng phát hành. Trước khi chuyển cây, cần đối chiếu riêng các tệp giữ lại, quyền tác vụ và đường dẫn sau khi di chuyển.

## Phát hành mô phỏng

Tách [cấu hình phát hành 1.x](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/.releaserc), tệp khóa npm và ba tệp release.mjs, release-bundle.mjs, release.test.mjs sang thư mục kiểm toán. Node 26.15.0, npm 11.21.3. Tải 194 phụ thuộc có mã toàn vẹn SHA-512 qua npm ci với --ignore-scripts. npm audit gồm devDependencies trả 0 phát hiện tại thời điểm kiểm tra. Bộ thử hiện có đạt 8/8 với kho Git cục bộ.

Hai phép thử bổ sung dùng hai kho tạm riêng có thẻ v1.159.0 và commit đánh dấu BREAKING CHANGE. Dùng cùng bộ tính phiên bản, cấu hình và chế độ dryRun như phép thử kênh dev hiện có. Kết quả lần lượt là 2.0.0-dev.1 trên dev và 2.0.0 trên main. Không cấp thông tin xác thực hoặc áp dụng lên GitHub. Chưa kiểm tra xuất bản thực tế hay ký sản xuất.

## Lỗi phát hiện khi tích hợp

[Bước chuẩn bị](https://github.com/k4z3x0r/kazexor-patches/blob/d822105c78cc3ae77fc285e6b88d436bd380d0f0/scripts/release-bundle.mjs) viết khoảng trắng hai bên dấu bằng. Trước khi sửa, kiểm tra từ chối cú pháp đó nhưng bỏ sót ba dạng dòng phiên bản thứ hai. Đã tái hiện bằng kiểm thử. Sau sửa, dùng bản xuất riêng ở trên với công cụ mới và định dạng version = 2.0.0-dev.1, dựng lại từ đầu. Cả 39 kiểm thử đạt, danh mục và SHA-256 MPP không đổi. Chưa thay quy trình phát hành đang hoạt động. Xem [các bước duyệt còn lại](03-release-review.md).
