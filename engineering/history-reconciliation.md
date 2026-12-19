# Đối chiếu lịch sử và dự thảo ghi nhận bổ sung

Ngày 19/12/2026 lúc 15:08:49 UTC, nhánh kiểm toán tại `87826ed54221b2aaeab5b7e88460748cc01d99fb`. Đợt này chỉ đọc GitHub, không sửa thông báo, thẻ, lịch sử hay tài sản.

[Bảng đối chiếu từng thẻ](history-reconciliation.tsv) có SHA-256 `d4126ed4265708cf66bfaf830e582cc7a6e870510d0e58fd6017389c524aed5c` với xuống dòng LF. Ghép dữ liệu theo tên thẻ, không theo thứ tự API. Cột `tag` giữ nguyên phiên bản kể cả hậu tố thử nghiệm. Dấu gạch ngang đánh dấu trường không áp dụng.

## Kết quả kiểm tra

- **PASS** cho 378 cặp tên thẻ và commit từ `git ls-remote --tags https://github.com/k4z3x0r/kazexor-patches.git` so với [chỉ mục thẻ](v2/history/tags.jsonl). Năm thẻ `v1.11.0`, `v1.47.0`, `v1.98.0-dev.1`, `v1.106.1-dev.1`, `v1.154.0-dev.5` không có bản phát hành trên API. Giữ nguyên và theo dõi ở hồ sơ nguồn, không có mô tả để sửa.
- **PASS** cho bốn trang có 100, 100, 100 và 73 mục từ `gh api --paginate --slurp 'repos/k4z3x0r/kazexor-patches/releases?per_page=100'`. Đủ 373 mã bản phát hành, mỗi bản có đúng một MPP. Tên, số byte, URL và SHA-256 từ GitHub khớp các [băm đã kiểm tra](v2/history/assets.jsonl) và [ảnh chụp thẻ](v2/history/tags.jsonl). Đợt này không tải lại 8.357.700.579 byte. Lần [kiểm tra nhị phân trước](v2/06-release-assets.md) đã tính băm và CRC.
- **PASS** cho SHA-256 chuỗi `body` mã hóa UTF-8 nguyên trạng. [Đợt đầu](v2/history/corrections.jsonl) khớp băm gốc từng thẻ. Có 322 băm sau đợt đầu trùng băm trước [đợt hai](v2/history/notice-migration-2026-12-19.jsonl), cả 322 băm sau đợt hai khớp GitHub. Trong số đó 33 bản thêm AUTH, 258 thêm SIL, 31 thêm cả hai. Cả 51 bản còn lại khớp chính xác băm sau đợt đầu. Đã kiểm tra cả tên Nezumi-2711 và zeldrisho trong 373 mô tả.
- Cả 51 bản đều có thông báo C ghi nhận nguồn. Không bản nào trong nhóm này có cờ điều khoản riêng, khẳng định cần rút theo chỉ mục nguồn, dòng NOTICE cần rút, mục khẳng định trong dữ liệu quét, ứng dụng có khẳng định nén hoặc dữ liệu SIL theo [chỉ mục bổ sung](v2/history/notice-review.jsonl). Cả 51 chứa đúng đối tượng Git của tệp giao diện tại lần nhập. Không cần áp lại AUTH hay SIL theo tiêu chí cũ.
- **PASS** khi chạy lại `python engineering/v2/release_inventory.py` và `python engineering/v2/notice_review.py`. Cột `notice` nối mã của [đợt đầu](v2/history/README.md) và [đợt hai](v2/14-packed-notices.md). A và AUTH rút khẳng định quá mức, B rút điều kiện riêng của dự án, C bổ sung nguồn, SIL nêu dữ liệu ngôn ngữ.

## Phát hiện bổ sung về nguồn giao diện

