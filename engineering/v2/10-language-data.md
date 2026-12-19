# Kiểm toán dữ liệu ngôn ngữ 1.x · 19/12/2026 UTC

## Nguồn và phạm vi

[Chỉ mục](history/language-sources.json) ghi SHA-256, mã đối tượng Git, nguồn của 11 tệp và danh sách riêng theo từng thẻ. Đã tải dữ liệu công khai trực tiếp từ ba nguồn trong thư mục kiểm toán ngoài Git, so từng byte với đối tượng ở hai đầu nhánh lưu trữ. Không chạy mã của đối tượng lịch sử. [Trình kiểm tra](language_sources.py) dùng git cat-file với đúng SHA của từng thẻ. Chạy lại bằng `python engineering/v2/language_sources.py`. Tham số --sources dùng để đối chiếu cả các tệp nguồn đã tải riêng. CI đối chiếu biên bản đã ghim và dữ liệu lưu trong lịch sử, không tải hoặc đăng lại bảng mã.

* Chín tệp [Unicode CLDR 49](https://github.com/unicode-org/cldr-json/tree/7d2b9cb11cec08f4d333ad73209deb3df0711c3b) trùng nguyên văn. Bản cũ có ghi nhận Unicode chung. Bổ sung nguyên văn [Unicode-3.0](history/Unicode-3.0.txt) với năm và tác giả theo [đúng mốc nguồn](https://github.com/unicode-org/cldr-json/blob/7d2b9cb11cec08f4d333ad73209deb3df0711c3b/LICENSE).
* [Bảng IANA](https://www.iana.org/assignments/language-subtag-registry/language-subtag-registry) ghi File-Date 2026-11-30, trùng nguyên văn. [Điều khoản của IANA và IETF](https://www.iana.org/help/licensing-terms) nêu CC0-1.0 đối với phần quyền của họ trong dữ liệu đăng ký giao thức. Không mở rộng kết luận sang mã hay tài liệu liên kết.
* [Bảng SIL](https://iso639-3.sil.org/code_tables/download_tables#termsofuse) có 7.928 mã, 178.362 byte. Nguồn công bố điều kiện ghi nhận, bảo toàn mã và giới hạn việc cung cấp lại bảng. Dùng LicenseRef-SIL-ISO-639-3 trong hồ sơ nội bộ cho các điều khoản này. Chưa có bằng chứng dự án được cho phép phân phối lại. LICENSE_CONFLICT đánh dấu xung đột cần giải quyết khi phân phối, không kết luận pháp lý về từng bản phát hành.

Cả hai đầu nhánh lưu trữ có bản đầy đủ của bảng SIL và tệp tổng hợp global-language-registry.json chứa đủ 7.928 mã. Hai cặp tệp được đánh dấu LICENSE_CONFLICT. Bản tổng hợp còn thông tin từ các nguồn khác. Tệp unsupported-locales.json chứa một phần thông tin và được rút gọn thận trọng, không kết luận giấy phép của tệp từ một trường dữ liệu.

Trong 378 thẻ, 292 có đúng đối tượng bảng mã và một trong sáu phiên bản JSON. Mỗi phiên bản JSON chứa đủ tập mã trong trường iso639_3. Có 289 bản phát hành liên quan tới các thẻ này. Ba thẻ không có bản phát hành là v1.98.0-dev.1, v1.106.1-dev.1 và v1.154.0-dev.5. Bằng chứng nói về cây nguồn tại thẻ. Chưa kết luận MPP hoặc MPE chứa bảng. Không thay thẻ, tệp đính kèm, mô tả đã đính chính hoặc nhánh lưu trữ.

## Xử lý

Trên rebuild/v2, bỏ bản lưu thô, chuyển hai báo cáo sang số liệu tổng hợp và giữ ngày chụp của báo cáo gốc. Đối chiếu lại 8.278 dòng nguồn, 1.054 dòng thuộc hai nhóm bị chặn hoặc không hỗ trợ. Công cụ đời cũ dùng KAZEXOR_SIL_TABLE trỏ đến tệp do người chạy lấy trực tiếp từ SIL ở ngoài kho khi cần tính lại báo cáo. Không tải bảng qua mạng trong CI, không ghi bảng vào kho. Không mang trình tạo của 1.x vào thư mục v2. Đã thêm kiểm tra cho tên tệp, dấu hiệu bảng bị đổi tên và dữ liệu cũ trong ứng viên.

Thử tạo lại trong thư mục tạm với đầu vào đã đối chiếu, so hai báo cáo sau khi bỏ thời gian tạo. Cả hai khớp. Hàm validate_universal_deliverables của 1.x kiểm đủ 14 báo cáo và 248 gói ngôn ngữ. Thử phục hồi tệp lưu hoặc chỉ định đầu vào trong kho đều bị từ chối. Không suy ra đã nghiệm thu bản dịch. Cả hai tệp translation-review-status.json ở bản lưu đều có danh sách người rà soát trống.

[Phân loại mới](history/lineage.jsonl) gồm 3.114 UNVERIFIED, 974 GENERATED, 471 UPSTREAM_DERIVED, 50 VERBATIM_UPSTREAM, 4 LICENSE_CONFLICT và 2 THIRD_PARTY_DEPENDENCY. 145 lượt dẫn xuất vẫn cần xem riêng.

## Đề xuất thông tin đính chính cho 289 bản ghi

> Bản chụp mã nguồn 1.x tại thẻ này từng lưu dữ liệu ISO 639-3 của SIL. Vui lòng lấy bảng mã từ [nguồn chính thức](https://iso639-3.sil.org/code_tables/download_tables) và tham khảo điều khoản sử dụng tại đó. KazeXor đang rà soát quyền phân phối lại dữ liệu trong các bản chụp cũ. Thông báo này chỉ đề cập đến cây mã nguồn.

Đây là dự thảo riêng cho phát hiện mới. Đợt đính chính Zalo trước đó không bao gồm nội dung này. Không tự sửa lại hàng loạt hoặc xóa lịch sử. Cần xử lý trên dev và main qua quy trình xét duyệt, rà soát phạm vi phân phối lịch sử và xác nhận quyền sử dụng nếu có.
