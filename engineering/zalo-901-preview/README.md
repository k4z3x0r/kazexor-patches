# Zalo 26.12.01 Morphe research build

A dev push marked `[zalo-901-preview]` builds a separate seven-day CI artifact after the normal checks. This build targets `com.zing.zalo` 26.12.01 on API 32 or newer. It contains the 65 standard selections plus 14 research selections. Recommended selects 72 of 79. App switches start off. The release signing key is unavailable to this job.

Import only the research MPP in Morphe and select a clean 26.12.01 input. Keep the clone option off for the primary package. Check the in-app Lab after patching. The research entries reuse existing modules, so the number of Morphe entries does not count unique runtime switches.

| Research entry | Default |
| --- | --- |
| Confirm Calls in Floating Chats | Recommended |
| Sculpted Glass Chat Controls | Recommended |
| Conversation Notification Groups and Quiet Hours | Recommended |
| Highlighted Chat Filter | Recommended |
| Draft Countdown and Text Attachments | Recommended |
| Chat Attachment Audit and PDF Export | Recommended |
| Local OA List and Timed Chat Mute | Recommended |
| Metered Network Photo Rules | Recommended |
| Composer Translation and Checked Copy | Recommended |
| Conversation Tints and Bubble Contrast | Recommended |
| Wristwatch Video Speaker Routing | Opt in |
| Visible Profile Image Export | Recommended |
| Offline Chat Image Text Search | Recommended |
| Personal Maps SDK Credential | Opt in |

Use only one Maps credential option. The personal key is embedded in the output APK and must be restricted to its Android package and certificate. Do not share the key or the resulting APK. The watch route requires a recognized watch and Bluetooth permission. No server-side OA subscription changes or Zen backup import are included.

## Historical floating chat preview

Select **Confirm Calls in Floating Chats** and **Sculpted Glass Chat Controls**. The existing **Per-Contact Call Auto-Record & Auto-Mute** entry supplies the call shield. Leave recording off. In the shield, choose **Blocklist only** and prefer numeric user IDs to avoid matching people with the same name. VIPs are exempt. This mode ignores quiet hours. Silencing temporarily affects the device ringer. It does not control what the caller sees.

Use a clean 26.12.01 input. Do not layer the preview over a previously patched APK. Retain the previous build and a backup. No APK, messages or credentials belong in this job. Remove the preview source from Morphe to return to the standard catalog.

The floating chat prompt reuses the originating window token, cancels on detach and checks the title again before dispatch. The optical overlay is drawn below the controls. The two declarations use the existing attributed confirmation and glass implementations, including the retained Nezumi and Liquid Glass notices. The historical catalog review predates the 65-entry restoration.

Local checkpoint on 2026-12-23 against cf2fe285. Focused Java and Robolectric tests passed 23/23, including an unlisted caller regression, duplicate taps, detach and native canvas rendering. The preview Kotlin declarations and confirmation hook compiled against the cached project classpath. Portfolio, bytecode, provenance, localization, catalog and workflow security checks passed. Full Gradle checks await CI. Stock APK validation and physical testing of this preview remain outstanding. Prior launch evidence only covered the previously installed build.
