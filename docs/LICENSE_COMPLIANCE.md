# Phạm vi giấy phép

Dùng GPL-3.0-only cho mã mới. Giữ nguyên [GPLv3](../LICENSE) và [thông báo](../NOTICE). Không đặt hạn chế bổ sung riêng mang tên KazeXor. Dự án có tên và nhận diện riêng. Dẫn tên Morphe để mô tả tương thích.

[Mẫu](https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/NOTICE) nêu giới hạn tên dự án. [Patcher](https://github.com/MorpheApp/morphe-patcher/blob/v2.9.0/NOTICE) có điều khoản về nguồn gốc và nhãn hiệu. [Kho bản vá chính](https://github.com/MorpheApp/morphe-patches/blob/38d767448dfaec76a5d4d8ef1a007f958bdcb8d9/NOTICE) có cả yêu cầu bảo lưu thông báo. Giữ văn bản riêng theo nguồn, không gán điều khoản của kho này cho mọi thư viện. [Phần bổ trợ dựng](https://github.com/MorpheApp/morphe-patches-gradle-plugin/blob/v2.3.1/LICENSE) có quy định tên riêng. Không có mã bản vá từ kho chính trong gói thử.

Đã kiểm tra tệp LICENSE và NOTICE trong META-INF/kazexor của MPP. Trước phân phối cần kiểm tra toàn bộ phụ thuộc bắc cầu, cung cấp mã nguồn tương ứng, văn bản giấy phép và đảm bảo thẻ trỏ đúng commit. Chưa hoàn tất rà soát pháp lý toàn bộ lịch sử.

## Các khai báo cần đọc kèm nguồn

* [ANTLR 2](https://www.antlr2.org/license.html) mô tả phần chính thuộc phạm vi công cộng, kèm điều kiện dự phòng tùy nơi áp dụng. JAR 2.7.7 có các lớp sinh mã Python trong antlr/actions/python thuộc BSD-3-Clause. Không gán chung nhãn BSD của POM cho cả bộ.
* kXML 2.3.0 chứa cả org/xmlpull/v1. POM ghi hai nhãn BSD style và Public Domain. [Văn bản kXML hiện tại](https://github.com/kobjects/kxml2/blob/master/license.txt) là nguồn tham khảo, chưa xác minh toàn bộ bản 2.3.0 theo từng tệp. Giữ nguyên khai báo và không tự quy đổi thành một mã SPDX.
* [JDOM 2.0.6](https://github.com/hunterhacker/jdom/blob/JDOM-2.0.6/LICENSE.txt) có điều kiện về ghi nhận và tên dự án. Đã kiểm tra META-INF/LICENSE.txt trong JAR, bản quyền Jason Hunter và Brett McLaughlin. Không suy ra Apache-2.0 từ mô tả vắn tắt trong POM.

Ba thư viện này phục vụ quá trình dựng. Kiểm kê gói thử chỉ thấy các lớp của hai bản vá và trình tạo danh mục. [Hồ sơ thư viện](DEPENDENCIES.md) lưu riêng tên khai báo gốc. Trước khi thay đổi cách đóng gói cần xác minh lại mã được đưa vào DEX và mọi nghĩa vụ phân phối liên quan.
