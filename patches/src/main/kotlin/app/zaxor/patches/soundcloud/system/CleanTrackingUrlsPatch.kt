// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/CleanTrackingUrlsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Strip tracking query params from copied & shared SoundCloud links

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.applySoundCloudDefault
import app.zaxor.patches.soundcloud.shared.ensureClipboardAndShareHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

private val copiedLinkFormatOption = stringOption(
    key = "copiedLinkFormat",
    default = "share_text",
    values = mapOf(
        "Keep SoundCloud share text" to "share_text",
        "Copy URL only (keep SoundCloud short link)" to "url_only",
    ),
    title = "Copied link format",
    description = "Choose whether Copy Link keeps SoundCloud's message or copies only its supplied link. Short links are not resolved.",
    required = true,
) { it in setOf("share_text", "url_only") }

@Suppress("unused")
val cleanTrackingUrlsPatch = patch(
    name = "Clean shared tracking URLs",
    description = "Strips tracking parameters from SoundCloud links and optionally copies only the supplied URL. SoundCloud short links are kept as provided.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)
    copiedLinkFormatOption()

    execute {
        applySoundCloudDefault("sc_copy_link_format", copiedLinkFormatOption.value ?: "share_text")
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CLEAN_TRACKING_URLS)
        ensureClipboardAndShareHooked()
    }
}