Cả 373 mô tả đều trỏ tới hồ sơ ở `494297693543b18b0da69eca481e8f20ffd79575`. Hồ sơ đó đã ghi nhận QWEA0 và pandadog nhưng chưa nêu riêng đường dẫn trung gian của `LiquidGlassView.java` trong [đối chiếu sau này](v2/08-import-review.md). Cả 373 mô tả đều không có chuỗi `LiquidGlassView`.

Đọc đối tượng Git tại `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java` và `NOTICE` của từng commit bằng `git cat-file`. Có chín phiên bản tệp. Cột `sharedLines` đếm giao hai tập dòng theo hàm `significant` trong [công cụ đối chiếu](v2/compare_sources.py), so với đối tượng `0ddfa4201cfbf4e9a3bbaa48fc1bbe0068350655` tại lần nhập. Cột `fileMitMarkers` yêu cầu đủ ba chuỗi `QWEA0`, `pandadog`, `Permission is hereby granted`. Ba cột tiếp theo lần lượt kiểm tra `pandadog`, `replaced in active code by` không phân biệt hoa thường và `Permission is hereby granted` trong NOTICE.

| Nhóm | Bản phát hành | Việc cần duyệt |
| --- | ---: | --- |
| CREDIT_REVIEW | 125 | Tệp có cả ba chỉ dấu. Xét thêm nguồn trung gian theo dự thảo dưới đây. |
| MIT_REVIEW | 248 | Bốn phiên bản không có đủ chỉ dấu. NOTICE ghi pandadog và nói đã thay thế. Từng phiên bản còn 29 dòng chung với lần nhập. Kiểm tra riêng phạm vi sử dụng và văn bản giấy phép đi kèm trước mọi quyết định phân phối lại. |
| TAG_ONLY | 0 | Ba trong năm thẻ không có bản phát hành cũng thiếu chỉ dấu trong tệp. Ghi nhận trong hồ sơ lịch sử. |

**UNVERIFIED** về việc thực thi nghĩa vụ giấy phép từng gói. Số dòng chung không xác định quyền tác giả hay mức độ sử dụng. Phép dò chuỗi ở hai đường dẫn không bao phủ mọi vị trí có thể chứa giấy phép trong nguồn và gói. Không suy diễn sự vắng mặt trong gói từ tên tệp. Chưa đánh giá pháp lý hoặc cấp phép phân phối lại.

## Dự thảo chờ chủ dự án xét duyệt

Đề nghị thêm đoạn sau vào 373 mô tả sau khi kiểm tra lại mã bản phát hành và `bodySha256`. Giữ nguyên toàn bộ nội dung cũ. Dừng nếu có sai lệch. Không có thao tác tự động gửi hoặc sửa.

> Bổ sung lịch sử nguồn của giao diện Zalo. Khi nhập LiquidGlassView.java, dự án sử dụng nguồn trung gian [Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/extensions/extension/src/main/java/app/template/extension/zalo/navigation/liquidglass/LiquidGlassView.java). Giữ nguyên ghi nhận [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android), Copyright (c) 2025-2026 pandadog, [giấy phép MIT](https://github.com/k4z3x0r/kazexor-patches/blob/9a510f851d0d3d73534c6245de0011a418c8458d/engineering/v2/history/pandadog-MIT.txt). Xem [bằng chứng tại lần nhập](https://github.com/k4z3x0r/kazexor-patches/blob/9a510f851d0d3d73534c6245de0011a418c8458d/engineering/v2/08-import-review.md).

Riêng 248 bản MIT_REVIEW, đề nghị thêm đoạn dưới đây khi chủ dự án kiểm tra phạm vi.

> Dự án rút khẳng định đã thay thế hoàn toàn nguồn giao diện nêu trên. Việc đối chiếu phát hiện các dòng còn trùng với phiên bản lúc nhập. Phạm vi sử dụng và thông báo đi kèm từng gói vẫn đang được rà soát. Mọi ghi nhận tác giả và điều khoản giấy phép áp dụng vẫn được bảo lưu.
