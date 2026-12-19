# APP-54 · Deezer · Clarify repeat mode indicators

R-54, `codex/v2-app-54`, `task-app-54`, mốc `c4106b29`. **BLOCKED**. [Cửa hàng Android](https://play.google.com/store/apps/details?gl=US&id=deezer.android.app) xác nhận `deezer.android.app`. Có [21 danh mục lịch sử](inventory.json) và chưa có [APK gốc](local-inputs.json). Rà vấn đề và bình luận theo Deezer chưa thấy báo cáo liên quan ở kho này.

## Điều cần quan sát

[Thảo luận do cộng đồng Deezer đóng góp](https://en.deezercommunity.com/your-account-favorites-and-playlists-70/tip-how-to-repeat-a-song-or-all-tracks-in-a-playlist-77126) mô tả lặp một bài và cả danh sách. [Một báo cáo Android cũ](https://en.deezercommunity.com/android-47/cannot-loop-a-single-track-on-android-76779) nêu hiện tượng tự thoát chế độ lặp sau lần đầu. Đây là gợi ý ca thử, chưa xác nhận hành vi của bản hiện hành.

## Tách lỗi chỉ báo khỏi lỗi phát

Dùng danh sách hai bài A, B được phép phát theo thứ tự, không phát ngẫu nhiên. Ghi riêng biểu tượng, nhãn TalkBack, trạng thái nút ngẫu nhiên và thứ tự nghe thực tế khi chuyển chế độ bằng nút có sẵn.

- Lặp một bài từ A phải quan sát được A → A → A. Lặp danh sách phải thấy A → B → A. Khi tắt lặp, đối chiếu hành vi cuối danh sách với cài đặt phát tiếp gốc.
- Nếu chế độ tự đổi hoặc âm thanh không theo trạng thái, ghi lỗi riêng và dừng [đề xuất giao diện](README.md). Nếu bản gốc đã có ký hiệu dễ phân biệt khi bỏ màu, không thêm viền.
- Chỉ xét mẫu tự tạo có ba trạng thái tách biệt. Loại biểu tượng dùng chung với phát ngẫu nhiên, thiết bị truyền phát hay trình phát thu nhỏ chưa kiểm tra. Không sửa thứ tự, quyền nghe hoặc hành động phát. Chưa đo hoặc tạo bản vá.
