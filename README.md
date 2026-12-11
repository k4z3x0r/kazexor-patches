# KazeXor Patches

<p align="center">
  <a href="https://morphe.software/add-source?github=k4z3x0r/kazexor-patches"><img src="https://img.shields.io/badge/Morphe-Add%20Source-FFB000?style=for-the-badge&logo=android&logoColor=111111" alt="Add to Morphe"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0%20%2B%20%C2%A77(b)(c)-1F6FEB?style=for-the-badge" alt="GPL-3.0 + Section 7(b)/(c)"></a>
  <img src="https://img.shields.io/badge/Flagship%20Suites-94%20Suites%20%C2%B7%205%20Apps-10B981?style=for-the-badge" alt="94 Flagship Suites across 5 Apps">
  <img src="https://img.shields.io/badge/Root%20Required-100%25%20Non--Root-8B5CF6?style=for-the-badge" alt="100% Non-Root">
  <img src="https://img.shields.io/badge/Aurora%20X0R-222%20Languages%20%C2%B7%20API%2024--38-0EA5E9?style=for-the-badge" alt="222 Languages API 24-38">
</p>

> **Ngôn ngữ / Language:** 🇻🇳 **Tiếng Việt** *(bên dưới)* · 🇬🇧 [**English**](#english)

**KazeXor Patches** là kho **nghiên cứu độc lập & bản vá Android không cần root** tương thích hoàn toàn với [Morphe](https://morphe.software), được thiết kế theo triết lý **"Chất lượng nghiên cứu hơn số lượng copy"**. Toàn bộ kho tập trung chuyên sâu vào **5 ứng dụng chủ lực** (**Google Maps**, **Zalo**, **Google Photos**, **Locket Widget**, **Netflix**) — tinh luyện thành **`94` Gói Tinh Hoa (`Curated Flagship Suites`)** chứa hơn **`375+` công tắc bật/tắt sống** và **hàng chục Phòng Lab & Studio nguyên bản** tự nghiên cứu bởi **k4z3x0r**.

[➕ Thêm vào Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [🔬 Công Trình Nghiên Cứu Độc Quyền](#cong-trinh-nghien-cuu-doc-quyen) · [📱 Ứng Dụng Hỗ Trợ](#ung-dung-ho-tro) · [📦 Cài Đặt](#huong-dan-cai-dat) · [⚖️ Bản Quyền & Quyền Sao Chép Theo Luật Morphe](#giay-phep)

---

<a id="cong-trinh-nghien-cuu-doc-quyen"></a>

## 🔬 Công Trình Nghiên Cứu Độc Quyền KazeXor (`Original R&D Showcase`)

Khác với các kho tổng hợp rời rạc, **KazeXor Patches** tự nghiên cứu và xây dựng nguyên bản cả **hệ nền tảng giao diện liên ứng dụng (`shared-ui/`)**, **thư viện native AArch64 W^X (`native/kxguard/`)**, **bộ máy sửa bytecode Hermes/SQLite/DEX không hardcode R8**, cùng **hệ sinh thái Phòng Lab chuyên sâu** cho từng ứng dụng:

### 🧊 Nền Tảng Dùng Chung `Aurora X0R v5.1 Spatial Glass` (Chung Cả 5 Ứng Dụng)
- **Động cơ giao diện kính không gian tự viết (`shared-ui/`):** Bộ kết xuất AGSL `0.25x` (`AuroraGraphics`), làm mờ nền API 31+ (`Window Blur`), lò xo chuyển động `120Hz/144Hz`, 14 chủ đề chuẩn tương phản WCAG 2.2 AA & mã chia sẻ theme `X0R1`.
- **Trải nghiệm người dùng chuẩn mực:** **Thẻ giải thích kép `Khi BẬT / Khi TẮT`** trực tiếp trên từng công tắc, **Zero Dead Hub Controls** (tự ẩn hoàn toàn nút/studio của bản vá không chọn lúc patch), và **222 ngôn ngữ (248 locale / 17 RTL)** tự nhận diện hệ thống.
- **3 Vũ Khí Pro tích hợp sẵn trên cả 5 app:**
  1. **Safe Mode 1 Chạm (`AuroraSafeMode`)** — tạm vô hiệu mọi hook khi cần đối chiếu lỗi mà không phải gỡ app.
  2. **Khám Bệnh Hook & Crash Flight Recorder (`AuroraHookHealth`)** — đo trạng thái hook thời gian thực và ghi hộp đen lỗi, lọc sạch thông tin cá nhân/token tuyến tính `O(N)` qua `AuroraRedactor`.
  3. **Sao Lưu Hồ Sơ `.kxprof` CRC-32 (`AuroraProfileBackup`)** — xuất/nhập cấu hình an toàn giữa các máy, tự động tước sạch PIN/mật khẩu.
- **Giáp an toàn bytecode & kiểm toán tự động:** `ReturnVoidSafety` & `ReturnHookSafety` chặn lỗi `VerifyError` do D8 ghi đè thanh ghi; `AArch64ElfScanner` chỉ quét phân đoạn thực thi `PT_LOAD (PF_X)`; `AnimalSniffer` ép tương thích API 26; và **Radar 3 Tầng Giám Sát Tái Sử Dụng & Bản Quyền GPL-3.0 (`scripts/downstream_reuse_watch.py`)** tự chạy hàng ngày trên `780+` bundle Morphe & GitHub.

### 🗺️ Google Maps — `23` Gói Tinh Hoa (100% Nghiên Cứu Clean-Room Độc Quyền)
- **5 Phòng Lab Độc Quyền KazeXor Apex:**
  - **`MapsWindshieldHudProjector`**: Chiếu gương kính lái OLED `#000000` (`Windshield HUD`) hiển thị tốc độ, giới hạn tốc độ & mũi tên rẽ ban đêm.
  - **`MapsCornerAndGForceTelemetryEngine`**: Vòng tròn ma sát **G-Force**, góc nghiêng thân xe, đo tăng tốc `0–100 km/h` và **Auto-SOS khi phát hiện va chạm `>= 2.8g`**.
  - **`MapsRouteStopOptimizerAndCorridorEngine`**: Bộ giải bài toán lộ trình đa điểm **`TSP 2-Opt` tới 25 điểm hoàn toàn ngoại tuyến**.
  - **`MapsGeoFenceAndDestinationWakeAlarmEngine`**: Báo thức đánh thức theo vùng tọa độ **`Geo-Fence` ngoại tuyến**.
  - **`MapsGnssSatelliteAndTunnelDeadReckoningEngine`**: Radar vệ tinh đa chòm sao **`GNSS L5` Polar Skyplot**, cảnh báo giả mạo GPS và **dẫn đường quán tính trong hầm (`Tunnel Dead-Reckoning`)**.
- **Trợ lý lái xe & Bản địa hóa VN:** True-Black `#000000` AMOLED, Trợ lý giọng nói Co-Pilot ngoại tuyến (TTS + tự hạ nhạc nền), Radar Camera & ALPR (`±45°`) kèm chuông cảnh báo, Kho địa điểm cục bộ + tìm không dấu, Cầu nối **VIETMAP LIVE**, Proxy riêng từng app & **MicroG-RE** hoàn chỉnh.

### 💬 Zalo — `20` Gói Tinh Hoa & `8` Xưởng Việt Nam Ngoại Tuyến Độc Quyền
- **Hệ Xưởng Tài Chính & Giao Dịch VN (`100% Offline`):**
  - **`ZaloVietQrStudio`**: Tạo thẻ hóa đơn **VietQR chuẩn NAPAS (45+ ngân hàng, CRC-16)** quét trực tiếp & chia sẻ 1 chạm vào đoạn chat.
  - **`ZaloBillSplitterStudio` & Máy Tính Tiền Việt trong ô chat**: Gõ trực tiếp `=150k*3+30k`, `=1tr5/4`, `=500k-15%` để tính tiền và xuất thẻ VietQR tức thì.
- **Kỹ thuật lõi tự nghiên cứu:**
  - **`JavaAudioCaptureSession`**: Ghi âm cuộc gọi 1:1 & nhóm **100% thuần Java** (AAC/Opus/H.264/HEVC), loại bỏ hoàn toàn JNI hook dễ crash.
  - **`PrismOpticsRenderer` (`KAZEXOR_PRISM_AGSL`)**: Hiệu ứng kính tán sắc Cauchy AGSL sạch nguyên bản trên thanh điều hướng, phòng chat & menu ngữ cảnh.
  - **Bảo mật & Năng suất:** Chống lừa đảo **Punycode/IDN** (phát hiện link giả ngân hàng/VNeID), **Che mờ & đóng dấu chống lạm dụng CCCD**, **Két sắt AES-256-GCM `.kxv` + PIN Chim Mồi**, **Bắt lịch họp 1 chạm (0 quyền Lịch)**, **Auto-Reply gắn Lịch Im Lặng & né VIP**, **Anti-Recall Vault** (tự bật khi cài, tắt/bật sống) và cầu nối **MicroG Drive/Maps**.

### 🖼️ Google Photos — `19` Gói Tinh Hoa & `26` Quick Studios
- **`PhotosMicroGMddBridge` (Nghiên cứu độc quyền):** Cầu nối MobileDataDownload giải quyết triệt để lỗi **`0 MB` không tải được mô hình AI** (`Portrait Blur`, `Unblur`, `Magic Editor`...) trên thiết bị **MicroG-RE không root**.
- **`PhotosDeviceProfileEngine` (`Auto 4K XL`):** Cô lập cờ thế hệ thiết bị khỏi hardware codec (`Media3`/`ExoPlayer`/`WorkManager`) giúp phát mượt video 4K HDR không văng app.
- **Động cơ xử lý ảnh & quyền riêng tư cục bộ:** Bộ phân tích từ vựng SQLite (`PhotosTimelineSqlRewriter`), tẩy EXIF/GPS không suy hao theo chuẩn **ITU-T T.81** (`PhotosCleanShareProvider`), dọn ảnh trùng SHA-256 + ảnh mờ dHash, **Soi lộ GPS Nhà**, **Scan Tài Liệu PDF**, **Soi A/B 8×**, **Nén đúng dung lượng KB**, **Khôi phục EXIF Google Takeout**, **Che mờ CCCD** & Két `.kxv`.

### 📸 Locket Widget — `18` Gói Tinh Hoa · `22` Studio Sáng Tạo · `130` Công Tắc Sống
- **Động cơ Hermes `HBC v96` một lượt không phụ thuộc offset** + **Chuyển mã tải lên HEVC → AVC** thực nghiệm + **Đăng ảnh tĩnh từ Thư viện & đổi nút Flash 1 chạm**.
- **22 Studio Nhiếp Ảnh & Sáng Tạo Độc Quyền:** 15 Bộ lọc GPU thời gian thực, **Fujifilm Film Recipe Book (`.kxfilm`)**, **Laplacian Best-Shot Sharpness Ranker**, **Custom `.cube` 3D LUT**, **CineStill 800T Halation & Light Leak**, **0.5x Fisheye / Bokeh / Auto-HDR**, **Dual-Cam PiP (BeReal)**, **35mm Half-Frame Diptych**, **4-Shot Burst Photobooth**, **Boomerang & Photo-to-Video Reels H.264**, **Story Card 9:16**, **Doodle/Mosaic/Sticker PNG Cutout**, **Video BGM & Voice FX Mixer**, **Locket Wrapped & Collage Poster**, **Ghost Friends Radar**, **Panic Shake-to-Lock (Máy tính chim mồi)** và **35-Icon Studio**.

### 🎬 Netflix — `14` Gói Tinh Hoa & Thư Viện Native W^X `libkxguard.so`
- **`libkxguard.so` (`native/kxguard/`) viết mới 100% clean-room:** Thư viện native AArch64 chuẩn **16 KB page-alignment, BTI/PAC**, 0 trang nhớ `RWX`, 0 `And64InlineHook`, bảo toàn **Widevine L1**.
- **Trải nghiệm rạp chiếu & học ngoại ngữ:** Hộp công cụ kính X0R kéo thả trong player, cử chỉ vuốt MX an toàn Widevine-L1, **Lặp hội thoại A-B + Phòng học Quote xuất Anki `.csv`**, 32 bookmark cảnh, 263 mã thể loại ẩn, bộ điều tốc tần số quét theo nhiệt (`120Hz` duyệt / `60Hz` phát), **Cinema Audio DSP & Ear Guard**, nền phụ đề WCAG AA và **Proxy SOCKS5/HTTP riêng từng app**.

---

## 📊 Bảng Tổng Hợp Kiến Trúc Kỹ Thuật

| Ứng dụng | Phạm vi gói | Thành phần kỹ thuật nghiên cứu bởi KazeXor |
| :--- | :---: | :--- |
| **Cả 5 Ứng Dụng (`shared-ui`)** | Nền tảng lõi | `AuroraGraphics` (`0.25x` AGSL + API 31+ Blur), `AuroraSafeMode`, `AuroraHookHealth`, `AuroraProfileBackup` (`.kxprof`), `AuroraRedactor`, `ReturnVoidSafety`, `ReturnHookSafety`, `AArch64ElfScanner`, `downstream_reuse_watch.py` |
| **Google Maps** | `23` gói | `MapsPatchKernel`, `MapsX0RRuntime`, `MapsWindshieldHudProjector`, `MapsCornerAndGForceTelemetryEngine`, `MapsRouteStopOptimizerAndCorridorEngine`, `MapsGeoFenceAndDestinationWakeAlarmEngine`, `MapsGnssSatelliteAndTunnelDeadReckoningEngine`, `MapsSpeedCameraRadar`, `MapsAndroid18CompatGuard` |
| **Zalo** | `20` gói | `ZaloFlagshipSuites`, `ZaloPolicyKernel`, `ZaloVietQrStudio`, `ZaloBillSplitterStudio`, `ZaloCalendarMeetingExtractor`, `ZaloPrivacyMosaicStudio`, `ZaloLocalKxvVault`, `ZaloWorkQuietSchedule`, `PrismOpticsRenderer`, `JavaAudioCaptureSession` |
| **Google Photos** | `19` gói | `PhotosPatchKernel`, `PhotosDeviceProfileEngine`, `PhotosMicroGMddBridge`, `PhotosCleanShareProvider`, `PhotosTimelineSqlRewriter`, `26` Quick Studios |
| **Locket Widget** | `18` gói | `LocketFlagshipSuites`, `LocketPolicyKernel`, `LocketGalleryPhotoUploader`, `Wave9HermesRewriter`, `LocketMediaListenerService`, `LocketAccentColorEngine`, `22` Creative Studios |
| **Netflix** | `14` gói | `NetflixFlagshipSuites`, `NetflixPolicyBinder`, `native/kxguard/` (`libkxguard.so` 16 KB BTI/PAC), `kazexor_genre_catalog.json`, `NetflixAutoSkipper`, `NetflixRotationLock` |

---

<a id="ung-dung-ho-tro"></a>

## 📱 Ứng Dụng Hỗ Trợ

Bảng dưới đây phản ánh **5 ứng dụng** hiện đang được phân phối trong `patches-list.json` và tự động đồng bộ mỗi khi phát hành. Xem danh mục chi tiết từng bản vá tại [`PATCHES.md`](PATCHES.md) hoặc hướng dẫn phân nhóm tại [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START_VI -->
> **[v1.106.3-dev.1](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.3-dev.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 bản vá** trên **5 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

---

<a id="huong-dan-cai-dat"></a>

## 📦 Hướng Dẫn Cài Đặt

1. Mở **Morphe Manager → Sources → `+`** và thêm `https://github.com/k4z3x0r/kazexor-patches` (hoặc nhấn trực tiếp [**Thêm vào Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Tải tệp APK/APKM gốc chưa chỉnh sửa khớp phiên bản tại mục [Ứng Dụng Hỗ Trợ](#ung-dung-ho-tro) (Google Play hoặc APKMirror).
3. Chọn ứng dụng trong Morphe Manager → chọn **Recommended** (hoặc tùy chọn từng gói tinh hoa) → nhấn **Patch** và cài đặt (**100% không cần root**). Toàn bộ công tắc chi tiết đều bật/tắt sống được trong trung tâm **Aurora X0R** ngay trong ứng dụng.
4. *(Tùy chọn)* Xác thực chữ ký nguồn gốc bản phát hành bằng GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## 🧪 Kiểm Thử, Kênh Phát Hành & Đóng Góp

- **Kênh phát hành:** **`main`** (`.mpp` ổn định chính thức) và **`dev`** (tích hợp & thử nghiệm `v*-dev.N`). Mọi PR nhắm vào nhánh `dev` và tuân thủ [`AGENTS.md`](AGENTS.md) cùng [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md).
- **Kiểm định đa tầng:** Gradle + JUnit/Robolectric (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `AnimalSniffer` API 26, `ExtensionBridgeVerificationTest`, các cổng tĩnh/bytecode/bản địa hóa/bảo mật trong `.github/workflows/ci.yml`, và kiểm chứng thực tế trên thiết bị ARM64 không root khi có APK gốc.
- **Báo lỗi & bảo mật:** Gửi qua [GitHub Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) (kèm log đã lọc PII từ **Aurora X0R → Support Center**) hoặc báo riêng tư lỗi bảo mật tại [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) ([`.github/SECURITY.md`](.github/SECURITY.md)).

---

<a id="giay-phep"></a>

## ⚖️ Bản Quyền, Quyền Sao Chép & Giữ Tên Người Nghiên Cứu (GPL-3.0 + Luật Morphe)

Bản quyền © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Phát hành theo **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) kèm điều khoản bổ sung ràng buộc pháp lý theo **GPL-3.0 §7(b) & §7(c)** trong [`NOTICE`](NOTICE) và **Chuẩn Ghi Công Tệp Của Hệ Sinh Thái Morphe**.

**Bất kỳ cá nhân, nhóm, bản fork, bản port, trích xuất mã nguồn/kiến trúc, hoặc gói `.mpp` / `.mpe` / APK phân phối lại nào sử dụng một phần hoặc toàn bộ KazeXor Patches BẮT BUỘC phải tuân thủ đủ 5 quy tắc sau:**

1. **Giữ nguyên tên tác giả nghiên cứu & liên kết gốc (`GPL-3.0 §5(d), §7(b)`):**
   Ghi công nổi bật **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** tại `README.md`, `NOTICE`, trang nguồn Morphe, trang phát hành và mục *Giới thiệu / Pháp lý* bên trong ứng dụng. **Cấm tuyệt đối** xóa tên tác giả nghiên cứu hoặc đổi tên biến/cấu trúc để tẩy trắng nguồn gốc.
2. **Bắt buộc tuân thủ chuẩn tiêu đề tệp `Modified by` của Morphe (`GPL-3.0 §4, §5(a), §7(b)`):**
   Mọi tệp mã nguồn kế thừa hoặc chỉnh sửa từ KazeXor Patches **PHẢI** giữ nguyên dòng `Copyright` gốc của `k4z3x0r` và ghi dòng `Modified by <URL kho của bạn>` ngay bên dưới theo đúng luật Morphe:
   ```kotlin
   /*
    * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
    * Modified by https://github.com/<your-username>/<your-repo>
    * SPDX-License-Identifier: GPL-3.0-or-later
    */
   ```
3. **Bảo toàn nguyên vẹn toàn bộ hồ sơ pháp lý (`GPL-3.0 §4, §7(b)`):**
   Giữ nguyên bản các tệp [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), và [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) trong mọi bản fork và bản phân phối.
4. **Mở nguồn công bằng theo GNU GPL-3.0 (`Copyleft — GPL-3.0 §5(c), §6`):**
   Mọi bản `.mpp`, `.mpe` hoặc APK phái sinh sử dụng mã nguồn KazeXor **PHẢI** công bố đầy đủ mã nguồn tương ứng dưới giấy phép **GNU GPL-3.0-or-later**. Cấm đóng nguồn, phân phối nhị phân giấu code hoặc thương mại hóa vi phạm GPL-3.0.
5. **Bảo hộ tên dự án & thương hiệu KazeXor / Morphe (`GPL-3.0 §7(c)`):**
   Không được dùng **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`** hoặc **`Morphe`** làm tên chính hay thương hiệu của bản fork/phái sinh (chỉ được nhắc trong ngữ cảnh ghi công nguồn gốc thực tế hoặc mô tả tương thích *"compatible with Morphe"*).

> **Hiệu lực pháp lý & Giám sát tự động:** Vi phạm bất kỳ điều khoản nào ở trên sẽ **tự động chấm dứt toàn bộ quyền sử dụng giấy phép theo GPL-3.0 §8**. Dự án vận hành hệ thống giám sát tự động hàng ngày ([`scripts/downstream_reuse_watch.py`](scripts/downstream_reuse_watch.py) · [`.github/workflows/downstream-reuse-watch.yml`](.github/workflows/downstream-reuse-watch.yml)) trên toàn bộ danh mục Morphe (`780+` bundles) và GitHub để kiểm tra tính tuân thủ `NOTICE` và bản quyền tác giả.
>
> Hồ sơ nguồn gốc, tài liệu tham chiếu cộng đồng và thông báo bên thứ ba được công khai minh bạch tại [`docs/UPSTREAM.md`](docs/UPSTREAM.md), [`docs/PROVENANCE.md`](docs/PROVENANCE.md), [`NOTICE`](NOTICE) và [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

---

<a id="english"></a>

# KazeXor Patches (English)

> **Language / Ngôn ngữ:** 🇻🇳 [**Tiếng Việt**](#kazexor-patches) · 🇬🇧 **English**

**KazeXor Patches** is an independent **Android reverse-engineering research & non-root patch portfolio** built for [Morphe](https://morphe.software), engineered around **originality, bytecode safety, and real-world utility over bloated patch counts**. It focuses deeply on **5 flagship applications** (**Google Maps**, **Zalo**, **Google Photos**, **Locket Widget**, and **Netflix**) — distilled into **`94` Curated Flagship Suites** with **`375+` live in-app toggles** and dozens of original clean-room studios researched and engineered by **k4z3x0r**.

[➕ Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [🔬 Original Research Showcase](#original-research-showcase) · [📱 Supported Applications](#supported-applications) · [📦 Installation](#installation) · [⚖️ License & Morphe Attribution Rights](#license)

---

<a id="original-research-showcase"></a>

## 🔬 Original KazeXor Research & Innovations Showcase

Rather than mirroring fragmented micro-patches, **KazeXor Patches** invests in original cross-app infrastructure (`shared-ui/`), clean-room AArch64 W^X native libraries (`native/kxguard/`), zero-R8-hardcoding Hermes/SQLite/DEX patch kernels, and deep domain-specific engineering labs:

### 🧊 Shared `Aurora X0R v5.1 Spatial Glass` Platform (All 5 Apps)
- **Independent Cross-App UI Engine (`shared-ui/`):** `0.25x` AGSL `RuntimeShader` (`AuroraGraphics`), API 31+ backdrop blur, `120Hz/144Hz` kinetic springs, 14 WCAG 2.2 AA themes & `X0R1` share codes.
- **Clarity & Zero Bloat:** Inline **Dual `When ON / When OFF` cards** on every toggle, strict **Zero Dead Hub Controls** (`isApplied` / bitmask gating hides unselected patches completely), and unified auto-detecting **222 languages (248 locales / 17 RTL)**.
- **3 Universal Pro Weapons across all 5 apps:**
  1. **1-Tap Safe Mode (`AuroraSafeMode`)** — bypass all hooks cleanly without uninstalling to isolate upstream bugs.
  2. **Live Hook Health & Crash Flight Recorder (`AuroraHookHealth`)** — real-time hook telemetry and linear `O(N)` PII/token-redacted diagnostics (`AuroraRedactor`).
  3. **Portable `.kxprof` CRC-32 Profile Backup (`AuroraProfileBackup`)** — verified settings export/import with automatic secret/PIN stripping.
- **Structural Bytecode Armor & Automated Compliance:** `ReturnVoidSafety` / `ReturnHookSafety` (eliminating D8 `RETURN_VOID` `VerifyError`s), `AArch64ElfScanner` (`PT_LOAD PF_X` bounded scanning), `AnimalSniffer` API 26 verification, and our daily **3-Tier Downstream Reuse & GPL-3.0 Attribution Watch (`scripts/downstream_reuse_watch.py`)**.

### 🗺️ Google Maps — `23` Curated Suites (100% Clean-Room Original Research)
- **5 Exclusive KazeXor Apex Labs:**
  - **`MapsWindshieldHudProjector`**: Horizontally mirrored true-black `#000000` OLED **`Windshield HUD`** for night driving.
  - **`MapsCornerAndGForceTelemetryEngine`**: Real-time **G-Force Friction Circle**, lean angle, `0–100 km/h` sprint timer, and **`>= 2.8g` impact Auto-SOS**.
  - **`MapsRouteStopOptimizerAndCorridorEngine`**: Fully offline **`TSP 2-Opt` 25-stop route optimizer**.
  - **`MapsGeoFenceAndDestinationWakeAlarmEngine`**: Offline **`Geo-Fence` arrival wake alarm**.
  - **`MapsGnssSatelliteAndTunnelDeadReckoningEngine`**: Multi-constellation **`GNSS L5` polar skyplot**, spoofing detection, and **tunnel inertial `Dead-Reckoning`**.
- **Complete Driving Suite:** True-Black `#000000` AMOLED theme, Offline Voice Co-Pilot (TTS + media ducking), Offline OSM/ALPR Speed Camera Radar (`±45°`), Local Places Vault with diacritic-insensitive search, non-root **VIETMAP LIVE** bridge, per-app proxy & full **MicroG-RE** compatibility.

### 💬 Zalo — `20` Curated Suites & `8` Exclusive Offline VN Studios
- **Offline Financial & Productivity Studios:** **`ZaloVietQrStudio`** (live scannable NAPAS VietQR PNG invoices for 45+ VN banks with CRC-16), **`ZaloBillSplitterStudio`**, and **Inline VN Money Calculator** (`=150k*3+30k`, `=1tr5/4` → 1-tap VietQR card).
- **Clean-Room Core Engineering:** **`JavaAudioCaptureSession`** (100% pure-Java 1:1 & group call recorder, zero native JNI hooks), **`PrismOpticsRenderer` (`KAZEXOR_PRISM_AGSL`)** Cauchy-dispersion AGSL glass chrome, **Punycode/IDN Anti-Phishing**, **CCCD Anti-Fraud Mosaic & Watermark**, **Local AES-256-GCM `.kxv` Vault + Decoy PIN**, **Zero-Permission 1-Tap Calendar Meeting Extractor**, **Schedule-Linked VIP-Skip Auto-Reply**, **Anti-Recall Vault**, and **MicroG Drive/Maps** bridge.

### 🖼️ Google Photos — `19` Curated Suites & `26` Quick Studios
- **`PhotosMicroGMddBridge` (Original Research):** Structural clean-room MobileDataDownload bridge fixing the **`0 MB` on-demand AI model download failure** (`Portrait Blur`, `Unblur`, etc.) on non-root **MicroG-RE**.
- **`PhotosDeviceProfileEngine` (`Auto 4K XL`):** Wait-free device profile engine isolating generation flags from `Media3`/`ExoPlayer`/`WorkManager` hardware codecs for crash-free 4K HDR playback.
- **Local Privacy & Media Labs:** Finite-state lexical SQLite rewriter (`PhotosTimelineSqlRewriter`), lossless ITU-T T.81 JPEG EXIF/GPS scrubber (`PhotosCleanShareProvider`), SHA-256 duplicate + dHash blur cleaner, **GPS Home-Leak Auditor**, **PDF Document Scanner**, **8× A/B Loupe**, **Target-KB Compressor**, **Google Takeout EXIF Restorer**, **CCCD Privacy Mosaic**, and `.kxv` Vault.

### 📸 Locket Widget — `18` Curated Suites · `22` Creative Studios · `130` Live Controls
- **Single-pass offset-free Hermes `HBC v96` patch engine** + empirical **HEVC → AVC upload transcoding** + **Gallery Still-Photo Upload & 1-tap Flash-button swap**.
- **22 Original Creative Studios:** 15 Real-Time GPU Filters, **Fujifilm Film Recipe Book (`.kxfilm`)**, **Laplacian Best-Shot Sharpness Ranker**, **Custom `.cube` 3D LUT Studio**, **CineStill 800T Halation**, **0.5x Fisheye/Bokeh/Auto-HDR**, **Dual-Cam PiP (BeReal)**, **35mm Half-Frame Diptych**, **4-Shot Burst Photobooth**, **H.264 Boomerang & Reels**, **9:16 Story Card**, **Doodle/Mosaic/Sticker PNG Cutout**, **Video BGM & Voice FX**, **Offline Wrapped & Ghost Friends Radar**, **Panic Shake-to-Lock (Decoy Calculator)**, and **35-Icon Studio**.

### 🎬 Netflix — `14` Curated Suites & Clean-Room W^X `libkxguard.so`
- **`libkxguard.so` (`native/kxguard/`) written 100% clean-room:** AArch64 **16 KB page-aligned BTI/PAC** native guard with zero lingering `RWX` pages, zero `And64InlineHook`, and **Widevine L1 preserved**.
- **Cinema & Language Learning Suite:** Draggable Spatial Glass X0R In-Player Toolbox, Widevine-L1-safe MX swipe gestures, **Precision A-B Dialogue Loop + Anki `.csv` Quote Study Lab**, 32 scene bookmarks, 263 hidden genre codes, thermal refresh governor (`120Hz` browse / `60Hz` playback), **Cinema Audio DSP & Ear Guard**, WCAG AA subtitle backdrop, and **Per-App SOCKS5/HTTP Proxy**.

---

## 📊 Technical Architecture Summary

| Application | Suites | Original KazeXor Engineering Modules |
| :--- | :---: | :--- |
| **All 5 Apps (`shared-ui`)** | Core Platform | `AuroraGraphics` (`0.25x` AGSL + API 31+ Blur), `AuroraSafeMode`, `AuroraHookHealth`, `AuroraProfileBackup` (`.kxprof`), `AuroraRedactor`, `ReturnVoidSafety`, `ReturnHookSafety`, `AArch64ElfScanner`, `downstream_reuse_watch.py` |
| **Google Maps** | `23` suites | `MapsPatchKernel`, `MapsX0RRuntime`, `MapsWindshieldHudProjector`, `MapsCornerAndGForceTelemetryEngine`, `MapsRouteStopOptimizerAndCorridorEngine`, `MapsGeoFenceAndDestinationWakeAlarmEngine`, `MapsGnssSatelliteAndTunnelDeadReckoningEngine`, `MapsSpeedCameraRadar`, `MapsAndroid18CompatGuard` |
| **Zalo** | `20` suites | `ZaloFlagshipSuites`, `ZaloPolicyKernel`, `ZaloVietQrStudio`, `ZaloBillSplitterStudio`, `ZaloCalendarMeetingExtractor`, `ZaloPrivacyMosaicStudio`, `ZaloLocalKxvVault`, `ZaloWorkQuietSchedule`, `PrismOpticsRenderer`, `JavaAudioCaptureSession` |
| **Google Photos** | `19` suites | `PhotosPatchKernel`, `PhotosDeviceProfileEngine`, `PhotosMicroGMddBridge`, `PhotosCleanShareProvider`, `PhotosTimelineSqlRewriter`, `26` Quick Studios |
| **Locket Widget** | `18` suites | `LocketFlagshipSuites`, `LocketPolicyKernel`, `LocketGalleryPhotoUploader`, `Wave9HermesRewriter`, `LocketMediaListenerService`, `LocketAccentColorEngine`, `22` Creative Studios |
| **Netflix** | `14` suites | `NetflixFlagshipSuites`, `NetflixPolicyBinder`, `native/kxguard/` (`libkxguard.so` 16 KB BTI/PAC), `kazexor_genre_catalog.json`, `NetflixAutoSkipper`, `NetflixRotationLock` |

---

<a id="supported-applications"></a>

## 📱 Supported Applications

The table below reflects the **5 applications** currently distributed in `patches-list.json` and is automatically synced on release. Browse full patch descriptions and options in [`PATCHES.md`](PATCHES.md) or the categorized guide in [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START -->
> **[v1.106.3-dev.1](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.3-dev.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

---

<a id="installation"></a>

## 📦 Installation

1. Open **Morphe Manager → Sources → `+`** and add `https://github.com/k4z3x0r/kazexor-patches` (or tap [**Add to Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Obtain an unmodified stock APK/APKM matching the version in [Supported Applications](#supported-applications) (Google Play or APKMirror).
3. Select the app in Morphe Manager → pick **Recommended** (or customize suites) → tap **Patch** and install (**100% non-root**). All granular switches remain live-toggleable inside the in-app **Aurora X0R** hub.
4. *(Optional)* Verify release provenance with GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## 🧪 Testing, Release Channels & Contributions

- **Release channels:** **`main`** (official stable `.mpp` releases) and **`dev`** (integration & `v*-dev.N` pre-releases). Target pull requests to `dev` following [`AGENTS.md`](AGENTS.md) and [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md).
- **Multi-layer verification:** Gradle + JUnit/Robolectric (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `AnimalSniffer` API 26, `ExtensionBridgeVerificationTest`, automated static/bytecode/localization/security CI gates in `.github/workflows/ci.yml`, plus physical non-root ARM64 ART checks when stock APKs are available.
- **Feedback & security:** Open an issue via [GitHub Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) (export redacted logs from **Aurora X0R → Support Center**) or report vulnerabilities privately via [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) ([`.github/SECURITY.md`](.github/SECURITY.md)).

---

<a id="license"></a>

## ⚖️ License, Researcher Attribution & Morphe Redistribution Rules (GPL-3.0 §7(b)/(c))

Copyright © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) with legally binding **GPL-3.0 §7(b) & §7(c)** additional attribution and branding terms in [`NOTICE`](NOTICE) and the **Morphe File-Level Attribution Standard**.

**Anyone who uses, forks, ports, extracts code/architectures from, or redistributes `.mpp` / `.mpe` / patched APK artifacts derived from KazeXor Patches MUST comply with all 5 rules:**

1. **Preserve Researcher Identity & Upstream Credit (`GPL-3.0 §5(d), §7(b)`):**
   Visibly credit **`KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)`** in your `README.md`, `NOTICE`, Morphe source listing, release notes, and in-app *About / Legal* notices. Stripping researcher names or obscuring origin through cosmetic renaming is strictly forbidden.
2. **Follow the Morphe File-Level `Modified by` Header Standard (`GPL-3.0 §4, §5(a), §7(b)`):**
   Every source file copied or modified from KazeXor Patches **MUST** retain the original `k4z3x0r` `Copyright` header and place a `Modified by <your-repo-url>` line immediately below it:
   ```kotlin
   /*
    * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
    * Modified by https://github.com/<your-username>/<your-repo>
    * SPDX-License-Identifier: GPL-3.0-or-later
    */
   ```
3. **Preserve All Legal Records Verbatim (`GPL-3.0 §4, §7(b)`):**
   Keep [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) intact across all forks and derivative distributions.
4. **Full Copyleft Source Disclosure (`GPL-3.0 §5(c), §6`):**
   Every distributed `.mpp`, `.mpe`, or patched APK incorporating KazeXor Patches code **MUST** publish its complete corresponding source code under **GNU GPL-3.0-or-later**. Closed-source forks and commercial binary-only re-packaging are prohibited.
5. **Respect KazeXor & Morphe Branding (`GPL-3.0 §7(c)`):**
   Do not use **`KazeXor`**, **`KazeXor Patches`**, **`Aurora X0R`**, or **`Morphe`** as the primary name or branding of forks or derivative works (factual attribution and descriptive *"compatible with Morphe"* references remain permitted).

> **Enforcement & Automated Monitoring:** Non-compliance **automatically terminates all license rights under GPL-3.0 §8**. Downstream compliance across public Morphe bundles (`780+` bundles) and GitHub forks is monitored daily via [`scripts/downstream_reuse_watch.py`](scripts/downstream_reuse_watch.py) ([`.github/workflows/downstream-reuse-watch.yml`](.github/workflows/downstream-reuse-watch.yml)).
>
> Upstream ecosystem references, provenance ledgers, and third-party notices are maintained transparently in [`docs/UPSTREAM.md`](docs/UPSTREAM.md), [`docs/PROVENANCE.md`](docs/PROVENANCE.md), [`NOTICE`](NOTICE), and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
