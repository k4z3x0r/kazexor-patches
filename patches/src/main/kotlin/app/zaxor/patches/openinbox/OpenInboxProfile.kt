// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.openinbox

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Element

internal fun isolateOpenInboxProfile(root: Element) {
    val source = "io.openinbox.mobile"
    val clone = "$source.x0r"
    if (root.getAttribute("package") != source) throw PatchException("OpenInbox: expected stock package")
    val nodes = root.getElementsByTagName("*")
    val elements = (0 until nodes.length).map { nodes.item(it) as Element }
    val permissions = elements.filter { it.tagName == "permission" }
        .map { it.getAttribute("android:name") }
        .filter { it.startsWith("$source.") }
        .toSet()
    val providers = elements.filter { it.tagName == "provider" }
    if (permissions.isEmpty() || providers.isEmpty()) {
        throw PatchException("OpenInbox: unexpected manifest permission or provider layout")
    }
    fun rename(value: String): String = clone + value.removePrefix(source)
    for (node in elements) {
        if (node.tagName == "provider") {
            val auth = node.getAttribute("android:authorities")
            if (auth.isNotEmpty()) {
                node.setAttribute(
                    "android:authorities",
                    auth.split(';').joinToString(";") { if (it == source || it.startsWith("$source.")) rename(it) else it },
                )
            }
        }
        val affinity = node.getAttribute("android:taskAffinity")
        if (affinity == source || affinity.startsWith("$source.")) {
            node.setAttribute("android:taskAffinity", rename(affinity))
        }
        for (attr in listOf("android:permission", "android:readPermission", "android:writePermission", "android:name")) {
            val value = node.getAttribute(attr)
            if (value in permissions) node.setAttribute(attr, rename(value))
        }
        if (node.tagName in setOf("application", "activity", "activity-alias", "receiver", "service", "provider")) {
            for (attr in listOf("android:name", "android:targetActivity")) {
                val name = node.getAttribute(attr)
                if (name.startsWith('.')) node.setAttribute(attr, source + name)
                else if (name.isNotEmpty() && '.' !in name) node.setAttribute(attr, "$source.$name")
            }
        }
    }
    root.setAttribute("package", clone)
}
