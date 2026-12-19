# Danh mục và thông tin nghiệm thu · 19/12/2026 UTC

[Trình tạo Kotlin](../patches/src/main/kotlin/util/PatchListGenerator.kt) đọc phiên bản và các khai báo trong MPP. Nó ghi [patches-list.json](../patches-list.json). [Trình tạo tài liệu](../.github/scripts/generate_patches_readme.py) sử dụng chính tệp đó để ghi mục lục trong [README](../README.md) và bảng chi tiết [PATCHES](../PATCHES.md). Đối chiếu ứng dụng, phiên bản, API tối thiểu, ABI, mã phiên bản, chứng thư, trạng thái mặc định và phạm vi thử với [bộ APK gốc](../docs/compatibility/stock.json). Lấy kết quả khởi động và nghiệm thu riêng từ [biên bản chạy](runtime.json), số tên đổi ngoài dự kiến từ [đối chứng](apk-comparison.json).

Bản điều chỉnh từ [mẫu Morphe](https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/.github/scripts/generate_patches_readme.py) không tra biểu tượng qua mạng và không tạo liên kết đến thẻ chưa phát hành. Đã đối chiếu mã đối tượng Git của tệp gốc là `a8c73623abd96d4d2bae28e7015bde6ffe44c4c8`. Ghi SHA-256 và nguồn trong [hồ sơ](../docs/provenance-registry.json). Giữ giao diện dòng lệnh của quy trình phát hành cho hai đối số tên kho và nhánh.

Sau khi dựng và chạy generatePatchesList, dùng các lệnh sau tại thư mục ứng viên. Chỉ lệnh đầu tiên ghi hai tệp Markdown.

```sh
python .github/scripts/generate_patches_readme.py k4z3x0r/kazexor-patches rebuild/v2
python .github/scripts/generate_patches_readme.py --check
python scripts/check_docs.py
python scripts/provenance_attribution_gate.py --strict
python scripts/test_gate.py
```

Trước sửa, kiểm tra cũ bỏ lọt thay đổi phiên bản đích và không kiểm tra trạng thái trong tài liệu. Sau sửa, 45 kiểm thử công cụ đạt, gồm thử sai số lượng, sai đích, sửa FAIL thành PASS, thiếu hoặc trùng mốc, liên kết cục bộ sai, mục Markdown không tồn tại và đảo thứ tự ghi nhận nguồn. Kiểm tra ngoại tuyến chỉ xác minh cú pháp URL bên ngoài. Phải kiểm tra khả năng truy cập riêng.

Phép thử bước chuẩn bị chạy trên kho Git cục bộ riêng có cùng phiên bản dự kiến. Chưa ký phát hành, chưa kiểm tra công bố hoặc thao tác cập nhật sau phát hành. Giữ nguyên chặn nghiệm thu trên GitHub và cục bộ.
