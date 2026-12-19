# Đối chiếu nguồn theo dòng · 19/12/2026 UTC

Đã so 2.031 lượt tệp Kotlin, Java, C, C++ và Rust tương ứng 1.404 đối tượng Git khác nhau trong hai cây lịch sử với 17.165 lượt tệp tại 26 mốc thuộc 24 kho. Đọc từng tệp trong kho lưu trữ ZIP trên máy kiểm toán, kiểm tra mã đối tượng Git với cây của commit tương ứng trước khi tính số liệu. Không chuyển mã đó vào bản thử, không chạy mã từ kho khác.

[Chỉ mục đối chiếu](history/source-comparison.json) ghi các nguồn theo thứ tự trong [danh sách kho](history/trees.json), tiếp theo là hai mốc Nezumi-2711 ngày 02/12 và 05/12. Trường source đánh số từ 0. Trường prior giữ nguyên phân loại lúc kiểm kê ban đầu. Xem [phân loại cập nhật](history/lineage.jsonl) theo branch và path.

[Công cụ](compare_sources.py) loại dòng ngắn hơn 32 ký tự sau khi bỏ khoảng trắng đầu cuối và các dòng bắt đầu bằng dấu chú thích thông dụng, import, package hoặc @. So tập dòng duy nhất, chọn tệp khớp nhiều nhất ở mỗi cây, ưu tiên cùng tên tệp khi bằng nhau. Giữ kết quả cao nhất có ít nhất một dòng khớp và các nguồn còn lại nếu có ít nhất 5 dòng khớp và đạt nửa số dòng được chọn ở tệp cục bộ. Đây là cách sắp xếp để rà soát. Chưa thể kết luận tác giả từ số dòng, tên tệp, ngày commit hoặc việc không thấy đoạn khớp.

## Bổ sung ghi nhận Nezumi-2711

Ngoài [25 tệp kiểm thử](04-zalo-tests.md), ghi nhận [nguồn GroupCallRecorder.java](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/extensions/extension/src/main/java/app/template/extension/zalo/call/GroupCallRecorder.java) cho JavaAudioCaptureSession.java ở cả hai nhánh. Tại [commit tách tệp](https://github.com/k4z3x0r/kazexor-patches/commit/2ee42f6a225963e12bf70cfd02785e3a3ca3f425), có 44 dòng đủ tiêu chí biến mất khỏi tệp trước và xuất hiện trong tệp mới. Trong đó có 39 dòng hiện diện đồng thời ở nguồn trước ngày nhập, lần nhập, tệp mới và cả hai đầu nhánh đã lưu. [Phép đối chiếu](test_origins.py) kiểm lại chuỗi bằng chứng này từ bản lưu nguồn. Giữ nguyên [thông báo của Nezumi-2711](history/nezumi-20261205-NOTICE.txt). Không đưa chức năng này vào v2.

Tổng sau cập nhật là 471 lượt dẫn xuất, 498 lượt tự sinh, 2 lượt phụ thuộc và 3.644 lượt chưa xác minh. Kết quả khớp 6/10 dòng giữa ReturnHookSafety.kt và một tệp tiện ích 186 dòng chưa đủ căn cứ để phân loại. Không suy diễn từ các khai báo API chung hoặc tên tính năng.

## Tái hiện

Chạy `python engineering/v2/compare_sources.py` để kiểm tra tính nhất quán của chỉ mục. Để tính lại, đặt tệp lưu trữ trong thư mục kiểm toán riêng. Với từng tên tùy chọn S theo thứ tự sources, tạo S.meta chứa tên kho, S.sha chứa commit và S.tree chứa cặp mã đối tượng Git, đường dẫn phân cách bằng tab từ cây Git đệ quy. Tải ZIP ở commit tương ứng với tên S-COMMIT.zip. Truyền đường dẫn thư mục và danh sách S theo đúng thứ tự cho cùng lệnh. Chương trình từ chối tệp khác mã băm hoặc thiếu nguồn. CI đọc lại chỉ mục và so trực tiếp với mốc Nezumi-2711 ngày 05/12, không tải lại tất cả 26 mốc.
