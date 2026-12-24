/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.w3c.dom.Element

class ZaloUiResourceExecutionTest {
    @Test fun appliesUiCandidatesToStockInput() {
        val path = System.getenv("KZX_ZALO_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_STOCK_APK to pinned stock 261201901 base")
        verify(File(checkNotNull(path)), preview = false)
    }

    @Test fun appliesPreviewCandidatesToPinnedStockInput() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        verify(File(checkNotNull(path)), preview = true)
    }

    @Test fun previewKeepsStockLauncherNameWithoutRenameSelection() {
        val path = System.getenv("KZX_ZALO_PREVIEW_STOCK_APK")
        assumeTrue(!path.isNullOrBlank(), "Set KZX_ZALO_PREVIEW_STOCK_APK to pinned stock 261202903 base")
        verify(File(checkNotNull(path)), preview = true, rename = false)
    }

    companion object {
        @JvmStatic fun main(args: Array<String>) = verify(File(args.single()), preview = false)

        private fun verify(apk: File, preview: Boolean, rename: Boolean = true) {
            val digest = MessageDigest.getInstance("SHA-256")
            apk.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    digest.update(buffer, 0, count)
                }
            }
            val expectedSha = if (preview) "2e4b831e4dd9f9e05864298e4c719998a1e4d4c40e0fa8e0e11dd98223223444"
                else "ed05c24edb0fc3ce3e752a9cf3ebe0bd6d89ab1bbbde47467f0b3857b5fa6b20"
            assertEquals(expectedSha, digest.digest().joinToString("") { "%02x".format(it) })
            val selected = setOf(accessibleShareActionsPatch, readableChatResumePatch,
                readablePhotoSelectionCountPatch, readableMentionJumpPatch, quietReactionPickerPatch,
                compactBirthdayCardsPatch).let { if (rename) it + changeAppNamePatch else it }
            val readback = patch(name = "Zalo resource execution test readback") {
                dependsOn(*selected.toTypedArray())
                finalize {
                    document("AndroidManifest.xml").use { doc ->
                        assertEquals("com.zing.zalo", doc.documentElement.getAttribute("package"))
                        val application = doc.getElementsByTagName("application").item(0) as Element
                        assertEquals(if (rename) "Zalo Aurora" else "@string/app_name", application.attr("label"))
                        val aliases = doc.getElementsByTagName("activity-alias")
                        val launchers = (0 until aliases.length).map { aliases.item(it) as Element }
                            .filter { alias ->
                                val categories = alias.getElementsByTagName("category")
                                (0 until categories.length).any {
                                    (categories.item(it) as Element).attr("name") == "android.intent.category.LAUNCHER"
                                }
                            }
                        assertTrue(launchers.isNotEmpty())
                        if (rename) {
                            launchers.forEach { assertEquals("Zalo Aurora", it.attr("label")) }
                        } else {
                            val stockLauncher = launchers.single {
                                it.attr("name") == "com.zing.zalo.ui.SplashActivity"
                            }
                            assertEquals("@string/app_name", stockLauncher.attr("label"))
                        }
                    }
                }
                execute {
                    document("res/layout/share_view.xml").use {
                        assertEquals("@string/str_send", it.documentElement.control("floating_btn_send").attr("contentDescription"))
                        assertEquals("@string/str_retry", it.documentElement.control("btn_retry").attr("contentDescription"))
                        assertEquals("gone", it.documentElement.control("btn_retry").attr("visibility"))
                        assertEquals("14sp", it.documentElement.control("btn_continue").attr("textSize"))
                    }
                    document("res/layout/chat_btn_jump_where_left.xml").use {
                        assertEquals("48dp", it.documentElement.attr("minHeight"))
                        assertEquals("@string/str_where_left_jump", it.documentElement.control("tv_content").attr("text"))
                    }
                    document("res/layout/media_picker_view.xml").use {
                        assertEquals("14sp", it.documentElement.control("selected_photo_count_text").attr("textSize"))
                        assertEquals("true", it.documentElement.control("send_layout").attr("clickable"))
                    }
                    for (direction in listOf("up", "down")) {
                        document("res/layout/chat_btn_jump_mention_$direction.xml").use {
                            assertEquals("48dp", it.documentElement.attr("minWidth"))
                            assertEquals("48dp", it.documentElement.attr("minHeight"))
                            assertEquals("14sp", it.documentElement.attr("textSize"))
                            assertEquals("@drawable/ic_chevron_double_${direction}_line_24", it.documentElement.attr("drawableStart"))
                        }
                    }
                }
            }
            val temporaryRoot = File(System.getProperty("java.io.tmpdir")).canonicalFile.toPath()
            val scratch = Files.createTempDirectory(temporaryRoot, "zalo-resource-execution-").toFile()
            try {
                Patcher(PatcherConfig(apk, scratch)).use { patcher ->
                    patcher += selected + readback
                    val results = runBlocking { patcher().toList() }
                    assertEquals(selected + readback, results.map { it.patch }.toSet())
                    assertTrue(results.size == selected.size + 1)
                    for (result in results) {
                        result.exception?.let { throw AssertionError("Patch failed: ${result.patch.name}", it) }
                        println("${result.patch.name}: PASS (Morphe execution on stock input)")
                    }
                    // Deliberately do not encode, sign, or write an installable APK.
                }
            } finally {
                check(scratch.canonicalFile.toPath().parent == temporaryRoot)
                check(scratch.deleteRecursively()) { "Cannot remove test workspace" }
            }
        }

        private fun Element.attr(name: String): String =
            getAttributeNS("http://schemas.android.com/apk/res/android", name)

        private fun Element.control(id: String): Element {
            val all = getElementsByTagName("*")
            return (0 until all.length).map { all.item(it) as Element }
                .single { it.attr("id") in setOf("@id/$id", "@+id/$id") }
        }
    }
}
