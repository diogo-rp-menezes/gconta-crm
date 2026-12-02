package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.CnpjVisualTransformation
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.CommunicationLog
import br.com.gconta.crm.data.model.DepartmentRecord
import br.com.gconta.crm.data.model.StaffMember
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestFormSheet(
    strings: AppStrings,
    initial: ClientRequest?,
    clients: List<ClientRecord>,
    staffMembers: List<StaffMember>,
    departments: List<DepartmentRecord>,
    onDismiss: () -> Unit,
    onSave: (ClientRequest) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cnpjMask = remember { CnpjVisualTransformation() }

    val initialDays = remember(initial) {
        if (initial != null && initial.dueDateEpochMs > 0L) {
            ((initial.dueDateEpochMs - System.currentTimeMillis()) / 86_400_000.0).roundToLong().toString()
        } else {
            "3"
        }
    }

    var clientId by remember(initial) { mutableStateOf(initial?.clientId.orEmpty()) }
    var clientName by remember(initial) { mutableStateOf(initial?.clientName.orEmpty()) }
    var cnpjDigits by remember(initial) { mutableStateOf(initial?.clientCnpj?.filter { it.isDigit() }.orEmpty()) }
    var departmentId by remember(initial) { mutableStateOf(initial?.departmentId.orEmpty()) }
    var departmentName by remember(initial) { mutableStateOf(initial?.departmentName.orEmpty()) }
    var staffId by remember(initial) { mutableStateOf(initial?.staffId.orEmpty()) }
    var staffName by remember(initial) {
        mutableStateOf(initial?.staffName?.ifBlank { initial.assignedTo }.orEmpty())
    }
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var resolutionNotes by remember(initial) { mutableStateOf(initial?.resolutionNotes.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category?.ifBlank { "TAX" } ?: "TAX") }
    var priority by remember(initial) { mutableStateOf(initial?.priority?.ifBlank { "HIGH" } ?: "HIGH") }
    var status by remember(initial) { mutableStateOf(initial?.status?.ifBlank { "PENDING" } ?: "PENDING") }
    var regime by remember(initial) { mutableStateOf(initial?.taxRegime?.ifBlank { "SIMPLES" } ?: "SIMPLES") }
    var daysUntil by remember(initial) { mutableStateOf(initialDays) }
    var attempted by remember { mutableStateOf(false) }

    val clientValid = InputValidators.isValidCompanyName(clientName)
    val cnpjValid = InputValidators.isValidCnpj(cnpjDigits, allowBlank = true)
    val titleValid = title.trim().length in 2..120

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) strings.newRequest else strings.editRequest,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }
            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Client Picker
                Text(strings.selectClientLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeClients = remember(clients) { clients.filter { it.active } }
                if (activeClients.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeClients.forEach { cli ->
                            FilterChip(
                                selected = clientId == cli.id || clientName.equals(cli.companyName, ignoreCase = true),
                                onClick = {
                                    clientId = cli.id
                                    clientName = cli.companyName
                                    cnpjDigits = cli.cnpj.filter { it.isDigit() }
                                    regime = cli.taxRegime
                                },
                                label = { Text(cli.tradeName.ifBlank { cli.companyName }) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = {
                        clientName = it.take(120)
                        val match = clients.firstOrNull { c -> c.companyName.equals(it.trim(), ignoreCase = true) }
                        clientId = match?.id.orEmpty()
                    },
                    label = { Text("${strings.clientNameLabel} *") },
                    isError = attempted && !clientValid,
                    supportingText = if (attempted && !clientValid) {
                        { Text(strings.validationCompanyRequired) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_form_client")
                )

                OutlinedTextField(
                    value = cnpjDigits,
                    onValueChange = { cnpjDigits = it.filter { ch -> ch.isDigit() }.take(14) },
                    label = { Text(strings.cnpjLabel) },
                    placeholder = { Text("00.000.000/0000-00") },
                    visualTransformation = cnpjMask,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = attempted && !cnpjValid,
                    supportingText = if (attempted && !cnpjValid) {
                        { Text(strings.validationCnpjInvalid) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. Department Picker
                Text(strings.selectDeptLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeDepts = remember(departments) { departments.filter { it.active } }
                if (activeDepts.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeDepts.forEach { dept ->
                            FilterChip(
                                selected = departmentId == dept.id || departmentName == dept.name,
                                onClick = {
                                    departmentId = dept.id
                                    departmentName = dept.name
                                },
                                label = { Text("${dept.code} â€¢ ${dept.name}") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = departmentName,
                    onValueChange = {
                        departmentName = it.take(100)
                        departmentId = departments.firstOrNull { d -> d.name.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text(strings.departmentLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 3. Staff Member Picker
                Text(strings.selectStaffLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeStaff = remember(staffMembers) { staffMembers.filter { it.active } }
                if (activeStaff.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeStaff.forEach { member ->
                            FilterChip(
                                selected = staffId == member.id || staffName.equals(member.fullName, ignoreCase = true),
                                onClick = {
                                    staffId = member.id
                                    staffName = member.fullName
                                    if (departmentName.isBlank() && member.departmentName.isNotBlank()) {
                                        departmentId = member.departmentId
                                        departmentName = member.departmentName
                                    }
                                },
                                label = { Text("${member.fullName} (${member.departmentName.ifBlank { member.specialty }})") }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = staffName,
                    onValueChange = {
                        staffName = it.take(120)
                        staffId = staffMembers.firstOrNull { s -> s.fullName.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text(strings.staffNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_form_staff")
                )

                // 4. Request Details
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("${strings.titleLabel} *") },
                    isError = attempted && !titleValid,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_form_title")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(1000) },
                    label = { Text(strings.descriptionLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = daysUntil,
                    onValueChange = { daysUntil = it.filter { ch -> ch.isDigit() || ch == '-' }.take(4) },
                    label = { Text(strings.dueDaysLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(strings.categoryLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("TAX", "PAYROLL", "ACCOUNTING", "CORPORATE", "CONSULTING").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }

                Text(strings.priorityLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("LOW", "MEDIUM", "HIGH", "URGENT").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }

                Text(strings.statusLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "PENDING" to strings.statusPending,
                        "IN_PROGRESS" to strings.statusInProgress,
                        "AWAITING_DOCS" to strings.statusAwaitingDocs,
                        "COMPLETED" to strings.statusCompleted
                    ).forEach { (st, lbl) ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(lbl) })
                    }
                }

                Text(strings.regimeLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SIMPLES", "PRESUMIDO", "REAL", "MEI").forEach { r ->
                        FilterChip(selected = regime == r, onClick = { regime = r }, label = { Text(r) })
                    }
                }

                OutlinedTextField(
                    value = resolutionNotes,
                    onValueChange = { resolutionNotes = it.take(1000) },
                    label = { Text(strings.resolutionNotesLabel) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request_form_resolution")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelLabel)
                }
                Button(
                    onClick = {
                        attempted = true
                        if (clientValid && cnpjValid && titleValid) {
                            val days = daysUntil.toLongOrNull() ?: 3L
                            val dueEpoch = System.currentTimeMillis() + days * 86_400_000L
                            val cleanStaff = staffName.trim()
                            onSave(
                                (initial ?: ClientRequest()).copy(
                                    clientId = clientId,
                                    clientName = clientName.trim(),
                                    clientCnpj = InputValidators.formatCnpj(cnpjDigits),
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = category,
                                    taxRegime = regime,
                                    priority = priority,
                                    status = status,
                                    assignedTo = cleanStaff,
                                    staffId = staffId,
                                    staffName = cleanStaff,
                                    departmentId = departmentId,
                                    departmentName = departmentName.trim(),
                                    resolutionNotes = resolutionNotes.trim(),
                                    dueDateEpochMs = dueEpoch
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("request_form_save")
                ) {
                    Text(strings.saveLabel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunicationFormSheet(
    strings: AppStrings,
    initial: CommunicationLog?,
    prefillRequest: ClientRequest?,
    clients: List<ClientRecord>,
    staffMembers: List<StaffMember>,
    departments: List<DepartmentRecord>,
    requests: List<ClientRequest>,
    onDismiss: () -> Unit,
    onSave: (CommunicationLog) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var clientId by remember(initial, prefillRequest) {
        mutableStateOf(initial?.clientId ?: prefillRequest?.clientId.orEmpty())
    }
    var clientName by remember(initial, prefillRequest) {
        mutableStateOf(initial?.clientName ?: prefillRequest?.clientName.orEmpty())
    }
    var staffId by remember(initial, prefillRequest) {
        mutableStateOf(initial?.staffId ?: prefillRequest?.staffId.orEmpty())
    }
    var staffName by remember(initial, prefillRequest) {
        mutableStateOf(
            initial?.staffName?.ifBlank { "" }
                ?: prefillRequest?.staffName?.ifBlank { prefillRequest.assignedTo }.orEmpty()
        )
    }
    var departmentId by remember(initial, prefillRequest) {
        mutableStateOf(initial?.departmentId ?: prefillRequest?.departmentId.orEmpty())
    }
    var departmentName by remember(initial, prefillRequest) {
        mutableStateOf(initial?.departmentName ?: prefillRequest?.departmentName.orEmpty())
    }
    var requestId by remember(initial, prefillRequest) {
        mutableStateOf(initial?.requestId ?: prefillRequest?.id.orEmpty())
    }
    var requestTitle by remember(initial, prefillRequest) {
        mutableStateOf(initial?.requestTitle ?: prefillRequest?.title.orEmpty())
    }
    var channel by remember(initial) { mutableStateOf(initial?.channel?.ifBlank { "WHATSAPP" } ?: "WHATSAPP") }
    var direction by remember(initial) { mutableStateOf(initial?.direction?.ifBlank { "OUTBOUND" } ?: "OUTBOUND") }
    var subject by remember(initial, prefillRequest) {
        mutableStateOf(
            initial?.subject ?: prefillRequest?.let { "Atendimento: ${it.title}" }.orEmpty()
        )
    }
    var summary by remember(initial) { mutableStateOf(initial?.summary.orEmpty()) }
    var attempted by remember { mutableStateOf(false) }

    val clientValid = clientName.trim().length >= 2
    val subjectValid = subject.trim().length in 2..150
    val summaryValid = summary.trim().length in 2..1000

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) strings.newCommunication else strings.editCommunication,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }
            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Staff Member
                Text(strings.selectStaffLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeStaff = remember(staffMembers) { staffMembers.filter { it.active } }
                if (activeStaff.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeStaff.forEach { member ->
                            FilterChip(
                                selected = staffId == member.id || staffName.equals(member.fullName, ignoreCase = true),
                                onClick = {
                                    staffId = member.id
                                    staffName = member.fullName
                                    if (departmentName.isBlank() && member.departmentName.isNotBlank()) {
                                        departmentId = member.departmentId
                                        departmentName = member.departmentName
                                    }
                                },
                                label = { Text(member.fullName) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = staffName,
                    onValueChange = {
                        staffName = it.take(120)
                        staffId = staffMembers.firstOrNull { s -> s.fullName.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text(strings.staffNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comm_form_staff")
                )

                // 2. Client
                Text(strings.selectClientLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeClients = remember(clients) { clients.filter { it.active } }
                if (activeClients.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeClients.forEach { cli ->
                            FilterChip(
                                selected = clientId == cli.id || clientName.equals(cli.companyName, ignoreCase = true),
                                onClick = {
                                    clientId = cli.id
                                    clientName = cli.companyName
                                },
                                label = { Text(cli.tradeName.ifBlank { cli.companyName }) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = clientName,
                    onValueChange = {
                        clientName = it.take(120)
                        clientId = clients.firstOrNull { c -> c.companyName.equals(it.trim(), ignoreCase = true) }?.id.orEmpty()
                    },
                    label = { Text("${strings.clientNameLabel} *") },
                    isError = attempted && !clientValid,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comm_form_client")
                )

                // 3. Department
                Text(strings.selectDeptLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                val activeDepts = remember(departments) { departments.filter { it.active } }
                if (activeDepts.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeDepts.forEach { dept ->
                            FilterChip(
                                selected = departmentId == dept.id || departmentName == dept.name,
                                onClick = {
                                    departmentId = dept.id
                                    departmentName = dept.name
                                },
                                label = { Text("${dept.code} â€¢ ${dept.name}") }
                            )
                        }
                    }
                }

                // 4. Optional Linked Request
                val clientRequests = remember(requests, clientName) {
                    if (clientName.isBlank()) requests
                    else requests.filter { it.clientName.equals(clientName.trim(), ignoreCase = true) }
                }
                if (clientRequests.isNotEmpty()) {
                    Text("${strings.linkedRequestLabel} (${strings.optionalLabel})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        clientRequests.forEach { req ->
                            FilterChip(
                                selected = requestId == req.id,
                                onClick = {
                                    if (requestId == req.id) {
                                        requestId = ""
                                        requestTitle = ""
                                    } else {
                                        requestId = req.id
                                        requestTitle = req.title
                                    }
                                },
                                label = { Text(req.title) }
                            )
                        }
                    }
                }

                // 5. Channel & Direction
                Text(strings.channelLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("WHATSAPP", "EMAIL", "PHONE", "PORTAL").forEach { ch ->
                        FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(ch) })
                    }
                }

                Text(strings.directionLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "OUTBOUND" to strings.dirOutbound,
                        "INBOUND" to strings.dirInbound,
                        "INTERNAL" to strings.dirInternal
                    ).forEach { (dir, lbl) ->
                        FilterChip(selected = direction == dir, onClick = { direction = dir }, label = { Text(lbl) })
                    }
                }

                // 6. Subject & Summary
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it.take(150) },
                    label = { Text("${strings.titleLabel} *") },
                    isError = attempted && !subjectValid,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comm_form_subject")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it.take(1000) },
                    label = { Text("${strings.descriptionLabel} *") },
                    isError = attempted && !summaryValid,
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comm_form_summary")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(strings.cancelLabel)
                }
                Button(
                    onClick = {
                        attempted = true
                        if (clientValid && subjectValid && summaryValid) {
                            onSave(
                                (initial ?: CommunicationLog()).copy(
                                    clientId = clientId,
                                    clientName = clientName.trim(),
                                    staffId = staffId,
                                    staffName = staffName.trim(),
                                    departmentId = departmentId,
                                    departmentName = departmentName.trim(),
                                    channel = channel,
                                    direction = direction,
                                    subject = subject.trim(),
                                    summary = summary.trim(),
                                    requestId = requestId,
                                    requestTitle = requestTitle.trim()
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("comm_form_save")
                ) {
                    Text(strings.saveLabel)
                }
            }
        }
    }
}
