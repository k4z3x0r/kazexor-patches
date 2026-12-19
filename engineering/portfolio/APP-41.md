# APP-41 · Snapchat · Separate camera flip and flash

R-41, `codex/v2-app-41`, `task-app-41`, mốc `c4106b29`. **BLOCKED**. Giữ quyết định ngừng hỗ trợ. Chưa có mẫu trong [sổ đầu vào](local-inputs.json) cho `com.snapchat.android`, dù [sổ lịch sử](inventory.json) ghi 21 danh mục đã phát hành.

## Rủi ro trước khi thử

- [#37](https://github.com/k4z3x0r/kazexor-patches/issues/37) báo hoạt động đáng ngờ trên ứng dụng đã sửa. Bình luận sau cùng xác nhận ngừng hỗ trợ. [#39](https://github.com/k4z3x0r/kazexor-patches/issues/39) nêu phiên bản 14.36.0.53, chưa chứng minh đăng nhập thành công hay hai nút chồng nhau. Chưa xác minh nguyên nhân từ thiết bị.
- [Snapchat](https://help.snapchat.com/hc/en-us/articles/7012315286164-My-Snapchat-account-is-locked) cảnh báo nguy cơ khóa tài khoản khi dùng ứng dụng bên thứ ba trái phép. Không đưa tài khoản vào bản ký lại. Không sửa xác thực, kiểm tra toàn vẹn hay quyền camera.

## Đánh giá nhu cầu trên bản chính thức

[Hướng dẫn tạo Snap](https://help.snapchat.com/hc/en-us/articles/7012326414612-How-do-I-create-a-Snap) mô tả cả biểu tượng đổi camera và thao tác chạm đúp. Biểu tượng tia sét điều khiển đèn. Chưa xác nhận vị trí tương đối trên điện thoại cụ thể.

Chỉ khi có môi trường được phép, dùng máy thử dọc hướng về bảng màu vô danh. Đo riêng hai vùng chạm ở từng camera. So hai lần đổi bằng nút với hai lần chạm đúp khi đèn tắt. Ghi số lần chạm nhầm và trạng thái đèn sau khi quay về cùng camera, loại khác biệt do phần cứng. Không chụp hay gửi. Dừng [đề xuất](README.md) nếu thao tác sẵn có đáp ứng hoặc không tái hiện lỗi. Chỉ dùng mô hình ngoại tuyến tự tạo để thử bố cục, từ chối mẫu thiếu nút đèn và nút sinh động. Chưa triển khai hoặc nghiệm thu.
