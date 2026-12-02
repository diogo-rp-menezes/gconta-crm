package br.com.gconta.crm.core

import androidx.compose.runtime.Immutable

data class FaqEntry(
    val id: String,
    val category: String,
    val question: String,
    val answer: String
)

@Immutable
interface AppStrings {
    val langCode: String
    val appTitle: String
    val appSubtitle: String
    val signInTitle: String
    val signInSubtitle: String
    val signInWithGoogle: String
    val privacyNotice: String
    val navDashboard: String
    val navWorkspace: String
    val navPayments: String
    val navSupport: String
    val navAdmin: String
    val navSecurity: String
    val tabClients: String
    val tabRequests: String
    val tabDeadlines: String
    val tabDocuments: String
    val tabComms: String
    val kpiSummary: String
    val activeRequests: String
    val urgentAlerts: String
    val monthlyRevenue: String
    val slaCompliance: String
    val processDistribution: String
    val monthlyObligationsChart: String
    val exportMonthlyReport: String
    val exportPdf: String
    val exportCsv: String
    val exportExcel: String
    val sendPushAlert: String
    val pushSentToast: String
    val notifChannelName: String
    val notifChannelDesc: String
    val searchPlaceholder: String
    val filterAll: String
    val statusPending: String
    val statusInProgress: String
    val statusAwaitingDocs: String
    val statusCompleted: String
    val paid: String
    val pending: String
    val newRequest: String
    val newDeadline: String
    val newDocument: String
    val newCommunication: String
    val newPayment: String
    val attachFromDrive: String
    val linkGoogleDrive: String
    val openDriveFile: String
    val generatePix: String
    val copyPixCode: String
    val pixCopied: String
    val markAsPaid: String
    val markFiled: String
    val advanceStatus: String
    val gatewayStatusTitle: String
    val gatewayConfigured: String
    val gatewayMissingKey: String
    val paymentRecordedLocally: String
    val asaasChargeCreated: String
    val openPaymentInvoice: String
    val aiBotTitle: String
    val aiBotSubtitle: String
    val aiPromptHint: String
    val aiWelcomeMsg: String
    val aiQuickPrompts: List<String>
    val clearChatLabel: String
    val faqTitle: String
    val faqSearchHint: String
    val askAiAboutFaq: String
    val adminAnalyticsTitle: String
    val adminPerformanceMetrics: String
    val adminActivityReportTitle: String
    val exportAdminPdf: String
    val exportAdminCsv: String
    val rbacTitle: String
    val rbacSearchHint: String
    val userActiveLabel: String
    val userSuspendedLabel: String
    val rbacMatrixSummary: String
    val reportsModuleTitle: String
    val periodAll: String
    val period30Days: String
    val period7Days: String
    val reportPreviewTitle: String
    val tapChartHint: String
    val security2faTitle: String
    val firebaseMfaSetupInfo: String
    val firebaseMfaEnrollmentInfo: String
    val enable2fa: String
    val disable2fa: String
    val verify2faCode: String
    val enter6DigitCode: String
    val totpCurrentPreview: String
    val totpSecretLabel: String
    val twoFactorChallengeTitle: String
    val twoFactorInvalidCode: String
    val copyOtpAuthUriLabel: String
    val otpCountdownLabel: String
    val rbacRestrictedTitle: String
    val rbacRestrictedBody: String
    val currentRoleLabel: String
    val accountSuspendedTitle: String
    val accountSuspendedBody: String
    val lgpdTitle: String
    val lgpdConsentLabel: String
    val auditTrailTitle: String
    val preferencesTitle: String
    val languageLabel: String
    val themeLabel: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val signOutLabel: String
    val loadStarterTemplates: String
    val emptyWorkspaceHint: String
    val saveLabel: String
    val cancelLabel: String
    val clientNameLabel: String
    val cnpjLabel: String
    val titleLabel: String
    val descriptionLabel: String
    val amountLabel: String
    val categoryLabel: String
    val priorityLabel: String
    val regimeLabel: String
    val channelLabel: String
    val driveUrlLabel: String
    val obligationCodeLabel: String
    val newClient: String
    val editClient: String
    val deleteClient: String
    val confirmDeleteClient: String
    val companyNameLabel: String
    val tradeNameLabel: String
    val emailLabel: String
    val phoneLabel: String
    val accountantOwnerLabel: String
    val monthlyFeeLabel: String
    val notesLabel: String
    val clientInactiveLabel: String
    val pendingRequestsSummary: String
    val upcomingDeadlinesSummary: String
    val activeClientsSummary: String
    val quickShortcutsTitle: String
    val viewAllLabel: String
    val editLabel: String
    val deleteLabel: String
    val validationCompanyRequired: String
    val validationCnpjInvalid: String
    val validationEmailInvalid: String
    val validationPhoneInvalid: String
    val validationFeeInvalid: String
    val clientSectionCompany: String
    val clientSectionContact: String
    val clientSectionTax: String
    val mrrLabel: String
    val statusActiveOnly: String
    val statusInactiveOnly: String
    val optionalLabel: String
    val navClients: String
    val clientsExclusiveSubtitle: String
    val clientsSearchHint: String
    val clientSectionAddress: String
    val clientSectionSped: String
    val clientSectionEsocial: String
    val naturezaJuridicaLabel: String
    val cnaePrincipalLabel: String
    val inscricaoEstadualLabel: String
    val inscricaoMunicipalLabel: String
    val suframaLabel: String
    val cepLabel: String
    val logradouroLabel: String
    val numeroLabel: String
    val complementoLabel: String
    val bairroLabel: String
    val codigoMunicipioIbgeLabel: String
    val ufLabel: String
    val indAtivSpedLabel: String
    val codIncTribLabel: String
    val perfilSpedLabel: String
    val spedEcdLabel: String
    val spedEcfLabel: String
    val efdReinfLabel: String
    val dctfWebLabel: String
    val classTribEsocialLabel: String
    val fpasCodeLabel: String
    val codigoTerceirosLabel: String
    val ratAliquotaLabel: String
    val fapFatorLabel: String
    val desoneracaoFolhaLabel: String
    val certificadoTipoLabel: String
    val certificadoValidadeLabel: String
    val fiscalDossierTitle: String
    val spedObligationsSummary: String
    val viewFiscalDossierLabel: String
    val filterSpedEcdOnly: String
    val filterEfdReinfOnly: String
    val filterDesoneracaoOnly: String
    val validationCnaeInvalid: String
    val validationCepInvalid: String
    val validationIbgeInvalid: String
    val validationUfInvalid: String
    val validationFpasInvalid: String
    val validationTerceirosInvalid: String
    val validationFapInvalid: String
    val validationCertDateInvalid: String
    val navStaffDepartments: String
    val staffDepartmentsSubtitle: String
    val tabStaff: String
    val tabDepartments: String
    val newStaff: String
    val editStaff: String
    val deleteStaff: String
    val confirmDeleteStaff: String
    val newDepartment: String
    val editDepartment: String
    val deleteDepartment: String
    val confirmDeleteDepartment: String
    val staffNameLabel: String
    val fullNameLabel: String
    val departmentLabel: String
    val departmentCodeLabel: String
    val crcNumberLabel: String
    val roleTitleLabel: String
    val specialtyLabel: String
    val slaHoursLabel: String
    val managerLabel: String
    val resolutionNotesLabel: String
    val directionLabel: String
    val linkedRequestLabel: String
    val selectClientLabel: String
    val selectStaffLabel: String
    val selectDeptLabel: String
    val editRequest: String
    val confirmDeleteRequest: String
    val editCommunication: String
    val confirmDeleteCommunication: String
    val statusLabel: String
    val dueDaysLabel: String
    val manageTeamShortcut: String
    val avgSlaHoursLabel: String
    val validationNameRequired: String
    val validationDeptCodeInvalid: String
    val validationSlaInvalid: String
    val dirOutbound: String
    val dirInbound: String
    val dirInternal: String
    val dashboardViewOverview: String
    val dashboardViewMetrics: String
    val metricsScreenTitle: String
    val resolvedByDeptTitle: String
    val resolvedByDeptSubtitle: String
    val taxDeadlinesStatusTitle: String
    val taxDeadlinesStatusSubtitle: String
    val resolvedLabel: String
    val openLabel: String
    val resolutionRateLabel: String
    val deadlineFiled: String
    val deadlineUpcoming: String
    val deadlineUrgent: String
    val deadlineOverdue: String
    val complianceIndexLabel: String
    val unassignedDeptLabel: String
    val noMetricsDataHint: String
    val totalObligationsLabel: String
    val faqEntries: List<FaqEntry>
}

object LocalizationProvider {
    fun forLanguage(code: String): AppStrings = when (code) {
        "en" -> EnStrings
        "es" -> EsStrings
        else -> PtStrings
    }
}

