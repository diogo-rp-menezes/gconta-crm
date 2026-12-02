package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ClientsScreen(
    strings: AppStrings,
    clientsState: UiState<List<ClientRecord>>,
    onCreateClient: (ClientRecord) -> Unit,
    onUpdateClient: (ClientRecord) -> Unit,
    onDeleteClient: (String) -> Unit
) {
    val brlFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val clients = (clientsState as? UiState.Success)?.data.orEmpty()

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("ALL") } // ALL, ACTIVE, INACTIVE
    var regimeFilter by remember { mutableStateOf("ALL") } // ALL, SIMPLES, PRESUMIDO, REAL, MEI
    var obligationFilter by remember { mutableStateOf("ALL") } // ALL, SPED_ECD, EFD_REINF, CPRB

    var showCreateClientSheet by remember { mutableStateOf(false) }
    var inspectingClient by remember { mutableStateOf<ClientRecord?>(null) }
    var editingClient by remember { mutableStateOf<ClientRecord?>(null) }
    var deletingClient by remember { mutableStateOf<ClientRecord?>(null) }

    val q = searchQuery.trim().lowercase()
    val filteredClients = remember(clients, q, activeFilter, regimeFilter, obligationFilter) {
        clients.filter { cli ->
            val qDigits = q.filter { it.isDigit() }
            val matchesQuery = q.isEmpty() ||
                cli.companyName.lowercase().contains(q) ||
                cli.tradeName.lowercase().contains(q) ||
                cli.cnpj.lowercase().contains(q) ||
                (qDigits.isNotEmpty() && cli.cnpj.filter { it.isDigit() }.contains(qDigits)) ||
                cli.cnaePrincipal.lowercase().contains(q) ||
                cli.codigoMunicipioIbge.lowercase().contains(q) ||
                cli.uf.lowercase().contains(q) ||
                cli.accountantOwner.lowercase().contains(q) ||
                cli.email.lowercase().contains(q)
            val matchesActive = when (activeFilter) {
                "ACTIVE" -> cli.active
                "INACTIVE" -> !cli.active
                else -> true
            }
            val matchesRegime = regimeFilter == "ALL" || cli.taxRegime == regimeFilter
            val matchesObligation = when (obligationFilter) {
                "SPED_ECD" -> cli.spedEcdObrigatorio
                "EFD_REINF" -> cli.efdReinfObrigatorio
                "CPRB" -> cli.indDesoneracaoFolha
                else -> true
            }
            matchesQuery && matchesActive && matchesRegime && matchesObligation
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateClientSheet = true },
                modifier = Modifier.testTag("clients_fab_add")
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.newClient)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Exclusive Client Management Header Tile
            item {
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.navClients,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.clientsExclusiveSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = { showCreateClientSheet = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("clients_add_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.newClient)
                        }
                    }
                }
            }

            // 2. Bento Fiscal KPI Grid (2x2)
            item {
                val activeCount = clients.count { it.active }
                val activeMrr = clients.filter { it.active }.sumOf { it.monthlyFeeBrl }
                val spedReinfCount = clients.count { it.efdReinfObrigatorio || it.dctfWebAtivo }
                val certCount = clients.count { it.certificadoTipo != "NENHUM" }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoPairRow(leftWeight = 1f, rightWeight = 1.25f) { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.activeClientsSummary,
                            value = "$activeCount / ${clients.size}",
                            icon = Icons.Filled.Business,
                            accent = Sky600,
                            modifier = leftMod
                        )
                        BentoStatTile(
                            title = strings.mrrLabel,
                            value = brlFormat.format(activeMrr),
                            icon = Icons.Filled.Payments,
                            accent = Emerald500,
                            subtitle = if (clients.isNotEmpty()) "${(activeCount * 100) / clients.size}%" else null,
                            modifier = rightMod
                        )
                    }
                    BentoPairRow { leftMod, rightMod ->
                        BentoStatTile(
                            title = strings.spedObligationsSummary,
                            value = "$spedReinfCount / ${clients.size}",
                            icon = Icons.Filled.Badge,
                            accent = Amber500,
                            modifier = leftMod
                        )
                        BentoStatTile(
                            title = strings.certificadoTipoLabel,
                            value = "$certCount / ${clients.size}",
                            icon = Icons.Filled.VerifiedUser,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = rightMod
                        )
                    }
                }
            }

            // 3. Search & Multi-Facet Filter Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.clientsSearchHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clients_search_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "ALL" to strings.filterAll,
                            "ACTIVE" to strings.statusActiveOnly,
                            "INACTIVE" to strings.statusInactiveOnly
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = activeFilter == code,
                                onClick = { activeFilter = code },
                                label = { Text(label) },
                                modifier = Modifier.testTag("client_status_filter_$code")
                            )
                        }
                        listOf("SIMPLES", "PRESUMIDO", "REAL", "MEI").forEach { reg ->
                            FilterChip(
                                selected = regimeFilter == reg,
                                onClick = { regimeFilter = if (regimeFilter == reg) "ALL" else reg },
                                label = { Text(reg) },
                                modifier = Modifier.testTag("client_regime_filter_$reg")
                            )
                        }
                        listOf(
                            "SPED_ECD" to strings.filterSpedEcdOnly,
                            "EFD_REINF" to strings.filterEfdReinfOnly,
                            "CPRB" to strings.filterDesoneracaoOnly
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = obligationFilter == code,
                                onClick = { obligationFilter = if (obligationFilter == code) "ALL" else code },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // 4. Client List Cards
            if (filteredClients.isEmpty()) {
                item {
                    BentoCard(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.emptyWorkspaceHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredClients, key = { it.id }) { cli ->
                    ClientFiscalBentoCard(
                        cli = cli,
                        strings = strings,
                        formattedFee = brlFormat.format(cli.monthlyFeeBrl),
                        onInspect = { inspectingClient = cli },
                        onEdit = { editingClient = cli },
                        onDelete = { deletingClient = cli }
                    )
                }
            }
        }
    }

    inspectingClient?.let { target ->
        ClientFiscalDossierSheet(
            client = target,
            strings = strings,
            formattedFee = brlFormat.format(target.monthlyFeeBrl),
            onDismiss = { inspectingClient = null },
            onEdit = {
                inspectingClient = null
                editingClient = target
            }
        )
    }

    if (showCreateClientSheet || editingClient != null) {
        ClientFiscalFormSheet(
            strings = strings,
            initialClient = editingClient,
            onDismiss = {
                showCreateClientSheet = false
                editingClient = null
            },
            onSave = { record ->
                if (editingClient != null) {
                    onUpdateClient(record)
                } else {
                    onCreateClient(record)
                }
                showCreateClientSheet = false
                editingClient = null
            }
        )
    }

    deletingClient?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingClient = null },
            title = { Text(strings.deleteClient) },
            text = {
                Text("${strings.confirmDeleteClient}\n\n${target.companyName} (${InputValidators.formatCnpj(target.cnpj).ifBlank { "-" }})")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteClient(target.id)
                        deletingClient = null
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingClient = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}

