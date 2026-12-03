package br.com.gconta.crm.ui.navigation

import android.content.Intent

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val CLIENTS = "clients"
    const val WORKSPACE = "workspace"
    const val PAYMENTS = "payments"
    const val SUPPORT = "support"
    const val ADMIN = "admin"
    const val STAFF_DEPARTMENTS = "staff_departments"

    val ALL: Set<String> = setOf(
        DASHBOARD,
        CLIENTS,
        WORKSPACE,
        PAYMENTS,
        SUPPORT,
        ADMIN,
        STAFF_DEPARTMENTS
    )
}

data class DeepLinkTarget(
    val route: String,
    val workspaceSubTab: Int = 0
)

fun parseDeepLinkFromExtras(
    routeExtra: String?,
    typeExtra: String?,
    workspaceSubTabExtra: String?
): DeepLinkTarget? {
    val cleanRoute = routeExtra?.trim()?.lowercase().orEmpty()
    val parsedSubTab = workspaceSubTabExtra?.toIntOrNull()?.coerceIn(0, 3)

    if (cleanRoute in AppRoutes.ALL) {
        return DeepLinkTarget(
            route = cleanRoute,
            workspaceSubTab = parsedSubTab ?: if (cleanRoute == AppRoutes.WORKSPACE && typeExtra == "EXPIRING_TAX_DEADLINE") 1 else 0
        )
    }

    return when (typeExtra?.trim()?.uppercase()) {
        "EXPIRING_TAX_DEADLINE" -> DeepLinkTarget(AppRoutes.WORKSPACE, parsedSubTab ?: 1)
        "URGENT_CLIENT_REQUEST" -> DeepLinkTarget(AppRoutes.WORKSPACE, parsedSubTab ?: 0)
        "BILLING_DUE_ALERT" -> DeepLinkTarget(AppRoutes.PAYMENTS, 0)
        else -> null
    }
}

fun parseDeepLinkFromIntent(intent: Intent?): DeepLinkTarget? {
    if (intent == null) return null
    val routeExtra = intent.getStringExtra("route")
    val typeExtra = intent.getStringExtra("type")
    val subTabExtra = intent.getStringExtra("workspaceSubTab")
    return parseDeepLinkFromExtras(routeExtra, typeExtra, subTabExtra)
}