private object PtStrings : AppStrings {
    override val langCode = "pt"
    override val appTitle = "GConta CRM"
    override val appSubtitle = "InteligÃªncia ContÃ¡bil, Fiscal & Compliance"
    override val signInTitle = "Plataforma ContÃ¡bil Corporativa"
    override val signInSubtitle = "Centralize solicitaÃ§Ãµes, documentos no Google Drive, prazos fiscais, pagamentos PIX/API, suporte 24h com IA e auditoria LGPD/GDPR."
    override val signInWithGoogle = "Entrar com Google"
    override val privacyNotice = "Protegido com Google Sign-In, 2FA TOTP, RBAC e conformidade LGPD/GDPR."
    override val navDashboard = "Painel"
    override val navWorkspace = "OperaÃ§Ãµes"
    override val navPayments = "Pagamentos"
    override val navSupport = "Suporte 24h"
    override val navAdmin = "Admin & Seg."
    override val navSecurity = "SeguranÃ§a"
    override val tabClients = "Clientes"
    override val tabRequests = "SolicitaÃ§Ãµes"
    override val tabDeadlines = "Prazos Fiscais"
    override val tabDocuments = "Documentos"
    override val tabComms = "ComunicaÃ§Ãµes"
    override val kpiSummary = "Resumo Executivo"
    override val activeRequests = "Processos Ativos"
    override val urgentAlerts = "Vencimentos Urgentes"
    override val monthlyRevenue = "Receita / HonorÃ¡rios"
    override val slaCompliance = "Taxa SLA Fiscal"
    override val processDistribution = "Status dos Processos em Tempo Real"
    override val monthlyObligationsChart = "ObrigaÃ§Ãµes & Recebimentos por Categoria"
    override val exportMonthlyReport = "Exportar RelatÃ³rio Mensal"
    override val exportPdf = "PDF"
    override val exportCsv = "CSV"
    override val exportExcel = "Excel (.xls)"
    override val sendPushAlert = "Disparar Alerta Push"
    override val pushSentToast = "NotificaÃ§Ã£o push de vencimento fiscal enviada!"
    override val notifChannelName = "Alertas Fiscais Urgentes"
    override val notifChannelDesc = "NotificaÃ§Ãµes automÃ¡ticas de guias DAS, DCTF, SPED e prazos prÃ³ximos do vencimento."
    override val searchPlaceholder = "Buscar cliente, CNPJ, guia ou protocolo..."
    override val filterAll = "Todos"
    override val statusPending = "Pendente"
    override val statusInProgress = "Em AnÃ¡lise"
    override val statusAwaitingDocs = "Aguard. Docs"
    override val statusCompleted = "ConcluÃ­do"
    override val paid = "Pago"
    override val pending = "Pendente"
    override val newRequest = "Nova SolicitaÃ§Ã£o"
    override val newDeadline = "Novo Prazo Fiscal"
    override val newDocument = "Disponibilizar Doc"
    override val newCommunication = "Registrar Contato"
    override val newPayment = "Nova CobranÃ§a"
    override val attachFromDrive = "Selecionar do Drive / Arquivos"
    override val linkGoogleDrive = "Vincular Link Google Drive"
    override val openDriveFile = "Abrir Documento"
    override val generatePix = "Gerar PIX Copia e Cola"
    override val copyPixCode = "Copiar CÃ³digo PIX"
    override val pixCopied = "CÃ³digo PIX copiado para a Ã¡rea de transferÃªncia!"
    override val markAsPaid = "Confirmar Pagamento"
    override val markFiled = "Marcar Entregue"
    override val advanceStatus = "AvanÃ§ar Etapa"
    override val gatewayStatusTitle = "IntegraÃ§Ã£o API de Pagamentos"
    override val gatewayConfigured = "Asaas conectado pelo servidor. A confirmaÃ§Ã£o do pagamento vem do webhook."
    override val gatewayMissingKey = "CobranÃ§as online estÃ£o desativadas atÃ© publicar as Cloud Functions e configurar os segredos."
    override val paymentRecordedLocally = "CobranÃ§a registrada apenas no CRM; nada foi enviado ao gateway."
    override val asaasChargeCreated = "CobranÃ§a criada no Asaas. A confirmaÃ§Ã£o de pagamento serÃ¡ sincronizada pelo webhook."
    override val openPaymentInvoice = "Abrir cobranÃ§a no Asaas"
    override val aiBotTitle = "Chatbot 24h"
    override val aiBotSubtitle = "Atendimento automatizado para dÃºvidas fiscais, documentos, prazos e suporte"
    override val aiPromptHint = "Pergunte sobre DAS, SPED, prazos, Drive ou pagamentos..."
    override val aiWelcomeMsg = "OlÃ¡! Sou o assistente contÃ¡bil e suporte tÃ©cnico 24h da GConta CRM. Posso consultar o status dos seus prazos e explicar serviÃ§os, documentos e pagamentos."
    override val aiQuickPrompts = listOf(
        "Quais prazos fiscais estÃ£o urgentes?",
        "Quais documentos preciso para o fechamento mensal?",
        "Como funciona o envio pelo Google Drive?",
        "Qual a diferenÃ§a entre Simples Nacional e Lucro Presumido?"
    )
    override val clearChatLabel = "Limpar conversa"
    override val faqTitle = "Perguntas Frequentes (FAQ)"
    override val faqSearchHint = "Buscar no FAQ (ex: DAS, Drive, PIX, 2FA, LGPD)..."
    override val askAiAboutFaq = "Perguntar ao Chatbot"
    override val adminAnalyticsTitle = "Dashboard Administrativo & Desempenho"
    override val adminPerformanceMetrics = "MÃ©tricas Globais de Desempenho"
    override val adminActivityReportTitle = "RelatÃ³rio Geral de Atividade da Plataforma"
    override val exportAdminPdf = "Atividade (PDF)"
    override val exportAdminCsv = "Atividade (CSV)"
    override val rbacTitle = "Gerenciamento de UsuÃ¡rios & RBAC"
    override val rbacSearchHint = "Filtrar usuÃ¡rio por nome, e-mail ou funÃ§Ã£o..."
    override val userActiveLabel = "Ativo"
    override val userSuspendedLabel = "Suspenso"
    override val rbacMatrixSummary = "ADMIN: Controle total e RBAC  |  ACCOUNTANT: Processos, Guias e Docs  |  AUDITOR: Leitura e Auditoria  |  CLIENT: Portal e Pagamentos"
    override val reportsModuleTitle = "MÃ³dulo de RelatÃ³rios & Insights"
    override val periodAll = "Todo PerÃ­odo"
    override val period30Days = "30 Dias"
    override val period7Days = "7 Dias"
    override val reportPreviewTitle = "PrÃ©-visualizaÃ§Ã£o do RelatÃ³rio"
    override val tapChartHint = "Toque nas fatias ou barras do grÃ¡fico para inspecionar detalhes"
    override val security2faTitle = "AutenticaÃ§Ã£o de Dois Fatores (2FA TOTP)"
    override val firebaseMfaSetupInfo = "A verificaÃ§Ã£o serÃ¡ aplicada pelo Firebase Authentication durante o login. Confirme sua conta Google para registrar o autenticador."
    override val firebaseMfaEnrollmentInfo = "Adicione esta chave ao seu autenticador e informe o cÃ³digo atual para concluir o cadastro no Firebase."
    override val enable2fa = "Ativar 2FA"
    override val disable2fa = "Desativar 2FA"
    override val verify2faCode = "Verificar CÃ³digo 2FA"
    override val enter6DigitCode = "CÃ³digo de 6 dÃ­gitos (Google Authenticator / Authy)"
    override val totpCurrentPreview = "CÃ³digo TOTP Atual (teste)"
    override val totpSecretLabel = "Chave Secreta Base32"
    override val twoFactorChallengeTitle = "VerificaÃ§Ã£o em Duas Etapas ObrigatÃ³ria"
    override val twoFactorInvalidCode = "CÃ³digo TOTP invÃ¡lido. Verifique seu autenticador e tente novamente."
    override val copyOtpAuthUriLabel = "Copiar Link otpauth://"
    override val otpCountdownLabel = "Renova em"
    override val rbacRestrictedTitle = "Acesso Administrativo Restrito (RBAC)"
    override val rbacRestrictedBody = "Dados administrativos globais, mÃ©tricas da equipe e gestÃ£o de permissÃµes RBAC sÃ£o restritos Ã s funÃ§Ãµes ADMIN e AUDITOR."
    override val currentRoleLabel = "Sua FunÃ§Ã£o Atual"
    override val accountSuspendedTitle = "Acesso Suspenso pelo Administrador"
    override val accountSuspendedBody = "Sua conta estÃ¡ temporariamente desativada no controle RBAC do GConta CRM. Contate a diretoria@gcontadf.com."
    override val lgpdTitle = "Conformidade LGPD & GDPR"
    override val lgpdConsentLabel = "Consentimento de tratamento de dados corporativos (LGPD/GDPR) ativo"
    override val auditTrailTitle = "Trilha de Auditoria ImutÃ¡vel"
    override val preferencesTitle = "Idioma, AparÃªncia & SessÃ£o"
    override val languageLabel = "Idioma da Plataforma"
    override val themeLabel = "Tema Visual (Modo Escuro)"
    override val themeSystem = "Sistema"
    override val themeLight = "Claro"
    override val themeDark = "Escuro"
    override val signOutLabel = "Encerrar SessÃ£o"
    override val loadStarterTemplates = "Carregar Modelo Inicial ContÃ¡bil"
    override val emptyWorkspaceHint = "Nenhum registro encontrado. Crie um novo item ou carregue modelos contÃ¡beis iniciais para explorar o painel."
    override val saveLabel = "Salvar"
    override val cancelLabel = "Cancelar"
    override val clientNameLabel = "RazÃ£o Social / Cliente"
    override val cnpjLabel = "CNPJ"
    override val titleLabel = "TÃ­tulo"
    override val descriptionLabel = "DescriÃ§Ã£o / Detalhes"
    override val amountLabel = "Valor (R$)"
    override val categoryLabel = "Categoria"
    override val priorityLabel = "Prioridade"
    override val regimeLabel = "Regime TributÃ¡rio"
    override val channelLabel = "Canal de Atendimento"
    override val driveUrlLabel = "Link ou ID do Google Drive"
    override val obligationCodeLabel = "ObrigaÃ§Ã£o (ex: DAS, DCTF, SPED)"
    override val newClient = "Novo Cliente"
    override val editClient = "Editar Cliente"
    override val deleteClient = "Excluir Cliente"
    override val confirmDeleteClient = "Deseja excluir permanentemente o cadastro deste cliente?"
    override val companyNameLabel = "RazÃ£o Social"
    override val tradeNameLabel = "Nome Fantasia"
    override val emailLabel = "E-mail Corporativo"
    override val phoneLabel = "Telefone / WhatsApp"
    override val accountantOwnerLabel = "Contador ResponsÃ¡vel"
    override val monthlyFeeLabel = "HonorÃ¡rio Mensal (R$)"
    override val notesLabel = "ObservaÃ§Ãµes Fiscais"
    override val clientInactiveLabel = "Inativo"
    override val pendingRequestsSummary = "SolicitaÃ§Ãµes Pendentes"
    override val upcomingDeadlinesSummary = "PrÃ³ximos Prazos Fiscais"
    override val activeClientsSummary = "Clientes Ativos"
    override val quickShortcutsTitle = "Atalhos RÃ¡pidos para Gerenciamento"
    override val viewAllLabel = "Ver todos"
    override val editLabel = "Editar"
    override val deleteLabel = "Excluir"
    override val validationCompanyRequired = "Informe a RazÃ£o Social (mÃ­n. 2 caracteres)."
    override val validationCnpjInvalid = "CNPJ invÃ¡lido. Digite 14 dÃ­gitos vÃ¡lidos."
    override val validationEmailInvalid = "E-mail corporativo invÃ¡lido."
    override val validationPhoneInvalid = "Telefone invÃ¡lido (10 ou 11 dÃ­gitos com DDD)."
    override val validationFeeInvalid = "Informe um valor de honorÃ¡rio vÃ¡lido."
    override val clientSectionCompany = "IdentificaÃ§Ã£o Empresarial"
    override val clientSectionContact = "Contato & ResponsÃ¡vel"
    override val clientSectionTax = "Enquadramento & HonorÃ¡rios"
    override val mrrLabel = "HonorÃ¡rios MRR"
    override val statusActiveOnly = "Ativos"
    override val statusInactiveOnly = "Inativos"
    override val optionalLabel = "Opcional"
    override val navClients = "Clientes"
    override val clientsExclusiveSubtitle = "RFB â€¢ SPED â€¢ eSocial â€¢ e-CAC"
    override val clientsSearchHint = "Buscar razÃ£o social, CNPJ, CNAE, IBGE, UF..."
    override val clientSectionAddress = "EndereÃ§o Fiscal (SPED 0005)"
    override val clientSectionSped = "SPED / EFD / DCTFWeb"
    override val clientSectionEsocial = "eSocial & Certificado"
    override val naturezaJuridicaLabel = "Natureza JurÃ­dica (RFB)"
    override val cnaePrincipalLabel = "CNAE Principal"
    override val inscricaoEstadualLabel = "InscriÃ§Ã£o Estadual (IE)"
    override val inscricaoMunicipalLabel = "InscriÃ§Ã£o Municipal (IM)"
    override val suframaLabel = "InscriÃ§Ã£o SUFRAMA"
    override val cepLabel = "CEP"
    override val logradouroLabel = "Logradouro / EndereÃ§o"
    override val numeroLabel = "NÃºmero"
    override val complementoLabel = "Complemento"
    override val bairroLabel = "Bairro"
    override val codigoMunicipioIbgeLabel = "CÃ³d. MunicÃ­pio IBGE (7 dÃ­gitos)"
    override val ufLabel = "UF"
    override val indAtivSpedLabel = "IND_ATIV SPED (0=IndÃºstria / 1=Outros)"
    override val codIncTribLabel = "COD_INC_TRIB EFD-ContribuiÃ§Ãµes"
    override val perfilSpedLabel = "Perfil SPED EFD-ICMS/IPI"
    override val spedEcdLabel = "SPED ECD (Livro DiÃ¡rio Digital)"
    override val spedEcfLabel = "SPED ECF (IRPJ/CSLL)"
    override val efdReinfLabel = "EFD-Reinf (RetenÃ§Ãµes R-2000/4000)"
    override val dctfWebLabel = "DCTFWeb (PrevidenciÃ¡rio & Tributos)"
    override val classTribEsocialLabel = "Class. TributÃ¡ria eSocial (Tab. 08)"
    override val fpasCodeLabel = "CÃ³digo FPAS (Tabela 04)"
    override val codigoTerceirosLabel = "CÃ³d. Terceiros / Outras Entidades"
    override val ratAliquotaLabel = "AlÃ­quota RAT / GIIL-RAT (%)"
    override val fapFatorLabel = "Fator FAP (0.5000 a 2.0000)"
    override val desoneracaoFolhaLabel = "DesoneraÃ§Ã£o da Folha (CPRB)"
    override val certificadoTipoLabel = "Certificado / Acesso e-CAC"
    override val certificadoValidadeLabel = "Validade do Certificado"
    override val fiscalDossierTitle = "Ficha Cadastral RFB / SPED / eSocial"
    override val spedObligationsSummary = "SPED ECD / Reinf / DCTFWeb"
    override val viewFiscalDossierLabel = "Ficha RFB/SPED"
    override val filterSpedEcdOnly = "SPED ECD"
    override val filterEfdReinfOnly = "EFD-Reinf"
    override val filterDesoneracaoOnly = "CPRB"
    override val validationCnaeInvalid = "CNAE invÃ¡lido. Informe 7 dÃ­gitos (0000-0/00)."
    override val validationCepInvalid = "CEP invÃ¡lido. Informe 8 dÃ­gitos (00000-000)."
    override val validationIbgeInvalid = "CÃ³digo IBGE invÃ¡lido. Informe 7 dÃ­gitos."
    override val validationUfInvalid = "UF invÃ¡lida (ex: DF, SP, RJ)."
    override val validationFpasInvalid = "FPAS invÃ¡lido. Informe 3 dÃ­gitos (ex: 515)."
    override val validationTerceirosInvalid = "CÃ³digo Terceiros invÃ¡lido (4 dÃ­gitos, ex: 0115)."
    override val validationFapInvalid = "FAP deve estar entre 0.5 e 2.0."
    override val validationCertDateInvalid = "Data invÃ¡lida. Use o formato dd/mm/aaaa."
    override val navStaffDepartments = "Equipe & Deptos"
    override val staffDepartmentsSubtitle = "FuncionÃ¡rios â€¢ Departamentos â€¢ SLA"
    override val tabStaff = "FuncionÃ¡rios"
    override val tabDepartments = "Departamentos"
    override val newStaff = "Novo FuncionÃ¡rio"
    override val editStaff = "Editar FuncionÃ¡rio"
    override val deleteStaff = "Excluir FuncionÃ¡rio"
    override val confirmDeleteStaff = "Deseja excluir permanentemente este funcionÃ¡rio do escritÃ³rio?"
    override val newDepartment = "Novo Departamento"
    override val editDepartment = "Editar Departamento"
    override val deleteDepartment = "Excluir Departamento"
    override val confirmDeleteDepartment = "Deseja excluir permanentemente este departamento?"
    override val staffNameLabel = "FuncionÃ¡rio ResponsÃ¡vel"
    override val fullNameLabel = "Nome Completo"
    override val departmentLabel = "Departamento"
    override val departmentCodeLabel = "Sigla / CÃ³digo (ex: FIS, DP)"
    override val crcNumberLabel = "Registro CRC (ex: CRC-DF 018422/O)"
    override val roleTitleLabel = "Cargo no EscritÃ³rio"
    override val specialtyLabel = "Especialidade"
    override val slaHoursLabel = "SLA PadrÃ£o (horas)"
    override val managerLabel = "Gestor / Coordenador"
    override val resolutionNotesLabel = "Notas de Atendimento / ResoluÃ§Ã£o"
    override val directionLabel = "DireÃ§Ã£o do Contato"
    override val linkedRequestLabel = "SolicitaÃ§Ã£o Vinculada"
    override val selectClientLabel = "Vincular Cliente"
    override val selectStaffLabel = "Atribuir FuncionÃ¡rio"
    override val selectDeptLabel = "Departamento Atuante"
    override val editRequest = "Editar SolicitaÃ§Ã£o"
    override val confirmDeleteRequest = "Deseja excluir esta solicitaÃ§Ã£o operacional?"
    override val editCommunication = "Editar ComunicaÃ§Ã£o"
    override val confirmDeleteCommunication = "Deseja excluir este registro de comunicaÃ§Ã£o?"
    override val statusLabel = "Status da SolicitaÃ§Ã£o"
    override val dueDaysLabel = "Prazo (dias a partir de hoje)"
    override val manageTeamShortcut = "Equipe & Deptos"
    override val avgSlaHoursLabel = "SLA MÃ©dio"
    override val validationNameRequired = "Informe o nome completo (mÃ­n. 2 caracteres)."
    override val validationDeptCodeInvalid = "Informe a sigla do departamento (2 a 12 caracteres)."
    override val validationSlaInvalid = "Informe um SLA vÃ¡lido entre 1 e 720 horas."
    override val dirOutbound = "EscritÃ³rio -> Cliente"
    override val dirInbound = "Cliente -> EscritÃ³rio"
    override val dirInternal = "Interna EscritÃ³rio"
    override val dashboardViewOverview = "VisÃ£o Geral"
    override val dashboardViewMetrics = "MÃ©tricas Visuais"
    override val metricsScreenTitle = "Central de MÃ©tricas Visuais"
    override val resolvedByDeptTitle = "SolicitaÃ§Ãµes Resolvidas por Departamento"
    override val resolvedByDeptSubtitle = "Volume concluÃ­do vs. em aberto por setor contÃ¡bil"
    override val taxDeadlinesStatusTitle = "Status Atual dos Prazos Fiscais"
    override val taxDeadlinesStatusSubtitle = "Entregues, prÃ³ximos, urgentes (48h) e em atraso"
    override val resolvedLabel = "Resolvidas"
    override val openLabel = "Em Aberto"
    override val resolutionRateLabel = "Taxa de ResoluÃ§Ã£o"
    override val deadlineFiled = "Entregues"
    override val deadlineUpcoming = "PrÃ³ximos"
    override val deadlineUrgent = "Urgentes"
    override val deadlineOverdue = "Em Atraso"
    override val complianceIndexLabel = "Conformidade"
    override val unassignedDeptLabel = "Geral / Sem Depto"
    override val noMetricsDataHint = "Nenhum dado operacional encontrado para o filtro selecionado."
    override val totalObligationsLabel = "ObrigaÃ§Ãµes"
    override val faqEntries = listOf(
        FaqEntry("f1", "Fiscal", "Como funcionam os alertas automÃ¡ticos de vencimento?", "O GConta CRM monitora prazos de DAS, DCTF, SPED, FGTS e IRPJ e dispara notificaÃ§Ãµes push sempre que uma guia entra em janela de 48h ou atraso."),
        FaqEntry("f2", "Fiscal", "Quais documentos enviar todo mÃªs para apuraÃ§Ã£o de impostos?", "Notas fiscais de entrada/saÃ­da (XML/PDF), extratos bancÃ¡rios em OFX/PDF, comprovantes de despesas operacionais e folha de ponto ou admissÃµes."),
        FaqEntry("f3", "Fiscal", "Quando vence o DAS do Simples Nacional e a DCTF?", "Em regra, o DAS vence no dia 20 de cada mÃªs subsequente ao perÃ­odo de apuraÃ§Ã£o, e a DCTF atÃ© o 15Âº dia Ãºtil do 2Âº mÃªs subsequente (antecipando se nÃ£o houver expediente bancÃ¡rio)."),
        FaqEntry("f4", "Documentos", "Como enviar ou acessar arquivos pelo Google Drive?", "Na aba OperaÃ§Ãµes -> Documentos, toque em 'Selecionar do Drive / Arquivos' para escolher arquivos via Android Document Picker ou cole o link compartilhado do Google Drive."),
        FaqEntry("f5", "Pagamentos", "Quais mÃ©todos e gateways de pagamento sÃ£o suportados?", "Suportamos PIX BR Code (EMVCo com CRC16), Boleto e CartÃ£o via APIs REST (Asaas, Stripe e Mercado Pago) configuradas com chave segura no Secrets."),
        FaqEntry("f6", "SeguranÃ§a", "Como ativar a autenticaÃ§Ã£o de dois fatores (2FA)?", "Acesse Admin & Seg. -> SeguranÃ§a 2FA TOTP, copie a chave Base32 para o Google Authenticator ou Authy e valide com o cÃ³digo de 6 dÃ­gitos."),
        FaqEntry("f7", "SeguranÃ§a", "Como funciona o controle de acesso por funÃ§Ãµes (RBAC)?", "Administradores gerenciam funÃ§Ãµes (ADMIN, ACCOUNTANT, AUDITOR, CLIENT) na seÃ§Ã£o Admin & Seg., garantindo isolamento de dados e menor privilÃ©gio."),
        FaqEntry("f8", "LGPD/GDPR", "Como auditar acessos e exportar relatÃ³rios para compliance?", "Todas as aÃ§Ãµes crÃ­ticas ficam registradas na Trilha de Auditoria imutÃ¡vel. RelatÃ³rios mensais podem ser exportados em PDF, CSV e Excel no Painel.")
    )
}

