# Kiểm tra thêm các lớp đổi tên tại lần nhập Zalo

Ngày 19/12/2026 UTC. [Bảng số liệu](history/renamed-sources.json) đối chiếu 26 đường dẫn có nguồn tương ứng trong số chưa đủ dữ liệu ở [lần kiểm tra đầu](08-import-review.md). Dùng cùng [cây Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f), cùng lần nhập và hai đầu nhánh lưu trữ. Kiểm tra danh sách 172 tệp nguồn, mã đối tượng và SHA-256 của chỉ mục trước khi đo.

[Phép đo bổ sung](renamed_sources.py) giữ nguyên tiêu chí trước đó ở hồ sơ cũ. Với đợt này, so đúng đường dẫn sau đổi mô-đun, tên gói và chuỗi phân biệt hoa thường Nezumi sang Zaxor. Chuẩn hóa chuỗi này trên toàn văn bản nên có thể ảnh hưởng cả hằng chuỗi. Chỉ đếm dòng đủ tiêu chí chung giữa nguồn, lần nhập và đầu nhánh. uniqueRetained là số dòng trong phần chung chỉ có tại một tệp trong 172 tệp nguồn. Không suy ra tính duy nhất trên toàn bộ GitHub.

Yêu cầu ít nhất năm dòng như vậy và một trong ba điều kiện sau.

* Trùng toàn bộ sau chuẩn hóa.
* Trùng ít nhất 10 dòng và ít nhất 70% số dòng được chọn ở lần nhập.
* Còn ít nhất 25 dòng riêng của tệp đó và lần nhập bao phủ ít nhất 85% số dòng được chọn của nguồn.

Có 16 đường dẫn đạt trên mỗi nhánh. ChatHeadAction.java và VideoAds.java trùng toàn bộ sau chuẩn hóa tại lần nhập. ZaxorSettingsPage.java có 510 dòng chung trên 578 dòng nguồn và 825 dòng của lần nhập. Còn 460 dòng tại cả ba mốc, trong đó 419 dòng chỉ gặp trong tệp nguồn tương ứng. Với ZaloMicroGSupport.java, tiếp tục giữ ghi nhận lịch sử cho Nezumi-2711 và zeldrisho. Phép đo bổ sung không đủ để nâng trạng thái của tệp này.

Đã kiểm tra chỉ 32 dòng trong [chỉ mục tổng](history/lineage.jsonl) được thêm bằng chứng, không sửa bất kỳ trường có sẵn nào. Trong 471 lượt dẫn xuất có 274 lượt truy vết ban đầu, 50 lượt kiểm thử, 2 lượt tệp tách và 32 lượt bổ sung. Còn 113 lượt sơ bộ. Không thay đổi phân loại tác giả hoặc đưa mã nguồn này vào ứng viên.

Tái hiện bằng `python engineering/v2/renamed_sources.py --archive DUONG_DAN_ZIP` với cùng tệp như ở đợt đầu. Kiểm tra lịch sử và chỉ mục tổng bằng `python engineering/v2/verify_history.py`.
