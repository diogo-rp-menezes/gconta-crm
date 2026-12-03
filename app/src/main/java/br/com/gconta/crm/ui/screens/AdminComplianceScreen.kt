package br.com.gconta.crm.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.ExportFormat
import br.com.gconta.crm.core.ReportExporter
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.OfficeRecord
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.data.model.UserProfile
import br.com.gconta.crm.data.model.UserRole
import br.com.gconta.crm.ui.viewmodel.TotpEnrollmentInfo
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminComplianceScreen(
    strings: AppStrings,
    currentProfileState: UiState<UserProfile?>,
    currentOfficeState: UiState<OfficeRecord?> = UiState.Success(null),
    adminUsersState: UiState<List<UserProfile>>,
    auditLogsState: UiState<List<AuditLog>>,
    requestsState: UiState<List<ClientRequest>>,
    deadlinesState: UiState<List<TaxDeadline>>,
    paymentsState: UiState<List<PaymentTransaction>>,
    currentLanguage: String,
    currentDarkMode: String,
    onLanguageChange: (String) -> Unit,
    onDarkModeChange: (String) -> Unit,
    twoFactorEnabled: Boolean,
    totpEnrollment: TotpEnrollmentInfo?,
    onBegin2FA: () -> Unit,
    onEnable2FA: (String) -> Unit,
    onDisable2FA: () -> Unit,
    onUpdateLgpdConsent: (Boolean) -> Unit,
    onCreateOffice: (String, String) -> Unit = { _, _ -> },
    onUpdateUserRole: (String, String, String, Boolean) -> Unit,
    onRecordExportAudit: (String) -> Unit,
    onPostMessage: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val brlFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val profile = (currentProfileState as? UiState.Success)?.data
    val currentOffice = (currentOfficeState as? UiState.Success)?.data
    val adminUsers = (adminUsersState as? UiState.Success)?.data.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()
    val requests = (requestsState as? UiState.Success)?.data.orEmpty()
    val deadlines = (deadlinesState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()

    var otpInput by remember { mutableStateOf("") }
    var userSearch by remember { mutableStateOf("") }
    var officeNameInput by remember { mutableStateOf("") }
    var officeCnpjInput by remember { mutableStateOf("") }

    val is2faEnabled = twoFactorEnabled

    val isAdmin = profile?.role == UserRole.ADMIN.name && profile.active
    val isAuditor = profile?.role == UserRole.AUDITOR.name && profile.active
    val canViewAdminAnalytics = isAdmin || isAuditor
    val baseUsers = if (isAdmin && adminUsers.isNotEmpty()) adminUsers else listOfNotNull(profile)
    val filteredUsers = remember(baseUsers, userSearch) {
        val q = userSearch.trim().lowercase()
        if (q.isEmpty()) baseUsers else baseUsers.filter {
            it.displayName.lowercase().contains(q) ||
                it.email.lowercase().contains(q) ||
                it.role.lowercase().contains(q)
        }
    }

    val completedReq = requests.count { it.status == "COMPLETED" }
    val slaRate = if (requests.isEmpty()) 100 else (completedReq * 100) / requests.size
    val filedDeadlines = deadlines.count { it.status == "FILED" }
    val onTimeTaxRate = if (deadlines.isEmpty()) 100 else (filedDeadlines * 100) / deadlines.size
    val paidRevenue = payments.filter { it.status == "PAID" }.sumOf { it.amountBrl }

    fun exportAdminActivity(format: ExportFormat) {
        val file = ReportExporter.generateAdminActivityReportFile(
            context = context,
            format = format,
            strings = strings,
            operatorEmail = profile?.email ?: "admin@gcontadf.com",
            users = baseUsers,
            auditLogs = auditLogs,
            requests = requests,
            deadlines = deadlines,
            payments = payments
        )
        onRecordExportAudit("ADMIN_ACTIVITY_${format.name}")
        val mime = if (format == ExportFormat.PDF) "application/pdf" else "text/csv"
        ReportExporter.shareFile(context, file, mime, strings.adminActivityReportTitle)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Multi-Tenant Accounting Office Workspace Card
        item(key = "office_multitenancy_card") {
            val activeOfficeId = profile?.officeId?.trim().orEmpty()
            BentoCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Apartment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Escritório Multi-Tenant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (activeOfficeId.isNotBlank()) {
                                    currentOffice?.name?.ifBlank { activeOfficeId } ?: activeOfficeId
                                } else {
                                    "Modo conta individual (crie um escritório para compartilhar a carteira com a equipe)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (activeOfficeId.isNotBlank()) {
                        StatusBadge("MULTI-TENANT")
                    }
                }

                if (activeOfficeId.isNotBlank()) {
                    Text(
                        text = buildString {
                            append("ID: $activeOfficeId")
                            if (!currentOffice?.cnpj.isNullOrBlank()) {
                                append(" • CNPJ: ${currentOffice?.cnpj}")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    OutlinedTextField(
                        value = officeNameInput,
                        onValueChange = { officeNameInput = it.take(120) },
                        label = { Text("Nome do Escritório Contábil") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("office_name_input")
                    )
                    OutlinedTextField(
                        value = officeCnpjInput,
                        onValueChange = { officeCnpjInput = it.take(20) },
                        label = { Text("CNPJ do Escritório (opcional)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("office_cnpj_input")
                    )
                    Button(
                        onClick = {
                            if (officeNameInput.trim().length >= 2) {
                                onCreateOffice(officeNameInput.trim(), officeCnpjInput.trim())
                            } else {
                                onPostMessage("Informe o nome do escritório (mín. 2 caracteres).")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("create_office_button")
                    ) {
                        Text("Criar Escritório Compartilhado")
                    }
                }
            }
        }

        // 1. Admin & Global Performance Bento Grid + Platform Activity Report (RBAC: ADMIN or AUDITOR only)
        if (canViewAdminAnalytics) {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(strings.adminAnalyticsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${profile?.displayName.orEmpty()} (${profile?.email.orEmpty()})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(profile?.role ?: UserRole.CLIENT.name)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoPairRow { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.slaCompliance,
                            value = "$slaRate%",
                            icon = Icons.Filled.AssignmentTurnedIn,
                            accent = Emerald500,
                            subtitle = "$completedReq/${requests.size}",
                            modifier = leftMod
                        )
                        BentoStatTile(
                            title = strings.tabDeadlines,
                            value = "$onTimeTaxRate%",
                            icon = Icons.Filled.CalendarMonth,
                            accent = Amber500,
                            subtitle = "$filedDeadlines/${deadlines.size}",
                            modifier = rightMod
                        )
                    }
                    BentoPairRow(leftWeight = 1f, rightWeight = 1.1f) { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.rbacTitle,
                            value = "${baseUsers.size}",
                            icon = Icons.Filled.ManageAccounts,
                            accent = Sky600,
                            modifier = leftMod
                        )
                        BentoStatTile(
                            title = strings.auditTrailTitle,
                            value = "${auditLogs.size}",
                            icon = Icons.Filled.History,
                            accent = MaterialTheme.colorScheme.primary,
                            subtitle = brlFormat.format(paidRevenue),
                            modifier = rightMod
                        )
                    }
                }
            }

            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.adminActivityReportTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { exportAdminActivity(ExportFormat.PDF) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_admin_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.exportAdminPdf)
                        }
                        FilledTonalButton(
                            onClick = { exportAdminActivity(ExportFormat.CSV) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("export_admin_csv_button")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.exportAdminCsv)
                        }
                    }
                }
            }
        } else {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(strings.rbacRestrictedTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        StatusBadge(profile?.role ?: UserRole.CLIENT.name)
                    }
                    Text(
                        text = "${profile?.displayName.orEmpty()} (${profile?.email.orEmpty()})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = strings.rbacRestrictedBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. RBAC User Directory & Permission Management (Strictly ADMIN only)
        if (isAdmin) {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(strings.rbacTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.rbacMatrixSummary,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        placeholder = { Text(strings.rbacSearchHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rbac_user_search_input")
                    )

                    filteredUsers.forEach { u ->
                        val isSelf = u.userId == profile?.userId
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                        Text(u.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StatusBadge(if (u.active) strings.userActiveLabel else strings.userSuspendedLabel)
                                        StatusBadge(u.role)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (u.active) strings.userActiveLabel else strings.userSuspendedLabel,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Switch(
                                        checked = u.active,
                                        enabled = !isSelf,
                                        onCheckedChange = { checked ->
                                            onUpdateUserRole(u.userId, u.email, u.role, checked)
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    UserRole.entries.forEach { role ->
                                        FilterChip(
                                            selected = u.role == role.name,
                                            enabled = !isSelf || role == UserRole.ADMIN,
                                            onClick = { onUpdateUserRole(u.userId, u.email, role.name, u.active) },
                                            label = { Text(role.name) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Two-Factor Authentication (2FA TOTP) Bento Card
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.security2faTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                if (is2faEnabled) {
                    StatusBadge("2FA TOTP ATIVO")
                    OutlinedButton(
                        onClick = onDisable2FA,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("disable_2fa_button")
                    ) {
                        Text(strings.disable2fa)
                    }
                } else if (totpEnrollment == null) {
                    Text(strings.firebaseMfaSetupInfo, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onBegin2FA,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("begin_firebase_mfa_button")
                    ) {
                        Text(strings.enable2fa)
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${strings.totpSecretLabel}: ${totpEnrollment.sharedSecretKey}", style = MaterialTheme.typography.labelMedium)
                            Text(strings.firebaseMfaEnrollmentInfo, style = MaterialTheme.typography.bodySmall)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("TOTP", totpEnrollment.sharedSecretKey))
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.totpSecretLabel)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("OTPAUTH", totpEnrollment.qrCodeUri))
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.copyOtpAuthUriLabel)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                                otpInput = it
                            }
                        },
                        label = { Text(strings.enter6DigitCode) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_2fa_code_input")
                    )
                    Button(
                        onClick = {
                            onEnable2FA(otpInput)
                            otpInput = ""
                        },
                        enabled = otpInput.length == 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("enable_2fa_button")
                    ) {
                        Text(strings.enable2fa)
                    }
                }
            }
        }

        // 4. Language & Dark Mode & Sign Out Bento Card
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Text(strings.preferencesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(strings.languageLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("pt" to "Português", "en" to "English", "es" to "Español").forEach { (code, label) ->
                        FilterChip(
                            selected = currentLanguage == code,
                            onClick = { onLanguageChange(code) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("pref_lang_$code")
                        )
                    }
                }
                Text(strings.themeLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("system" to strings.themeSystem, "light" to strings.themeLight, "dark" to strings.themeDark).forEach { (mode, label) ->
                        FilterChip(
                            selected = currentDarkMode == mode,
                            onClick = { onDarkModeChange(mode) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("pref_theme_$mode")
                        )
                    }
                }

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.signOutLabel)
                }
            }
        }

        // 5. LGPD & GDPR Compliance + Audit Trail Bento Card
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.lgpdTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.lgpdConsentLabel,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = profile?.lgpdConsentAccepted ?: true,
                        onCheckedChange = onUpdateLgpdConsent
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.auditTrailTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(auditLogs.take(15), key = { it.id }) { log ->
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(log.action, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    StatusBadge(log.complianceStandard)
                }
                Text(log.details, style = MaterialTheme.typography.bodySmall)
                Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
