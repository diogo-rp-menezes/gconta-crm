package br.com.gconta.crm

import br.com.gconta.crm.ui.navigation.AppRoutes
import br.com.gconta.crm.ui.navigation.DeepLinkTarget
import br.com.gconta.crm.ui.navigation.parseDeepLinkFromExtras
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationDeepLinkTest {

    @Test
    fun parseDeepLink_explicitRouteAndSubTab_returnsExpectedTarget() {
        val target = parseDeepLinkFromExtras(
            routeExtra = "workspace",
            typeExtra = "EXPIRING_TAX_DEADLINE",
            workspaceSubTabExtra = "1"
        )
        assertEquals(DeepLinkTarget(AppRoutes.WORKSPACE, 1), target)
    }

    @Test
    fun parseDeepLink_fallsBackToNotificationTypeWhenRouteMissing() {
        assertEquals(
            DeepLinkTarget(AppRoutes.WORKSPACE, 1),
            parseDeepLinkFromExtras(null, "EXPIRING_TAX_DEADLINE", null)
        )
        assertEquals(
            DeepLinkTarget(AppRoutes.WORKSPACE, 0),
            parseDeepLinkFromExtras(null, "URGENT_CLIENT_REQUEST", null)
        )
        assertEquals(
            DeepLinkTarget(AppRoutes.PAYMENTS, 0),
            parseDeepLinkFromExtras(null, "BILLING_DUE_ALERT", null)
        )
    }

    @Test
    fun parseDeepLink_unknownRouteAndType_returnsNull() {
        assertNull(parseDeepLinkFromExtras("unknown_route", "OTHER_EVENT", null))
        assertNull(parseDeepLinkFromExtras(null, null, null))
    }
}
