# Locket · Phiên theo dõi 30 phút chưa đăng nhập

Ngày 19/12/2026 UTC. **PASS trong phạm vi quan sát.** [Dữ liệu đã kiểm tra](soak-long.json) ghi 61 mẫu trong 1.804,47 giây, 15 lần về màn hình chính và mở lại, PSS 59.602–117.369 KiB, trung vị 81.737 KiB. Tiến trình chính giữ nguyên PID và ở tiền cảnh tại các lần kiểm tra. Không có bản ghi thoát mới trong lịch sử tiến trình, không thấy bản ghi thoát do sự cố hoặc ANR khi bắt đầu. Quan sát rời rạc không loại trừ mọi trường hợp giật hay treo thoáng qua. Chưa đánh giá ANR dài hạn sau đăng nhập.

## Điều kiện đo

Pixel 6 ảo tách biệt, Android 15 API 35, bản user, trình lệnh UID 2000, ro.debuggable bằng 0, 2 lõi và 2.048 MiB. Không tài khoản, không ảnh, không đọc dữ liệu cá nhân. Xác nhận SHA-256 của APK ký thử và tệp đã cài là `3bbac16af5623f64272cca055a25af1e8a7f6ec2f39045a51894a1bdd2794f12`. Cùng ảnh hệ thống với [bản thử widget](widget-patched.json). Lần gọi đầu khi ADB chưa sẵn sàng không thu được dữ liệu. Biên bản chỉ dùng lần đo đủ sau khởi động.

Tổng chênh lệch số byte nhận theo UID là 36.676, gửi là 45.087 theo các dòng không gắn thẻ trong netstats. Có buộc cập nhật số liệu trước và sau. Không ghi địa chỉ mạng hay nội dung gói tin. Máy chủ đồng thời thực hiện kiểm toán tài sản. Đây là một lượt quan sát chưa đăng nhập, chưa có đối chứng tương ứng để quy chênh lệch mạng hoặc PSS cho bản vá.

## Tái hiện

Cài đúng gói Locket ký thử trên máy ảo mới tên kazexor-long-locket-35. Đợi hệ thống khởi động xong. [Công cụ](../scripts/soak_locket.py) tích hợp quy trình thu mẫu đã dùng trong lần đo, yêu cầu trước đó đã cài đúng tệp. Chạy trong thư mục ứng viên.

```sh
python scripts/soak_locket.py ADB emulator-5588 engineering/perf-patched.json DU_LIEU_MOI.json --extended
```

Cứ 30 giây kiểm tra tiến trình, tiền cảnh, hồ sơ thoát và PSS. Cứ bốn khoảng thực hiện HOME rồi mở lại qua MainActivity. Đối chiếu từng mẫu của tệp kết quả với nhật ký đo, khóa mã băm tệp trong hồ sơ nguồn. Chưa xác minh bằng máy thật, mức tiêu hao pin, hoặc hành vi nhận, cắt và đồng bộ ảnh của tài khoản thử.