@Composable
private fun ClientFiscalBentoCard(
    cli: ClientRecord,
    strings: AppStrings,
    formattedFee: String,
    onInspect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val initials = remember(cli.companyName) {
        cli.companyName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "CL" }
    }
    val formattedCnpj = InputValidators.formatCnpj(cli.cnpj).ifBlank { "-" }
    val formattedCnae = InputValidators.formatCnae(cli.cnaePrincipal)
    val formattedPhone = InputValidators.formatPhone(cli.phone)

    BentoCard(
        onClick = onInspect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("client_card_${cli.id}")
    ) {
        // Header: Avatar + RazÃ£o Social + Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (cli.active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (cli.active) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cli.companyName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (cli.tradeName.isNotBlank()) {
                        Text(
                            text = cli.tradeName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            StatusBadge(if (cli.active) strings.userActiveLabel else strings.clientInactiveLabel)
        }

        // RFB / SPED / eSocial Identity Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClientMetaPill(Icons.Filled.Badge, formattedCnpj)
            ClientMetaPill(Icons.Filled.Business, cli.taxRegime)
            if (formattedCnae.isNotBlank()) {
                ClientMetaPill(Icons.Filled.Description, "CNAE $formattedCnae")
            }
            if (cli.uf.isNotBlank() || cli.codigoMunicipioIbge.isNotBlank()) {
                val loc = buildString {
                    if (cli.uf.isNotBlank()) append(cli.uf)
                    if (cli.codigoMunicipioIbge.isNotBlank()) {
                        if (isNotEmpty()) append(" â€¢ ")
                        append("IBGE ${cli.codigoMunicipioIbge}")
                    }
                }
                ClientMetaPill(Icons.Filled.Business, loc)
            }
            ClientMetaPill(Icons.Filled.Payments, formattedFee)
        }

        // SPED / eSocial / Certificado Summary Strip
        val obligations = buildList {
            add("SPED ${cli.perfilSped}")
            if (cli.spedEcdObrigatorio) add("ECD")
            if (cli.spedEcfObrigatorio) add("ECF")
            if (cli.efdReinfObrigatorio) add("Reinf")
            if (cli.dctfWebAtivo) add("DCTFWeb")
            add("FPAS ${cli.fpasCode.ifBlank { "-" }}")
            if (cli.indDesoneracaoFolha) add("CPRB")
            add(cli.certificadoTipo)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            obligations.forEach { tag ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Contact & Accountant Row
        if (cli.email.isNotBlank() || formattedPhone.isNotBlank() || cli.accountantOwner.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (cli.email.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(cli.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (formattedPhone.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text(formattedPhone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (cli.accountantOwner.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text(cli.accountantOwner, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        // Bottom CRUD Actions (Inspect Dossier, Edit, Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = onInspect,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("inspect_client_${cli.id}")
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.viewFiscalDossierLabel)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_client_${cli.id}")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.editLabel)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_client_${cli.id}")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = strings.deleteLabel, tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun ClientMetaPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(4.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
        }
    }
}
