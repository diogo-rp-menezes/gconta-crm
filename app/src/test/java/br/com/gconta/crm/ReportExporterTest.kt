package br.com.gconta.crm

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.core.ExportFormat
import br.com.gconta.crm.core.FaqEntry
import br.com.gconta.crm.core.ReportExporter
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReportExporterTest {

    private val strings: AppStrings = object : AppStrings {
        override val langCode = "pt"
        override val appTitle = "GConta CRM"
        override val appSubtitle = "Test"
        override val signInTitle = "Sign In"
        override val signInSubtitle = "Sub"
        override val signInWithGoogle = "Google"
        override val privacyNotice = "Privacy"
        override val navDashboard = "Dashboard"
        override val navWorkspace = "Workspace"
        override val navPayments = "Pagamentos"
        override val navSupport = "Suporte"
        override val navAdmin = "Admin"
        override val navSecurity = "Seguranca"
        override val tabClients = "Clientes"
        override val tabRequests = "Solicitacoes"
        override val tabDeadlines = "Prazos"
        override val tabDocuments = "Documentos"
        override val tabComms = "Comunicacoes"
        override val kpiSummary = "Resumo"
        override val activeRequests = "Ativos"
        override val urgentAlerts = "Urgentes"
        override val monthlyRevenue = "Receita"
        override val slaCompliance = "SLA"
        override val processDistribution = "Distribuicao"
        override val monthlyObligationsChart = "Obrigacoes"
        override val exportMonthlyReport = "Exportar Mensal"
        override val exportPdf = "PDF"
        override val exportCsv = "CSV"
        override val exportExcel = "Excel"
        override val sendPushAlert = "Push"
        override val pushSentToast = "Enviado"
        override val notifChannelName = "Canal"
        override val notifChannelDesc = "Desc"
        override val searchPlaceholder = "Buscar"
        override val filterAll = "Todos"
        override val statusPending = "Pendente"
        override val statusInProgress = "Andamento"
        override val statusAwaitingDocs = "Docs"
        override val statusCompleted = "Concluido"
        override val paid = "Pago"
        override val pending = "Pendente"
        override val newRequest = "Nova"
        override val newDeadline = "Novo Prazo"
        override val newDocument = "Novo Doc"
        override val newCommunication = "Nova Comunicacao"
        override val newPayment = "Novo Pagamento"
        override val attachFromDrive = "Drive"
        override val linkGoogleDrive = "Link"
        override val openDriveFile = "Abrir"
        override val generatePix = "PIX"
        override val copyPixCode = "Copiar"
        override val pixCopied = "Copiado"
        override val markAsPaid = "Pagar"
        override val markFiled = "Entregar"
        override val advanceStatus = "Avancar"
        override val gatewayStatusTitle = "Gateway"
        override val gatewayConfigured = "Config"
        override val gatewayMissingKey = "Falta chave"
        override val paymentRecordedLocally = "Local"
        override val asaasChargeCreated = "Criado"
        override val openPaymentInvoice = "Fatura"
        override val aiBotTitle = "IA"
        override val aiBotSubtitle = "Sub IA"
        override val aiPromptHint = "Pergunte"
        override val aiWelcomeMsg = "Bem vindo"
        override val aiQuickPrompts = listOf("p1", "p2")
        override val clearChatLabel = "Limpar"
        override val faqTitle = "FAQ"
        override val faqSearchHint = "Buscar FAQ"
        override val askAiAboutFaq = "Perguntar IA"
        override val adminAnalyticsTitle = "Admin"
        override val adminPerformanceMetrics = "Metricas"
        override val adminActivityReportTitle = "Atividade"
        override val exportAdminPdf = "Admin PDF"
        override val exportAdminCsv = "Admin CSV"
        override val rbacTitle = "RBAC"
        override val rbacSearchHint = "Buscar RBAC"
        override val userActiveLabel = "Ativo"
        override val userSuspendedLabel = "Suspenso"
        override val rbacMatrixSummary = "Matrix"
        override val reportsModuleTitle = "Relatorios"
        override val periodAll = "Todos"
        override val period30Days = "30d"
        override val period7Days = "7d"
        override val reportPreviewTitle = "Preview"
        override val tapChartHint = "Toque"
        override val security2faTitle = "2FA"
        override val firebaseMfaSetupInfo = "Setup"
        override val firebaseMfaEnrollmentInfo = "Enroll"
        override val enable2fa = "Ativar"
        override val disable2fa = "Desativar"
        override val verify2faCode = "Verificar"
        override val enter6DigitCode = "6 digitos"
        override val totpCurrentPreview = "TOTP"
        override val totpSecretLabel = "Segredo"
        override val twoFactorChallengeTitle = "Desafio"
        override val twoFactorInvalidCode = "Invalido"
        override val copyOtpAuthUriLabel = "Copiar URI"
        override val otpCountdownLabel = "Contagem"
        override val rbacRestrictedTitle = "Restrito"
        override val rbacRestrictedBody = "Body"
        override val currentRoleLabel = "Role"
        override val accountSuspendedTitle = "Suspenso"
        override val accountSuspendedBody = "Body"
        override val lgpdTitle = "LGPD"
        override val lgpdConsentLabel = "Consent"
        override val auditTrailTitle = "Auditoria"
        override val preferencesTitle = "Preferencias"
        override val languageLabel = "Idioma"
        override val themeLabel = "Tema"
        override val themeSystem = "Sistema"
        override val themeLight = "Claro"
        override val themeDark = "Escuro"
        override val signOutLabel = "Sair"
        override val loadStarterTemplates = "Templates"
        override val emptyWorkspaceHint = "Vazio"
        override val saveLabel = "Salvar"
        override val cancelLabel = "Cancelar"
        override val clientNameLabel = "Cliente"
        override val cnpjLabel = "CNPJ"
        override val titleLabel = "Titulo"
        override val descriptionLabel = "Descricao"
        override val amountLabel = "Valor"
        override val categoryLabel = "Categoria"
        override val priorityLabel = "Prioridade"
        override val regimeLabel = "Regime"
        override val channelLabel = "Canal"
        override val driveUrlLabel = "Drive URL"
        override val obligationCodeLabel = "Codigo"
        override val newClient = "Novo Cliente"
        override val editClient = "Editar"
        override val deleteClient = "Excluir"
        override val confirmDeleteClient = "Confirmar"
        override val companyNameLabel = "Razao Social"
        override val tradeNameLabel = "Nome Fantasia"
        override val emailLabel = "Email"
        override val phoneLabel = "Telefone"
        override val accountantOwnerLabel = "Contador"
        override val monthlyFeeLabel = "Mensalidade"
        override val notesLabel = "Notas"
        override val clientInactiveLabel = "Inativo"
        override val pendingRequestsSummary = "Pendentes"
        override val upcomingDeadlinesSummary = "Proximos"
        override val activeClientsSummary = "Ativos"
        override val quickShortcutsTitle = "Atalhos"
        override val viewAllLabel = "Ver todos"
        override val editLabel = "Editar"
        override val deleteLabel = "Excluir"
        override val validationCompanyRequired = "Obrig"
        override val validationCnpjInvalid = "Invalido"
        override val validationEmailInvalid = "Email"
        override val validationPhoneInvalid = "Tel"
        override val validationFeeInvalid = "Taxa"
        override val clientSectionCompany = "Empresa"
        override val clientSectionContact = "Contato"
        override val clientSectionTax = "Fiscal"
        override val mrrLabel = "MRR"
        override val statusActiveOnly = "Ativos"
        override val statusInactiveOnly = "Inativos"
        override val optionalLabel = "Opcional"
        override val navClients = "Clientes"
        override val clientsExclusiveSubtitle = "Sub"
        override val clientsSearchHint = "Buscar"
        override val clientSectionAddress = "Endereco"
        override val clientSectionSped = "SPED"
        override val clientSectionEsocial = "ESocial"
        override val naturezaJuridicaLabel = "Nat Jur"
        override val cnaePrincipalLabel = "CNAE"
        override val inscricaoEstadualLabel = "IE"
        override val inscricaoMunicipalLabel = "IM"
        override val suframaLabel = "SUFRAMA"
        override val cepLabel = "CEP"
        override val logradouroLabel = "Logradouro"
        override val numeroLabel = "Numero"
        override val complementoLabel = "Complemento"
        override val bairroLabel = "Bairro"
        override val codigoMunicipioIbgeLabel = "IBGE"
        override val ufLabel = "UF"
        override val indAtivSpedLabel = "SPED"
        override val codIncTribLabel = "Trib"
        override val perfilSpedLabel = "Perfil"
        override val spedEcdLabel = "ECD"
        override val spedEcfLabel = "ECF"
        override val efdReinfLabel = "REINF"
        override val dctfWebLabel = "DCTF"
        override val classTribEsocialLabel = "Class"
        override val fpasCodeLabel = "FPAS"
        override val codigoTerceirosLabel = "Ter"
        override val ratAliquotaLabel = "RAT"
        override val fapFatorLabel = "FAP"
        override val desoneracaoFolhaLabel = "Deson"
        override val certificadoTipoLabel = "Cert"
        override val certificadoValidadeLabel = "Val"
        override val fiscalDossierTitle = "Dossie"
        override val spedObligationsSummary = "Resumo"
        override val viewFiscalDossierLabel = "Ver"
        override val filterSpedEcdOnly = "ECD"
        override val filterEfdReinfOnly = "REINF"
        override val filterDesoneracaoOnly = "Deson"
        override val validationCnaeInvalid = "CNAE"
        override val validationCepInvalid = "CEP"
        override val validationIbgeInvalid = "IBGE"
        override val validationUfInvalid = "UF"
        override val validationFpasInvalid = "FPAS"
        override val validationTerceirosInvalid = "Ter"
        override val validationFapInvalid = "FAP"
        override val validationCertDateInvalid = "Cert"
        override val navStaffDepartments = "Staff"
        override val staffDepartmentsSubtitle = "Sub"
        override val tabStaff = "Staff"
        override val tabDepartments = "Depts"
        override val newStaff = "Novo"
        override val editStaff = "Editar"
        override val deleteStaff = "Excluir"
        override val confirmDeleteStaff = "Conf"
        override val newDepartment = "Novo Depto"
        override val editDepartment = "Editar"
        override val deleteDepartment = "Excluir"
        override val confirmDeleteDepartment = "Conf"
        override val staffNameLabel = "Nome"
        override val fullNameLabel = "Nome Completo"
        override val departmentLabel = "Depto"
        override val departmentCodeLabel = "Codigo"
        override val crcNumberLabel = "CRC"
        override val roleTitleLabel = "Cargo"
        override val specialtyLabel = "Especialidade"
        override val slaHoursLabel = "SLA"
        override val managerLabel = "Gerente"
        override val resolutionNotesLabel = "Notas"
        override val directionLabel = "Direcao"
        override val linkedRequestLabel = "Req"
        override val selectClientLabel = "Cliente"
        override val selectStaffLabel = "Staff"
        override val selectDeptLabel = "Depto"
        override val editRequest = "Editar"
        override val confirmDeleteRequest = "Conf"
        override val editCommunication = "Editar"
        override val confirmDeleteCommunication = "Conf"
        override val statusLabel = "Status"
        override val dueDaysLabel = "Dias"
        override val manageTeamShortcut = "Time"
        override val avgSlaHoursLabel = "SLA Med"
        override val validationNameRequired = "Nome"
        override val validationDeptCodeInvalid = "Codigo"
        override val validationSlaInvalid = "SLA"
        override val dirOutbound = "Saida"
        override val dirInbound = "Entrada"
        override val dirInternal = "Interna"
        override val dashboardViewOverview = "Visao"
        override val dashboardViewMetrics = "Metricas"
        override val metricsScreenTitle = "Tela"
        override val resolvedByDeptTitle = "Depto"
        override val resolvedByDeptSubtitle = "Sub"
        override val taxDeadlinesStatusTitle = "Prazos"
        override val taxDeadlinesStatusSubtitle = "Sub"
        override val resolvedLabel = "Resolvido"
        override val openLabel = "Aberto"
        override val resolutionRateLabel = "Taxa"
        override val deadlineFiled = "Entregue"
        override val deadlineUpcoming = "Proximo"
        override val deadlineUrgent = "Urgente"
        override val deadlineOverdue = "Vencido"
        override val complianceIndexLabel = "Indice"
        override val unassignedDeptLabel = "Sem"
        override val noMetricsDataHint = "Sem dados"
        override val totalObligationsLabel = "Total"
        override val faqEntries: List<FaqEntry> = emptyList()
    }

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val requests = listOf(
        ClientRequest(
            id = "req_1",
            clientName = "Cliente A",
            title = "Abertura",
            category = "TAX",
            taxRegime = "SIMPLES",
            priority = "HIGH",
            status = "COMPLETED",
            dueDateEpochMs = 1700000000000L
        ),
        ClientRequest(
            id = "req_2",
            clientName = "Cliente B",
            title = "Fechamento",
            category = "ACCOUNTING",
            taxRegime = "REAL",
            priority = "MEDIUM",
            status = "PENDING",
            dueDateEpochMs = 0L
        )
    )

    private val deadlines = listOf(
        TaxDeadline(
            id = "td_1",
            clientName = "Cliente A",
            obligationCode = "DAS",
            description = "Mensal",
            dueDateEpochMs = 1700000000000L,
            amountBrl = 150.0,
            status = "FILED"
        ),
        TaxDeadline(
            id = "td_2",
            clientName = "Cliente B",
            obligationCode = "DCTF",
            description = "Anual",
            dueDateEpochMs = 1710000000000L,
            amountBrl = 500.0,
            status = "URGENT"
        )
    )

    private val payments = listOf(
        PaymentTransaction(
            id = "pt_1",
            clientName = "Cliente A",
            description = "Mensalidade",
            amountBrl = 1000.0,
            method = "PIX",
            gatewayProvider = "ASAAS",
            status = "PAID",
            dueDateEpochMs = 1700000000000L
        ),
        PaymentTransaction(
            id = "pt_2",
            clientName = "Cliente B",
            description = "Consultoria",
            amountBrl = 250.0,
            method = "BOLETO",
            gatewayProvider = "STRIPE",
            status = "PENDING",
            dueDateEpochMs = 0L
        )
    )

    @Test
    fun `generateMonthlyReportFile creates CSV file`() {
        val file = ReportExporter.generateMonthlyReportFile(
            context = context,
            format = ExportFormat.CSV,
            strings = strings,
            operatorEmail = "admin@gcontadf.com",
            requests = requests,
            deadlines = deadlines,
            payments = payments
        )
        assertNotNull(file)
        assertTrue(file.exists())
        assertTrue(file.name.endsWith(".csv"))
        val content = file.readText()
        assertTrue(content.contains("Section,Client"))
        assertTrue(content.contains("Cliente A"))
    }

    @Test
    fun `generateMonthlyReportFile creates Excel XML file`() {
        val file = ReportExporter.generateMonthlyReportFile(
            context = context,
            format = ExportFormat.EXCEL,
            strings = strings,
            operatorEmail = "admin@gcontadf.com",
            requests = requests,
            deadlines = deadlines,
            payments = payments
        )
        assertNotNull(file)
        assertTrue(file.exists())
        assertTrue(file.name.endsWith(".xls"))
        val content = file.readText()
        assertTrue(content.contains("Workbook"))
        assertTrue(content.contains("Cliente A"))
    }

    @Test
    fun `writeToUri copies file content`() {
        val source = File(context.cacheDir, "source_test.txt")
        source.writeText("conteudo de teste para uri")
        val targetUri = android.net.Uri.fromFile(File(context.cacheDir, "target_test.txt"))
        ReportExporter.writeToUri(context, source, targetUri)
        val target = File(context.cacheDir, "target_test.txt")
        assertTrue(target.exists())
        assertEquals("conteudo de teste para uri", target.readText())
        source.delete()
        target.delete()
    }

    @Test
    fun `csvRow escapes quotes`() {
        val file = ReportExporter.generateMonthlyReportFile(
            context = context,
            format = ExportFormat.CSV,
            strings = strings,
            operatorEmail = "admin@gcontadf.com",
            requests = requests,
            deadlines = deadlines,
            payments = payments
        )
        val content = file.readText()
        assertTrue(content.contains("\"Cliente A\""))
    }
}
