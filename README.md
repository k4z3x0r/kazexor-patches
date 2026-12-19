![KazeXor Patches v2 · Chưa phát hành](.github/assets/kazexor-banner-v2.svg)

**Chưa đủ điều kiện phát hành.** Locket cho phép thu nhỏ widget trên Pixel Launcher nhưng [đăng nhập thất bại trên bản ký thử](engineering/43-locket-auth.md). Zalo tự thoát sau khi ký thử. Hai bản vá đều mặc định bỏ chọn. Chưa khuyến nghị cài trên điện thoại cá nhân.

<!-- PATCHES_START -->
**2.0.0-dev.1** · **2 bản vá** cho **2 ứng dụng** · [Chi tiết và giới hạn](PATCHES.md)

| Ứng dụng | Phiên bản thử | Khởi động | Nghiệm thu tính năng |
|---|---|---|---|
| [**Locket**](PATCHES.md#locket-comlocketlocket) | 2.6.0 | `PASS` | `BLOCKED` |
| [**Zalo**](PATCHES.md#zalo-comzingzalo) | 26.12.02 | `FAIL` | `BLOCKED` |
<!-- PATCHES_END -->

[Danh mục](PATCHES.md) · [Kết quả kiểm tra](docs/REBUILD_REPORT.md) · [Nguồn gốc](docs/PROVENANCE.md) · [Ghi nhận lịch sử](https://github.com/k4z3x0r/kazexor-patches/tree/494297693543b18b0da69eca481e8f20ffd79575/engineering/v2/history)

KazeXor là dự án độc lập tương thích với [Morphe](https://morphe.software/). Dùng [mẫu dựng chính thức](https://github.com/MorpheApp/morphe-patches-template) và [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher). Không có xác nhận bảo trợ hay phê duyệt từ Morphe.

## Kiểm tra cục bộ

Trong thư mục này, dùng Java 21, Android SDK và Python 3.12 trở lên. Cấu hình Gradle tự đặt múi giờ UTC và chuẩn hóa line ending của giấy phép nhúng để MPP có cùng byte trên Windows và Linux. Không cần đặt biến môi trường riêng.

```sh
./gradlew clean buildAndroid :patches:generatePatchesList --no-daemon --no-build-cache --dependency-verification strict
python .github/scripts/generate_patches_readme.py --check
python scripts/provenance_attribution_gate.py --strict
python scripts/verify_dex.py "$ANDROID_HOME/build-tools/36.0.0/dexdump"
python scripts/test_gate.py
```

Trên Windows, chạy `gradlew.bat` với cùng tham số.

Khi có đúng bộ APK gốc, chạy `python scripts/validate_stock.py THU_MUC_APK BUILD_TOOLS MORPHE_CLI_JAR KET_QUA_JSON --workspace THU_MUC_THU`. [Thư mục thử](engineering/09-zalo-case.md) phải phân biệt chữ hoa và chữ thường. Thư mục đầu vào chứa hai thư mục con `zalo` và `locket`. Xem [dấu vân tay](docs/compatibility/stock.json). Không đưa APK, khóa ký hoặc dữ liệu tài khoản vào Git.

[Kiểm tra widget trên Pixel Launcher](engineering/02-widget-launcher.md) · [Hỗ trợ](SUPPORT.md) · [Bảo mật](SECURITY.md) · [Thư viện](docs/DEPENDENCIES.md) · [Giấy phép](LICENSE) · [Thông báo](NOTICE)

[So sánh APK đối chứng](engineering/05-apk-comparison.md) · [Số đo Locket](engineering/04-locket-samples.md) · [Kiểm tra phát hành](engineering/03-release-review.md)

Ghi nhận lịch sử 1.x gồm [Nezumi-2711, zeldrisho, toidicakhia và QWEA0/pandadog](https://github.com/k4z3x0r/kazexor-patches/tree/e67166a945cefa0d1f91bd32ad487a2d85d519b3/engineering/v2). Đã bổ sung nguồn cho 25 tệp kiểm thử, một tệp triển khai và [15 biểu tượng Zalo](docs/PROVENANCE_AUDIT.md). Những tệp này nằm ngoài gói thử v2.
