// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
package app.zaxor.extension.capcut;

import java.util.Locale;

/** Pure decisions called from patched host methods. */
public final class NetworkRules {
    private static final String[] ASSET_DOMAINS = {"capcutapi.com", "ibyteimg.com", "tiktokcdn-us.com"};

    private NetworkRules() { }

    public static boolean isAssetHost(String host) {
        if (host == null) return false;
        String value = host.toLowerCase(Locale.ROOT);
        for (String domain : ASSET_DOMAINS) {
            if (value.equals(domain) || value.endsWith("." + domain)) return true;
        }
        return false;
    }

    public static boolean isPackageWarning(String url) {
        return url != null && url.contains("channel=image_lynx_global_unsafe_pkg_modal");
    }
}
