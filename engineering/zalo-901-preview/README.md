# Zalo 26.12.01 Morphe preview

A dev push marked `[zalo-901-preview]` builds a separate seven-day CI artifact after the normal checks. The release catalog stays unchanged. The preview includes the standard bundle plus two experimental declarations for com.zing.zalo 26.12.01, Android 12 or newer. The release signing key is never supplied to this job.

Select **Confirm Calls in Floating Chats** and **Sculpted Glass Chat Controls**. The existing **Per-Contact Call Auto-Record & Auto-Mute** entry supplies the call shield. Leave recording off. In the shield, choose **Blocklist only** and prefer numeric user IDs to avoid matching people with the same name. VIPs are exempt. This mode ignores quiet hours. Silencing temporarily affects the device ringer. It does not control what the caller sees.

Use a clean 26.12.01 input. Do not layer the preview over a previously patched APK. Retain the previous build and a backup. No APK, messages or credentials belong in this job. Remove the preview source from Morphe to return to the standard catalog.

The floating chat prompt reuses the originating window token, cancels on detach and checks the title again before dispatch. The optical overlay is drawn below the controls. The two declarations use the existing attributed confirmation and glass implementations, including the retained Nezumi and Liquid Glass notices. The broader quarantined suites remain excluded.

Local checkpoint on 2026-12-23 against cf2fe285. Focused Java and Robolectric tests passed 23/23, including an unlisted caller regression, duplicate taps, detach and native canvas rendering. The preview Kotlin declarations and confirmation hook compiled against the cached project classpath. Portfolio, bytecode, provenance, localization, catalog and workflow security checks passed. Full Gradle checks await CI. Stock APK validation and physical testing of this preview remain outstanding. Prior launch evidence only covered the previously installed build.
