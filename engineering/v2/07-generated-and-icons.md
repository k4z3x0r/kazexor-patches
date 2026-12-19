# Đối chiếu 1.x ngày 19/12/2026 UTC

## Biểu tượng Zalo

[15 PNG trong bản lưu của Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f/patches/src/main/resources/zalo/icon) có cùng đường dẫn và mã đối tượng Git tại [lần nhập](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2cc676d002cdfe096ace9eda07d65f0579), cả hai đầu nhánh lưu trữ và toàn bộ 378 thẻ. Ba bộ glitch, nature và pixel đều có năm tệp background, foreground, legacy, monochrome và notification. Ghi nhận nguồn trung gian, chưa kết luận ai thiết kế hình gốc hoặc quyền phân phối riêng của từng ảnh. Không sử dụng các ảnh này trong v2.

[Kiểm tra đối chiếu](test_origins.py) dùng cùng tệp ZIP như [kiểm tra nguồn Zalo](04-zalo-tests.md). [Thông báo tại mốc đối chiếu](history/nezumi-20261205-NOTICE.txt) được lưu riêng. Phép kiểm tra so sánh cây Git, không khẳng định cả 15 ảnh được đóng gói trong từng MPP.

## Dữ liệu nghiên cứu cũ

[Trình tạo hồ sơ 1.x](https://github.com/k4z3x0r/kazexor-patches/blob/92eda87f1806cf27ef9fef53370d9204ace61789/scripts/build_research_kb.py) ghi trực tiếp giá trị PASS vào trường gradleUnitTests. Cả 19 tệp testing/verification_status.json ở mỗi nhánh chứa giá trị đó. Trường này không chứng minh lệnh kiểm thử đã chạy. Chưa kết luận kết quả thực tế của các lần dựng tương ứng. Loại khỏi bằng chứng nghiệm thu.

[Trình kiểm tra lịch sử](verify_history.py) đối chiếu lần đầu xuất hiện, nội dung tại commit tạo, đường dẫn đầu ra, trường nhận diện, mốc thời gian và quan hệ giữa các biên bản với chỉ mục của 19 ứng dụng. Có 238 tệp mỗi nhánh, gồm 12 tệp cho mỗi ứng dụng và 10 bản ghi phiên bản trước. Phân loại GENERATED áp dụng cho tài liệu đầu ra, kể cả phần công cụ chép từ báo cáo phân tích. Chưa xác minh nguồn các câu trong tài liệu hay dựng lại dữ liệu phân tích gốc.

## Kết quả cộng dồn

[Chỉ mục](history/lineage.jsonl) có 4.615 lượt, gồm 3.138 UNVERIFIED, 974 GENERATED, 471 UPSTREAM_DERIVED, 30 VERBATIM_UPSTREAM và 2 THIRD_PARTY_DEPENDENCY. Trong số dẫn xuất còn 419 phân loại sơ bộ. Giữ lại các mốc kiểm toán trước để đối chiếu tiến độ.
