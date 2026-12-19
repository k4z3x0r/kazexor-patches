# Đối chiếu chứng thư ký của 18 bộ APK

Ngày 19/12/2026 UTC. Đợt kiểm tra sau f1166f35. Đã chạy lại aapt2 và apksigner 36.0.0 trên 62 tệp. So với [đợt trước](39-portfolio-inputs.md), thêm 9 bộ đủ bằng chứng danh tính ký. Tổng 14 bộ gồm 12 bộ khớp đầy đủ trong bảng và hai bộ Locket, Zalo khớp [mốc gốc](../docs/compatibility/stock.json). WARP chưa có khai báo phù hợp. 40 mã gói khác chưa có bộ cài. Không nâng trạng thái triển khai hay phân phối.

| Mã | Gói | Nguồn | Chứng thư khớp / đã quan sát | Danh tính ký |
|---|---|---|---|---|
| APP-06 | com.booking | www.booking.com | 1/1 | PASS |
| APP-14 | com.duolingo | www.duolingo.com | 1/1 | PASS |
| APP-15 | com.facebook.katana | www.facebook.com | 2/2 | PASS |
| APP-16 | com.facebook.lite | www.facebook.com | 1/1 | PASS |
| APP-17 | com.facebook.orca | www.messenger.com | 2/2 | PASS |
| APP-18 | com.google.android.apps.maps | maps.google.com | 1/2 | UNVERIFIED |
| APP-19 | com.google.android.apps.photos | photos.google.com | 1/2 | UNVERIFIED |
| APP-27 | com.instagram.android | www.instagram.com | 2/2 | PASS |
| APP-28 | com.instagram.barcelona | www.threads.com | 2/2 | PASS |
| APP-34 | com.netflix.mediaclient | www.netflix.com | 1/2 | UNVERIFIED |
| APP-40 | com.reddit.frontpage | www.reddit.com | 1/1 | PASS |
| APP-42 | com.soundcloud.android | soundcloud.com | 1/1 | PASS |
| APP-43 | com.spotify.music | open.spotify.com | 1/1 | PASS |
| APP-44 | com.tinder | tinder.com | 1/1 | PASS |
| APP-48 | com.waze | www.waze.com | 1/1 | PASS |

Chỉ xét mục android_app có tên gói chính xác và quan hệ delegate_permission/common.handle_all_urls. [Sổ khai báo](portfolio/publisher-links.json) lưu băm SHA-256 của nội dung phản hồi HTTPS và các dấu vân tay đã chuẩn hóa ở mục phù hợp. [Đầu vào](portfolio/local-inputs.json) lưu URL và phần giao với chứng thư quan sát. Không suy ra tính hợp lệ của các khóa chưa khớp. Không lấy chứng thư đóng dấu nguồn thay cho chứng thư ký ứng dụng.

Dùng [công cụ](../scripts/verify_portfolio_apks.py) với hai đối số như lần trước và thêm `--responses THU_MUC` để đối chiếu các phản hồi gốc lưu ngoài Git theo tên `ten-mien.json`. Chạy không có đối số tùy chọn này chỉ so sổ và tệp APK. CI chỉ kiểm tra sổ đã ghim. Khi nguồn thay đổi, cần rà lại nội dung và lập mốc riêng. Không tự ghi đè băm.

Không cài ứng dụng lên điện thoại. Chưa đo các thao tác trong [từng đề xuất](portfolio/README.md). Không tạo bản vá khi chưa xác định vấn đề trên bản gốc.
