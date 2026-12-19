# Kiểm tra tại thời điểm nhập Zalo · 19/12/2026 UTC

[Chỉ mục](history/import-review.json) ghi 196 đường dẫn Java và Kotlin ngoài thư mục kiểm thử, xuất hiện lần đầu tại [efc20d2c](https://github.com/k4z3x0r/kazexor-patches/commit/efc20d2cc676d002cdfe096ace9eda07d65f0579) và vẫn còn ở ít nhất một đầu nhánh lưu trữ. Đối chiếu 172 tệp tại [Nezumi-2711 ngày 05/12](https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f). So mã băm danh sách đường dẫn và mã đối tượng với cây Git trước khi so nội dung.

[Trình kiểm tra](import_review.py) chuẩn hóa xuống dòng CRLF, hai dạng tên gói app.template và app/template sang app.zaxor và app/zaxor. Đếm tập dòng theo [tiêu chí trước](05-cross-check.md). Chọn tệp có nhiều dòng chung nhất. Khi bằng nhau, ưu tiên đường dẫn tương ứng sau đổi tên mô-đun và gói, rồi tên cuối đường dẫn. Giữ số liệu thô bao gồm cả trường hợp không đạt ngưỡng. Không nhập mã bản vá vào cây triển khai thử.

* Có 156 đường dẫn tương ứng. Trong đó 36 tệp giống hoàn toàn sau chuẩn hóa tại lần nhập. Đây vẫn là tệp dẫn xuất vì có thay đổi và phiên bản hiện tại có thể khác.
* Để bổ sung bằng chứng, yêu cầu cùng đường dẫn sau chuẩn hóa và trùng nội dung sau chuẩn hóa với ít nhất một dòng đủ tiêu chí còn ở đầu nhánh. Trường hợp khác phải cùng đường dẫn, có ít nhất 10 dòng trùng, đạt 70% tập dòng của bản nhập và còn ít nhất 5 dòng chung ở cả ba mốc.
* Mỗi nhánh có 137 tệp đạt điều kiện gồm 36 trường hợp trùng sau chuẩn hóa và 101 trường hợp khác. Trong 471 lượt dẫn xuất của hai nhánh, đã bổ sung số liệu cho 274 lượt cùng 50 lượt kiểm thử và hai lượt tệp tách đã truy vết trước đó. Còn 145 lượt chỉ phân loại sơ bộ. Không đủ ngưỡng không phủ nhận ghi nhận ban đầu.

## Các nguồn trung gian

[LiquidGlassView.java](https://github.com/Nezumi-2711/morphe-patches/blob/10a2e2032c0407a5118af7db40b1a570fe12828f/extensions/extension/src/main/java/app/template/extension/zalo/navigation/liquidglass/LiquidGlassView.java) trùng toàn bộ sau chuẩn hóa, 150 dòng đủ tiêu chí tại lần nhập, 29 dòng còn ở cả ba mốc của dev. Bổ sung ghi nhận Nezumi-2711 là nguồn trung gian bên cạnh QWEA0 và pandadog, giữ [thông báo MIT](history/pandadog-MIT.txt). Không chuyển quyền tác giả cho người trung gian.

DriveBackupMicroGPatch.kt trùng 200/211 dòng tại thời điểm nhập và còn 29 dòng ở cả ba mốc của dev. ZaloMicroGSupport.java trùng 18/31, còn 6 dòng ở cả ba mốc. Duy trì [ghi nhận Nezumi-2711 và zeldrisho](history/README.md) cho cả hai tệp. Không tự suy ra tác giả từng dòng hoặc giấy phép từ tỷ lệ. Không sử dụng những thành phần này trong ứng viên v2.

Để tái hiện, dùng cùng tệp lưu trữ như [bài kiểm tra nguồn](04-zalo-tests.md) với lệnh `python engineering/v2/import_review.py --archive DUONG_DAN_ZIP`.
