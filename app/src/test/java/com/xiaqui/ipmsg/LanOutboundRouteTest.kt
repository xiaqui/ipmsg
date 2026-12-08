package com.xiaqui.ipmsg

import org.junit.Assert.assertEquals
import org.junit.Test

class LanOutboundRouteTest {
    @Test fun physicalNetworksKeepTheirExistingOrderWithoutDefaultVpn() {
        assertEquals(listOf("wifi", "ethernet"), LanOutboundRoute<String>(null, true).select(listOf("wifi", "ethernet")))
    }

    @Test fun activeVpnIsTheOnlyAttemptAndRequiresAnEligibleLan() {
        val route = LanOutboundRoute("vpn", true)
        assertEquals(listOf("vpn"), route.select(listOf("wifi", "ethernet")))
        assertEquals(emptyList<String>(), route.select(emptyList()))
    }

    @Test fun unknownRouteKeepsTrafficPending() {
        assertEquals(emptyList<String>(), LanOutboundRoute<String>(null, false).select(listOf("wifi")))
    }
}
