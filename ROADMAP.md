# Điều kiện để chuyển sang v2

1. Giữ cả Zalo và Locket trong phạm vi v2. Nếu Zalo chưa mở ổn định sau đóng gói, giữ chặn phát hành. Đối chiếu gói gốc và gói ký thử trên thiết bị ARM64 riêng theo [quy trình thử](engineering/13-device-acceptance.md).
2. Thử Locket với ảnh thử, trình khởi chạy thật và tài khoản tách biệt. Đo hồi quy theo [tiêu chí](engineering/01-requirements.md). Chỉ xét phát hành khi cả hai ứng dụng đã đạt.
3. Hoàn tất rà soát nguồn, thư viện, quy trình phát hành và các bước kiểm tra CI. Kiểm tra từng thay đổi trước khi thay cây mã đang hoạt động.
4. Duyệt yêu cầu hợp nhất vào dev, xác minh bản thử và theo dõi 24–48 giờ trước khi xem xét main. Cần chủ dự án đồng ý trước khi phát hành chính thức.
