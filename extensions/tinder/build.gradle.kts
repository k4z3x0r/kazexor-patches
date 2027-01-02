// SPDX-License-Identifier: GPL-3.0-or-later
extension { name = "extensions/tinder.mpe" }
android {
    namespace = "app.zaxor.extension.tinder"
    sourceSets.getByName("main") { java.directories.add("../../shared-ui/src/main/java") }
    buildFeatures { buildConfig = true }
    defaultConfig {
        val bundleVersion = rootProject.version.toString().replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "BUNDLE_VERSION", "\"$bundleVersion\"")
    }
}
dependencies {
    testImplementation("junit:junit:4.13.2")
}
