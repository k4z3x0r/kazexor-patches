# Patches

> Generated from `patches-list.json` — **v1.108.0** (`main`) · **225 patches** across **5 apps** · back to [README](README.md)

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.49.00.1032234246`

| Patch | Details |
|---|---|
| **1-Tap Emergency SOS GPS Location Card** | Displays an instant shareable Emergency SOS card with live GPS coordinates, accuracy, and 1-tap emergency message export. |
| **120Hz Refresh Rate Lock &amp; Keep Screen Awake** | Unlocks maximum 120Hz/144Hz map panning smoothness and keeps the display awake while mounted on bikes or car dashboards. |
| **Battery Thermal Shield, Nav Governor &amp; GPS Saver Pill** | Monitors battery temperature during navigation, warns and gently dims above threshold, paces thermal frames, and notifies on Battery-Saver GPS throttling. |
| **Biometric App Lock &amp; Recents Privacy Shield** | Protects Google Maps with fail-closed Biometric/PIN lock (AuroraBackGuard API 33–38) and blanks previews in Android Recents. |
| **Cockpit Night-Vision, Auto Dimmer &amp; OLED Comfort Veil** | Adds scheduled auto night dimming, cockpit night-vision red/amber tint, tunnel auto-dimmer, brightness boost, and a touch-passthrough OLED glare veil. |
| **Custom Map UI Font Scale &amp; DPI Density Tuner** | Fine-tunes Google Maps typography scaling and display DPI density independently of system settings for larger dashboard readability. |
| **Double-Back to Exit Navigation Guard** | Requires pressing Back twice on MapsActivity so accidental back gestures never abort active navigation. |
| **Fuel/EV Range Guardian, Trip Computer &amp; Split-Fare Studio** | 100% offline Haversine Trip Computer (VND/USD/EUR fuel &amp; EV costs), Fuel/EV Range Reserve Guardian (-15% buffer), Toll &amp; Split-Fare Receipt Calculator (1–20 riders), and 6-item pre-drive checklist. |
| **G-Force Friction Circle, Lean-Angle, Sprint &amp; Impact Guard** | Live accelerometer G-Force Friction Circle, motorbike/car lean-angle meter with mount calibration, Eco smoothness score, 0–60/0–100 km/h sprint stopwatch, and &gt;= 2.8g impact auto-SOS countdown. |
| **GNSS Satellite Skyplot Radar, Anti-Spoof &amp; Tunnel Dead-Reckoning** | Multi-constellation GNSS polar skyplot radar (GPS/GLONASS/Galileo/BeiDou + Dual-Freq L5), anti-spoofing/jamming detector, and tunnel dead-reckoning distance estimator. |
| **High-Contrast Turn Cards &amp; Orientation/Immersive Lock** | Boosts turn-by-turn navigation card contrast to WCAG AAA under direct sunlight and adds screen orientation lock &amp; fullscreen immersive mode. |
| **Live Digital Compass &amp; Parked-Car Radar** | Sensor-driven digital magnetic compass and straight-line distance/bearing radar pointing directly back to your saved parking spot. |
| **Live GPS Cockpit HUD &amp; Altitude/Slope Meter** | Floating real-time GPS speedometer &amp; heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, and steep mountain pass warnings (&gt;= 8%). |
| **Local Saved Places Vault, Home/Work &amp; Diacritic Search** | 100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic-insensitive instant search, KML/GPX/GeoJSON/Takeout importer, and opt-in local visit timeline. |
| **Map Region Override &amp; Per-App HTTP/SOCKS5 Proxy Router** | Overrides ISO-2 map region/locale live and routes Maps network connections through a per-app Java HTTP/SOCKS5 proxy with automatic loopback bypass. |
| **Maps X0R Aurora v5.1 Hub &amp; Android 18 Guard** | [9 Features] • 100% Clean-Room Application Lifecycle Bootstrap (Zero Obfuscated Anchors) • Clean-Room Maps API Identity Bridge (X-Android-Package/X-Android-Cert &amp; Self-Cert Digest) &amp; Play Services Check Guard • Android 15–18 Beta Edge-to-Edge, PendingIntent &amp; Receiver Guard • Aurora X0R v5.1 Spatial Glass Hub (248 Locales / 17 RTL) • Draggable Floating X0R Hub Pill &amp; zaxor-maps://settings Deep Link • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode &amp; Crash Flight Recorder • Portable .kxprof &amp; SAF JSON Backup • Opt-In X0R Update Radar &amp; PII-Redacted Diagnostics<br><sub>Options: Default Hub language</sub> |
| **Maps X0R Custom App Name &amp; Vector Adaptive Icon Studio** | [2 Features] • Split-Safe Custom Launcher Name (Default: Maps X0R) • 6 Original KazeXor Geometric VectorDrawable Adaptive Icons (Obsidian Compass, Emerald Route, Neon Pin, Cyber Radar, Midnight OLED, Classic Light — Opt-in)<br><sub>Options: Custom launcher name, Original KazeXor vector launcher icon</sub> |
| **Maps X0R GmsCore / MicroG-RE Compatibility Bridge** | [6 Features] • Complete Clean-Room MicroG-RE / Morphe GmsCore Router (Account Type com.google, 60+ Verified Auth/Location/Places/Phenotype/Clearcut Services &amp; Content URIs) • Injects SPOOFED_PACKAGE_NAME, Official Maps SHA-1 SPOOFED_PACKAGE_SIGNATURE &amp; Scoped &lt;queries&gt; • Relaxes GoogleSignatureVerifier, GooglePlayServicesUtilLight &amp; Phenotype FLAG_SYSTEM for Non-Root Sign-In • Supports Original MicroG Signature-Spoofing ROMs (Opt-in)<br><sub>Options: MicroG runtime variant</sub> |
| **Maps X0R HTTPS Proxy &amp; User CA Certificate Trust** | [1 Feature] • Configures Android network_security_config to Trust User-Installed CA Certificates (overridePins=true) for AdGuard HTTPS Filtering or Local Proxies Without Root (Opt-in) |
| **Maps X0R Play Store Auto-Update Version Lock** | [1 Feature] • Sets Manifest android:versionCode to Max Int (or Custom) to Block Unwanted Play Store / Aurora Store Overwrites (Opt-in)<br><sub>Options: Manifest versionCode</sub> |
| **Maps X0R Side-by-Side Clone Package** | [3 Features] • 100% Clean-Room Coexistence Alongside Preinstalled System Google Maps (Essential on Pixel / Android 15–18) • Relocates Package, Authorities, Custom Permissions, Process Names, Activity-Aliases &amp; Android 13–18 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION • Rewrites Matching Authority String Literals in DEX<br><sub>Options: Clone package name</sub> |
| **Mute Map Touch &amp; Navigation UI Haptics** | Optionally mutes map pinch, pin-drop, and navigation touch haptic feedback vibrations across Google Maps. |
| **Navigation Audio Channel Router &amp; System TTS Pro** | Routes turn-by-turn guidance audio cleanly to car head-units (including BYD/Bluetooth HFP), warms up TTS, and supports System TTS engines (Sherpa-ONNX / Samsung). |
| **Offline GPX Trip Recorder &amp; Waypoint Importer** | Records GPS tracks to standard GPX 1.1 files offline with a coordinate converter toolkit and imports external GPX waypoints for direct route launch. |
| **Offline Multi-Stop Route Optimizer (TSP 2-Opt) &amp; Arrival Alarm** | Offline TSP 2-Opt route optimizer (up to 25 stops in &lt; 2ms, open/loop, GPX 1.1 export) plus offline proximity geo-fence commuter arrival wake alarm (PCM siren + vibration + TTS). |
| **Offline Parked-Car Saver &amp; Meter Countdown** | Saves your exact parked vehicle GPS pin 100% offline with optional parking-meter expiration countdown alerts. |
| **Offline Speed Camera Radar, ALPR &amp; Multi-Alert Chime** | Offline OSM Speed Camera &amp; ALPR radar (JSON/CSV/GPX up to 10,000 nodes), spherical ±45° heading-cone filter, Waze-style approach chimes, and external road-alert bridge. |
| **On-Device Waypoint Notes &amp; Offline Trip Notes Vault** | Stores private categorized waypoint notes (Pin/Fuel/Parking/Hazard/Favorite) and route stop checklists completely offline. |
| **Personal Speed Limit Alert &amp; Driving Fatigue Guard** | Adds configurable personal speed-limit visual/audio warnings and long-drive fatigue break reminder prompts. |
| **Picture-in-Picture (PiP) Guard &amp; Live-Update Suppressor** | Lets you toggle automatic Picture-in-Picture window entry live and optionally suppresses persistent Live Update navigation notifications. |
| **Tracking-Free Clean Share, Link Expander &amp; External Maps** | Strips g_st, g_ep, utm_*, and fbclid tracking tags from shared Maps links, expands short maps.app.goo.gl URLs, and adds an external map link toolkit. |
| **True-Black OLED Driving Power-Saver Cockpit** | Adds a 1-tap minimal true-black #000000 OLED driving cockpit screen to slash display battery drain plus optional Android Auto template-only head-unit mode.<br><sub>Options: Android Auto template-only head-unit mode</sub> |
| **Update Prompt Guard, Play Installer Spoof &amp; Telemetry Hygiene** | Spoofs Play Store installer source (API 29–38), suppresses forced update &amp; survey nags, and strips AD_ID &amp; advertising telemetry permissions (with optional strict offline profile).<br><sub>Options: Manifest permission hygiene profile</sub> |
| **VietMap Live &amp; WYN Non-Root Alert Widget Companion** | 100% non-root AppWidgetHost companion bridge reading VIETMAP LIVE / WYN speed-camera &amp; speed-limit alerts onto the Live GPS HUD with scoped &lt;queries&gt; visibility. |
| **Virtual GPS Mask &amp; Location Privacy Jitter Shield** | Live configurable virtual GPS coordinates and privacy jitter radius (50m–5km) via clean-room LocationManager.getLastKnownLocation bridge. |
| **Windshield HUD Mirror Projection &amp; Quick Cockpit Sheet** | Pure-#000000 OLED horizontally mirrored windshield HUD (EMA speed, speed-limit color shift, compass, road grade %, 4 night palettes) + long-press X0R Quick Cockpit Sheet. |
| **Zero-Permission Now-Playing Floating Media Strip** | Shows a compact touch-friendly now-playing music strip inside Maps for Spotify, YT Music, Poweramp, Zing MP3, and TIDAL with zero extra permissions. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.3.0.1035852144`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **4K video upload cap &amp; smart backup filter** | Live Smart Video Backup Cap (Unlimited, &lt;50 MB, &lt;200 MB, &lt;500 MB, or Photos-Only) scoped strictly to backup upload queues.<br><sub>Options: Default video backup size cap</sub> |
| **AMOLED pure black dark theme** | Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched. |
| **Anti-glare Ultra HDR SDR viewer lock** | Locks viewer windows to SDR (COLOR_MODE_DEFAULT + 1.0x HDR headroom on Android 14+) to stop blinding Ultra HDR flashes at night. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Charging-only, battery &amp; anti-roaming backup guard** | Defers heavy cloud backup uploads unless charging (or above chosen battery %) and blocks metered/roaming cellular backups. |
| **Clean share &amp; EXIF privacy guard** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share (via owned PhotosCleanShareProvider), enables manual SAF EXIF Lab, and bridges real-time Auto-Geo upload stamping. |
| **Custom app name &amp; launcher icons** | [Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos X0R) • 6 Clean-Room Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome &amp; live switching<br><sub>Options: Custom application label, Initial launcher icon preset</sub> |
| **Customize bottom navigation tabs** | [5 Tabs] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs on HomeActivity with live toggling while keeping primary Photos tab intact<br><sub>Options: Hide 'Ask' (AI) tab, Hide 'Create' tab, Hide 'Updates / Sharing' tab</sub> |
| **Disable Play Store auto-updates** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos X0R builds |
| **Disable grid video autoplay previews** | Stops muted video previews from auto-playing while scrolling the main Photos grid to save battery and protect privacy in public. |
| **Double-back exit viewer guard** | Requires pressing Back twice within 2 seconds on Home and full-screen viewer so accidental swipe gestures never close Photos. |
| **GmsCore / MicroG-RE support** | [Opt-In] • Routes Google Play Services bindings, permissions, push actions &amp; signature checks through MicroG-RE for non-root installs and preserves active MicroG account across cold restarts |
| **Hide AI &amp; Gemini tools** | [6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix &amp; Photo-to-Video • Generative Create Tools |
| **Hide Google One &amp; storage upsell banners** | Hides Google One upgrade banners, backup nags, winback offers, and the account storage upsell card while preserving real storage-full and legal notices. |
| **Hide Memories nags &amp; top stories carousel** | Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid. |
| **Hide or 2-tap confirm TV Cast button** | Hides the Chromecast/TV Cast icon in the viewer or requires a 2-tap confirmation to prevent accidental living-room casting. |
| **Hide print &amp; photo-book store offers** | Blocks photo book, canvas print, mug, and retail print store promotional cards across Google Photos. |
| **Independent local media scanner** | [1 Feature] • Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably indexes local folders without root (live toggleable) |
| **Install beside stock Photos (Clone)** | [Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities &amp; DEX literals for side-by-side install<br><sub>Options: Clone package name</sub> |
| **Lift 200 MiB media cap to 10 GiB (4K)** | Raises legacy 200 MiB client-side media size thresholds to 10 GiB so large 4K/60fps local videos back up smoothly. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Only DCIM/Camera counts as Camera roll** | Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup so you choose which folders upload. |
| **Per-folder DCIM backup switches &amp; classification** | Unlocks individual cloud backup toggles for every subfolder inside DCIM and fixes LocalMedia inCameraFolder classification. |
| **Photos X0R settings hub** | [28 Quick Studios] • Aurora X0R v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Remove telemetry &amp; analytics** | [5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet &amp; Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Sanitize tracking params from shared links** | Automatically strips utm_*, fbclid, gclid, si, and igsh tracking parameters from outgoing Google Photos share URLs. |
| **Spoof Pixel device profile** | [3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build &amp; all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed<br><sub>Options: Initial Pixel device profile</sub> |
| **Storage cache cleaner &amp; .nomedia shield** | Inspects and safely clears temporary Photos caches with automatic external .nomedia protection and low-RAM thumbnail trim without touching local photos. |
| **Storage hygiene, duplicate &amp; heavy-video cleaner** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), aging screenshot auto-expire, swipe cleaner, and Android 11+ reversible System Trash. |
| **Timeline folder filter** | [3 Features] • Live Device MediaStore Folder Auto-Discovery • Both Blocklist (NOT IN) &amp; Allowlist (IN) Timeline Modes • Clean-Room Finite-State SQLite Lexical Tokenizer Rewriter |
| **Video playback speed, loop &amp; autoplay guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, and session video loudness normalizer.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness boost &amp; OLED night dimmer** | Auto-boosts brightness in full-screen viewer, applies an adjustable 0–65% warm amber OLED night dimmer, plus orientation lock &amp; monochrome viewing. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.2.3`

| Patch | Details |
|---|---|
| **120Hz Refresh Lock, Start Tab &amp; Mute Haptics** | Locks smooth 120Hz display refresh rate, sets your preferred initial startup tab, and optionally silences haptic vibrations. |
| **24/7 Camera Overlays &amp; Unlimited Captions** | Unlocks all camera overlays 24/7 with granular category filters, unlimited multi-line caption lengths, and quick caption templates. |
| **35mm Half-Frame Diptych &amp; 4-Shot Photobooth** | Composes Olympus Pen F 35mm half-frame side-by-side diptychs and live 4-shot burst photobooth film strips. |
| **3D QR Friend Code, Groups Chat &amp; @Handles** | Unlocks 3D QR friend scanner, Groups chat &amp; Rollcall, displays @handles in friend lists, and adds cached @username lookup fallback. |
| **9:16 Story Card &amp; Aesthetic Text Status Studio** | Generates share-ready 9:16 Instagram/TikTok Story Cards and minimalist gradient/clock Text-Only status moments. |
| **Ad-Free History &amp; Zero-Telemetry Blocker** | Removes Nimbus history/feed ads and blocks AppsFlyer, Amplitude, Sentry, and Firebase analytics telemetry. |
| **Adaptive Wi-Fi Video Autoplay Control** | Configures Wi-Fi-only or tap-to-play video autoplay and start-muted playback to save mobile data and battery. |
| **App icon studio (35 icons)** | [35 Icons] • Visual 35-Icon Launcher Picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems &amp; Year of the Horse) live inside Settings + prevents auto icon reset |
| **Auto-Save Sent, VIP Friends &amp; Batch Exporter** | Auto-saves your sent moments and incoming VIP friends' moments, plus batch gallery exporter, HD avatar viewer/saver, offline chat transcripts, and account link export. |
| **BeReal-Style Dual-Camera PiP Studio** | Captures simultaneous front-and-rear picture-in-picture moments with customizable corner placement, border style, scale, and lens swap. |
| **Biometric App Lock &amp; Panic Privacy Blur** | Protects Locket &amp; chats with fail-closed biometric/PIN lock plus instant shake-to-lock panic screen blur. |
| **Catch Up Recap Deck &amp; 24/7 Monthly Rewind** | Unlocks the Catch Up friend recap deck and keeps Monthly Rewind accessible 24/7 all month long. |
| **CineStill 800T Halation &amp; Light Leak FX** | Applies analog CineStill 800T red halation bloom, vintage light leaks, grain, and chromatic RGB film effects. |
| **Composition Grid, Horizon &amp; Outdoor HUD** | Overlays Rule-of-Thirds / Golden Ratio grids, haptic virtual horizon level, sensor telemetry, and high-contrast outdoor HUD. |
| **Custom .cube 3D LUT Cinema Grading** | Imports and renders standard .cube 3D LUT cinema color grading files with adjustable intensity in real time. |
| **Custom app name** | [Opt-In] • Changes Locket's home-screen launcher label (e.g. Locket X0R / Locket Gold) without changing package ID<br><sub>Options: Launcher app name</sub> |
| **Disable Play Store auto-updates** | [Opt-In] • Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket while returning real versionCode in-app |
| **EXIF &amp; GPS Photo Privacy Scrubber** | Automatically strips GPS coordinates and camera model EXIF metadata from outgoing moments before upload. |
| **Exact Timestamps, Caption Copy &amp; Keep Awake** | Replaces vague relative times with exact clock/date timestamps, enables long-press caption copy, and keeps the screen awake while browsing. |
| **Forced-Update Skip &amp; Email Sign-In** | Skips forced version-wall prompts on patched builds and always shows the direct Email sign-in button on login. |
| **Freehand Doodle &amp; Privacy Mosaic Editor** | Draws freehand ink annotations and pixelates sensitive faces, plates, or text with adjustable privacy mosaic blocks before sending. |
| **Friend Mute, Retract Sent &amp; Secret Moment Vault** | Locally hides selected friends from feed, mutes per-friend alerts, unlocks retract/unsend on sent items, and adds offline moment search &amp; biometric vault. |
| **GPU Video Filters &amp; Retro Stamp Sync** | Syncs your active GPU film filter, retro quartz date stamp, and no-crop aspect fit seamlessly onto recorded videos. |
| **Gallery Still-Photo Upload &amp; Flash Swap** | Uploads existing still photos straight from your gallery with optional Flash-to-Gallery button swap and auto-shutter handoff. |
| **Ghost Friends Radar &amp; Locket Wrapped Studio** | Tracks inactive friend activity offline, builds Locket Wrapped stats &amp; charts, and exports Polaroid 3x3 / 9:16 / 35mm Bestie Collage posters. |
| **Global Custom .ttf/.otf Font Studio** | Applies custom .ttf/.otf fonts and adjustable bold weight cleanly across Locket UI and captions. |
| **Gold Accent Palette, AMOLED &amp; Backdrop Blur** | Customizes Locket Gold 8-color WCAG accents, true-black AMOLED &amp; curated backdrops, frosted backdrop blur, and local self star badge. |
| **Hardware H.264 Boomerang &amp; Photo Reels** | Encodes smooth hardware H.264 boomerang loops and multi-photo kinetic slideshow reels ready to send directly to Locket. |
| **Hide Upsells, Rollcall &amp; Streak Nudge Banners** | Declutters your feed by hiding Gold referral banners, Rollcall prompts, friend recommendation cards, and daily streak nudges. |
| **High-Clarity Media &amp; 92% JPEG Upload** | Upgrades photo resolution, 92% JPEG clarity, 1080p video capture bitrate/duration, and forces clean JPEG encoding. |
| **History Emoji Reactions &amp; Custom Quick-React** | Restores history emoji reactions, preserves smooth reaction particle animations, and lets you customize your pinned quick-react emoji bar. |
| **Hold-to-Torch LED &amp; Viewfinder Mic Mute** | Enables continuous hold-to-torch LED lighting on the camera icon plus a 1-tap microphone mute toggle during video capture. |
| **Home Widget Scheduler, Minimal &amp; VIP Slideshow** | Configures 1–720m widget sync interval with battery throttle, clean frameless minimal widget mode, and VIP home slideshow frames. |
| **Instant Shutter &amp; Snapshot Fallback** | Cuts camera shutter latency, adds fast preview snapshot fallback on slow HAL devices, and prevents accidental double-shutter captures. |
| **Interactive 0.5x–5x Zoom Bar &amp; Tap Stops** | Keeps the optical zoom pill always visible with hardware-clamped 0.5x–5x tap stops and a smooth interactive zoom picker. |
| **Interactive Sticker &amp; PNG Cutout Editor** | Places, drags, pinches, and rotates custom stickers and transparent PNG cutouts right on top of your Locket canvas. |
| **Landscape Viewfinder &amp; Home Gallery Preview** | Unlocks smooth landscape camera orientation rotation and shows your latest camera-roll thumbnail directly on the home viewfinder. |
| **Live Remote Config Flag Explorer** | Inspects and experiments with live Firebase Remote Config feature flags directly inside Locket X0R Settings. |
| **Live Viewfinder Pro Color Tone Lab** | Adjusts color temperature, contrast, saturation, film fade, and live LUT preview directly on the Locket camera pipeline. |
| **Local Offline Camera Drafts Vault** | Saves unfinished photo/caption drafts locally with optional auto-archiving so you can polish and send them later. |
| **Locket X0R Core &amp; Aurora Hub** | Firebase Release Signature Compatibility + Aurora X0R v5.1 Spatial Glass Hub (222+ languages, Dual When ON/OFF cards, 1-Tap Scenarios &amp; Undo, Safe Mode, Live Hook Health, Crash Flight Recorder &amp; Portable .kxprof Backup). |
| **Memories Calendar, Streak Guard &amp; Send Queue** | Browse saved moments on a visual Memories calendar with favorites, daily streak guard reminders, and a scheduled Locket send queue. |
| **Native UI Polish &amp; Upload Size HUD** | Adds live JPEG/MP4 upload payload size HUD diagnostics and native UX polish toggles (QR tooltips, username suggestions, festive icon). |
| **No-Crop Gallery Blur Fit &amp; Polaroid Frame** | Fits vertical and wide gallery photos cleanly inside square Locket frames with blurred backdrop padding or classic Polaroid borders. |
| **Optical 0.5x Fisheye, Bokeh &amp; Auto-HDR FX** | Simulates 0.5x fisheye wide-angle distortion, creamy optical lens bokeh, and balanced local Auto-HDR tone mapping. |
| **Poll, Streak, Live Badges &amp; Music/Weather Spoofer** | Adds interactive Poll/Streak/Zodiac caption cards, live battery/love-days/music photo badges, custom Now-Playing Music &amp; 12-Zodiac spoofers, reliable Weather/Location spoofing, and offline caption/music history. |
| **Pro Exposure EV, Focus Ring &amp; Night Boost** | Adds live viewfinder EV exposure slider, tap focus ring HUD, low-light night boost, smooth autofocus, and optical distortion correction. |
| **Real-Time GPU Film Filters &amp; Recipe Book** | 15 real-time GPU iOS/film viewfinder filters, Fujifilm-style Film Recipe Book (8 curated looks + .kxfilm share codes), Pro-Mist glow, Leica frames, and Laplacian Best-Shot sharpness ranker. |
| **Rear Camera Default &amp; Unmirrored Selfie** | Optionally launches directly onto the rear lens and unmirrors front-camera selfies so text reads naturally. |
| **Recents Thumbnail &amp; Lockscreen Push Shield** | Blanks Locket previews in Android Recents and redacts sender/caption content on lockscreen push notifications. |
| **Retro Film Date Stamp &amp; EXIF Signature** | Stamps authentic quartz film dates and real EXIF lens/focal-length/ISO camera signatures onto captured moments. |
| **Selfie Screen Flash &amp; Viewfinder Brightness** | Adds a warm/cool soft-box front screen flash for low-light selfies and automatic viewfinder brightness boost. |
| **Silent Shutter &amp; Mechanical Shutter Sounds** | Silences forced OEM shutter sounds or plays crisp mechanical film-camera shutter audio profiles (Leica / Nikon / Polaroid). |
| **Smooth Camera UI &amp; Photo Resolution Cap** | Boosts viewfinder UI frame smoothness and lets you cap high-megapixel camera captures for fast, crisp uploads. |
| **Stealth Moment &amp; Chat Ghost Mode** | Views friends' Locket moments and direct chats discreetly with manual mark-as-seen control. |
| **Video Slow-Mo, 2x Speed, BGM &amp; Voice FX** | Controls video export speed (slow-motion / 2x), mute audio export, fun Voice FX presets, and custom MP3/M4A background music mixing. |
| **Vietnamese Viral &amp; Seasonal Caption Packs** | Adds curated caption presets, keeps holiday/seasonal overlays unlocked year-round, and includes the Vietnamese viral caption pack. |
| **Volume-Key Zoom, Self-Timer &amp; Remote Shutter** | Binds hardware volume buttons to optical zoom or capture, adds a 1–60s self-timer, Bluetooth headset remote shutter, and shake gestures. |
| **Watermark-Free Moment &amp; Clean Share Downloads** | Downloads any photo or MP4 video moment directly in full quality without Locket share watermarks. |
| **Widget Privacy Blur, Quick Tiles &amp; .zaxor Backup** | Adds tap-to-shuffle &amp; privacy blur on home widgets, Quick Settings tiles, launcher shortcuts, and encrypted .zaxor backup. |
| **Zero-Recrop Square Video Passthrough** | Preserves crisp square video quality without destructive double-recropping or aggressive re-compression. |
| **Bypass Play Integrity &amp; SSL Pinning** | Provides App Check placeholder fallback on modified builds and optional OkHttp CertificatePinner bypass. |
| **Keep Deleted Lockets, Unsent Chat &amp; Screenshot** | Preserves cached deleted Moments and unsent chat messages locally, and clears FLAG_SECURE for screenshots. |
| **Unlock Locket Gold &amp; Anytime Unsend** | Unlocks Locket Gold entitlement locally and enables Undo Send for chat messages past the 24-hour window. |
| **iOS-Smooth History &amp; 120Hz FlashList Gallery** | Unlocks fluid iOS-style history scrolling, 120Hz FlashList grid rendering, and expanded 60-month history cache &amp; friend limits. |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `9.95.0 build 3 74836`

| Patch | Details |
|---|---|
| **120Hz Refresh Lock, Thermal Governor &amp; Browse Font** | Locks 60/90/120Hz browse smoothness with thermal-aware playback pacing, custom browse font scale, muted haptics, and double-back exit. |
| **263 Hidden Genre Codes Browser &amp; Surprise Me** | Explores all 382 secret Netflix micro-genre category codes offline with instant deep-link launch, Surprise Me randomizer, and an Auto-Title 1-tap IMDb / TMDB / SubDL Fansub chip on Movie/Series Details. |
| **AV1, HDR10 &amp; Dolby Vision Codec Unlocker** | Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ streaming profiles cleanly, plus 1-tap Force SDR (Disable HDR) for dim displays and a live read-only Cinema Stats HUD. |
| **Ad-Free Video, Pause Ads &amp; UMA Upsell Blocker** | Skips pre/mid/post-roll video ad breaks, hides pause-screen advertisements, and blocks intrusive UMA promo &amp; upsell popups. |
| **Auto-Select Profile &amp; Skip Startup Splash** | Jumps straight into your default Netflix profile on launch and skips the loud startup splash &amp; Tudum animation. |
| **Autoplay, Post-Play Credits &amp; Advisory Guard** | Controls trailer and next-episode autoplay, stops end-credits from shrinking into tiny post-play boxes, and hides content advisory overlays. |
| **Background Playback, Always-PiP &amp; Split-Screen** | Enables background audio playback, optional Auto-Pause on Screen Off, always-available Picture-in-Picture (PiP), and Android split-screen multi-window support. |
| **Child Touch Lock, Fill-Screen Zoom &amp; Rotation Lock** | 1-tap player touch lock, granular video zoom (100%–135% + Fill), custom orientation lock, system rotation enforcement, and preserved system brightness. |
| **Cinema Audio Boost, Stereo Balance &amp; Ear Guard** | Hardware LoudnessEnhancer dialogue boost, 5-Band Hardware Cinema EQ Studio (DynamicsProcessing API 28+) &amp; Night DRC, left/right stereo channel balance (-100% to +100%), and safe-listening ear health volume guard. |
| **Clean Home Feed, Hide Games &amp; Mute Trailers** | Declutters noisy Home feed rows (2026 Podcasts, Vertical Clips, cross-row Home Deduplicator &amp; local Keyword Blacklist), adds Anti-Spoiler Episode Blur &amp; Synopsis Guard with 1-tap reveal, hides Netflix Games rows, mutes browse trailers, and suppresses Play Store rating prompts. |
| **Custom Subtitle Styling &amp; WCAG AA Backdrop Box** | External .srt/.vtt &amp; Dual Subtitles studio, native [CC/SDH] noise cleaner, Xiaomi HyperOS anti-dim guard, OLED HDR Soft Gray / Warm Cream colors, 75% semi-transparent opacity, custom font/size/padding, and a high-contrast WCAG AA backdrop box. |
| **Custom app name** | [Opt-In] • Changes Netflix's launcher display label (default: Netflix X0R) at patch time<br><sub>Options: App name</sub> |
| **Default Audio/Sub Language &amp; Unlock Catalog Regions** | Persists your preferred audio &amp; subtitle languages with automatic Clean Non-SDH track preference, and unlocks hidden catalog audio/subtitle tracks across regions without a VPN. |
| **Disable Play Store auto-updates** | [Opt-In] • Bumps AndroidManifest versionCode by +10,000,000 so Google Play never silently overwrites your patched Netflix APK<br><sub>Options: versionCode offset</sub> |
| **Fail-Closed Biometric &amp; PIN App Lock** | Secures Netflix profiles and watch history behind fail-closed Android BiometricPrompt and PIN authentication. |
| **Forced-Update Bypass &amp; Artwork Cache Cleaner** | Bypasses forced version-upgrade walls on patched builds, adds a symlink-safe storage &amp; artwork cache cleaner, and provides 1-Tap Fix Stuck-Load &amp; Soft Reload Netflix (Error 12001). |
| **MX Swipe Gestures, Horizontal &amp; Volume-Key Seek** | Adds MX-style vertical brightness &amp; volume edge swipes with tunable sensitivity (50–180%), Accidental Tap-to-Seek Guard for Compose seekbars, horizontal swipe-to-seek scrubbing, and volume-key long-press seeking (even under Touch Lock). |
| **Netflix X0R Core &amp; libkxguard.so Native Guard** | Widevine-L1 safe clean-room native launch guard (libkxguard.so 16 KB BTI/PAC) + Aurora X0R v5.1 Spatial Glass Hub (222+ langs, 1-Tap Scenarios, Safe Mode, Hook Health &amp; .kxprof Backup). |
| **Offline Watchlist &amp; Episode Notes Vault** | Saves personal watchlists, ratings, and episode notes completely offline with clean TXT/JSON export. |
| **Per-Device Audio Profiles &amp; Headphone Auto-Pause** | Remembers separate audio DSP profiles for Headphones, Speaker, and Bluetooth, and auto-pauses cleanly on headphone disconnect. |
| **Per-app SOCKS5 / HTTP proxy** | [1 Feature] • Routes Netflix OkHttp &amp; HttpURLConnection traffic through a live-configurable SOCKS5 or HTTP proxy (with optional auth) without system-wide VPN<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Persistent Playback Speed, Hold-Rate &amp; Seek Steps** | Expands and remembers playback speed across episodes, customizes press-and-hold speedup rate, and sets exact double-tap seek intervals. |
| **Player Controls Timeout, Keep Awake &amp; Hide Buttons** | Customizes player HUD auto-hide delay, keeps screen awake with end-of-episode sleep timer, and hides cluttered player overlay buttons. |
| **Player X0R Toolbox, A-B Dialogue &amp; Anki Quote Lab** | Draggable Spatial Glass in-player toolbox with precision A-B dialogue looping, 1-tap -3s @ 0.75x Language Quote Study Lab + Anki .csv export, per-title profile memory, Watch Wrapped report, OLED Cinema Clock, Bluetooth/Gamepad key mapper, 1-tap Force SDR &amp; [CC/SDH] strip, and 32 scene bookmarks. |
| **Remove Nav Tabs, Smart Downloads &amp; Promo Alerts** | Hides unwanted bottom navigation tabs, stops unrequested Smart Downloads, and blocks promotional push notifications &amp; permission nags. |
| **Smart Auto-Skip Intros, Recaps &amp; Still-Watching** | Automatically skips show intros, recaps, and credits, dismisses 'Are you still watching?' prompts, and disables pause timeout. |
| **True-Black OLED Cinema, Night Filter &amp; Grayscale** | True-black #000000 OLED theme, warm Cinema Night Filter, Dark-Scene Brightness Lift (+15/+30/+45%), extra-dim blackout, plus grayscale late-night browsing mode. |
| **Uncapped Cellular Bitrate &amp; Offline Download Tweaks** | Removes the restrictive 600 kbps cellular bitrate ceiling, adds a voluntary manual bitrate ceiling (0.5–15 Mbps), and unlocks multi-channel surround &amp; offline download improvements. |
| **Watch-Time Binge Guard, Sparkline &amp; Bedtime Pacer** | Tracks local 7-day viewing sparklines and reminds you with gentle binge-session and bedtime pacer alerts (100% on-device). |
| **Zero-Telemetry, Hide Device IDs &amp; Clean Share Links** | Blocks Netflix telemetry beacons, masks device/carrier identifiers, VPN flags &amp; Bluetooth scan results, and strips trkid/shareUuid/vlang trackers from shared links. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Private Presence** | Activates 1-Tap Master Ghost Mode (6 stealth shields), views stories anonymously, and browses contacts' online status privately. |
| **1-Tap Media, Story, ZVideo Saver &amp; Expired Access** | Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps locally cached expired media accessible. |
| **4-Surface Wall &amp; Comment Google Photos Picker** | Enables picking images directly from Google Photos across QuickCommentView, FeedDetailsView, ImageCommentView, and UpdateStatusView. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control and 1-tap .m4a audio export. |
| **5x2 Contacts Grid, Focus Reader &amp; Profile MP3 Music** | Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music. |
| **Ad-Free Inbox, Timeline, Stories &amp; ZVideo Blocker** | Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, and ZVideo feed advertisements. |
| **Adaptive Launcher Icon Studio** | [10 Presets] • 9 Built-In Adaptive Launcher Icons (Original, Nature, Glitch, Pixel, AMOLED Black, Cyberpunk Neon, Gold VIP, Minimal White, Stealth Notes) + Custom User Icon Import • Live switching in Aurora v5.0 Hub with synced splash &amp; notification icons<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +2 more</sub> |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric App Lock &amp; Relock Grace Timer** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication and configurable background relock grace intervals. |
| **Bottom Navigation Customizer &amp; Minimal Top Bar** | Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace. |
| **Chat Ergonomics (Auto-Hide KB, Awake, 200-Select, Pin Jump)** | Auto-hides keyboard on scroll, keeps screen awake in chat, expands multi-select to 200 messages / 100 photos, and adds 1-tap pinned-message jump. |
| **Clean Search, Private DNS &amp; Block Update/Rating Nags** | Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating &amp; update popups. |
| **Configurable Backup Intervals &amp; Unlimited Media Age** | Unlocks 1h/3h/6h/12h native Drive backup intervals and removes cloud media backup age cutoffs. |
| **Confirm Before Call &amp; Hide Chat-List Call Button** | Adds a confirmation prompt before starting voice/video/group calls and hides accidental call-back buttons in the chat list. |
| **Confirm Send, Sticker Send &amp; Unfriend/Leave Guards** | Adds per-chat Confirm Send guard (with 60s grace unlock), double-tap Sticker send protection, and two-tap Unfriend / Leave-Group safety. |
| **Custom &amp; Per-Contact Notification Ringtones** | Sets custom global alert sounds and distinct per-contact notification tones so you recognize VIP messages instantly. |
| **Custom App Name** | [Opt-In] • Customizes Zalo's home-screen launcher display name (e.g. Zalo X0R) without cloning the package<br><sub>Options: Launcher app name</sub> |
| **Custom Chat Wallpaper &amp; High-Contrast Timestamps** | Applies custom per-chat wallpapers with legible WCAG AAA high-contrast message timestamps. |
| **Custom Disappearing Message TTL &amp; E2EE Everywhere** | Unlocks flexible disappearing message timers (10s–7d) and enables End-to-End Encryption controls across supported chats. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Customizes quick chat reaction emojis, adds Thanos snap instant-delete animations, and disables distracting seasonal chat effects. |
| **Custom Typeface &amp; App Font Scale (89%–160%)** | Loads custom .ttf/.otf typefaces across Zalo and fine-tunes global interface typography scaling from 89% to 160%. |
| **Dynamic Accent Colors, Bubble Text &amp; Avatar Comet** | Personalizes header gradients, dynamic accent themes, 5-target chat text &amp; bubble colors, and animated avatar comet rings. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **External Browser Links, Substring Copy &amp; Exact Time** | Opens chat links in your default external browser, unlocks partial substring &amp; zero-width-free text copy, and displays exact HH:mm:ss timestamps. |
| **Floating Mini Chat Heads &amp; Foldable Bounds Guard** | Enables touch-safe floating Mini Chat Heads with smart screen-edge clamping across rotations and foldable screens. |
| **Glass Inbox Filter Chips, Tags &amp; Work Labels** | Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels. |
| **Google Photos Picker Redirect** | [Opt-In] • Redirects Zalo's built-in Google Photos media picker &amp; queries manifest to a patched/cloned Google Photos package<br><sub>Options: Photos package name</sub> |
| **Hide zCloud, Birthday, Friend Cards, Tooltips &amp; Dots** | Strips friend recommendation cards, chat onboarding tooltips, zCloud upsell prompts, Birthday Hub banners, and Discovery red dots. |
| **Inbox Declutter (Hide Media, Business &amp; OA Boxes)** | Adds per-chat inbox privacy declutter and hides Media Box, Business Box, Official Accounts, and zStyle promos from Messages. |
| **Inline 8-Language Chat Translator &amp; Smart Auto-Reply** | Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip). |
| **Live Call Network Quality HUD &amp; Call Volume Boost** | Displays real-time Wi-Fi/4G/5G call signal/latency HUD during calls and boosts voice call earpiece/speaker volume cleanly. |
| **Live Media Info Inspector (EXIF, GPS &amp; HD Verdict)** | Inspects resolution, file size, compression quality, EXIF camera metadata, and GPS risk directly on chat photos and videos. |
| **Local Message Reminders &amp; Auto-Save Chat Drafts** | Schedules per-chat local follow-up reminders with zero cloud sync and automatically preserves unsent composer drafts. |
| **Lossless Full-Res Photos &amp; 1080p/60fps Video Upload** | Sends photos in uncompressed original resolution and forces maximum 1080p/60fps video upload bitrate. |
| **MicroG Dynamite Google Maps Location Bridge** | Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps (with ELF alignment preflight &amp; live X0R Settings toggle). |
| **MicroG-RE Google Drive Backup &amp; OAuth Recovery** | Restores the hidden Google Drive backup UI, bridges Drive tokens &amp; OAuth consent cleanly through MicroG-RE, and bypasses Drive Contacts permission nags. |
| **My Cloud PIN Hide, 10-Chat Pinning &amp; Group Nicknames** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, enables group nicknames, and adds quick chat header rename. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Eliminates delayed Zalo messages on aggressive OEM ROMs with rate-budgeted FCM WakeLock, 15s reconnect cap, and clean Keep-Alive. |
| **Notification Quick Mark-Read, Promo &amp; Stranger Filter** | Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a zero-overlay OLED night comfort &amp; warm amber dimmer plus 90/120/144Hz high refresh rate lock for silky scrolling. |
| **Offline HTML/TXT Chat History Exporter** | Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF. |
| **Offline VietQR Invoice, Bill Splitter &amp; Entity Studio** | Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers). |
| **On-Device Image OCR &amp; Offline QR Scanner** | Extracts Vietnamese/English text and scans QR / VietQR codes directly from chat images with zero cloud upload. |
| **Per-Chat Read-Only Composer Lock** | Locks the message input box on chosen announcement or work chats so you can read safely without accidental replies. |
| **Per-Contact Notes Vault &amp; Message Bookmarks** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, and unlimited local message bookmarks. |
| **PrismGlass AGSL Nav Dock, Chat &amp; Context Menu** | Renders clean-room Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode with live scrolling behind Search, Filter &amp; Dock. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Pure-Java 1:1 &amp; Group Voice/Video Call Recorder** | Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer with zero native JNI hooks. |
| **Recents Shield, Message Blur &amp; Lockscreen Redactor** | Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, and redacts sensitive lockscreen push previews. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Side-by-side app clone** | [Opt-In] • Isolated ARM64 Zalo clone package (com.zing.zalo.clone) with custom label so you can run a second account beside stock Zalo<br><sub>Options: Clone package name, Clone app name</sub> |
| **Stealth Read, Delivery &amp; Typing Receipt Shields** | Suppresses outbound Read Receipts (with on-demand Mark as Read button), Delivery Receipts, Typing indicator, and Voice-Recording status. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline Declutter (Stories, ZVideo, Autoplay &amp; Precache)** | Hides Stories bar, Feed Video section &amp; ZVideo tab, disables video autoplay and background precache reload, holds stories at end, and stops auto-sharing profile updates. |
| **True-Black OLED Static Theme** | [Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen |
| **VN Notification Rules, Quiet Schedule, History &amp; Cooldown** | Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, Group @All mute, 500-entry notification log, and burst cooldown. |
| **Video Call Rotation, Beauty &amp; Hide Ended Toast** | Unlocks smooth landscape video-call rotation, adds a clean-room GPU Bilateral Video Call Beauty Studio (6 presets, 5 live sliders, replaces Zalo's blotchy native blur for preview &amp; outgoing video), and silences intrusive Call-Ended toast banners. |
| **Video Call Speaker Volume Fix** | [Opt-In] • Hardware workaround re-applying speaker audio routing after video call connect for devices with low speaker volume |
| **Zalo X0R Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora X0R v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In X0R Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |
| **Zero-Telemetry, Background Trackers &amp; QoS Blocker** | Strips Advertising ID &amp; Firebase Crashlytics, silences background telemetry beacons, and blocks Zalo QoS tracking endpoints. |

---
