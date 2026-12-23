# Patches

> Generated from `patches-list.json` — base version **v1.161.0-dev.1** (`dev`) · **85 patches** across **3 apps** · back to [README](README.md)

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.4.0.1038368332`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Clean share, EXIF scrub, link sanitizer &amp; profiles** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share, strips utm_*/fbclid/gclid/igsh tracking params from shared links, adds 1-tap Share Profiles (Original/Privacy/Compact/Copyright), and bridges Auto-Geo upload stamping. |
| **Immich and WebDAV Configuration Preview** | Checks the saved endpoint format and selects Immich or WebDAV locally. This preview does not upload or back up photos. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **Local face clustering &amp; private album filters** | Enables on-device local face clustering, private &amp; shared album face filtering, union cluster filters, and auto-crop face detection directly on device. [Off by default, toggle live in Aurora X0R] |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Photos Aurora Settings Hub** | [28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Photos Play Store update shield** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds |
| **Pro AI video boost, stabilization &amp; relighting** | Unlocks hidden Pro editor pipelines including Video Boost, Spotlight HDRNet/Kalman smoothing, Portrait Relighting high-res EPI, Sky native decrypt, Best Take face-count bypass, and cancellable video stabilization. [Off by default, toggle live in Aurora X0R] |
| **RAW retention &amp; Locked Folder readiness** | Preserves local RAW/DNG copies after upload (blocks post-upload RAW deletion &amp; skip-RAW), enforces Locked Folder readiness flags, enables Memory slideshow controls, and stops shortened Trash retention on non-default gallery devices. [Off by default, toggle live in Aurora X0R] |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Storage hygiene, cache &amp; screenshot auto-expiry** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), safe cache cleaner &amp; .nomedia shield, aging screenshot/receipt auto-expiry (7/14/30/90d), swipe cleaner, and Android 11+ reversible System Trash. |
| **TV Cast 2-tap guard &amp; double-back exit** | Hides or requires 2-tap confirmation on the TV Cast button and requires pressing Back twice within 2s on Home and viewer so accidental gestures never cast or exit Photos. |
| **Video speed, loop, autoplay &amp; grid preview guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, loudness normalizer, and stops muted grid video autoplay previews.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness, OLED night dimmer &amp; Ultra HDR SDR** | Auto-boosts brightness in full-screen viewer, applies a 0–65% warm amber OLED night dimmer, locks viewer windows to anti-glare SDR (1.0x HDR headroom), plus orientation lock &amp; monochrome viewing. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.6.2` `2.6.0`

