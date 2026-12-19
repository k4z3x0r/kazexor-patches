package io.kazexor

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceIds
import app.morphe.patcher.resource.ResourceType
import org.w3c.dom.Element

val conversationSuggestions = patch(
    name = "Hide conversation shortcuts in Android sharing",
    description = "Remove Zalo's sharing shortcut declaration while keeping the normal share action. Older chooser services and cached suggestions may remain.",
    default = false
) {
    compatibleWith(Compatibility(
        packageName = "com.zing.zalo",
        name = "Zalo",
        description = "Messaging and calling",
        signatures = setOf("d86efe151e09bf4ca8440cb3bfa0a81be2544f70c78587daf0266dfca2fa25df"),
        targets = listOf(AppTarget("26.12.02", mapOf(SupportedAbi.ARM64_V8A to 261202901), isExperimental = true, minSdk = 32))
    ))
    execute {
        document("res/xml/sharing_shortcut.xml").use {
            requireDistinctIds(resourceIds.getOrNull(ResourceType.ID, "ADD"), resourceIds.getOrNull(ResourceType.ID, "add"))
            removeConversationTarget(it.documentElement)
        }
    }
}

internal fun requireDistinctIds(upper: Long?, lower: Long?) {
    require(upper != null && lower != null && upper != lower) {
        "Zalo resource names changed. Use case-sensitive storage for the patcher and Java temporary files."
    }
}

internal fun removeConversationTarget(root: Element) {
    require(root.tagName == "shortcuts") { "Unexpected Zalo shortcut document" }
    val targets = root.getElementsByTagName("share-target")
    require(targets.length == 1) { "Expected one Zalo share target" }
    val target = targets.item(0) as Element
    require(target.parentNode == root &&
        target.getAttribute("android:targetClass") == "com.zing.zalo.ui.TempShareViaActivity") {
        "Unknown Zalo share activity"
    }
    val categories = target.getElementsByTagName("category")
    require(categories.length == 1 && (categories.item(0) as Element).getAttribute("android:name") ==
        "com.zing.zalo.sharingShortcuts.category.SHARE_TARGET") { "Unknown Zalo sharing category" }
    val data = target.getElementsByTagName("data")
    val types = (0 until data.length).map { (data.item(it) as Element).getAttribute("android:mimeType") }
    require(types.size == 4 && types.toSet() == setOf("text/*", "image/*", "video/*", "*/*") &&
        target.getElementsByTagName("*").length == 5) { "Unexpected Zalo share data" }
    root.removeChild(target)
}
