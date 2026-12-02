package br.com.gconta.crm.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.BrazilPhoneVisualTransformation
import br.com.gconta.crm.core.CepVisualTransformation
import br.com.gconta.crm.core.CnaeVisualTransformation
import br.com.gconta.crm.core.CnpjVisualTransformation
import br.com.gconta.crm.core.DateBrVisualTransformation
import br.com.gconta.crm.core.InputValidators
import br.com.gconta.crm.data.model.ClientRecord
import br.com.gconta.crm.ui.components.BentoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFiscalDossierSheet(
    client: ClientRecord,
    strings: AppStrings,
    formattedFee: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.fiscalDossierTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = client.companyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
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
                // 1. Receita Federal (RFB)
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.Business, strings.clientSectionCompany)
                    DossierLine(strings.cnpjLabel, InputValidators.formatCnpj(client.cnpj).ifBlank { "-" })
                    if (client.tradeName.isNotBlank()) DossierLine(strings.tradeNameLabel, client.tradeName)
                    DossierLine(strings.naturezaJuridicaLabel, client.naturezaJuridica.ifBlank { "-" })
                    DossierLine(strings.cnaePrincipalLabel, InputValidators.formatCnae(client.cnaePrincipal).ifBlank { "-" })
                    DossierLine(strings.inscricaoEstadualLabel, client.inscricaoEstadual.ifBlank { "Isento / N/A" })
                    DossierLine(strings.inscricaoMunicipalLabel, client.inscricaoMunicipal.ifBlank { "-" })
                    if (client.suframa.isNotBlank()) DossierLine(strings.suframaLabel, client.suframa)
                    DossierLine(strings.monthlyFeeLabel, formattedFee)
                    if (client.accountantOwner.isNotBlank()) DossierLine(strings.accountantOwnerLabel, client.accountantOwner)
                }

                // 2. EndereÃ§o Fiscal (SPED Reg. 0005)
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.LocationOn, strings.clientSectionAddress)
                    val addrLine = listOf(client.logradouro, client.numero, client.complemento)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    DossierLine(strings.logradouroLabel, addrLine.ifBlank { "-" })
                    DossierLine(strings.bairroLabel, client.bairro.ifBlank { "-" })
                    DossierLine(strings.cepLabel, InputValidators.formatCep(client.cep).ifBlank { "-" })
                    DossierLine(
                        strings.codigoMunicipioIbgeLabel,
                        "${client.codigoMunicipioIbge.ifBlank { "-" }} â€¢ UF: ${client.uf.ifBlank { "-" }}"
                    )
                }

                // 3. SPED / EFD / DCTFWeb
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.Badge, strings.clientSectionSped)
                    DossierLine(strings.regimeLabel, client.taxRegime)
                    DossierLine(strings.indAtivSpedLabel, if (client.indAtivSped == "0") "0 - Industrial / Equiparado" else "1 - Outros")
                    DossierLine(strings.codIncTribLabel, "${client.codIncTrib} â€¢ ${strings.perfilSpedLabel}: ${client.perfilSped}")
                    val obrList = buildList {
                        if (client.spedEcdObrigatorio) add("ECD")
                        if (client.spedEcfObrigatorio) add("ECF")
                        if (client.efdReinfObrigatorio) add("EFD-Reinf")
                        if (client.dctfWebAtivo) add("DCTFWeb")
                    }.joinToString(" â€¢ ").ifEmpty { "-" }
                    DossierLine(strings.spedObligationsSummary, obrList)
                }

                // 4. eSocial & Certificado Digital
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DossierSectionTitle(Icons.Filled.VerifiedUser, strings.clientSectionEsocial)
                    DossierLine(strings.classTribEsocialLabel, client.classTribEsocial.ifBlank { "-" })
                    DossierLine(strings.fpasCodeLabel, "${client.fpasCode.ifBlank { "-" }} â€¢ Terc: ${client.codigoTerceiros.ifBlank { "-" }}")
                    DossierLine("RAT / FAP", "${client.ratAliquota}% â€¢ FAP ${client.fapFator}")
                    DossierLine(strings.desoneracaoFolhaLabel, if (client.indDesoneracaoFolha) "Sim (CPRB)" else "NÃ£o")
                    DossierLine(
                        strings.certificadoTipoLabel,
                        "${client.certificadoTipo} (${client.certificadoValidade.ifBlank { "-" }})"
                    )
                    if (client.notes.isNotBlank()) DossierLine(strings.notesLabel, client.notes)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dossier_edit_client_button")
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.editLabel)
                }
            }
        }
    }
}

