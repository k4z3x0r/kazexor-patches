/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessengerWavePPatches.kt
// Kotlin / Morphe Patcher 2.7 / Wave P: Full 21-Feature Parity & Pro UX Suite (4 curated suites -> 260 Hub features)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val x0rInboxFoldersTagsSearchPatch = bytecodePatch(
    name = "Chat folders, tags & Search tab studio",
    description = "Adds custom inbox Chat Folders, colored per-thread Chat Tags, and an optional bottom Search tab toggle inside Aurora Hub. [Toggle in Settings: Live/Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHAT_FOLDERS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CHAT_TAGS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_SEARCH_TAB)
    }
}

@Suppress("unused")
val x0rBubbleShapeStatusCursorThemesPatch = bytecodePatch(
    name = "Bubble shape, status bar, cursor & recent themes studio",
    description = "Controls Round/Square chat bubble corners, immersive Status Bar hiding, thicker composer cursor, and Recent-Themes-First ordering. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BUBBLE_CORNER_STYLE)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_STATUS_BAR)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_RECENT_THEMES_FIRST)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_THICKER_CURSOR)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_OLED_BEDTIME_VEIL)
    }
}

@Suppress("unused")
val x0rComposerPowerControlsPatch = bytecodePatch(
    name = "Smart composer: multi-forward, Enter send & effects",
    description = "Enables batch multi-message forwarding, auto-hide keyboard after send, plain-text ASCII emoticons, default send effects, and Enter-to-send. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_FORWARD_SEVERAL)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_KEYBOARD_AFTER_SEND)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_KEEP_EMOTICONS_AS_TEXT)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SEND_WITH_EFFECT)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SEND_WITH_ENTER)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SCROLL_HIDE_KEYBOARD)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CONFIRM_SEND_MEDIA)
    }
}

@Suppress("unused")
val x0rVoiceStoryCallsNotifParityPatch = bytecodePatch(
    name = "Voice autoplay, Story any-emoji & notification parity",
    description = "Unlocks background voice playback, auto-play next voice note, any-emoji Story reactions, hiding Add-People in calls & Get Started tips, quiet Chat Heads notice, message request alerts, Facebook app links, and inbox notification routing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_KEEP_VOICE_PLAYING)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_PLAY_NEXT_VOICE)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_REACT_STORY_ANY_EMOJI)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_ADD_PEOPLE_IN_CALLS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_GET_STARTED_TIP)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_QUIET_CHAT_HEADS_NOTICE)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_NOTIFY_MESSAGE_REQUESTS)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_OPEN_FB_LINKS_IN_FB_APP)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_OPEN_CHAT_LIST_FROM_NOTIF)
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BOOST_CALL_VOLUME)
    }
}

private val META_VERIFIED_HIDDEN_GATES = setOf(
    "com.facebook.messaging.customthreads.plugins.core.CustomthreadsCoreKillSwitch",
    "com.facebook.messaging.customthreads.plugins.threadsettings.CustomthreadsThreadsettingsKillSwitch",
    "com.facebook.messaging.dma.initparams.plugins.implementations.DmaInitparamsImplementationsKillSwitch",
    "com.facebook.messaging.advancedcrypto.plugins.msgrreaction.AdvancedcryptoMsgrreactionKillSwitch",
)

@Suppress("unused")
val x0rMetaVerifiedPremiumUnlockerPatch = bytecodePatch(
    name = "Meta Verified & hidden premium benefits unlocker",
    description = "Unlocks hidden Meta One & Meta Verified gates discovered on Messenger 591 (Custom Threads, DMA Third-Party Chats, E2EE Custom Reactions, and native App Icon launcher). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_META_VERIFIED_PREMIUM_UNLOCK)
        hookPluginGates(MessengerFeatureId.X0R_META_VERIFIED_PREMIUM_UNLOCK, META_VERIFIED_HIDDEN_GATES, required = false)
    }
}