private object EnStrings : AppStrings {
    override val langCode = "en"
    override val appTitle = "GConta CRM"
    override val appSubtitle = "Accounting, Tax & Compliance Intelligence"
    override val signInTitle = "Enterprise Accounting CRM"
    override val signInSubtitle = "Centralize client requests, Google Drive documents, tax deadlines, PIX/API payments, 24/7 AI support, and LGPD/GDPR audit trails."
    override val signInWithGoogle = "Sign in with Google"
    override val privacyNotice = "Secured with Google Sign-In, TOTP 2FA, RBAC, and LGPD/GDPR compliance."
    override val navDashboard = "Dashboard"
    override val navWorkspace = "Operations"
    override val navPayments = "Payments"
    override val navSupport = "24/7 Bot"
    override val navAdmin = "Admin & Sec."
    override val navSecurity = "Security"
    override val tabClients = "Clients"
    override val tabRequests = "Requests"
    override val tabDeadlines = "Tax Deadlines"
    override val tabDocuments = "Documents"
    override val tabComms = "Comms Log"
    override val kpiSummary = "Executive Summary"
    override val activeRequests = "Active Workflows"
    override val urgentAlerts = "Urgent Deadlines"
    override val monthlyRevenue = "Monthly Billing"
    override val slaCompliance = "Tax SLA Rate"
    override val processDistribution = "Real-Time Process Status"
    override val monthlyObligationsChart = "Obligations & Billing Breakdown"
    override val exportMonthlyReport = "Export Monthly Report"
    override val exportPdf = "PDF"
    override val exportCsv = "CSV"
    override val exportExcel = "Excel (.xls)"
    override val sendPushAlert = "Send Push Alert"
    override val pushSentToast = "Urgent tax deadline push notification sent!"
    override val notifChannelName = "Urgent Tax Alerts"
    override val notifChannelDesc = "Automated alerts for tax filings and upcoming due dates."
    override val searchPlaceholder = "Search client, tax ID, filing, or ticket..."
    override val filterAll = "All"
    override val statusPending = "Pending"
    override val statusInProgress = "In Progress"
    override val statusAwaitingDocs = "Awaiting Docs"
    override val statusCompleted = "Completed"
    override val paid = "Paid"
    override val pending = "Pending"
    override val newRequest = "New Request"
    override val newDeadline = "New Deadline"
    override val newDocument = "Share Document"
    override val newCommunication = "Log Contact"
    override val newPayment = "New Invoice"
    override val attachFromDrive = "Pick from Drive / Files"
    override val linkGoogleDrive = "Link Google Drive URL"
    override val openDriveFile = "Open Document"
    override val generatePix = "Generate PIX BR Code"
    override val copyPixCode = "Copy PIX Code"
    override val pixCopied = "PIX code copied to clipboard!"
    override val markAsPaid = "Mark as Paid"
    override val markFiled = "Mark Filed"
    override val advanceStatus = "Advance Stage"
    override val gatewayStatusTitle = "External Payment API Status"
    override val gatewayConfigured = "Asaas is connected through the server. Payment confirmation comes from its webhook."
    override val gatewayMissingKey = "Online charges are disabled until Cloud Functions are deployed and secrets are configured."
    override val paymentRecordedLocally = "Payment recorded in the CRM only; nothing was sent to a gateway."
    override val asaasChargeCreated = "Charge created in Asaas. Payment confirmation will sync through the webhook."
    override val openPaymentInvoice = "Open Asaas invoice"
    override val aiBotTitle = "24/7 Chatbot"
    override val aiBotSubtitle = "Automated client & technical support for taxes, documents, and platform help"
    override val aiPromptHint = "Ask about tax deadlines, Drive, invoices, or support..."
    override val aiWelcomeMsg = "Hello! I am the 24/7 GConta CRM accounting and technical support assistant. I can check your deadlines and explain services, documents, and billing."
    override val aiQuickPrompts = listOf(
        "Which tax deadlines are urgent right now?",
        "What documents are needed for monthly closing?",
        "How do I share files from Google Drive?",
        "How does PIX & API billing work?"
    )
    override val clearChatLabel = "Clear chat"
    override val faqTitle = "Frequently Asked Questions (FAQ)"
    override val faqSearchHint = "Search FAQ (e.g., DAS, Drive, PIX, 2FA, LGPD)..."
    override val askAiAboutFaq = "Ask Chatbot"
    override val adminAnalyticsTitle = "Admin & Performance Dashboard"
    override val adminPerformanceMetrics = "Global Performance Metrics"
    override val adminActivityReportTitle = "Platform Activity Report"
    override val exportAdminPdf = "Activity (PDF)"
    override val exportAdminCsv = "Activity (CSV)"
    override val rbacTitle = "User Management & RBAC"
    override val rbacSearchHint = "Filter users by name, email, or role..."
    override val userActiveLabel = "Active"
    override val userSuspendedLabel = "Suspended"
    override val rbacMatrixSummary = "ADMIN: Full Control & RBAC  |  ACCOUNTANT: Workflows, Tax & Docs  |  AUDITOR: Read & Audit  |  CLIENT: Portal & Payments"
    override val reportsModuleTitle = "Reports & Business Insights"
    override val periodAll = "All Time"
    override val period30Days = "30 Days"
    override val period7Days = "7 Days"
    override val reportPreviewTitle = "Report Preview"
    override val tapChartHint = "Tap chart slices or bars to inspect detailed breakdowns"
    override val security2faTitle = "Two-Factor Authentication (2FA TOTP)"
    override val firebaseMfaSetupInfo = "Firebase Authentication will require the code during sign-in. Reconfirm your Google account to enroll an authenticator."
    override val firebaseMfaEnrollmentInfo = "Add this key to your authenticator and enter the current code to finish enrollment in Firebase."
    override val enable2fa = "Enable 2FA"
    override val disable2fa = "Disable 2FA"
    override val verify2faCode = "Verify 2FA Code"
    override val enter6DigitCode = "6-digit code (Google Authenticator / Authy)"
    override val totpCurrentPreview = "Current TOTP Code (preview)"
    override val totpSecretLabel = "Base32 Secret Key"
    override val twoFactorChallengeTitle = "Two-Factor Verification Required"
    override val twoFactorInvalidCode = "Invalid TOTP code. Please check your authenticator app."
    override val copyOtpAuthUriLabel = "Copy otpauth:// URI"
    override val otpCountdownLabel = "Refreshes in"
    override val rbacRestrictedTitle = "Restricted Administrative Access (RBAC)"
    override val rbacRestrictedBody = "Global team metrics, platform activity exports, and RBAC user management are restricted to ADMIN and AUDITOR roles."
    override val currentRoleLabel = "Your Current Role"
    override val accountSuspendedTitle = "Account Suspended"
    override val accountSuspendedBody = "Your GConta CRM account is currently suspended under RBAC policy. Contact diretoria@gcontadf.com."
    override val lgpdTitle = "LGPD & GDPR Compliance"
    override val lgpdConsentLabel = "Corporate data processing consent (LGPD/GDPR) active"
    override val auditTrailTitle = "Immutable Audit Trail"
    override val preferencesTitle = "Language, Appearance & Session"
    override val languageLabel = "Platform Language"
    override val themeLabel = "Theme Mode (Dark Mode)"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val signOutLabel = "Sign Out"
    override val loadStarterTemplates = "Load Starter Accounting Workspace"
    override val emptyWorkspaceHint = "No records yet. Create an item or load starter accounting templates to explore analytics."
    override val saveLabel = "Save"
    override val cancelLabel = "Cancel"
    override val clientNameLabel = "Client / Company Name"
    override val cnpjLabel = "Tax ID / CNPJ"
    override val titleLabel = "Title"
    override val descriptionLabel = "Description"
    override val amountLabel = "Amount (BRL)"
    override val categoryLabel = "Category"
    override val priorityLabel = "Priority"
    override val regimeLabel = "Tax Regime"
    override val channelLabel = "Channel"
    override val driveUrlLabel = "Google Drive URL or File ID"
    override val obligationCodeLabel = "Tax Code (e.g., DAS, DCTF, SPED)"
    override val newClient = "New Client"
    override val editClient = "Edit Client"
    override val deleteClient = "Delete Client"
    override val confirmDeleteClient = "Permanently delete this client record?"
    override val companyNameLabel = "Company Legal Name"
    override val tradeNameLabel = "Trade Name"
    override val emailLabel = "Corporate Email"
    override val phoneLabel = "Phone / WhatsApp"
    override val accountantOwnerLabel = "Assigned Accountant"
    override val monthlyFeeLabel = "Monthly Fee (BRL)"
    override val notesLabel = "Tax Notes"
    override val clientInactiveLabel = "Inactive"
    override val pendingRequestsSummary = "Pending Requests"
    override val upcomingDeadlinesSummary = "Upcoming Tax Deadlines"
    override val activeClientsSummary = "Active Clients"
    override val quickShortcutsTitle = "Quick Management Shortcuts"
    override val viewAllLabel = "View all"
    override val editLabel = "Edit"
    override val deleteLabel = "Delete"
    override val validationCompanyRequired = "Enter company legal name (min 2 chars)."
    override val validationCnpjInvalid = "Invalid Tax ID / CNPJ (must be 14 valid digits)."
    override val validationEmailInvalid = "Invalid corporate email address."
    override val validationPhoneInvalid = "Invalid phone number (10â€“11 digits)."
    override val validationFeeInvalid = "Enter a valid monthly fee amount."
    override val clientSectionCompany = "Company Identity"
    override val clientSectionContact = "Contact & Owner"
    override val clientSectionTax = "Tax Regime & Billing"
    override val mrrLabel = "Monthly MRR"
    override val statusActiveOnly = "Active"
    override val statusInactiveOnly = "Inactive"
    override val optionalLabel = "Optional"
    override val navClients = "Clients"
    override val clientsExclusiveSubtitle = "RFB â€¢ SPED â€¢ eSocial â€¢ e-CAC"
    override val clientsSearchHint = "Search company, CNPJ, CNAE, IBGE, State..."
    override val clientSectionAddress = "Fiscal Address (SPED 0005)"
    override val clientSectionSped = "SPED / EFD / DCTFWeb"
    override val clientSectionEsocial = "eSocial & Certificate"
    override val naturezaJuridicaLabel = "Legal Nature (RFB)"
    override val cnaePrincipalLabel = "Primary CNAE"
    override val inscricaoEstadualLabel = "State Tax ID (IE)"
    override val inscricaoMunicipalLabel = "Municipal Tax ID (IM)"
    override val suframaLabel = "SUFRAMA ID"
    override val cepLabel = "ZIP / CEP"
    override val logradouroLabel = "Street Address"
    override val numeroLabel = "Number"
    override val complementoLabel = "Suite / Complement"
    override val bairroLabel = "District"
    override val codigoMunicipioIbgeLabel = "IBGE Municipality Code (7 digits)"
    override val ufLabel = "State (UF)"
    override val indAtivSpedLabel = "SPED IND_ATIV (0=Industrial / 1=Other)"
    override val codIncTribLabel = "EFD COD_INC_TRIB"
    override val perfilSpedLabel = "SPED Layout Profile"
    override val spedEcdLabel = "SPED ECD (Digital Ledger)"
    override val spedEcfLabel = "SPED ECF (Corporate Tax)"
    override val efdReinfLabel = "EFD-Reinf (Withholding)"
    override val dctfWebLabel = "DCTFWeb Filing"
    override val classTribEsocialLabel = "eSocial Tax Class (Tab. 08)"
    override val fpasCodeLabel = "FPAS Code (Tab. 04)"
    override val codigoTerceirosLabel = "Third-Party Code"
    override val ratAliquotaLabel = "RAT Rate (%)"
    override val fapFatorLabel = "FAP Factor (0.5000 to 2.0000)"
    override val desoneracaoFolhaLabel = "Payroll Tax Relief (CPRB)"
    override val certificadoTipoLabel = "Digital Certificate / e-CAC"
    override val certificadoValidadeLabel = "Certificate Expiration"
    override val fiscalDossierTitle = "RFB / SPED / eSocial Fiscal Dossier"
    override val spedObligationsSummary = "SPED ECD / Reinf / DCTFWeb"
    override val viewFiscalDossierLabel = "RFB/SPED File"
    override val filterSpedEcdOnly = "SPED ECD"
    override val filterEfdReinfOnly = "EFD-Reinf"
    override val filterDesoneracaoOnly = "CPRB"
    override val validationCnaeInvalid = "Invalid CNAE (7 digits: 0000-0/00)."
    override val validationCepInvalid = "Invalid CEP (8 digits: 00000-000)."
    override val validationIbgeInvalid = "Invalid IBGE code (7 digits)."
    override val validationUfInvalid = "Invalid Brazilian State UF (e.g., DF, SP)."
    override val validationFpasInvalid = "Invalid FPAS code (3 digits, e.g., 515)."
    override val validationTerceirosInvalid = "Invalid third-party code (4 digits)."
    override val validationFapInvalid = "FAP factor must be between 0.5 and 2.0."
    override val validationCertDateInvalid = "Invalid date (use dd/mm/yyyy)."
    override val navStaffDepartments = "Staff & Depts"
    override val staffDepartmentsSubtitle = "Office Staff â€¢ Departments â€¢ SLA"
    override val tabStaff = "Staff"
    override val tabDepartments = "Departments"
    override val newStaff = "New Staff Member"
    override val editStaff = "Edit Staff Member"
    override val deleteStaff = "Delete Staff Member"
    override val confirmDeleteStaff = "Permanently delete this accounting office staff member?"
    override val newDepartment = "New Department"
    override val editDepartment = "Edit Department"
    override val deleteDepartment = "Delete Department"
    override val confirmDeleteDepartment = "Permanently delete this department?"
    override val staffNameLabel = "Assigned Staff"
    override val fullNameLabel = "Full Name"
    override val departmentLabel = "Department"
    override val departmentCodeLabel = "Dept. Code (e.g., TAX, PR)"
    override val crcNumberLabel = "CRC / License Number"
    override val roleTitleLabel = "Office Role / Title"
    override val specialtyLabel = "Specialty"
    override val slaHoursLabel = "Default SLA (hours)"
    override val managerLabel = "Department Manager"
    override val resolutionNotesLabel = "Resolution / Office Notes"
    override val directionLabel = "Direction"
    override val linkedRequestLabel = "Linked Request"
    override val selectClientLabel = "Link Client"
    override val selectStaffLabel = "Assign Staff Member"
    override val selectDeptLabel = "Handling Department"
    override val editRequest = "Edit Request"
    override val confirmDeleteRequest = "Permanently delete this client request?"
    override val editCommunication = "Edit Communication"
    override val confirmDeleteCommunication = "Permanently delete this communication log?"
    override val statusLabel = "Request Status"
    override val dueDaysLabel = "Due in (days)"
    override val manageTeamShortcut = "Team & Depts"
    override val avgSlaHoursLabel = "Avg SLA"
    override val validationNameRequired = "Enter full name (min 2 chars)."
    override val validationDeptCodeInvalid = "Enter department code (2â€“12 chars)."
    override val validationSlaInvalid = "Enter a valid SLA between 1 and 720 hours."
    override val dirOutbound = "Office -> Client"
    override val dirInbound = "Client -> Office"
    override val dirInternal = "Internal Office"
    override val dashboardViewOverview = "Overview"
    override val dashboardViewMetrics = "Visual Metrics"
    override val metricsScreenTitle = "Visual Metrics Hub"
    override val resolvedByDeptTitle = "Resolved Requests by Department"
    override val resolvedByDeptSubtitle = "Completed vs. open request volume per accounting department"
    override val taxDeadlinesStatusTitle = "Current Tax Deadlines Status"
    override val taxDeadlinesStatusSubtitle = "Filed, upcoming, urgent (48h), and overdue filings"
    override val resolvedLabel = "Resolved"
    override val openLabel = "Open"
    override val resolutionRateLabel = "Resolution Rate"
    override val deadlineFiled = "Filed"
    override val deadlineUpcoming = "Upcoming"
    override val deadlineUrgent = "Urgent"
    override val deadlineOverdue = "Overdue"
    override val complianceIndexLabel = "Compliance"
    override val unassignedDeptLabel = "General / Unassigned"
    override val noMetricsDataHint = "No operational records found for the selected filter."
    override val totalObligationsLabel = "Filings"
    override val faqEntries = listOf(
        FaqEntry("f1", "Tax", "How do automatic tax deadline alerts work?", "GConta CRM tracks due dates and fires push notifications whenever filings are within 48 hours or overdue."),
        FaqEntry("f2", "Tax", "What documents are needed for monthly accounting closing?", "Invoices (XML/PDF), bank statements (OFX/PDF), expense receipts, and payroll changes."),
        FaqEntry("f3", "Tax", "When are DAS and DCTF filings typically due?", "DAS is generally due on the 20th of the following month, while DCTF is due on the 15th business day of the second following month."),
        FaqEntry("f4", "Documents", "How do I share files from Google Drive?", "In Operations -> Documents, tap 'Pick from Drive / Files' via Android Document Picker or paste a Google Drive URL."),
        FaqEntry("f5", "Payments", "Which payment gateways and methods are supported?", "Supports EMVCo PIX BR Code, Boleto, and Card via REST APIs (Asaas, Stripe, Mercado Pago) secured in Secrets."),
        FaqEntry("f6", "Security", "How do I enable Two-Factor Authentication?", "Open Admin & Sec. -> 2FA TOTP, copy the Base32 key into Google Authenticator or Authy, and verify with a 6-digit code."),
        FaqEntry("f7", "Security", "How does Role-Based Access Control (RBAC) work?", "Administrators assign ADMIN, ACCOUNTANT, AUDITOR, or CLIENT roles in Admin & Sec., enforcing least-privilege access."),
        FaqEntry("f8", "Compliance", "How are LGPD and GDPR audits handled?", "Every critical action is logged immutably in the Audit Trail, and monthly reports export cleanly to PDF, CSV, and Excel.")
    )
}

