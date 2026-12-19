# Nguồn đã đối chiếu

| Nguồn | Vai trò |
|---|---|
| [Morphe](https://morphe.software/) và [chỉ mục cộng đồng](https://morphe-patches.software/) | Tài liệu công khai, không suy ra trạng thái phê duyệt |
| [Mẫu tại 14c57f5e](https://github.com/MorpheApp/morphe-patches-template/tree/14c57f5ed8013ca20bc8e39b0b5fd558a859331e) | Cấu hình dựng, tạo danh mục, [trình tạo tài liệu](https://github.com/MorpheApp/morphe-patches-template/blob/14c57f5ed8013ca20bc8e39b0b5fd558a859331e/.github/scripts/generate_patches_readme.py) và thông báo |
| [Patcher 2.9.0](https://github.com/MorpheApp/morphe-patcher/tree/b9720eab53db7363d446299af4f37131d8c556fa) | Khai báo tương thích và xử lý XML |
| [Quy tắc đóng góp](https://github.com/MorpheApp/morphe-patches/blob/38d767448dfaec76a5d4d8ef1a007f958bdcb8d9/CONTRIBUTING.md) | Phân biệt quy định đóng góp vào kho chính với dự án bên thứ ba |
| [Chia sẻ Android](https://developer.android.com/training/sharing/direct-share-targets) và [kích thước widget](https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo) | Hành vi nền tảng, cần kiểm thử trên máy |
| [Nguồn lịch sử](https://github.com/k4z3x0r/kazexor-patches/tree/494297693543b18b0da69eca481e8f20ffd79575/engineering/v2/history) | Dẫn chiếu riêng cho phiên bản 1.x |

Không sử dụng phản hồi riêng của người bảo trì làm điều kiện công khai. Không nhập bản vá mẫu hoặc mã ứng dụng bên thứ ba vào bản thử.

Xem thêm [ghi nhận 25 tệp kiểm thử Zalo](https://github.com/k4z3x0r/kazexor-patches/blob/e67166a945cefa0d1f91bd32ad487a2d85d519b3/engineering/v2/04-zalo-tests.md) và [truy vết tệp tách từ mã của Nezumi-2711](https://github.com/k4z3x0r/kazexor-patches/blob/e67166a945cefa0d1f91bd32ad487a2d85d519b3/engineering/v2/05-cross-check.md).

## Giới hạn xử lý báo cáo cộng đồng

Đối chiếu API cây Git của mẫu Morphe tại `14c57f5ed8013ca20bc8e39b0b5fd558a859331e`. Hai tệp ở [mốc trước](https://github.com/k4z3x0r/kazexor-patches/tree/87826ed54221b2aaeab5b7e88460748cc01d99fb/.github) trùng nguyên bản theo Git blob. Tệp `.github/scripts/issue-triage/triage.js` có mã `11046c14163a095dcb1635d5a66e7fde105fa22a`, quy trình `.github/workflows/issue_triage.yml` có mã `36981b7950b1869013d0b32ba8786d802eeb08c5`. Đã loại cả hai khỏi cây v2 để nội dung báo cáo và bình luận không tự chuyển tới OpenRouter và tránh đóng vấn đề theo phản hồi mô hình. Lịch sử Git và ghi nhận Morphe được giữ nguyên. Chưa thay đổi nhánh mặc định trên GitHub. Quy trình gắn nhãn nội bộ vẫn có mặt.

Ba tài nguyên nguyên bản của cùng mẫu còn trong `.github/assets/` gồm `add-to-morphe.svg`, `blank-app-icon.svg`, `universal-icon.svg`. Chúng không nằm trong MPP.

## Cấu hình phát hành kế thừa

Cấu hình JSON không nhận chú thích. Hai dòng dưới đây áp dụng riêng cho tệp .releaserc.

```text
# Source: https://github.com/MorpheApp/morphe-patches-template/blob/2ec9a267f653095ecc41b9058766f904ad86c51e/.releaserc
# Modified by https://github.com/k4z3x0r/kazexor-patches
```

Đối chiếu cây Git của [lần nhập đầu](../engineering/v2/13-template-and-pointers.md). Giữ nguyên nguồn Morphe của quy tắc phiên bản và ghi chú phát hành. Các thay đổi gồm lựa chọn phần bổ trợ nội bộ, phạm vi tệp và cấu hình công bố. Hai quy trình phát hành, mở PR và cấu hình Dependabot có thông báo ngay trong tệp. Tệp .editorconfig cùng ba SVG nguyên trạng được ghi theo phiên bản nhập đầu. Đối chiếu tệp không trao quyền dùng thương hiệu.

[Phần bổ trợ phát hành](../scripts/release-bundle.mjs) chuyển thể trình tự successCmd và mẫu thông điệp Git của .releaserc ở mốc mẫu nêu trên. KazeXor triển khai bằng Node, bổ sung xác minh đầu nhánh, kiểm tra trước ký, đối chiếu nội dung sau ký và ghi trạng thái hai kênh. [Biên bản bổ sung](../engineering/reviews/tools-followup.json) ghi phạm vi chuyển thể.
