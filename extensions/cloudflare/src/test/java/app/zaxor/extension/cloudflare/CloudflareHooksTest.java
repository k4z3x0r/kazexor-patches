// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.cloudflare;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CloudflareHooksTest {
    @Test
    public void formatTraceSummaryExtractsKeyFields() {
        String sample = "fl=123f45\nh=1.1.1.1\nip=1.2.3.4\nts=1700000000.0\nvisit_scheme=https\n"
            + "uag=Mozilla\ncolo=SIN\nsliver=none\nhttp=http/2\nloc=VN\ntls=TLSv1.3\nsni=off\nwarp=plus\n"
            + "gateway=off\nrbi=off\nkex=X25519MLKEM768\n";
        String summary = CloudflareHooks.formatTraceSummary(sample);
        assertTrue(summary.contains("POP (colo): SIN"));
        assertTrue(summary.contains("WARP: plus"));
        assertTrue(summary.contains("KEX (PQ): X25519MLKEM768"));
        assertTrue(summary.contains("Location: VN"));
    }

    @Test
    public void resolveFallbacksReturnOriginalWhenPrefsUnset() {
        assertEquals("1.1.1.1", CloudflareHooks.resolveDohHost("1.1.1.1"));
        assertEquals("cloudflare-dns.com", CloudflareHooks.resolveSniHost("cloudflare-dns.com"));
        assertEquals("162.159.192.1:2408", CloudflareHooks.resolveWarpEndpoint("162.159.192.1:2408"));
    }
}
