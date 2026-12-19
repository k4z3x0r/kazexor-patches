# KazeXor Patches · v2

**Bản thử 2.0.0-dev.1 đang bị chặn phát hành.** Hai bản vá tài nguyên cho hai ứng dụng đã qua Morphe CLI. Zalo tự thoát sau khi ký thử. Chưa khuyến nghị cài trên điện thoại cá nhân.

[Danh mục](PATCHES.md) · [Kết quả kiểm tra](docs/REBUILD_REPORT.md) · [Nguồn gốc](docs/PROVENANCE.md) · [Ghi nhận lịch sử](https://github.com/k4z3x0r/kazexor-patches/tree/494297693543b18b0da69eca481e8f20ffd79575/engineering/v2/history)

KazeXor là dự án độc lập tương thích với [Morphe](https://morphe.software/). Dùng [mẫu dựng chính thức](https://github.com/MorpheApp/morphe-patches-template) và [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher). Không có xác nhận bảo trợ hay phê duyệt từ Morphe.

## Kiểm tra cục bộ

Trong thư mục này, dùng Java 21, Android SDK và Python 3.12 trở lên. Dựng với múi giờ UTC và tiến trình Gradle riêng để D8 ghi cùng dấu thời gian vào gói. Trên Windows dùng `gradlew.bat` và đặt `$env:JAVA_TOOL_OPTIONS='-Duser.timezone=UTC'` trong cửa sổ PowerShell dành riêng cho phép thử.

```sh
JAVA_TOOL_OPTIONS=-Duser.timezone=UTC ./gradlew clean buildAndroid :patches:generatePatchesList --no-daemon --no-build-cache --dependency-verification strict
python scripts/provenance_attribution_gate.py --strict
python scripts/test_gate.py
```

Khi có đúng bộ APK gốc, chạy `python scripts/validate_stock.py THU_MUC_APK BUILD_TOOLS MORPHE_CLI_JAR KET_QUA_JSON`. Thư mục đầu vào chứa hai thư mục con `zalo` và `locket`. Xem [dấu vân tay](docs/compatibility/stock.json). Không đưa APK, khóa ký hoặc dữ liệu tài khoản vào Git.

[Kiểm tra widget trên Pixel Launcher](engineering/02-widget-launcher.md) · [Hỗ trợ](SUPPORT.md) · [Bảo mật](SECURITY.md) · [Thư viện](docs/DEPENDENCIES.md) · [Giấy phép](LICENSE) · [Thông báo](NOTICE)