| Patch | Details |
|---|---|
| **Locket 3D LUT Photo Grading** | Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis. |
| **Locket Account Export &amp; ZIP Media Saver** | Request an account export in Locket settings and save supported media from a ZIP you select. Archive contents depend on Locket. |
| **Locket Aurora Control Hub** | Installs an exclusive native Settings entry, dynamic launcher shortcut, Aurora v6.0 Hub (222+ languages &amp; .kxprof backup), and opt-in floating pill (default OFF). |
| **Locket Black System Bars** | Request black status and navigation bars where Android allows it. |
| **Locket Camera Grid and Level** | Show a rule-of-thirds grid and a tilt indicator. |
| **Locket Caption Templates** | Choose a preset caption to copy to the clipboard. |
| **Locket Copy Current Time** | Add the current time with seconds to the caption menu. |
| **Locket Custom Launcher Label** | Changes the launcher label while preserving Locket’s package for sign-in. A differently signed APK cannot update the Play Store installation.<br><sub>Options: Package mode, Launcher label</sub> |
| **Locket Custom Quick Emoji Reactions** | Edit the default emoji list in the reaction menu. Reopen Locket to reload. |
| **Locket Film Tones** | Apply warm film or monochrome tones to a photo copy. |
| **Locket Gallery Photo Studio** | Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting. |
| **Locket History Catch Up** | Use the native Catch Up viewer when available. |
| **Locket Horizontal Photo Flip** | Mirror the selected photo horizontally in the studio. |
| **Locket JPEG Metadata Cleanup** | Remove EXIF data and comments when encoding JPEG images. |
| **Locket JPEG Quality** | Use the JPEG compression quality selected in advanced settings. |
| **Locket Limit Analytics** | Block selected analytics services at startup. |
| **Locket Live Flag Lab** | Adjusts supported camera, history and widget display flags locally when Locket next reads them. |
| **Locket Local Date Stamp** | Add the current local date to the photo copy. |
| **Locket Local PIN Prompt** | Ask for the configured PIN when returning to Locket. |
| **Locket Manual Cache Cleanup** | Adds a button to clear temporary cache files from Locket settings. |
| **Locket Multi-Window Support** | Requests resizable activities and removes the maximum aspect ratio constraint. |
| **Locket Music Captions** | Show the music option in the native caption editor. |
| **Locket Mute Camera Sounds** | Mute camera sounds played through Android media sound controls. |
| **Locket Nimbus Startup Control** | Prevent the Nimbus advertising service from starting. |
| **Locket Notification Quiet Hours** | Suppress notifications during the hours set in advanced settings. |
| **Locket Photo Brightness** | Lighten or darken a copy of a photo in the studio. |
| **Locket Photo Drawing** | Draw with your finger on a photo copy in the studio. |
| **Locket Play Store Update Shield** | Raises the APK version code to discourage automatic replacement by the Play Store. |
| **Locket Private Photo Draft** | Save one photo draft on this device. Saving again replaces it. |
| **Locket Private Widget Placeholder** | Replace the next widget update with a private placeholder until disabled and refreshed. |
| **Locket Quick Tile &amp; Shortcut Launcher** | Registers a Quick Settings tile and dynamic launcher shortcut for 1-tap Locket Aurora Hub access. |
| **Locket Refresh Rate and Keep Awake** | Request the selected refresh rate, keep the screen on and mute touch feedback. |
| **Locket Screen Fill Light** | Draw a warm light around the edges of the screen. |
| **Locket Screen and Notification Privacy** | Restrict screenshots and mark public notifications as private. |
| **Locket Shorter Shutter Delay** | Skip the optional wait before capture. Focus can be less stable. |
| **Locket Silent Video Copy** | Save an MP4 copy of a selected video without its audio track. |
| **Locket Text Size** | Apply the text scale selected in advanced settings. |
| **Locket Two-Photo Collage** | Place a second photo beside the first in the studio. |
| **Locket Ultra-Wide Lens** | Request the separate ultra-wide lens on supported devices. |
| **Locket Viewfinder Rotation** | Allow the viewfinder to follow screen rotation. |
| **Locket Volume Key Countdown** | Uses either volume key in Locket to display a 3-second countdown without taking a photo. |
| **Locket Widget Refresh &amp; Battery Guard** | Limit repeated updates separately for each home widget while battery saver is active. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.02` `26.12.01`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Stealth Receipts** | Activates 1-Tap Master Ghost Mode (6 stealth shields) and suppresses Read/Delivery/Typing receipts with per-chat stealth overrides. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control, on-device voice-to-text transcript, and 1-tap .m4a audio export. |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric Chat &amp; App Lock** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication. |
| **CRM Contact Notes, Bookmarks, Reminders &amp; Drafts** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, unlimited local message bookmarks, per-chat local follow-up reminders, and auto-saved composer drafts. |
| **Chat File Keeper &amp; Bulk Media Purge** | Auto-archives chat documents in Chat File Keeper and adds 1-tap per-chat Delete All Media. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Unlocks custom &amp; native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **Group Member Nicknames &amp; Quick Header Rename** | Enables custom group member nicknames and adds 1-tap quick contact rename in the chat header. |
| **Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)** | Adds 7 opt-in live toggles unlocking 40 verified hidden Zalo client flags: 10s Undo Delete, Floating Date, Realtime Inbox Preview, In-Chat Audio Player, MiniApp PDF, Native View Origin, HTTP/3 (QUIC), Modern CameraX, MediaPipe Face FX, Story Beauty, Friend Cleanup, E2EE Incognito, Clone Group, Account Data Export, Native TTS/STT (incl. E2EE), AI Vision OCR, CallStyle, and JPEG XL/HEIC. |
| **My Cloud PIN Lock, 10-Chat &amp; Share Pinning** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, and pins favorite chats at top of Share/Forward sheet. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Eliminates delayed Zalo messages on aggressive OEM ROMs with rate-budgeted FCM WakeLock, 15s reconnect cap, and clean Keep-Alive. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a zero-overlay OLED night comfort &amp; warm amber dimmer plus 90/120/144Hz high refresh rate lock for silky scrolling. |
| **On-Device Image OCR, QR Scanner &amp; Media Inspector** | Extracts Vietnamese/English text and scans QR/VietQR codes offline from chat images, and inspects resolution, file size, EXIF camera metadata, and GPS risk live on photos &amp; videos. |
| **Per-Contact Call Auto-Record &amp; Auto-Mute** | Adds per-contact UID whitelist rules for automatic call recording and opt-in auto-mute microphone on call join. |
| **Protected Chat Screenshot &amp; Copy Freedom** | Adds opt-in screenshot, screen recording, forwarding, and copy freedom in protected conversations. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Scheduled Message Queue &amp; Birthday Auto-Sender** | Adds a local scheduled message queue with once/daily/yearly repeat scheduling inside Aurora Studios. |
| **Smart Media &amp; Cache Auto-Purge** | Reclaims stale Zalo cache &amp; media files older than 7-90 days while strictly protecting .kxv encrypted vaults and databases. |
| **Stealth Hidden Chat Search &amp; Biometric Shield** | Hides protected conversation UIDs from local search suggestions and requires biometric unlock before revealing stealth threads. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline, Stories, zCloud &amp; UI Clutter Blocker** | Hides Stories bar, Feed Video &amp; ZVideo tab, disables video autoplay &amp; precache reload, holds stories at end, stops auto-sharing profile updates, and strips friend cards, tooltips, zCloud prompts, Birthday Hub &amp; Discovery dots. |
| **Unfriend &amp; Group Leave Protection** | Adds two-tap confirmation protection before unfriending a contact or leaving a group. |
| **Voice Note Mic Gain &amp; Noise Gate DSP** | Adds pure-Java 16-bit PCM mic gain boost (1.0x-3.0x) with soft-knee limiter and configurable noise-gate threshold. |
| **Zalo Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |

---
