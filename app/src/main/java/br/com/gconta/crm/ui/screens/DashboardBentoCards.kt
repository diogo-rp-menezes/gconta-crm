package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.R
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.ui.components.BentoActionTile
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoSectionHeader
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600

@Composable
internal fun HeroBentoTile(
    strings: AppStrings,
    userEmail: String,
    onOpenWorkspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 154.dp)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_crm_hero_banner),
            contentDescription = strings.kpiSummary,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(154.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.80f),
                            Color.Black.copy(alpha = 0.34f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${strings.kpiSummary} — Escritório",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.labelMedium,
                    color = Emerald500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                FilledTonalButton(
                    onClick = onOpenWorkspace,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dashboard_open_workspace_btn")
                ) {
                    Text(strings.navWorkspace)
                }
            }
        }
    }
}

@Composable
internal fun UrgentAlertBentoTile(
    strings: AppStrings,
    urgentDeadlines: List<TaxDeadline>,
    onSendPush: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUrgent = urgentDeadlines.isNotEmpty()
    BentoCard(
        containerColor = if (hasUrgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = strings.urgentAlerts,
                    tint = if (hasUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${strings.urgentAlerts}: ${urgentDeadlines.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = urgentDeadlines.firstOrNull()?.let {
                            "${it.obligationCode} — ${it.clientName}"
                        } ?: strings.notifChannelDesc,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSendPush,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasUrgent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("send_push_alert_button")
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.sendPushAlert)
            }
        }
    }
}

@Composable
internal fun ClientManagementBentoShortcutCard(
    strings: AppStrings,
    activeClientsCount: Int,
    totalClientsCount: Int,
    spedReadyCount: Int,
    clientsMrrFormatted: String,
    onNavigateToClients: () -> Unit,
    modifier: Modifier = Modifier
) {
    BentoCard(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        accentBorderColor = Sky600.copy(alpha = 0.45f),
        onClick = onNavigateToClients,
        modifier = modifier.testTag("bento_clients_shortcut_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = Sky600.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Business,
                            contentDescription = strings.navClients,
                            tint = Sky600,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navClients,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.clientsExclusiveSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            FilledTonalButton(
                onClick = onNavigateToClients,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("bento_clients_shortcut_button")
            ) {
                Text(strings.viewAllLabel)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = strings.navClients,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = strings.activeClientsSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$activeClientsCount / $totalClientsCount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = strings.mrrLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = clientsMrrFormatted,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                color = Sky600.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = "SPED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Sky600,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = spedReadyCount.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Sky600
                    )
                }
            }
        }
    }
}

@Composable
internal fun DashboardQuickShortcutsCard(
    strings: AppStrings,
    totalClientsCount: Int,
    activeRequestsCount: Int,
    upcomingDeadlinesCount: Int,
    paymentsCount: Int,
    activeStaffCount: Int,
    activeDepartmentsCount: Int,
    onNavigateToClients: () -> Unit,
    onNavigateToWorkspace: (Int) -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToStaffDepartments: () -> Unit,
    modifier: Modifier = Modifier
) {
    BentoCard(modifier = modifier) {
        BentoSectionHeader(
            title = strings.quickShortcutsTitle,
            badge = "8"
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BentoActionTile(
                label = strings.navClients,
                icon = Icons.Filled.Business,
                badgeCount = totalClientsCount.toString(),
                accent = Sky600,
                onClick = onNavigateToClients,
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_clients")
            )
            BentoActionTile(
                label = strings.tabRequests,
                icon = Icons.Filled.AssignmentTurnedIn,
                badgeCount = activeRequestsCount.toString(),
                accent = MaterialTheme.colorScheme.primary,
                onClick = { onNavigateToWorkspace(0) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_requests")
            )
            BentoActionTile(
                label = strings.tabDeadlines,
                icon = Icons.Filled.CalendarMonth,
                badgeCount = upcomingDeadlinesCount.toString(),
                accent = Amber500,
                onClick = { onNavigateToWorkspace(1) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_deadlines")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BentoActionTile(
                label = strings.tabDocuments,
                icon = Icons.Filled.FolderShared,
                accent = Emerald500,
                onClick = { onNavigateToWorkspace(2) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_documents")
            )
            BentoActionTile(
                label = strings.navPayments,
                icon = Icons.Filled.Payments,
                badgeCount = paymentsCount.toString(),
                accent = Emerald500,
                onClick = onNavigateToPayments,
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_payments")
            )
            BentoActionTile(
                label = strings.navAdmin,
                icon = Icons.Filled.AdminPanelSettings,
                accent = MaterialTheme.colorScheme.tertiary,
                onClick = onNavigateToAdmin,
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_admin")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BentoActionTile(
                label = strings.navStaffDepartments,
                icon = Icons.Filled.Groups,
                badgeCount = "$activeStaffCount/$activeDepartmentsCount",
                accent = Sky600,
                onClick = onNavigateToStaffDepartments,
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_staff_departments")
            )
            BentoActionTile(
                label = strings.tabComms,
                icon = Icons.Filled.Forum,
                accent = MaterialTheme.colorScheme.primary,
                onClick = { onNavigateToWorkspace(3) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("shortcut_comms")
            )
        }
    }
}
