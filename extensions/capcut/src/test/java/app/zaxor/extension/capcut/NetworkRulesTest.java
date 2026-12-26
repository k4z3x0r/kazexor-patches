// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.capcut;

import org.junit.Test;
import static org.junit.Assert.*;

public class NetworkRulesTest {
    @Test public void acceptsAssetHostsOnDomainBoundaries() {
        assertTrue(NetworkRules.isAssetHost("capcutapi.com"));
        assertTrue(NetworkRules.isAssetHost("Feed-API.capcutapi.com"));
        assertTrue(NetworkRules.isAssetHost("p16.ibyteimg.com"));
        assertFalse(NetworkRules.isAssetHost("evilcapcutapi.com"));
        assertFalse(NetworkRules.isAssetHost("capcutapi.com.example.org"));
        assertFalse(NetworkRules.isAssetHost(""));
        assertFalse(NetworkRules.isAssetHost(null));
    }
    @Test public void recognisesOnlyThePackageWarningPage() {
        assertTrue(NetworkRules.isPackageWarning(
                "capcut://main/lynx?channel=image_lynx_global_unsafe_pkg_modal&bundle=template.js"));
        assertFalse(NetworkRules.isPackageWarning("capcut://main/lynx?channel=image_lynx_template_portal"));
        assertFalse(NetworkRules.isPackageWarning(null));
    }
}