@Composable
private fun DossierSectionTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DossierLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.46f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.54f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientFiscalFormSheet(
    strings: AppStrings,
    initialClient: ClientRecord?,
    onDismiss: () -> Unit,
    onSave: (ClientRecord) -> Unit
) {
    val isEditing = initialClient != null
    val cnpjMask = remember { CnpjVisualTransformation() }
    val phoneMask = remember { BrazilPhoneVisualTransformation() }
    val cnaeMask = remember { CnaeVisualTransformation() }
    val cepMask = remember { CepVisualTransformation() }
    val dateMask = remember { DateBrVisualTransformation() }

    var activeSection by remember { mutableIntStateOf(0) }

    // Section 0: RFB & Contato
    var companyName by remember(initialClient) { mutableStateOf(initialClient?.companyName.orEmpty()) }
    var tradeName by remember(initialClient) { mutableStateOf(initialClient?.tradeName.orEmpty()) }
    var cnpjDigits by remember(initialClient) {
        mutableStateOf(initialClient?.cnpj?.filter { it.isDigit() }?.take(14).orEmpty())
    }
    var naturezaJuridica by remember(initialClient) { mutableStateOf(initialClient?.naturezaJuridica?.ifBlank { "206-2" } ?: "206-2") }
    var cnaeDigits by remember(initialClient) {
        mutableStateOf(initialClient?.cnaePrincipal?.filter { it.isDigit() }?.take(7).orEmpty())
    }
    var inscricaoEstadual by remember(initialClient) { mutableStateOf(initialClient?.inscricaoEstadual.orEmpty()) }
    var inscricaoMunicipal by remember(initialClient) { mutableStateOf(initialClient?.inscricaoMunicipal.orEmpty()) }
    var suframa by remember(initialClient) { mutableStateOf(initialClient?.suframa.orEmpty()) }
    var email by remember(initialClient) { mutableStateOf(initialClient?.email.orEmpty()) }
    var phoneDigits by remember(initialClient) {
        mutableStateOf(initialClient?.phone?.filter { it.isDigit() }?.take(11).orEmpty())
    }
    var owner by remember(initialClient) { mutableStateOf(initialClient?.accountantOwner.orEmpty()) }
    var feeText by remember(initialClient) {
        mutableStateOf(
            if (initialClient != null && initialClient.monthlyFeeBrl > 0.0) {
                initialClient.monthlyFeeBrl.toString()
            } else {
                "1800.00"
            }
        )
    }

    // Section 1: EndereÃ§o Fiscal (SPED Reg. 0005 / IBGE)
    var cepDigits by remember(initialClient) {
        mutableStateOf(initialClient?.cep?.filter { it.isDigit() }?.take(8).orEmpty())
    }
    var logradouro by remember(initialClient) { mutableStateOf(initialClient?.logradouro.orEmpty()) }
    var numero by remember(initialClient) { mutableStateOf(initialClient?.numero.orEmpty()) }
    var complemento by remember(initialClient) { mutableStateOf(initialClient?.complemento.orEmpty()) }
    var bairro by remember(initialClient) { mutableStateOf(initialClient?.bairro.orEmpty()) }
    var ibgeDigits by remember(initialClient) {
        mutableStateOf(initialClient?.codigoMunicipioIbge?.filter { it.isDigit() }?.take(7).orEmpty())
    }
    var uf by remember(initialClient) { mutableStateOf(initialClient?.uf?.ifBlank { "DF" } ?: "DF") }

    // Section 2: SPED / EFD / DCTFWeb
    var regime by remember(initialClient) { mutableStateOf(initialClient?.taxRegime ?: "SIMPLES") }
    var indAtivSped by remember(initialClient) { mutableStateOf(initialClient?.indAtivSped ?: "1") }
    var codIncTrib by remember(initialClient) { mutableStateOf(initialClient?.codIncTrib ?: "2") }
    var perfilSped by remember(initialClient) { mutableStateOf(initialClient?.perfilSped ?: "A") }
    var spedEcd by remember(initialClient) { mutableStateOf(initialClient?.spedEcdObrigatorio ?: false) }
    var spedEcf by remember(initialClient) { mutableStateOf(initialClient?.spedEcfObrigatorio ?: true) }
    var efdReinf by remember(initialClient) { mutableStateOf(initialClient?.efdReinfObrigatorio ?: true) }
    var dctfWeb by remember(initialClient) { mutableStateOf(initialClient?.dctfWebAtivo ?: true) }

    // Section 3: eSocial & Certificado Digital
    var classTribEsocial by remember(initialClient) { mutableStateOf(initialClient?.classTribEsocial?.ifBlank { "01" } ?: "01") }
    var fpasDigits by remember(initialClient) {
        mutableStateOf(initialClient?.fpasCode?.filter { it.isDigit() }?.take(3)?.ifBlank { "515" } ?: "515")
    }
    var terceirosDigits by remember(initialClient) {
        mutableStateOf(initialClient?.codigoTerceiros?.filter { it.isDigit() }?.take(4)?.ifBlank { "0115" } ?: "0115")
    }
    var ratText by remember(initialClient) { mutableStateOf((initialClient?.ratAliquota ?: 1.0).toString()) }
    var fapText by remember(initialClient) { mutableStateOf((initialClient?.fapFator ?: 1.0).toString()) }
    var desoneracaoFolha by remember(initialClient) { mutableStateOf(initialClient?.indDesoneracaoFolha ?: false) }
    var certificadoTipo by remember(initialClient) { mutableStateOf(initialClient?.certificadoTipo ?: "A1_PFX") }
    var certValidDigits by remember(initialClient) {
        mutableStateOf(initialClient?.certificadoValidade?.filter { it.isDigit() }?.take(8).orEmpty())
    }
    var active by remember(initialClient) { mutableStateOf(initialClient?.active ?: true) }
    var notes by remember(initialClient) { mutableStateOf(initialClient?.notes.orEmpty()) }

    var attemptedSubmit by remember { mutableStateOf(false) }

    // Validators across all sections
    val companyValid = InputValidators.isValidCompanyName(companyName)
    val cnpjValid = InputValidators.isValidCnpj(cnpjDigits, allowBlank = false)
    val cnaeValid = InputValidators.isValidCnae(cnaeDigits, allowBlank = true)
    val emailValid = InputValidators.isValidEmail(email, allowBlank = true)
    val phoneValid = InputValidators.isValidPhone(phoneDigits, allowBlank = true)
    val parsedFee = InputValidators.parseCurrencyAmount(feeText)
    val feeValid = parsedFee != null

    val cepValid = InputValidators.isValidCep(cepDigits, allowBlank = true)
    val ibgeValid = InputValidators.isValidIbgeCode(ibgeDigits, allowBlank = true)
    val ufValid = InputValidators.isValidUf(uf, allowBlank = true)

    val fpasValid = InputValidators.isValidFpas(fpasDigits, allowBlank = true)
    val terceirosValid = InputValidators.isValidTerceiros(terceirosDigits, allowBlank = true)
    val parsedRat = InputValidators.parseCurrencyAmount(ratText)?.takeIf { it in 0.0..10.0 }
    val parsedFap = InputValidators.parseFapFator(fapText)
    val certDateValid = InputValidators.isValidDateBr(certValidDigits, allowBlank = true)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEditing) strings.editClient else strings.newClient,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.clientsExclusiveSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = strings.cancelLabel)
                }
            }

            Spacer(Modifier.height(8.dp))

            // 4-Section Pill Navigator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "1. RFB",
                    "2. EndereÃ§o/IBGE",
                    "3. SPED/Fiscal",
                    "4. eSocial/Cert."
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeSection == idx,
                        onClick = { activeSection = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("client_form_section_$idx")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeSection) {
                    0 -> {
                        Text(strings.clientSectionCompany, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = companyName,
                            onValueChange = { companyName = it.take(120) },
                            label = { Text("${strings.companyNameLabel} *") },
                            isError = attemptedSubmit && !companyValid,
                            supportingText = if (attemptedSubmit && !companyValid) {
                                { Text(strings.validationCompanyRequired) }
                            } else null,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("client_company_name_input")
                        )
                        OutlinedTextField(
                            value = tradeName,
                            onValueChange = { tradeName = it.take(120) },
                            label = { Text("${strings.tradeNameLabel} (${strings.optionalLabel})") },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cnpjDigits,
                            onValueChange = { cnpjDigits = it.filter { ch -> ch.isDigit() }.take(14) },
                            label = { Text("${strings.cnpjLabel} *") },
                            placeholder = { Text("00.000.000/0000-00") },
                            visualTransformation = cnpjMask,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = attemptedSubmit && !cnpjValid,
                            supportingText = if (attemptedSubmit && !cnpjValid) {
                                { Text(strings.validationCnpjInvalid) }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("client_cnpj_input")
                        )
                        Text(strings.naturezaJuridicaLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("206-2" to "206-2 LTDA", "230-5" to "230-5 SLU", "213-5" to "213-5 EI", "205-4" to "205-4 S/A").forEach { (code, lbl) ->
                                FilterChip(
                                    selected = naturezaJuridica == code,
                                    onClick = { naturezaJuridica = code },
                                    label = { Text(lbl) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = cnaeDigits,
                                onValueChange = { cnaeDigits = it.filter { ch -> ch.isDigit() }.take(7) },
                                label = { Text(strings.cnaePrincipalLabel) },
                                placeholder = { Text("6920-6/01") },
                                visualTransformation = cnaeMask,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = attemptedSubmit && !cnaeValid,
                                supportingText = if (attemptedSubmit && !cnaeValid) {
                                    { Text(strings.validationCnaeInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_cnae_input")
                            )
                            OutlinedTextField(
                                value = inscricaoEstadual,
                                onValueChange = { inscricaoEstadual = it.take(24) },
                                label = { Text(strings.inscricaoEstadualLabel) },
                                placeholder = { Text("ISENTO") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inscricaoMunicipal,
                                onValueChange = { inscricaoMunicipal = it.take(24) },
                                label = { Text(strings.inscricaoMunicipalLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = suframa,
                                onValueChange = { suframa = it.take(20) },
                                label = { Text(strings.suframaLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.take(120) },
                            label = { Text(strings.emailLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = attemptedSubmit && !emailValid,
                            supportingText = if (attemptedSubmit && !emailValid) {
                                { Text(strings.validationEmailInvalid) }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("client_email_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = phoneDigits,
                                onValueChange = { phoneDigits = it.filter { ch -> ch.isDigit() }.take(11) },
                                label = { Text(strings.phoneLabel) },
                                placeholder = { Text("(61) 99999-9999") },
                                visualTransformation = phoneMask,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                isError = attemptedSubmit && !phoneValid,
                                supportingText = if (attemptedSubmit && !phoneValid) {
                                    { Text(strings.validationPhoneInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_phone_input")
                            )
                            OutlinedTextField(
                                value = feeText,
                                onValueChange = { feeText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(12) },
                                label = { Text(strings.monthlyFeeLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = attemptedSubmit && !feeValid,
                                supportingText = if (attemptedSubmit && !feeValid) {
                                    { Text(strings.validationFeeInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_fee_input")
                            )
                        }
                        OutlinedTextField(
                            value = owner,
                            onValueChange = { owner = it.take(80) },
                            label = { Text(strings.accountantOwnerLabel) },
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    1 -> {
                        Text(strings.clientSectionAddress, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = cepDigits,
                                onValueChange = { cepDigits = it.filter { ch -> ch.isDigit() }.take(8) },
                                label = { Text(strings.cepLabel) },
                                placeholder = { Text("70040-010") },
                                visualTransformation = cepMask,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = attemptedSubmit && !cepValid,
                                supportingText = if (attemptedSubmit && !cepValid) {
                                    { Text(strings.validationCepInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_cep_input")
                            )
                            OutlinedTextField(
                                value = uf,
                                onValueChange = { uf = it.filter { ch -> ch.isLetter() }.uppercase().take(2) },
                                label = { Text(strings.ufLabel) },
                                placeholder = { Text("DF") },
                                isError = attemptedSubmit && !ufValid,
                                supportingText = if (attemptedSubmit && !ufValid) {
                                    { Text(strings.validationUfInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(0.6f)
                                    .testTag("client_uf_input")
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("DF", "SP", "RJ", "MG", "GO", "PR", "SC", "RS", "BA").forEach { st ->
                                FilterChip(
                                    selected = uf.equals(st, ignoreCase = true),
                                    onClick = { uf = st },
                                    label = { Text(st) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = logradouro,
                            onValueChange = { logradouro = it.take(120) },
                            label = { Text(strings.logradouroLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = numero,
                                onValueChange = { numero = it.take(16) },
                                label = { Text(strings.numeroLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(0.7f)
                            )
                            OutlinedTextField(
                                value = complemento,
                                onValueChange = { complemento = it.take(60) },
                                label = { Text(strings.complementoLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = bairro,
                                onValueChange = { bairro = it.take(60) },
                                label = { Text(strings.bairroLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = ibgeDigits,
                                onValueChange = { ibgeDigits = it.filter { ch -> ch.isDigit() }.take(7) },
                                label = { Text(strings.codigoMunicipioIbgeLabel) },
                                placeholder = { Text("5300108") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = attemptedSubmit && !ibgeValid,
                                supportingText = if (attemptedSubmit && !ibgeValid) {
                                    { Text(strings.validationIbgeInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_ibge_input")
                            )
                        }
                    }

                    2 -> {
                        Text(strings.clientSectionSped, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(strings.regimeLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("SIMPLES", "PRESUMIDO", "REAL", "MEI").forEach { item ->
                                FilterChip(
                                    selected = regime == item,
                                    onClick = { regime = item },
                                    label = { Text(item) },
                                    modifier = Modifier.testTag("form_regime_$item")
                                )
                            }
                        }

                        Text(strings.indAtivSpedLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = indAtivSped == "0",
                                onClick = { indAtivSped = "0" },
                                label = { Text("0 - Industrial") }
                            )
                            FilterChip(
                                selected = indAtivSped == "1",
                                onClick = { indAtivSped = "1" },
                                label = { Text("1 - Outros") }
                            )
                        }

                        Text(strings.codIncTribLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("1" to "1 - NÃ£o-Cumulativo", "2" to "2 - Cumulativo", "3" to "3 - Ambos").forEach { (code, lbl) ->
                                FilterChip(
                                    selected = codIncTrib == code,
                                    onClick = { codIncTrib = code },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        Text(strings.perfilSpedLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("A", "B", "C").forEach { p ->
                                FilterChip(
                                    selected = perfilSped == p,
                                    onClick = { perfilSped = p },
                                    label = { Text("Perfil $p") }
                                )
                            }
                        }

                        ToggleRow(strings.spedEcdLabel, spedEcd) { spedEcd = it }
                        ToggleRow(strings.spedEcfLabel, spedEcf) { spedEcf = it }
                        ToggleRow(strings.efdReinfLabel, efdReinf) { efdReinf = it }
                        ToggleRow(strings.dctfWebLabel, dctfWeb) { dctfWeb = it }
                    }

                    else -> {
                        Text(strings.clientSectionEsocial, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(strings.classTribEsocialLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "01" to "01 Simples Trib.",
                                "02" to "02 Simples Exc.",
                                "04" to "04 MEI",
                                "80" to "80 Entidade",
                                "99" to "99 Demais"
                            ).forEach { (code, lbl) ->
                                FilterChip(
                                    selected = classTribEsocial == code,
                                    onClick = { classTribEsocial = code },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = fpasDigits,
                                onValueChange = { fpasDigits = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text(strings.fpasCodeLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = attemptedSubmit && !fpasValid,
                                supportingText = if (attemptedSubmit && !fpasValid) {
                                    { Text(strings.validationFpasInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_fpas_input")
                            )
                            OutlinedTextField(
                                value = terceirosDigits,
                                onValueChange = { terceirosDigits = it.filter { ch -> ch.isDigit() }.take(4) },
                                label = { Text(strings.codigoTerceirosLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                isError = attemptedSubmit && !terceirosValid,
                                supportingText = if (attemptedSubmit && !terceirosValid) {
                                    { Text(strings.validationTerceirosInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ratText,
                                onValueChange = { ratText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(5) },
                                label = { Text(strings.ratAliquotaLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = attemptedSubmit && parsedRat == null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = fapText,
                                onValueChange = { fapText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(6) },
                                label = { Text(strings.fapFatorLabel) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                isError = attemptedSubmit && parsedFap == null,
                                supportingText = if (attemptedSubmit && parsedFap == null) {
                                    { Text(strings.validationFapInvalid) }
                                } else null,
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("client_fap_input")
                            )
                        }

                        ToggleRow(strings.desoneracaoFolhaLabel, desoneracaoFolha) { desoneracaoFolha = it }

                        Text(strings.certificadoTipoLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("A1_PFX" to "e-CNPJ A1", "A3_TOKEN" to "e-CNPJ A3", "PROCURACAO_ECAC" to "Proc. e-CAC", "NENHUM" to "Nenhum").forEach { (code, lbl) ->
                                FilterChip(
                                    selected = certificadoTipo == code,
                                    onClick = { certificadoTipo = code },
                                    label = { Text(lbl) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = certValidDigits,
                            onValueChange = { certValidDigits = it.filter { ch -> ch.isDigit() }.take(8) },
                            label = { Text(strings.certificadoValidadeLabel) },
                            placeholder = { Text("31/12/2026") },
                            visualTransformation = dateMask,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            isError = attemptedSubmit && !certDateValid,
                            supportingText = if (attemptedSubmit && !certDateValid) {
                                { Text(strings.validationCertDateInvalid) }
                            } else null,
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        ToggleRow(strings.userActiveLabel, active) { active = it }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it.take(400) },
                            label = { Text(strings.notesLabel) },
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        attemptedSubmit = true
                        val section0Ok = companyValid && cnpjValid && cnaeValid && emailValid && phoneValid && feeValid
                        val section1Ok = cepValid && ibgeValid && ufValid
                        val section3Ok = fpasValid && terceirosValid && parsedRat != null && parsedFap != null && certDateValid

                        when {
                            !section0Ok -> activeSection = 0
                            !section1Ok -> activeSection = 1
                            !section3Ok -> activeSection = 3
                            else -> {
                                val base = initialClient ?: ClientRecord()
                                onSave(
                                    base.copy(
                                        companyName = companyName.trim(),
                                        tradeName = tradeName.trim(),
                                        cnpj = InputValidators.formatCnpj(cnpjDigits),
                                        naturezaJuridica = naturezaJuridica.trim(),
                                        cnaePrincipal = InputValidators.formatCnae(cnaeDigits),
                                        inscricaoEstadual = inscricaoEstadual.trim(),
                                        inscricaoMunicipal = inscricaoMunicipal.trim(),
                                        suframa = suframa.trim(),
                                        cep = InputValidators.formatCep(cepDigits),
                                        logradouro = logradouro.trim(),
                                        numero = numero.trim(),
                                        complemento = complemento.trim(),
                                        bairro = bairro.trim(),
                                        codigoMunicipioIbge = ibgeDigits.trim(),
                                        uf = uf.trim().uppercase(),
                                        email = email.trim(),
                                        phone = InputValidators.formatPhone(phoneDigits),
                                        taxRegime = regime,
                                        indAtivSped = indAtivSped,
                                        codIncTrib = codIncTrib,
                                        perfilSped = perfilSped,
                                        spedEcdObrigatorio = spedEcd,
                                        spedEcfObrigatorio = spedEcf,
                                        efdReinfObrigatorio = efdReinf,
                                        dctfWebAtivo = dctfWeb,
                                        classTribEsocial = classTribEsocial.trim(),
                                        fpasCode = fpasDigits.trim(),
                                        codigoTerceiros = terceirosDigits.trim(),
                                        ratAliquota = parsedRat ?: 1.0,
                                        fapFator = parsedFap ?: 1.0,
                                        indDesoneracaoFolha = desoneracaoFolha,
                                        certificadoTipo = certificadoTipo,
                                        certificadoValidade = InputValidators.formatDateBr(certValidDigits),
                                        accountantOwner = owner.trim(),
                                        monthlyFeeBrl = parsedFee ?: 0.0,
                                        active = active,
                                        notes = notes.trim()
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("save_client_button")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.saveLabel)
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