private object EsStrings : AppStrings {
    override val langCode = "es"
    override val appTitle = "GConta CRM"
    override val appSubtitle = "Inteligencia Contable, Fiscal y Cumplimiento"
    override val signInTitle = "Plataforma Contable Corporativa"
    override val signInSubtitle = "Centralice solicitudes, documentos en Google Drive, plazos fiscales, pagos PIX/API, soporte 24h con IA y auditorÃ­a LGPD/GDPR."
    override val signInWithGoogle = "Iniciar sesiÃ³n con Google"
    override val privacyNotice = "Protegido con Google Sign-In, 2FA TOTP, RBAC y cumplimiento LGPD/GDPR."
    override val navDashboard = "Panel"
    override val navWorkspace = "Operaciones"
    override val navPayments = "Pagos"
    override val navSupport = "Soporte 24h"
    override val navAdmin = "Admin y Seg."
    override val navSecurity = "Seguridad"
    override val tabClients = "Clientes"
    override val tabRequests = "Solicitudes"
    override val tabDeadlines = "Plazos Fiscales"
    override val tabDocuments = "Documentos"
    override val tabComms = "Comunicaciones"
    override val kpiSummary = "Resumen Ejecutivo"
    override val activeRequests = "Procesos Activos"
    override val urgentAlerts = "Vencimientos Urgentes"
    override val monthlyRevenue = "FacturaciÃ³n Mensual"
    override val slaCompliance = "Tasa SLA Fiscal"
    override val processDistribution = "Estado de Procesos en Tiempo Real"
    override val monthlyObligationsChart = "Obligaciones y Cobros por CategorÃ­a"
    override val exportMonthlyReport = "Exportar Informe Mensual"
    override val exportPdf = "PDF"
    override val exportCsv = "CSV"
    override val exportExcel = "Excel (.xls)"
    override val sendPushAlert = "Enviar Alerta Push"
    override val pushSentToast = "Â¡NotificaciÃ³n push de plazo fiscal enviada!"
    override val notifChannelName = "Alertas Fiscales Urgentes"
    override val notifChannelDesc = "Notificaciones automÃ¡ticas de impuestos y vencimientos prÃ³ximos."
    override val searchPlaceholder = "Buscar cliente, CNPJ, obligaciÃ³n o ticket..."
    override val filterAll = "Todos"
    override val statusPending = "Pendiente"
    override val statusInProgress = "En AnÃ¡lisis"
    override val statusAwaitingDocs = "Esp. Docs"
    override val statusCompleted = "Completado"
    override val paid = "Pagado"
    override val pending = "Pendiente"
    override val newRequest = "Nueva Solicitud"
    override val newDeadline = "Nuevo Plazo"
    override val newDocument = "Compartir Doc"
    override val newCommunication = "Registrar Contacto"
    override val newPayment = "Nuevo Cobro"
    override val attachFromDrive = "Elegir de Drive / Archivos"
    override val linkGoogleDrive = "Vincular Enlace Google Drive"
    override val openDriveFile = "Abrir Documento"
    override val generatePix = "Generar PIX Copia y Pega"
    override val copyPixCode = "Copiar CÃ³digo PIX"
    override val pixCopied = "Â¡CÃ³digo PIX copiado al portapapeles!"
    override val markAsPaid = "Confirmar Pago"
    override val markFiled = "Marcar Presentado"
    override val advanceStatus = "Avanzar Etapa"
    override val gatewayStatusTitle = "IntegraciÃ³n API de Pagos"
    override val gatewayConfigured = "Asaas estÃ¡ conectado a travÃ©s del servidor. La confirmaciÃ³n llega por webhook."
    override val gatewayMissingKey = "Los cobros online estÃ¡n desactivados hasta publicar Cloud Functions y configurar los secretos."
    override val paymentRecordedLocally = "Cobro registrado solo en el CRM; no se enviÃ³ a ninguna pasarela."
    override val asaasChargeCreated = "Cobro creado en Asaas. La confirmaciÃ³n del pago se sincronizarÃ¡ por webhook."
    override val openPaymentInvoice = "Abrir cobro en Asaas"
    override val aiBotTitle = "Chatbot 24h"
    override val aiBotSubtitle = "Soporte automatizado para dudas fiscales, documentos y ayuda tÃ©cnica"
    override val aiPromptHint = "Pregunte sobre impuestos, Drive, cobros o soporte..."
    override val aiWelcomeMsg = "Â¡Hola! Soy el asistente contable y soporte tÃ©cnico 24h de GConta CRM. Puedo revisar sus plazos y explicar servicios, documentos y pagos."
    override val aiQuickPrompts = listOf(
        "Â¿QuÃ© plazos fiscales son urgentes ahora?",
        "Â¿QuÃ© documentos se requieren para el cierre mensual?",
        "Â¿CÃ³mo compartir archivos desde Google Drive?",
        "Â¿CÃ³mo activar el 2FA y revisar auditorÃ­a?"
    )
    override val clearChatLabel = "Limpiar chat"
    override val faqTitle = "Preguntas Frecuentes (FAQ)"
    override val faqSearchHint = "Buscar en FAQ (ej: DAS, Drive, PIX, 2FA, LGPD)..."
    override val askAiAboutFaq = "Preguntar al Bot"
    override val adminAnalyticsTitle = "Dashboard Administrativo y DesempeÃ±o"
    override val adminPerformanceMetrics = "MÃ©tricas Globales de DesempeÃ±o"
    override val adminActivityReportTitle = "Informe General de Actividad"
    override val exportAdminPdf = "Actividad (PDF)"
    override val exportAdminCsv = "Actividad (CSV)"
    override val rbacTitle = "GestiÃ³n de Usuarios y RBAC"
    override val rbacSearchHint = "Filtrar usuarios por nombre, correo o rol..."
    override val userActiveLabel = "Activo"
    override val userSuspendedLabel = "Suspendido"
    override val rbacMatrixSummary = "ADMIN: Control total y RBAC  |  ACCOUNTANT: Flujos y Docs  |  AUDITOR: Lectura y AuditorÃ­a  |  CLIENT: Portal y Pagos"
    override val reportsModuleTitle = "MÃ³dulo de Informes e Insights"
    override val periodAll = "Todo el PerÃ­odo"
    override val period30Days = "30 DÃ­as"
    override val period7Days = "7 DÃ­as"
    override val reportPreviewTitle = "Vista Previa del Informe"
    override val tapChartHint = "Toque las secciones o barras del grÃ¡fico para inspeccionar detalles"
    override val security2faTitle = "AutenticaciÃ³n de Dos Factores (2FA TOTP)"
    override val firebaseMfaSetupInfo = "Firebase Authentication solicitarÃ¡ el cÃ³digo al iniciar sesiÃ³n. Confirme su cuenta Google para registrar el autenticador."
    override val firebaseMfaEnrollmentInfo = "Agregue esta clave a su autenticador e ingrese el cÃ³digo actual para terminar el registro en Firebase."
    override val enable2fa = "Activar 2FA"
    override val disable2fa = "Desactivar 2FA"
    override val verify2faCode = "Verificar CÃ³digo 2FA"
    override val enter6DigitCode = "CÃ³digo de 6 dÃ­gitos (Google Authenticator / Authy)"
    override val totpCurrentPreview = "CÃ³digo TOTP Actual (vista previa)"
    override val totpSecretLabel = "Clave Secreta Base32"
    override val twoFactorChallengeTitle = "VerificaciÃ³n en Dos Pasos Requerida"
    override val twoFactorInvalidCode = "CÃ³digo TOTP invÃ¡lido. Verifique su aplicaciÃ³n autenticadora."
    override val copyOtpAuthUriLabel = "Copiar Enlace otpauth://"
    override val otpCountdownLabel = "Se renueva en"
    override val rbacRestrictedTitle = "Acceso Administrativo Restringido (RBAC)"
    override val rbacRestrictedBody = "Las mÃ©tricas globales y la gestiÃ³n de usuarios RBAC estÃ¡n restringidas a los roles ADMIN y AUDITOR."
    override val currentRoleLabel = "Su Rol Actual"
    override val accountSuspendedTitle = "Cuenta Suspendida"
    override val accountSuspendedBody = "Su acceso a GConta CRM ha sido suspendido por el administrador RBAC. Contacte a diretoria@gcontadf.com."
    override val lgpdTitle = "Cumplimiento LGPD y GDPR"
    override val lgpdConsentLabel = "Consentimiento de tratamiento de datos corporativos activo"
    override val auditTrailTitle = "Registro de AuditorÃ­a Inmutable"
    override val preferencesTitle = "Idioma, Apariencia y SesiÃ³n"
    override val languageLabel = "Idioma de la Plataforma"
    override val themeLabel = "Tema Visual (Modo Oscuro)"
    override val themeSystem = "Sistema"
    override val themeLight = "Claro"
    override val themeDark = "Oscuro"
    override val signOutLabel = "Cerrar SesiÃ³n"
    override val loadStarterTemplates = "Cargar Plantilla Contable Inicial"
    override val emptyWorkspaceHint = "No hay registros aÃºn. Cree un elemento o cargue la plantilla inicial para explorar el panel."
    override val saveLabel = "Guardar"
    override val cancelLabel = "Cancelar"
    override val clientNameLabel = "Cliente / RazÃ³n Social"
    override val cnpjLabel = "CNPJ / ID Fiscal"
    override val titleLabel = "TÃ­tulo"
    override val descriptionLabel = "DescripciÃ³n"
    override val amountLabel = "Monto (BRL)"
    override val categoryLabel = "CategorÃ­a"
    override val priorityLabel = "Prioridad"
    override val regimeLabel = "RÃ©gimen Fiscal"
    override val channelLabel = "Canal"
    override val driveUrlLabel = "URL o ID de Google Drive"
    override val obligationCodeLabel = "CÃ³digo Fiscal (ej: DAS, DCTF, SPED)"
    override val newClient = "Nuevo Cliente"
    override val editClient = "Editar Cliente"
    override val deleteClient = "Eliminar Cliente"
    override val confirmDeleteClient = "Â¿Desea eliminar permanentemente el registro de este cliente?"
    override val companyNameLabel = "RazÃ³n Social"
    override val tradeNameLabel = "Nombre Comercial"
    override val emailLabel = "Correo Corporativo"
    override val phoneLabel = "TelÃ©fono / WhatsApp"
    override val accountantOwnerLabel = "Contador Responsable"
    override val monthlyFeeLabel = "Honorario Mensual (BRL)"
    override val notesLabel = "Notas Fiscales"
    override val clientInactiveLabel = "Inactivo"
    override val pendingRequestsSummary = "Solicitudes Pendientes"
    override val upcomingDeadlinesSummary = "PrÃ³ximos Plazos Fiscales"
    override val activeClientsSummary = "Clientes Activos"
    override val quickShortcutsTitle = "Accesos RÃ¡pidos de GestiÃ³n"
    override val viewAllLabel = "Ver todos"
    override val editLabel = "Editar"
    override val deleteLabel = "Eliminar"
    override val validationCompanyRequired = "Ingrese la RazÃ³n Social (mÃ­n. 2 caracteres)."
    override val validationCnpjInvalid = "CNPJ/ID fiscal invÃ¡lido (14 dÃ­gitos vÃ¡lidos)."
    override val validationEmailInvalid = "Correo corporativo invÃ¡lido."
    override val validationPhoneInvalid = "TelÃ©fono invÃ¡lido (10 u 11 dÃ­gitos)."
    override val validationFeeInvalid = "Ingrese un honorario mensual vÃ¡lido."
    override val clientSectionCompany = "IdentificaciÃ³n Empresarial"
    override val clientSectionContact = "Contacto y Responsable"
    override val clientSectionTax = "RÃ©gimen Fiscal y Honorarios"
    override val mrrLabel = "MRR Mensual"
    override val statusActiveOnly = "Activos"
    override val statusInactiveOnly = "Inactivos"
    override val optionalLabel = "Opcional"
    override val navClients = "Clientes"
    override val clientsExclusiveSubtitle = "RFB â€¢ SPED â€¢ eSocial â€¢ e-CAC"
    override val clientsSearchHint = "Buscar razÃ³n social, CNPJ, CNAE, IBGE, UF..."
    override val clientSectionAddress = "DirecciÃ³n Fiscal (SPED 0005)"
    override val clientSectionSped = "SPED / EFD / DCTFWeb"
    override val clientSectionEsocial = "eSocial y Certificado"
    override val naturezaJuridicaLabel = "Naturaleza JurÃ­dica (RFB)"
    override val cnaePrincipalLabel = "CNAE Principal"
    override val inscricaoEstadualLabel = "InscripciÃ³n Estatal (IE)"
    override val inscricaoMunicipalLabel = "InscripciÃ³n Municipal (IM)"
    override val suframaLabel = "InscripciÃ³n SUFRAMA"
    override val cepLabel = "CEP / CÃ³digo Postal"
    override val logradouroLabel = "DirecciÃ³n / Calle"
    override val numeroLabel = "NÃºmero"
    override val complementoLabel = "Complemento"
    override val bairroLabel = "Barrio"
    override val codigoMunicipioIbgeLabel = "CÃ³d. Municipio IBGE (7 dÃ­gitos)"
    override val ufLabel = "UF"
    override val indAtivSpedLabel = "IND_ATIV SPED (0=Industrial / 1=Otros)"
    override val codIncTribLabel = "COD_INC_TRIB EFD"
    override val perfilSpedLabel = "Perfil SPED"
    override val spedEcdLabel = "SPED ECD (Libro Diario)"
    override val spedEcfLabel = "SPED ECF (Impuesto Corporativo)"
    override val efdReinfLabel = "EFD-Reinf (Retenciones)"
    override val dctfWebLabel = "DCTFWeb"
    override val classTribEsocialLabel = "Clasif. Tributaria eSocial (Tab. 08)"
    override val fpasCodeLabel = "CÃ³digo FPAS (Tab. 04)"
    override val codigoTerceirosLabel = "CÃ³d. Terceros"
    override val ratAliquotaLabel = "Tasa RAT (%)"
    override val fapFatorLabel = "Factor FAP (0.5000 a 2.0000)"
    override val desoneracaoFolhaLabel = "ExoneraciÃ³n de NÃ³mina (CPRB)"
    override val certificadoTipoLabel = "Certificado Digital / e-CAC"
    override val certificadoValidadeLabel = "Vencimiento del Certificado"
    override val fiscalDossierTitle = "Ficha Fiscal RFB / SPED / eSocial"
    override val spedObligationsSummary = "SPED ECD / Reinf / DCTFWeb"
    override val viewFiscalDossierLabel = "Ficha RFB/SPED"
    override val filterSpedEcdOnly = "SPED ECD"
    override val filterEfdReinfOnly = "EFD-Reinf"
    override val filterDesoneracaoOnly = "CPRB"
    override val validationCnaeInvalid = "CNAE invÃ¡lido (7 dÃ­gitos: 0000-0/00)."
    override val validationCepInvalid = "CEP invÃ¡lido (8 dÃ­gitos: 00000-000)."
    override val validationIbgeInvalid = "CÃ³digo IBGE invÃ¡lido (7 dÃ­gitos)."
    override val validationUfInvalid = "UF invÃ¡lida (ej: DF, SP)."
    override val validationFpasInvalid = "FPAS invÃ¡lido (3 dÃ­gitos, ej: 515)."
    override val validationTerceirosInvalid = "CÃ³digo Terceros invÃ¡lido (4 dÃ­gitos)."
    override val validationFapInvalid = "FAP debe estar entre 0.5 y 2.0."
    override val validationCertDateInvalid = "Fecha invÃ¡lida (use dd/mm/aaaa)."
    override val navStaffDepartments = "Equipo y Deptos"
    override val staffDepartmentsSubtitle = "Personal â€¢ Departamentos â€¢ SLA"
    override val tabStaff = "Personal"
    override val tabDepartments = "Departamentos"
    override val newStaff = "Nuevo Empleado"
    override val editStaff = "Editar Empleado"
    override val deleteStaff = "Eliminar Empleado"
    override val confirmDeleteStaff = "Â¿Desea eliminar permanentemente a este empleado del estudio?"
    override val newDepartment = "Nuevo Departamento"
    override val editDepartment = "Editar Departamento"
    override val deleteDepartment = "Eliminar Departamento"
    override val confirmDeleteDepartment = "Â¿Desea eliminar permanentemente este departamento?"
    override val staffNameLabel = "Empleado Responsable"
    override val fullNameLabel = "Nombre Completo"
    override val departmentLabel = "Departamento"
    override val departmentCodeLabel = "CÃ³digo Depto (ej: FIS, LAB)"
    override val crcNumberLabel = "Registro CRC"
    override val roleTitleLabel = "Cargo en el Estudio"
    override val specialtyLabel = "Especialidad"
    override val slaHoursLabel = "SLA EstÃ¡ndar (horas)"
    override val managerLabel = "Responsable del Depto"
    override val resolutionNotesLabel = "Notas de ResoluciÃ³n"
    override val directionLabel = "DirecciÃ³n"
    override val linkedRequestLabel = "Solicitud Vinculada"
    override val selectClientLabel = "Vincular Cliente"
    override val selectStaffLabel = "Asignar Empleado"
    override val selectDeptLabel = "Departamento"
    override val editRequest = "Editar Solicitud"
    override val confirmDeleteRequest = "Â¿Desea eliminar esta solicitud operativa?"
    override val editCommunication = "Editar ComunicaciÃ³n"
    override val confirmDeleteCommunication = "Â¿Desea eliminar este registro de comunicaciÃ³n?"
    override val statusLabel = "Estado de Solicitud"
    override val dueDaysLabel = "Plazo (dÃ­as)"
    override val manageTeamShortcut = "Equipo y Deptos"
    override val avgSlaHoursLabel = "SLA Promedio"
    override val validationNameRequired = "Ingrese el nombre completo (mÃ­n. 2 caracteres)."
    override val validationDeptCodeInvalid = "Ingrese el cÃ³digo del departamento (2â€“12 caracteres)."
    override val validationSlaInvalid = "Ingrese un SLA vÃ¡lido entre 1 y 720 horas."
    override val dirOutbound = "Estudio -> Cliente"
    override val dirInbound = "Cliente -> Estudio"
    override val dirInternal = "Interna Estudio"
    override val dashboardViewOverview = "Resumen"
    override val dashboardViewMetrics = "MÃ©tricas Visuales"
    override val metricsScreenTitle = "Central de MÃ©tricas Visuales"
    override val resolvedByDeptTitle = "Solicitudes Resueltas por Departamento"
    override val resolvedByDeptSubtitle = "Volumen completado vs. abierto por Ã¡rea contable"
    override val taxDeadlinesStatusTitle = "Estado Actual de Plazos Fiscales"
    override val taxDeadlinesStatusSubtitle = "Presentados, prÃ³ximos, urgentes (48h) y vencidos"
    override val resolvedLabel = "Resueltas"
    override val openLabel = "Abiertas"
    override val resolutionRateLabel = "Tasa de ResoluciÃ³n"
    override val deadlineFiled = "Presentados"
    override val deadlineUpcoming = "PrÃ³ximos"
    override val deadlineUrgent = "Urgentes"
    override val deadlineOverdue = "Vencidos"
    override val complianceIndexLabel = "Cumplimiento"
    override val unassignedDeptLabel = "General / Sin Depto"
    override val noMetricsDataHint = "No se encontraron registros operativos para el filtro seleccionado."
    override val totalObligationsLabel = "Obligaciones"
    override val faqEntries = listOf(
        FaqEntry("f1", "Fiscal", "Â¿CÃ³mo funcionan las alertas automÃ¡ticas?", "GConta CRM supervisa plazos y envÃ­a notificaciones push ante vencimientos en 48h o retrasos."),
        FaqEntry("f2", "Fiscal", "Â¿QuÃ© documentos enviar para el cierre mensual?", "Facturas XML/PDF, extractos bancarios OFX/PDF, comprobantes de gastos y novedades de nÃ³mina."),
        FaqEntry("f3", "Fiscal", "Â¿CuÃ¡ndo vencen DAS y DCTF?", "El DAS vence generalmente el dÃ­a 20 del mes siguiente y la DCTF el 15Âº dÃ­a hÃ¡bil del segundo mes posterior."),
        FaqEntry("f4", "Documentos", "Â¿CÃ³mo compartir archivos desde Google Drive?", "En Operaciones -> Documentos, toque 'Elegir de Drive / Archivos' o pegue la URL de Google Drive."),
        FaqEntry("f5", "Pagos", "Â¿QuÃ© pasarelas de pago estÃ¡n disponibles?", "PIX EMVCo BR Code, Boleto y Tarjeta vÃ­a APIs REST (Asaas, Stripe, Mercado Pago) con clave en Secrets."),
        FaqEntry("f6", "Seguridad", "Â¿CÃ³mo activar el 2FA?", "Vaya a Admin y Seg. -> 2FA TOTP, actÃ­velo y copie la clave Base32 en Google Authenticator."),
        FaqEntry("f7", "Seguridad", "Â¿CÃ³mo funciona el control RBAC?", "Los administradores asignan roles ADMIN, ACCOUNTANT, AUDITOR o CLIENT en Admin y Seg."),
        FaqEntry("f8", "Cumplimiento", "Â¿CÃ³mo se audita LGPD y GDPR?", "Todas las acciones crÃ­ticas quedan en el Registro de AuditorÃ­a inmutable y se exportan en PDF, CSV y Excel.")
    )
}
