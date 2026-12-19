# Thông báo, dữ liệu dịch và nội dung gói lịch sử

Ngày 19/12/2026 UTC. Hồ sơ này bổ sung cho [đợt sửa trước](02-reconciliation.md). **KazeXor rút các khẳng định tuyệt đối về tính nguyên gốc và quy trình phát triển thiếu bằng chứng trong bản 1.x, kể cả trong NOTICE, lớp biên dịch và dữ liệu nén.** Giữ nguyên quyền tác giả và điều khoản áp dụng của các nguồn. Chưa có đợt sửa mô tả thứ hai trên GitHub.

## Tệp đã phát hành

Đã đọc và so SHA-256 của 373 MPP với [chỉ mục trước](history/assets.jsonl). [Báo cáo từng gói](history/asset-contents.jsonl) bao gồm 947.258 mục không phải thư mục và 4.471 lượt MPE. [Công cụ](asset_contents.py) kiểm tra kích thước, tính duy nhất tên, mã băm và đọc nội dung từng mục, không nạp lớp ứng dụng.

* Không thấy mục nào trùng SHA-256 với bản SIL hoặc sáu bản tổng hợp đã lưu. Không thấy tiêu đề bảng, trường JSON được kiểm hay tên tệp đặc trưng. Dấu hiệu chuỗi DEX dài ba ký tự chữ thường khớp nhiều nhất 118 mã trong một MPE và 183 mã khi gộp theo MPP. Các chuỗi ngắn có thể trùng tình cờ. Phép quét không bao phủ mọi cách nén, đổi mã hóa, tách dữ liệu, hoặc lưu một phần. Không xác nhận gói hoàn toàn không chứa dữ liệu có nguồn gốc từ bảng. Phát hiện về [cây nguồn 292 thẻ](10-language-data.md) vẫn còn hiệu lực.
* Có 6.235 mục trong 320 gói khớp ít nhất một trong bốn cách viết liền, cách, gạch dưới hoặc gạch nối của cụm cần rà soát. Đây là dấu hiệu cần đọc ngữ cảnh, không tự động quy thành 6.235 tuyên bố sai.
* [Phân tích chuỗi DEX](claim_context.py) trên 62 bản ngoài nhóm đã đánh dấu ở lần đầu cho thấy **cả 62** có một chuỗi trong threads.mpe trùng SHA-256 với toàn văn NOTICE tại thẻ. Trong 17 bản còn có hai chuỗi trong subwaysurfers.mpe khẳng định quy trình hoặc tính nguyên gốc. [Chỉ mục](history/claim-context.jsonl) chỉ lưu mã băm. Lần dò đầu giới hạn chuỗi ở 1.024 byte nên bỏ sót văn bản dài. Đã chạy lại đủ 62 với toàn bộ chiều dài. Trường hợp v1.39.0 trùng 9.409 byte.
* Đối chiếu 45 đối tượng NOTICE khác nhau trên đủ 378 thẻ. Tìm thấy nhãn ở 323 thẻ, bao gồm 319 bản đã công bố. Ngoài 62 bản trên, v1.96.0 và v1.96.0-dev.1 còn nhãn ở NOTICE dù không thấy trong phép quét trực tiếp MPP. Tổng cộng cần thêm nội dung rút khẳng định cho 64 mô tả. Không thay đổi bản ghi đã sửa.

## Dữ liệu nén của ứng dụng

[Phép kiểm tra từng ô](translation_outputs.py) đọc hằng danh sách từ cây cú pháp của trình tạo, so các tệp JSON đã sắp xếp, đọc Base64 và GZIP có giới hạn, không chạy mã 1.x hoặc gửi nội dung qua mạng. [Bảng kết quả](history/translation-outputs.json) ghi 248 tệp ngôn ngữ với 204 khóa mỗi tệp. Trong đó 33 tệp mới tại c6533cf1 có cùng tập khóa, thứ tự và định dạng của trình tạo, đồng thời có mã ngôn ngữ trong danh sách của trình tạo tại cùng lần nhập. Ghi GENERATED cho cấu trúc của 33 đầu ra và tệp kê khai, giữ trạng thái riêng cho nguồn bản dịch. Không gán nhãn mới cho 215 tệp đã có ở commit cha.

Đã so 60 bảng đệm tại f3dbac09 với bảng nhúng của 18 ứng dụng còn ở main. Tại mốc đó toàn bộ 290.280 ô khớp giá trị trong bảng đệm. Ở main có 249.004 ô trùng văn bản đầu vào, gồm cả chuỗi kỹ thuật, tên riêng và dữ liệu không cần dịch. Không suy ra phần trăm chất lượng dịch từ số ô trùng. Trên dev còn hai ứng dụng với 122.940 ô, trong đó 110.682 ô trùng đầu vào.

