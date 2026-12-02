package br.com.gconta.crm.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.UiState
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Amber500
import br.com.gconta.crm.ui.theme.Emerald500
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PaymentsScreen(
    strings: AppStrings,
    paymentsState: UiState<List<PaymentTransaction>>,
    clients: List<ClientRecord>,
    isGatewayConfigured: Boolean,
    onCreatePayment: (PaymentTransaction) -> Unit,
    onConfirmPaid: (String) -> Unit,
    onPostMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val brlFormat = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")) }
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    var showCreateDialog by remember { mutableStateOf(false) }

    val paidTotal = payments.filter { it.status == "PAID" }.sumOf { it.amountBrl }
    val pendingTotal = payments.filter { it.status != "PAID" && it.status != "CANCELLED" }.sumOf { it.amountBrl }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("payments_fab_add")
            ) {
                Icon(Icons.Filled.Add, contentDescription = strings.newPayment)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bento Gateway Integration Card
            item {
                BentoCard(
                    containerColor = if (isGatewayConfigured) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Api,
                            contentDescription = strings.gatewayStatusTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(strings.gatewayStatusTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isGatewayConfigured) strings.gatewayConfigured else strings.gatewayMissingKey,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Bento Summary PairRow (Paid vs Pending)
            item {
                BentoPairRow(leftWeight = 1.05f, rightWeight = 1f) { leftMod, rightMod ->
                    BentoStatTile(
                        title = strings.paid,
                        value = brlFormat.format(paidTotal),
                        icon = Icons.Filled.Payments,
                        accent = Emerald500,
                        subtitle = "${payments.count { it.status == "PAID" }}",
                        modifier = leftMod
                    )
                    BentoStatTile(
                        title = strings.pending,
                        value = brlFormat.format(pendingTotal),
                        icon = Icons.Filled.PendingActions,
                        accent = Amber500,
                        subtitle = "${payments.count { it.status != "PAID" && it.status != "CANCELLED" }}",
                        modifier = rightMod
                    )
                }
            }

            if (payments.isEmpty()) {
                item {
                    BentoCard(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
                items(payments, key = { it.id }) { pay ->
                    BentoCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pay.clientName, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(pay.description, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            }
                            StatusBadge(pay.status)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = brlFormat.format(pay.amountBrl),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${pay.method} â€¢ ${pay.gatewayProvider} â€¢ ${pay.externalRef}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (pay.pixPayload.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = pay.pixPayload.take(42) + "...",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (pay.invoiceUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val invoiceUri = Uri.parse(pay.invoiceUrl)
                                        require(invoiceUri.scheme == "https" &&
                                            (invoiceUri.host == "asaas.com" || invoiceUri.host?.endsWith(".asaas.com") == true)) {
                                            "Link de pagamento invÃ¡lido."
                                        }
                                        context.startActivity(Intent(Intent.ACTION_VIEW, invoiceUri))
                                    }.onFailure { onPostMessage(it.localizedMessage ?: strings.openPaymentInvoice) }
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(strings.openPaymentInvoice)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (pay.pixPayload.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("PIX", pay.pixPayload))
                                        onPostMessage(strings.pixCopied)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.copyPixCode)
                                }
                            }
                            if (pay.status != "PAID" && pay.gatewayProvider != "ASAAS") {
                                FilledTonalButton(
                                    onClick = { onConfirmPaid(pay.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.markAsPaid)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePaymentDialog(
            strings = strings,
            clients = clients,
            onDismiss = { showCreateDialog = false },
            onSave = {
                onCreatePayment(it)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreatePaymentDialog(
    strings: AppStrings,
    clients: List<ClientRecord>,
    onDismiss: () -> Unit,
    onSave: (PaymentTransaction) -> Unit
) {
    var selectedClient by remember { mutableStateOf<ClientRecord?>(null) }
    var clientMenuExpanded by remember { mutableStateOf(false) }
    var desc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("2500.00") }
    var method by remember { mutableStateOf("PIX") }
    var gateway by remember { mutableStateOf("ASAAS") }

    val parsedAmount = InputValidators.parseCurrencyAmount(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newPayment) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(
                        onClick = { clientMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        enabled = clients.isNotEmpty()
                    ) {
                        Text(selectedClient?.companyName ?: strings.clientNameLabel)
                    }
                    DropdownMenu(
                        expanded = clientMenuExpanded,
                        onDismissRequest = { clientMenuExpanded = false }
                    ) {
                        clients.filter { it.active }.forEach { clientRecord ->
                            DropdownMenuItem(
                                text = { Text(clientRecord.companyName) },
                                onClick = {
                                    selectedClient = clientRecord
                                    clientMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(strings.descriptionLabel) }, singleLine = true)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = { Text(strings.amountLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = parsedAmount == null || parsedAmount <= 0.0,
                    singleLine = true
                )
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (if (gateway == "ASAAS") listOf("PIX", "BOLETO", "CREDIT_CARD") else listOf("PIX", "BOLETO", "CREDIT_CARD", "TRANSFER")).forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ASAAS", "CRM_ONLY").forEach { g ->
                        FilterChip(selected = gateway == g, onClick = { gateway = g }, label = { Text(g) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = parsedAmount ?: 0.0
                    onSave(
                        PaymentTransaction(
                            id = java.util.UUID.randomUUID().toString(),
                            clientId = selectedClient?.id.orEmpty(),
                            clientName = selectedClient?.companyName.orEmpty(),
                            description = desc.trim(),
                            amountBrl = value,
                            method = method,
                            gatewayProvider = gateway,
                            status = "PENDING",
                            dueDateEpochMs = System.currentTimeMillis() + 5 * 86_400_000L
                        )
                    )
                },
                enabled = selectedClient != null && desc.trim().length >= 2 && (parsedAmount ?: 0.0) > 0.0 &&
                    (gateway != "ASAAS" || method != "TRANSFER"),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.saveLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(strings.cancelLabel)
            }
        }
    )
}
