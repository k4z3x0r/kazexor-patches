<a id="kazexor-patches"></a>

<div align="center">

![KazeXor Patches](.github/brand/banner.png)

**Bản vá Android qua Morphe, không cần root**<br>
**Morphe patches for Android, no root required**

[![Add to Morphe](https://img.shields.io/badge/ADD_TO_MORPHE-FFB000?style=for-the-badge&logo=android&logoColor=111111)](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)
[![GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-1F6FEB?style=for-the-badge)](LICENSE)

[Tiếng Việt](#tieng-viet) · [English](#english) · [Tra cứu / Search](https://k4z3x0r.github.io/#android) · [Danh mục / Catalog](PATCHES.md) · [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases)

</div>

<a id="tieng-viet"></a>

## Tiếng Việt

KazeXor bổ sung các tính năng như kho tin nhắn đã thu hồi cho Zalo, chỉnh ảnh cho Locket Widget, xóa thông tin vị trí khi chia sẻ ảnh từ Google Photos và tùy chỉnh phụ đề cho Netflix. Nếu chọn bản vá có công tắc trong Morphe, bạn có thể bật hoặc tắt tính năng trong **Aurora X0R** của ứng dụng.

<a id="huong-dan-cai-dat"></a>

### Cài bằng Morphe Manager

1. [Thêm nguồn KazeXor vào Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Chọn **APK gốc** khớp tên gói và phiên bản hỗ trợ của bản phát hành `.mpp` bạn đang dùng. [Xem bảng ứng dụng](#ung-dung-ho-tro) để đối chiếu.
3. Chọn **Recommended** → **Patch** rồi cài APK đã vá. Mở **Cài đặt → Aurora X0R** trong ứng dụng nếu bản vá bạn chọn có thêm mục này.

**Trước khi cài**

- **Google Photos 8.4** yêu cầu Android 12L (API 32) trở lên.
- **Locket Widget 2.6.2** dùng gói gốc đã mở được màn hình đăng nhập trong lần thử. Bản `.x0r` dành cho thử giao diện. [Kết quả thử Locket](engineering/2026-12-20-locket-262-integration.md)
- **Netflix** từng tự thoát khi dùng bản cài song song trên Android 15. [Kết quả thử Netflix](engineering/2026-12-22-baseline-verification.md)
- APK đã vá ký bằng khóa khác sẽ bị Android từ chối khi cài đè bản Play Store.

<a id="ung-dung-ho-tro"></a>

### Ứng dụng và phiên bản APK

Bảng dưới đây mô tả nhánh đang xem. Nếu dùng bản phát hành cũ hơn, hãy mở danh mục tại thẻ Git tương ứng trong [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases).

<!-- PATCHES_START_VI -->
> **[Danh mục mã nguồn](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**231 bản vá** trên **5 ứng dụng**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Danh mục đầy đủ](PATCHES.md)

| # | Ứng dụng | Bản vá | Phiên bản mục tiêu | Trạng thái | Tên gói |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="24" height="24" align="absmiddle" alt=""> [**CapCut**](PATCHES.md#capcut-comlemonlvoverseas) | 2 | `20.8.0` | `Mục tiêu` | [`com.lemon.lvoverseas`](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Mục tiêu` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 59 | `2.6.2` | `Mục tiêu` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Mục tiêu` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 85 | `26.12.01` | `Mục tiêu` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END_VI -->

[Kiểm tra tệp tải về](docs/PATCHES.md) · [Báo lỗi](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose)

---

<a id="english"></a>

## English

KazeXor adds features such as a recalled-message archive for Zalo, photo editing for Locket Widget, location metadata removal when sharing from Google Photos, and subtitle customization for Netflix. Patches with in-app switches can be toggled in **Aurora X0R** after you select them in Morphe.

<a id="installation"></a>

### Install with Morphe Manager

1. [Add the KazeXor source to Morphe Manager](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches).
2. Choose a **stock APK** whose package name and version are supported by your `.mpp` release. [Check the app table](#supported-applications) for your APK.
3. Select **Recommended** → **Patch** and install the patched APK. Open **Settings → Aurora X0R** inside the app if your selected patches add that menu.

**Before you install**

- **Google Photos 8.4** requires Android 12L (API 32) or later.
- **Locket Widget 2.6.2** reached the sign-in screen with its original package name in testing. The `.x0r` build is for UI testing. [Locket test results](engineering/2026-12-20-locket-262-integration.md)
- **Netflix** previously exited on Android 15 in side-by-side testing. [Netflix test results](engineering/2026-12-22-baseline-verification.md)
- Android rejects updates to the Play Store installation if your patched APK is signed with a different key.

<a id="supported-applications"></a>

### Apps and APK versions

The table reflects the current branch. For an older release, use the catalog at its Git tag in [GitHub Releases](https://github.com/k4z3x0r/kazexor-patches/releases).

<details>
<summary>Show supported apps and versions</summary>

![231 patches · 5 apps](https://img.shields.io/badge/231_patches-5_apps-10B981?style=for-the-badge)

<!-- PATCHES_START -->
> **[Source catalog](patches-list.json)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**231 patches** across **5 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full catalog](PATCHES.md)

| # | App | Patches | Target Version | Status | Package |
|---:|---|---:|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="24" height="24" align="absmiddle" alt=""> [**CapCut**](PATCHES.md#capcut-comlemonlvoverseas) | 2 | `20.8.0` | `Target` | [`com.lemon.lvoverseas`](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) |
| 2 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 35 | `8.4.0.1038368332` | `Target` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 3 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 59 | `2.6.2` | `Target` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 4 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 50 | `9.96.1 build 16 74920` | `Target` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 5 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 85 | `26.12.01` | `Target` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

</details>

[Verify downloads](docs/PATCHES.md) · [Support](.github/SUPPORT.md) · [Security](.github/SECURITY.md)

---

<a id="license"></a>

## Giấy phép / License

Copyright © 2026 [k4z3x0r](https://github.com/k4z3x0r/kazexor-patches) and respective upstream contributors. [GNU GPL-3.0-or-later](LICENSE) · [NOTICE](NOTICE) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [Morphe terms](docs/MORPHE_NOTICES.md)

<a id="locket-credits"></a>

### Nguồn Locket / Locket credits

**Locket Widget** — [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (Copyright (C) 2026 toidicakhia) and [RyuuseiAkira/locket-patches](https://github.com/RyuuseiAkira/locket-patches) (Copyright (C) 2026 RyuuseiAkira). KazeXor modified the implementation. The [current feature lookup](engineering/2026-12-20-locket-current-lineage.md) retains RyuuseiAkira’s GPLv3 code. [Earlier releases remain under review](docs/LOCKET_PROVENANCE.md).

<details>
<summary>Nguồn mã theo ứng dụng / Upstream credits by app</summary>

- **Zalo** — [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches), [zeldrisho/morphe-patches](https://github.com/zeldrisho/morphe-patches), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android), [PATCoder97/morphe-zalo-tp75](https://github.com/PATCoder97/morphe-zalo-tp75), [segfawlt/morphe-patches-zalo](https://github.com/segfawlt/morphe-patches-zalo), [MrZen287/zensetting-patches](https://github.com/MrZen287/zensetting-patches), [rustybrozen/anhpan-patches](https://github.com/rustybrozen/anhpan-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [ElectroHeavenVN/morphe-patches](https://github.com/ElectroHeavenVN/morphe-patches)
- **Google Photos** — [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE). The launcher changes also credit [Nezumi](https://github.com/Nezumi-2711/morphe-patches).
- **Netflix** — [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

[Upstream projects](docs/UPSTREAM.md) · [Zalo credits and KazeXor changes](docs/PROVENANCE_AUDIT.md#zalo-source-and-modification-notes) · [Provenance audit](docs/PROVENANCE_AUDIT.md) · [Release history and checksums](engineering/release-source-inventory.tsv)

</details>