[Lần sửa nhãn](https://github.com/k4z3x0r/kazexor-patches/commit/338e9d6f22846247bcea8423909feaf5b8d876a1) sửa một khóa Locket, hai khóa Maps và một khóa Netflix. Dữ liệu nén sau giải nén giữ nguyên SHA-256. So với khóa mới, 240 ô không tìm được trong bảng đệm cũ. Trong hàng giá trị có 53 ô Locket, 107 ô Maps và 53 ô Netflix còn nhãn. Các tệp này là đầu ra được chỉnh sau sinh. Không dùng nhãn GENERATED để xác nhận tác giả hoặc chất lượng dịch.

[Đối chiếu theo thẻ](packed_claims.py) kiểm tra 20 đường dẫn bảng Java của mốc f3dbac09 ở 378 thẻ. Có 75 đối tượng bảng riêng biệt, 30 thẻ chứa giá trị nén cần lưu ý. Trong 29 bản đã công bố, đủ 48.520 lượt đoạn Base64 trong nguồn hiện diện trong bảng chuỗi DEX của đúng MPE đã băm. [Bằng chứng](history/packed-claims.json) ghi từng ứng dụng và thẻ. Phép kiểm tra so sự hiện diện, không xác nhận thứ tự ghép hoặc nội dung đã hiển thị cho người dùng. Thẻ v1.154.0-dev.5 không có bản phát hành. Cả 29 mô tả đã có đoạn rút khẳng định ở đợt đầu.

## Đề xuất theo từng thẻ

[Chỉ mục bổ sung](history/notice-review.jsonl) do [trình đối chiếu](notice_review.py) tạo, bao gồm mã băm mô tả sau đợt trước để kiểm tra chỉnh sửa đồng thời. Trong 373 bản, 33 chỉ cần đoạn AUTH, 258 chỉ cần đoạn SIL và 31 cần cả hai. Còn 51 bản không có đề xuất bổ sung từ hai phát hiện này. Năm thẻ không có mô tả phát hành. Mỗi đề xuất chỉ ghép thêm vào thông báo, giữ nguyên phần gốc. Cần đọc lại đúng mô tả và xác nhận phạm vi trước khi áp dụng.

**AUTH**

> Dự án rút các khẳng định tuyệt đối về tính nguyên gốc hoặc quy trình phát triển trong thông báo, mã, bản dịch và tệp đã đóng gói của bản lịch sử này. Các ghi nhận tác giả và điều khoản giấy phép vẫn được bảo lưu.

**SIL**

> Cây mã nguồn tại thẻ này từng lưu bảng ISO 639-3 của SIL. Theo [điều kiện SIL hiện công bố](https://iso639-3.sil.org/code_tables/download_tables), việc đưa bộ mã vào phần mềm phụ thuộc vào ghi nguồn, giữ nguyên mã nhận dạng và không cung cấp khả năng tái phân phối bộ mã; SIL chỉ định trang ISO 639-3 của mình là nguồn phân phối được ủy quyền. KazeXor đang rà soát việc lưu và phân phối trong lịch sử mã nguồn; thông báo này không kết luận về từng tệp phát hành.

Đã đọc trực tiếp trang điều khoản chính thức ngày 19/12/2026 UTC (HTTP 200). [Bằng chứng truy xuất](history/sil-terms-source.json) lưu URL, mã băm trang và kiểm tra sự hiện diện của bốn điều kiện, không sao lưu nội dung trang. Các điều kiện hiện hành cho phép tích hợp bộ mã vào phần mềm nếu đáp ứng hạn chế nêu trên; việc một bảng nằm trong cây nguồn lịch sử chưa tự nó xác định cách tệp đã phát hành đưa dữ liệu đến người dùng.

Bản xem trước cập nhật 16 nằm ngoài Git tại `audit/preview-notices-16.zip`, gồm 322 đề xuất; SHA-256 `34627cec9f14ab8f439dca891c33da3ad83d8197f81bbe23f8c864a3b7eb4d7a`. Các bản xem trước 14 và 15 ban đầu được giữ nguyên để so sánh. Tạo lại bản xem trước đã đọc 373 mô tả hiện có, xác minh định danh mọi bản phát hành và toàn bộ danh sách tài sản chưa đổi, rồi kiểm tra mỗi nội dung gốc bằng mã băm trước khi ghép đề xuất. Không cập nhật mô tả công khai.

## Tái hiện

Chạy lần lượt các công cụ trong [quy trình CI](../../.github/workflows/v2-verification.yml). CI đối chiếu Git, số liệu và mã băm biên bản đã lưu. Để thu lại bằng chứng nhị phân dùng --collect với thư mục mới riêng cho từng công cụ asset_contents.py, packed_claims.py và claim_context.py. Có thể chỉ định --output tới tệp mới ngoài Git rồi so với biên bản. Không ghi đè kết quả chưa xem xét. Không thay tệp tải, thẻ hoặc mã đời cũ trong quá trình kiểm tra.

Sau khi bổ sung dấu vết 208 đầu ra, [chỉ mục](history/lineage.jsonl) có 2.856 UNVERIFIED, 1.186 GENERATED, 493 UPSTREAM_DERIVED, 68 VERBATIM_UPSTREAM, 8 THIRD_PARTY_DEPENDENCY và 4 LICENSE_CONFLICT. Vẫn còn 113 lượt dẫn xuất sơ bộ.
