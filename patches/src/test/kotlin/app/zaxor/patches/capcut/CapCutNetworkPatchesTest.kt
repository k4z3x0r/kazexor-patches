// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.capcut

import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CapCutNetworkPatchesTest {
    @Test fun alternateEndpointChangesOnlyWholeKnownHosts() {
        assertEquals(
            "https://feed-api-v2-boot.capcutapi.com/lv/v1",
            alternateEndpoint("https://feed-api.capcutapi.com/lv/v1"),
        )
        assertEquals("passport-api-v2-boot.capcutapi.com", alternateEndpoint("passport-api.capcutapi.com"))
        assertNull(alternateEndpoint("mon.capcutapi.com"))
        assertNull(alternateEndpoint("myfeed-api.capcutapi.com"))
        assertNull(alternateEndpoint("feed-api.capcutapi.com.example.org"))
        assertNull(alternateEndpoint("feed-api-v2-boot.capcutapi.com"))
    }

    @Test fun localeSlimmerKeepsEnglishAndRequestedLanguages() {
        val keep = keptLanguages(" vi, PT ,")
        assertEquals(setOf("en", "vi", "pt"), keep)
        for (name in listOf("en.json", "vi.json", "pt-br.json", "en_GB.json", "index.txt")) {
            assertEquals(false, isDroppableLocale(name, keep), name)
        }
        assertEquals(true, isDroppableLocale("ar-arab.json", keep))
        assertEquals(true, isDroppableLocale("de.json", keep))
    }

    @Test fun trackerOptOutDisablesCollectorsWithoutTouchingOtherComponents() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.lemon.lvoverseas">
              <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
              <uses-permission android:name="android.permission.INTERNET"/>
              <application>
                <meta-data android:name="firebase_analytics_collection_enabled" android:value="true"/>
                <service android:name="com.google.android.gms.measurement.AppMeasurementService"/>
                <service android:name="com.google.firebase.messaging.FirebaseMessagingService"/>
              </application></manifest>""".byteInputStream(),
        )
        optOutOfTracking(doc)
        optOutOfTracking(doc)
        fun all(tag: String) = doc.getElementsByTagName(tag).let { l -> (0 until l.length).map { l.item(it) as Element } }
        assertEquals(listOf("android.permission.INTERNET"), all("uses-permission").map { it.getAttribute("android:name") })
        assertEquals(listOf("false", ""), all("service").map { it.getAttribute("android:enabled") })
        val flags = all("meta-data").associate { it.getAttribute("android:name") to it.getAttribute("android:value") }
        assertEquals(all("meta-data").size, flags.size)
        assertEquals("false", flags["firebase_analytics_collection_enabled"])
        assertEquals("false", flags["google_analytics_adid_collection_enabled"])
    }
}
