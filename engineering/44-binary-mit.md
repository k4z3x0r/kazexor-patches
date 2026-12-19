# Đối chiếu thông báo MIT trong 373 gói phát hành 1.x

Đã đối chiếu kích thước và SHA-256 của từng gói với [danh mục](v2/history/assets.jsonl), tổng cộng 8.357.700.579 byte. [Sổ kết quả](binary-mit.tsv) ghi 947.258 mục tệp, 16.190.758.706 byte sau giải nén và 4.471 MPE có đầu tệp DEX. Công cụ đọc trong bộ nhớ, giới hạn mỗi ZIP ở 10.000 mục và 650.000.000 byte sau giải nén, đối chiếu từng MPE theo đường dẫn và SHA-256. Không chạy mã trong gói.

Trong 71 gói, duy nhất mục `extensions/threads.mpe` khớp dòng bản quyền pandadog. Không mục nào trong 373 gói khớp đầy đủ phần từ “Permission is hereby” đến cuối [văn bản tham chiếu](v2/history/pandadog-MIT.txt) sau khi bỏ ký tự ngoài chữ và số ASCII và chuyển thành chữ thường. Không có mục khớp cả hai phần hoặc toàn văn nối liền. Dấu `-` chỉ có nghĩa là phép so khớp không tìm thấy kết quả.

Phép đo không ghép chuỗi rời, giải mã tài nguyên đặc thù hay đánh giá tài liệu đi kèm ngoài gói. Cần đối chiếu [hồ sơ nguồn](35-mit-review.md) và phạm vi phân phối từng phiên bản trước khi quyết định bổ sung thông báo. Chưa kết luận về quyền phân phối hay vi phạm giấy phép.

Chạy `python -X utf8 engineering/v2/binary_mit.py` để xác minh sổ ngoại tuyến và các danh mục đã ghim. Thêm `--cache <thư-mục-MPP>` để quét lại toàn bộ gói và so từng byte với sổ. SHA-256 của sổ dùng xuống dòng LF là `7e8d2be143290ceaea32dd65c01eb1e29070616abbdd73dce98158aee919a7a7`.
