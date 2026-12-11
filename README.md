# KazeXor Patches

> **Ngôn ngữ / Language:** 🇻🇳 **Tiếng Việt** · 🇬🇧 [**English**](#english)

[![Thêm vào Morphe](https://img.shields.io/badge/%E2%9E%95_Th%C3%AAm_v%C3%A0o_Morphe-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![94 Gói · 5 Ứng Dụng · Non-Root](https://img.shields.io/badge/94_G%C3%B3i_%C2%B7_5_%E1%BB%A8ng_D%E1%BB%A5ng_%C2%B7_Non--Root-10B981?style=for-the-badge)

👉 **[➕ Thêm nhanh nguồn KazeXor vào Morphe Manager (1 chạm)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)**
Hoặc thêm thủ công trong **Morphe Manager → Sources → `+`**: `https://github.com/k4z3x0r/kazexor-patches`

**KazeXor Patches** là bộ bản vá Android **100% không cần root** cho [Morphe](https://morphe.software), tập trung sâu vào **5 ứng dụng chủ lực** (**`94` Gói Tinh Hoa · `375+` công tắc bật/tắt sống**) từ các công trình nghiên cứu độc lập của **k4z3x0r**.

## 🔬 Các Bản Vá Nghiên Cứu Nổi Bật

| Ứng dụng | Nghiên cứu & tính năng độc quyền KazeXor |
| :--- | :--- |
| **Nền tảng chung (`shared-ui`)** | **Aurora X0R v5.1 Spatial Glass** (`0.25x` AGSL + Blur API 31+), thẻ `Khi BẬT / Khi TẮT`, **222 ngôn ngữ**, 3 công cụ Pro (**Safe Mode · Hook Health · Backup `.kxprof`**) & khiên bytecode `ReturnVoidSafety` |
| **Google Maps (`23` gói)** | 100% clean-room: **5 Phòng Lab Apex** (*Windshield OLED HUD*, *G-Force & Auto-SOS `>= 2.8g`*, *Tối ưu lộ trình `TSP 2-Opt` 25 điểm offline*, *Báo thức `Geo-Fence`*, *Radar vệ tinh `GNSS L5` & dẫn đường hầm*), AMOLED `#000000`, Co-Pilot TTS & cầu nối **VIETMAP LIVE / MicroG-RE** |
| **Zalo (`20` gói)** | **8 Xưởng VN ngoại tuyến** (*thẻ VietQR 45+ ngân hàng*, *Chia tiền nhóm*, *Máy tính tiền ngay trong ô chat `=150k*3`*, *Bắt lịch họp 0 quyền*, *Che mờ/đóng dấu CCCD*, *Két AES-256 `.kxv` + PIN Chim Mồi*), kính **PrismGlass AGSL**, ghi âm cuộc gọi **100% thuần Java** & Anti-Recall Vault |
| **Google Photos (`19` gói)** | **Cầu nối `MicroG-RE MDD`** trị lỗi `0 MB` tải model AI trên máy không root, **`Auto 4K XL`** cô lập hardware codec, tẩy EXIF/GPS không suy hao ITU-T T.81, dọn ảnh trùng/mờ & **`26` Quick Studios** |
| **Locket Widget (`18` gói)** | Máy sửa **Hermes `HBC v96`** 1 lượt + chuyển mã **HEVC→AVC**, đăng ảnh Thư viện 1 chạm & **`22` Studio sáng tạo** (*3D LUT `.cube`*, *Fujifilm `.kxfilm`*, *CineStill 800T*, *Dual-Cam PiP*, *Half-Frame*, *Photobooth*, *Boomerang*, *Wrapped*, *35 Icon*) |
| **Netflix (`14` gói)** | Thư viện native AArch64 W^X **`libkxguard.so`** (16 KB BTI/PAC, giữ **Widevine L1**), Hộp công cụ X0R trong player, cử chỉ MX, lặp A-B + xuất **Anki `.csv`**, 263 mã thể loại ẩn, Thermal 120Hz/60Hz & Proxy SOCKS5/HTTP |

<a id="ung-dung-ho-tro"></a>

## 📱 Ứng Dụng Hỗ Trợ

<!-- PATCHES_START_VI -->
> **[v1.106.3](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 bản vá** trên **5 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Xem chi tiết](PATCHES.md)

| # | Ứng dụng | Số bản vá | Phiên bản | Tên gói |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

<a id="huong-dan-cai-dat"></a>

## 📦 Cài Đặt (3 Bước)

1. Nhấn [**➕ Thêm vào Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) *(hoặc vào **Morphe Manager → Sources → `+`** dán `https://github.com/k4z3x0r/kazexor-patches`)*.
2. Tải APK/APKM gốc đúng phiên bản ở bảng trên (Google Play / APKMirror).
3. Chọn ứng dụng → **Recommended** → **Patch** → Cài đặt (**không cần root**), bật/tắt chi tiết ngay trong **Aurora X0R**.

<a id="giay-phep"></a>

## ⚖️ Bản Quyền & Quyền Sao Chép (GPL-3.0 + Luật Morphe)

Bản quyền © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)) — **GNU GPL-3.0** ([`LICENSE`](LICENSE)) kèm điều khoản **§7(b)/(c)** tại [`NOTICE`](NOTICE).

Mọi bản fork, port, sao chép hoặc phân phối lại (`.mpp` / `.mpe` / APK) dùng mã nguồn KazeXor **bắt buộc**:
1. **Giữ tên tác giả nghiên cứu & link gốc:** Ghi rõ `KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)` trong `README`, `NOTICE`, trang phát hành và mục Giới thiệu trong app (`GPL-3.0 §5(d), §7(b)`).
2. **Ghi tiêu đề `Modified by` theo chuẩn Morphe** ở mọi tệp chỉnh sửa (`GPL-3.0 §4, §5(a)`):
   ```kotlin
   // Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
   // Modified by https://github.com/<your-username>/<your-repo>
   ```
3. **Giữ nguyên `LICENSE`, `NOTICE`, `THIRD_PARTY_NOTICES.md`** và **công khai mã nguồn theo GPL-3.0-or-later** (`§5(c), §6`).
4. **Không dùng tên `KazeXor`, `Aurora X0R`, `Morphe`** làm thương hiệu bản fork (`§7(c)`). Vi phạm tự động chấm dứt giấy phép (`§8`).

> Giám sát tuân thủ tự động: [`scripts/downstream_reuse_watch.py`](scripts/downstream_reuse_watch.py) · Hướng dẫn chi tiết: [`docs/PATCHES.md`](docs/PATCHES.md) · Nguồn gốc: [`docs/UPSTREAM.md`](docs/UPSTREAM.md) · [`docs/PROVENANCE.md`](docs/PROVENANCE.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) · [Bảo mật](.github/SECURITY.md)

---

<a id="english"></a>

# KazeXor Patches (English)

> **Language / Ngôn ngữ:** 🇻🇳 [**Tiếng Việt**](#kazexor-patches) · 🇬🇧 **English**

[![Add to Morphe](https://img.shields.io/badge/%E2%9E%95_Add_to_Morphe-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0 + §7(b)(c)](https://img.shields.io/badge/GPL--3.0_%2B_%C2%A77(b)(c)-1F6FEB?style=for-the-badge)](LICENSE)
![94 Suites · 5 Apps · Non-Root](https://img.shields.io/badge/94_Suites_%C2%B7_5_Apps_%C2%B7_Non--Root-10B981?style=for-the-badge)

👉 **[➕ 1-Tap Add KazeXor Source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)**
Or add manually in **Morphe Manager → Sources → `+`**: `https://github.com/k4z3x0r/kazexor-patches`

**KazeXor Patches** is a **100% non-root** Android patch suite for [Morphe](https://morphe.software), focused deeply on **5 flagship apps** (**`94` Curated Suites · `375+` live switches**) built from independent research by **k4z3x0r**.

## 🔬 Original Research Highlights

| Application | Original KazeXor Research & Innovations |
| :--- | :--- |
| **Shared Platform (`shared-ui`)** | **Aurora X0R v5.1 Spatial Glass** (`0.25x` AGSL + API 31+ Blur), Dual `When ON / When OFF` cards, **222 languages**, 3 Pro Tools (**Safe Mode · Hook Health · `.kxprof` Backup**) & `ReturnVoidSafety` bytecode guards |
| **Google Maps (`23` suites)** | 100% clean-room: **5 Apex Labs** (*Windshield OLED HUD*, *G-Force & Auto-SOS `>= 2.8g`*, *Offline `TSP 2-Opt` 25-stop optimizer*, *Offline `Geo-Fence` wake alarm*, *`GNSS L5` radar & tunnel Dead-Reckoning*), `#000000` AMOLED, Co-Pilot TTS & **VIETMAP LIVE / MicroG-RE** |
| **Zalo (`20` suites)** | **8 Offline VN Studios** (*scannable 45-bank VietQR invoices*, *Group Bill Splitter*, *Inline chat math `=150k*3`*, *Zero-perm Meeting Extractor*, *CCCD Privacy Mosaic*, *AES-256 `.kxv` Vault + Decoy PIN*), **PrismGlass AGSL**, **100% pure-Java call recorder** & Anti-Recall Vault |
| **Google Photos (`19` suites)** | **`MicroG-RE MDD` Bridge** fixing `0 MB` AI model downloads on non-root, **`Auto 4K XL`** hardware-codec isolation, lossless ITU-T T.81 EXIF/GPS scrubber, duplicate/blur cleaner & **`26` Quick Studios** |
| **Locket Widget (`18` suites)** | Single-pass **Hermes `HBC v96`** engine + **HEVC→AVC** transcoding, 1-tap Gallery photo upload & **`22` Creative Studios** (*`.cube` 3D LUT*, *Fujifilm `.kxfilm`*, *CineStill 800T*, *Dual-Cam PiP*, *Half-Frame*, *Photobooth*, *Boomerang*, *Wrapped*, *35 Icons*) |
| **Netflix (`14` suites)** | Clean-room W^X AArch64 **`libkxguard.so`** (16 KB BTI/PAC, **Widevine L1** intact), in-player X0R Toolbox, MX gestures, A-B Loop + **Anki `.csv`**, 263 hidden genres, thermal 120Hz/60Hz governor & SOCKS5/HTTP proxy |

<a id="supported-applications"></a>

## 📱 Supported Applications

<!-- PATCHES_START -->
> **[v1.106.3](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.106.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**94 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 23 | `26.49.00.1032234246` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 19 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 18 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 14 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 20 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

<a id="installation"></a>

## 📦 Installation (3 Steps)

1. Tap [**➕ Add to Morphe**](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) *(or open **Morphe Manager → Sources → `+`** and paste `https://github.com/k4z3x0r/kazexor-patches`)*.
2. Download the matching stock APK/APKM from the table above (Google Play / APKMirror).
3. Select the app → **Recommended** → **Patch** → Install (**non-root**), and toggle features live inside **Aurora X0R**.

<a id="license"></a>

## ⚖️ License & Morphe Attribution Rights (GPL-3.0 §7(b)/(c))

Copyright © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)) — **GNU GPL-3.0** ([`LICENSE`](LICENSE)) with **§7(b)/(c)** terms in [`NOTICE`](NOTICE).

Any fork, port, code reuse, or redistributed `.mpp` / `.mpe` / APK derived from KazeXor Patches **must**:
1. **Credit the researcher & source:** Prominently attribute `KazeXor Patches — k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)` in `README`, `NOTICE`, release pages, and in-app About notices (`GPL-3.0 §5(d), §7(b)`).
2. **Use the Morphe `Modified by` file header** on every modified file (`GPL-3.0 §4, §5(a)`):
   ```kotlin
   // Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
   // Modified by https://github.com/<your-username>/<your-repo>
   ```
3. **Preserve `LICENSE`, `NOTICE`, `THIRD_PARTY_NOTICES.md`** verbatim and **publish full source under GPL-3.0-or-later** (`§5(c), §6`).
4. **Do not use `KazeXor`, `Aurora X0R`, or `Morphe`** as fork branding (`§7(c)`). Violations automatically terminate license rights (`§8`).

> Automated compliance watch: [`scripts/downstream_reuse_watch.py`](scripts/downstream_reuse_watch.py) · Patch guide: [`docs/PATCHES.md`](docs/PATCHES.md) · Provenance: [`docs/UPSTREAM.md`](docs/UPSTREAM.md) · [`docs/PROVENANCE.md`](docs/PROVENANCE.md) · [Issues](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) · [Security](.github/SECURITY.md)
