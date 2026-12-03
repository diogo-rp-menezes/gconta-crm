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
    override val appSubtitle = "Inteligência Contábil, Fiscal & Compliance"
    override val signInTitle = "Plataforma Contábil Corporativa"
    override val signInSubtitle = "Centralize solicitações, documentos no Google Drive, prazos fiscais, pagamentos PIX/API, suporte 24h com IA e auditoria LGPD/GDPR."
    override val signInWithGoogle = "Entrar com Google"
    override val privacyNotice = "Protegido com Google Sign-In, 2FA TOTP, RBAC e conformidade LGPD/GDPR."
    override val navDashboard = "Painel"
    override val navWorkspace = "Operações"
    override val navPayments = "Pagamentos"
    override val navSupport = "Suporte 24h"
    override val navAdmin = "Admin & Seg."
    override val navSecurity = "Segurança"
    override val tabClients = "Clientes"
    override val tabRequests = "Solicitações"
    override val tabDeadlines = "Prazos Fiscais"
    override val tabDocuments = "Documentos"
    override val tabComms = "Comunicações"
    override val kpiSummary = "Resumo Executivo"
    override val activeRequests = "Processos Ativos"
    override val urgentAlerts = "Vencimentos Urgentes"
    override val monthlyRevenue = "Receita / Honorários"
    override val slaCompliance = "Taxa SLA Fiscal"
    override val processDistribution = "Status dos Processos em Tempo Real"
    override val monthlyObligationsChart = "Obrigações & Recebimentos por Categoria"
    override val exportMonthlyReport = "Exportar Relatório Mensal"
    override val exportPdf = "PDF"
    override val exportCsv = "CSV"
    override val exportExcel = "Excel (.xls)"
    override val sendPushAlert = "Disparar Alerta Push"
    override val pushSentToast = "Notificação push de vencimento fiscal enviada!"
    override val notifChannelName = "Alertas Fiscais Urgentes"
    override val notifChannelDesc = "Notificações automáticas de guias DAS, DCTF, SPED e prazos próximos do vencimento."
    override val searchPlaceholder = "Buscar cliente, CNPJ, guia ou protocolo..."
    override val filterAll = "Todos"
    override val statusPending = "Pendente"
    override val statusInProgress = "Em Análise"
    override val statusAwaitingDocs = "Aguard. Docs"
    override val statusCompleted = "Concluído"
    override val paid = "Pago"
    override val pending = "Pendente"
    override val newRequest = "Nova Solicitação"
    override val newDeadline = "Novo Prazo Fiscal"
    override val newDocument = "Disponibilizar Doc"
    override val newCommunication = "Registrar Contato"
    override val newPayment = "Nova Cobrança"
    override val attachFromDrive = "Selecionar do Drive / Arquivos"
    override val linkGoogleDrive = "Vincular Link Google Drive"
    override val openDriveFile = "Abrir Documento"
    override val generatePix = "Gerar PIX Copia e Cola"
    override val copyPixCode = "Copiar Código PIX"
    override val pixCopied = "Código PIX copiado para a área de transferência!"
    override val markAsPaid = "Confirmar Pagamento"
    override val markFiled = "Marcar Entregue"
    override val advanceStatus = "Avançar Etapa"
    override val gatewayStatusTitle = "Integração API de Pagamentos"
    override val gatewayConfigured = "Asaas conectado pelo servidor. A confirmação do pagamento vem do webhook."
    override val gatewayMissingKey = "Cobranças online estão desativadas até publicar as Cloud Functions e configurar os segredos."
    override val paymentRecordedLocally = "Cobrança registrada apenas no CRM; nada foi enviado ao gateway."
    override val asaasChargeCreated = "Cobrança criada no Asaas. A confirmação de pagamento será sincronizada pelo webhook."
    override val openPaymentInvoice = "Abrir cobrança no Asaas"
    override val aiBotTitle = "Chatbot 24h"
    override val aiBotSubtitle = "Atendimento automatizado para dúvidas fiscais, documentos, prazos e suporte"
    override val aiPromptHint = "Pergunte sobre DAS, SPED, prazos, Drive ou pagamentos..."
    override val aiWelcomeMsg = "Olá! Sou o assistente contábil e suporte técnico 24h da GConta CRM. Posso consultar o status dos seus prazos e explicar serviços, documentos e pagamentos."
    override val aiQuickPrompts = listOf(
        "Quais prazos fiscais estão urgentes?",
        "Quais documentos preciso para o fechamento mensal?",
        "Como funciona o envio pelo Google Drive?",
        "Qual a diferença entre Simples Nacional e Lucro Presumido?"
    )
    override val clearChatLabel = "Limpar conversa"
    override val faqTitle = "Perguntas Frequentes (FAQ)"
    override val faqSearchHint = "Buscar no FAQ (ex: DAS, Drive, PIX, 2FA, LGPD)..."
    override val askAiAboutFaq = "Perguntar ao Chatbot"
    override val adminAnalyticsTitle = "Dashboard Administrativo & Desempenho"
    override val adminPerformanceMetrics = "Métricas Globais de Desempenho"
    override val adminActivityReportTitle = "Relatório Geral de Atividade da Plataforma"
    override val exportAdminPdf = "Atividade (PDF)"
    override val exportAdminCsv = "Atividade (CSV)"
    override val rbacTitle = "Gerenciamento de Usuários & RBAC"
    override val rbacSearchHint = "Filtrar usuário por nome, e-mail ou função..."
    override val userActiveLabel = "Ativo"
    override val userSuspendedLabel = "Suspenso"
    override val rbacMatrixSummary = "ADMIN: Controle total e RBAC  |  ACCOUNTANT: Processos, Guias e Docs  |  AUDITOR: Leitura e Auditoria  |  CLIENT: Portal e Pagamentos"
    override val reportsModuleTitle = "Módulo de Relatórios & Insights"
    override val periodAll = "Todo Período"
    override val period30Days = "30 Dias"
    override val period7Days = "7 Dias"
    override val reportPreviewTitle = "Pré-visualização do Relatório"
    override val tapChartHint = "Toque nas fatias ou barras do gráfico para inspecionar detalhes"
    override val security2faTitle = "Autenticação de Dois Fatores (2FA TOTP)"
    override val firebaseMfaSetupInfo = "A verificação será aplicada pelo Firebase Authentication durante o login. Confirme sua conta Google para registrar o autenticador."
    override val firebaseMfaEnrollmentInfo = "Adicione esta chave ao seu autenticador e informe o código atual para concluir o cadastro no Firebase."
    override val enable2fa = "Ativar 2FA"
    override val disable2fa = "Desativar 2FA"
    override val verify2faCode = "Verificar Código 2FA"
    override val enter6DigitCode = "Código de 6 dígitos (Google Authenticator / Authy)"
    override val totpCurrentPreview = "Código TOTP Atual (teste)"
    override val totpSecretLabel = "Chave Secreta Base32"
    override val twoFactorChallengeTitle = "Verificação em Duas Etapas Obrigatória"
    override val twoFactorInvalidCode = "Código TOTP inválido. Verifique seu autenticador e tente novamente."
    override val copyOtpAuthUriLabel = "Copiar Link otpauth://"
    override val otpCountdownLabel = "Renova em"
    override val rbacRestrictedTitle = "Acesso Administrativo Restrito (RBAC)"
    override val rbacRestrictedBody = "Dados administrativos globais, métricas da equipe e gestão de permissões RBAC são restritos às funções ADMIN e AUDITOR."
    override val currentRoleLabel = "Sua Função Atual"
    override val accountSuspendedTitle = "Acesso Suspenso pelo Administrador"
    override val accountSuspendedBody = "Sua conta está temporariamente desativada no controle RBAC do GConta CRM. Contate a diretoria@gcontadf.com."
    override val lgpdTitle = "Conformidade LGPD & GDPR"
    override val lgpdConsentLabel = "Consentimento de tratamento de dados corporativos (LGPD/GDPR) ativo"
    override val auditTrailTitle = "Trilha de Auditoria Imutável"
    override val preferencesTitle = "Idioma, Aparência & Sessão"
    override val languageLabel = "Idioma da Plataforma"
    override val themeLabel = "Tema Visual (Modo Escuro)"
    override val themeSystem = "Sistema"
    override val themeLight = "Claro"
    override val themeDark = "Escuro"
    override val signOutLabel = "Encerrar Sessão"
    override val loadStarterTemplates = "Carregar Modelo Inicial Contábil"
    override val emptyWorkspaceHint = "Nenhum registro encontrado. Crie um novo item ou carregue modelos contábeis iniciais para explorar o painel."
    override val saveLabel = "Salvar"
    override val cancelLabel = "Cancelar"
    override val clientNameLabel = "Razão Social / Cliente"
    override val cnpjLabel = "CNPJ"
    override val titleLabel = "Título"
    override val descriptionLabel = "Descrição / Detalhes"
    override val amountLabel = "Valor (R$)"
    override val categoryLabel = "Categoria"
    override val priorityLabel = "Prioridade"
    override val regimeLabel = "Regime Tributário"
    override val channelLabel = "Canal de Atendimento"
    override val driveUrlLabel = "Link ou ID do Google Drive"
    override val obligationCodeLabel = "Obrigação (ex: DAS, DCTF, SPED)"
    override val newClient = "Novo Cliente"
    override val editClient = "Editar Cliente"
    override val deleteClient = "Excluir Cliente"
    override val confirmDeleteClient = "Deseja excluir permanentemente o cadastro deste cliente?"
    override val companyNameLabel = "Razão Social"
    override val tradeNameLabel = "Nome Fantasia"
    override val emailLabel = "E-mail Corporativo"
    override val phoneLabel = "Telefone / WhatsApp"
    override val accountantOwnerLabel = "Contador Responsável"
    override val monthlyFeeLabel = "Honorário Mensal (R$)"
    override val notesLabel = "Observações Fiscais"
    override val clientInactiveLabel = "Inativo"
    override val pendingRequestsSummary = "Solicitações Pendentes"
    override val upcomingDeadlinesSummary = "Próximos Prazos Fiscais"
    override val activeClientsSummary = "Clientes Ativos"
    override val quickShortcutsTitle = "Atalhos Rápidos para Gerenciamento"
    override val viewAllLabel = "Ver todos"
    override val editLabel = "Editar"
    override val deleteLabel = "Excluir"
    override val validationCompanyRequired = "Informe a Razão Social (mín. 2 caracteres)."
    override val validationCnpjInvalid = "CNPJ inválido. Digite 14 dígitos válidos."
    override val validationEmailInvalid = "E-mail corporativo inválido."
    override val validationPhoneInvalid = "Telefone inválido (10 ou 11 dígitos com DDD)."
    override val validationFeeInvalid = "Informe um valor de honorário válido."
    override val clientSectionCompany = "Identificação Empresarial"
    override val clientSectionContact = "Contato & Responsável"
    override val clientSectionTax = "Enquadramento & Honorários"
    override val mrrLabel = "Honorários MRR"
    override val statusActiveOnly = "Ativos"
    override val statusInactiveOnly = "Inativos"
    override val optionalLabel = "Opcional"
    override val navClients = "Clientes"
    override val clientsExclusiveSubtitle = "RFB • SPED • eSocial • e-CAC"
    override val clientsSearchHint = "Buscar razão social, CNPJ, CNAE, IBGE, UF..."
    override val clientSectionAddress = "Endereço Fiscal (SPED 0005)"
    override val clientSectionSped = "SPED / EFD / DCTFWeb"
    override val clientSectionEsocial = "eSocial & Certificado"
    override val naturezaJuridicaLabel = "Natureza Jurídica (RFB)"
    override val cnaePrincipalLabel = "CNAE Principal"
    override val inscricaoEstadualLabel = "Inscrição Estadual (IE)"
    override val inscricaoMunicipalLabel = "Inscrição Municipal (IM)"
    override val suframaLabel = "Inscrição SUFRAMA"
    override val cepLabel = "CEP"
    override val logradouroLabel = "Logradouro / Endereço"
    override val numeroLabel = "Número"
    override val complementoLabel = "Complemento"
    override val bairroLabel = "Bairro"
    override val codigoMunicipioIbgeLabel = "Cód. Município IBGE (7 dígitos)"
    override val ufLabel = "UF"
    override val indAtivSpedLabel = "IND_ATIV SPED (0=Indústria / 1=Outros)"
    override val codIncTribLabel = "COD_INC_TRIB EFD-Contribuições"
    override val perfilSpedLabel = "Perfil SPED EFD-ICMS/IPI"
    override val spedEcdLabel = "SPED ECD (Livro Diário Digital)"
    override val spedEcfLabel = "SPED ECF (IRPJ/CSLL)"
    override val efdReinfLabel = "EFD-Reinf (Retenções R-2000/4000)"
    override val dctfWebLabel = "DCTFWeb (Previdenciário & Tributos)"
    override val classTribEsocialLabel = "Class. Tributária eSocial (Tab. 08)"
    override val fpasCodeLabel = "Código FPAS (Tabela 04)"
    override val codigoTerceirosLabel = "Cód. Terceiros / Outras Entidades"
    override val ratAliquotaLabel = "Alíquota RAT / GIIL-RAT (%)"
    override val fapFatorLabel = "Fator FAP (0.5000 a 2.0000)"
    override val desoneracaoFolhaLabel = "Desoneração da Folha (CPRB)"
    override val certificadoTipoLabel = "Certificado / Acesso e-CAC"
    override val certificadoValidadeLabel = "Validade do Certificado"
    override val fiscalDossierTitle = "Ficha Cadastral RFB / SPED / eSocial"
    override val spedObligationsSummary = "SPED ECD / Reinf / DCTFWeb"
    override val viewFiscalDossierLabel = "Ficha RFB/SPED"
    override val filterSpedEcdOnly = "SPED ECD"
    override val filterEfdReinfOnly = "EFD-Reinf"
    override val filterDesoneracaoOnly = "CPRB"
    override val validationCnaeInvalid = "CNAE inválido. Informe 7 dígitos (0000-0/00)."
    override val validationCepInvalid = "CEP inválido. Informe 8 dígitos (00000-000)."
    override val validationIbgeInvalid = "Código IBGE inválido. Informe 7 dígitos."
    override val validationUfInvalid = "UF inválida (ex: DF, SP, RJ)."
    override val validationFpasInvalid = "FPAS inválido. Informe 3 dígitos (ex: 515)."
    override val validationTerceirosInvalid = "Código Terceiros inválido (4 dígitos, ex: 0115)."
    override val validationFapInvalid = "FAP deve estar entre 0.5 e 2.0."
    override val validationCertDateInvalid = "Data inválida. Use o formato dd/mm/aaaa."
    override val navStaffDepartments = "Equipe & Deptos"
    override val staffDepartmentsSubtitle = "Funcionários • Departamentos • SLA"
    override val tabStaff = "Funcionários"
    override val tabDepartments = "Departamentos"
    override val newStaff = "Novo Funcionário"
    override val editStaff = "Editar Funcionário"
    override val deleteStaff = "Excluir Funcionário"
    override val confirmDeleteStaff = "Deseja excluir permanentemente este funcionário do escritório?"
    override val newDepartment = "Novo Departamento"
    override val editDepartment = "Editar Departamento"
    override val deleteDepartment = "Excluir Departamento"
    override val confirmDeleteDepartment = "Deseja excluir permanentemente este departamento?"
    override val staffNameLabel = "Funcionário Responsável"
    override val fullNameLabel = "Nome Completo"
    override val departmentLabel = "Departamento"
    override val departmentCodeLabel = "Sigla / Código (ex: FIS, DP)"
    override val crcNumberLabel = "Registro CRC (ex: CRC-DF 018422/O)"
    override val roleTitleLabel = "Cargo no Escritório"
    override val specialtyLabel = "Especialidade"
    override val slaHoursLabel = "SLA Padrão (horas)"
    override val managerLabel = "Gestor / Coordenador"
    override val resolutionNotesLabel = "Notas de Atendimento / Resolução"
    override val directionLabel = "Direção do Contato"
    override val linkedRequestLabel = "Solicitação Vinculada"
    override val selectClientLabel = "Vincular Cliente"
    override val selectStaffLabel = "Atribuir Funcionário"
    override val selectDeptLabel = "Departamento Atuante"
    override val editRequest = "Editar Solicitação"
    override val confirmDeleteRequest = "Deseja excluir esta solicitação operacional?"
    override val editCommunication = "Editar Comunicação"
    override val confirmDeleteCommunication = "Deseja excluir este registro de comunicação?"
    override val statusLabel = "Status da Solicitação"
    override val dueDaysLabel = "Prazo (dias a partir de hoje)"
    override val manageTeamShortcut = "Equipe & Deptos"
    override val avgSlaHoursLabel = "SLA Médio"
    override val validationNameRequired = "Informe o nome completo (mín. 2 caracteres)."
    override val validationDeptCodeInvalid = "Informe a sigla do departamento (2 a 12 caracteres)."
    override val validationSlaInvalid = "Informe um SLA válido entre 1 e 720 horas."
    override val dirOutbound = "Escritório -> Cliente"
    override val dirInbound = "Cliente -> Escritório"
    override val dirInternal = "Interna Escritório"
    override val dashboardViewOverview = "Visão Geral"
    override val dashboardViewMetrics = "Métricas Visuais"
    override val metricsScreenTitle = "Central de Métricas Visuais"
    override val resolvedByDeptTitle = "Solicitações Resolvidas por Departamento"
    override val resolvedByDeptSubtitle = "Volume concluído vs. em aberto por setor contábil"
    override val taxDeadlinesStatusTitle = "Status Atual dos Prazos Fiscais"
    override val taxDeadlinesStatusSubtitle = "Entregues, próximos, urgentes (48h) e em atraso"
    override val resolvedLabel = "Resolvidas"
    override val openLabel = "Em Aberto"
    override val resolutionRateLabel = "Taxa de Resolução"
    override val deadlineFiled = "Entregues"
    override val deadlineUpcoming = "Próximos"
    override val deadlineUrgent = "Urgentes"
    override val deadlineOverdue = "Em Atraso"
    override val complianceIndexLabel = "Conformidade"
    override val unassignedDeptLabel = "Geral / Sem Depto"
    override val noMetricsDataHint = "Nenhum dado operacional encontrado para o filtro selecionado."
    override val totalObligationsLabel = "Obrigações"
    override val faqEntries = listOf(
        FaqEntry("f1", "Fiscal", "Como funcionam os alertas automáticos de vencimento?", "O GConta CRM monitora prazos de DAS, DCTF, SPED, FGTS e IRPJ e dispara notificações push sempre que uma guia entra em janela de 48h ou atraso."),
        FaqEntry("f2", "Fiscal", "Quais documentos enviar todo mês para apuração de impostos?", "Notas fiscais de entrada/saída (XML/PDF), extratos bancários em OFX/PDF, comprovantes de despesas operacionais e folha de ponto ou admissões."),
        FaqEntry("f3", "Fiscal", "Quando vence o DAS do Simples Nacional e a DCTF?", "Em regra, o DAS vence no dia 20 de cada mês subsequente ao período de apuração, e a DCTF até o 15º dia útil do 2º mês subsequente (antecipando se não houver expediente bancário)."),
        FaqEntry("f4", "Documentos", "Como enviar ou acessar arquivos pelo Google Drive?", "Na aba Operações -> Documentos, toque em 'Selecionar do Drive / Arquivos' para escolher arquivos via Android Document Picker ou cole o link compartilhado do Google Drive."),
        FaqEntry("f5", "Pagamentos", "Quais métodos e gateways de pagamento são suportados?", "Suportamos PIX BR Code (EMVCo com CRC16), Boleto e Cartão via APIs REST (Asaas, Stripe e Mercado Pago) configuradas com chave segura no Secrets."),
        FaqEntry("f6", "Segurança", "Como ativar a autenticação de dois fatores (2FA)?", "Acesse Admin & Seg. -> Segurança 2FA TOTP, copie a chave Base32 para o Google Authenticator ou Authy e valide com o código de 6 dígitos."),
        FaqEntry("f7", "Segurança", "Como funciona o controle de acesso por funções (RBAC)?", "Administradores gerenciam funções (ADMIN, ACCOUNTANT, AUDITOR, CLIENT) na seção Admin & Seg., garantindo isolamento de dados e menor privilégio."),
        FaqEntry("f8", "LGPD/GDPR", "Como auditar acessos e exportar relatórios para compliance?", "Todas as ações críticas ficam registradas na Trilha de Auditoria imutável. Relatórios mensais podem ser exportados em PDF, CSV e Excel no Painel.")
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
    override val validationPhoneInvalid = "Invalid phone number (10–11 digits)."
    override val validationFeeInvalid = "Enter a valid monthly fee amount."
    override val clientSectionCompany = "Company Identity"
    override val clientSectionContact = "Contact & Owner"
    override val clientSectionTax = "Tax Regime & Billing"
    override val mrrLabel = "Monthly MRR"
    override val statusActiveOnly = "Active"
    override val statusInactiveOnly = "Inactive"
    override val optionalLabel = "Optional"
    override val navClients = "Clients"
    override val clientsExclusiveSubtitle = "RFB • SPED • eSocial • e-CAC"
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
    override val staffDepartmentsSubtitle = "Office Staff • Departments • SLA"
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
    override val validationDeptCodeInvalid = "Enter department code (2–12 chars)."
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
    override val signInSubtitle = "Centralice solicitudes, documentos en Google Drive, plazos fiscales, pagos PIX/API, soporte 24h con IA y auditoría LGPD/GDPR."
    override val signInWithGoogle = "Iniciar sesión con Google"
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
    override val monthlyRevenue = "Facturación Mensual"
    override val slaCompliance = "Tasa SLA Fiscal"
    override val processDistribution = "Estado de Procesos en Tiempo Real"
    override val monthlyObligationsChart = "Obligaciones y Cobros por Categoría"
    override val exportMonthlyReport = "Exportar Informe Mensual"
    override val exportPdf = "PDF"
    override val exportCsv = "CSV"
    override val exportExcel = "Excel (.xls)"
    override val sendPushAlert = "Enviar Alerta Push"
    override val pushSentToast = "¡Notificación push de plazo fiscal enviada!"
    override val notifChannelName = "Alertas Fiscales Urgentes"
    override val notifChannelDesc = "Notificaciones automáticas de impuestos y vencimientos próximos."
    override val searchPlaceholder = "Buscar cliente, CNPJ, obligación o ticket..."
    override val filterAll = "Todos"
    override val statusPending = "Pendiente"
    override val statusInProgress = "En Análisis"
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
    override val copyPixCode = "Copiar Código PIX"
    override val pixCopied = "¡Código PIX copiado al portapapeles!"
    override val markAsPaid = "Confirmar Pago"
    override val markFiled = "Marcar Presentado"
    override val advanceStatus = "Avanzar Etapa"
    override val gatewayStatusTitle = "Integración API de Pagos"
    override val gatewayConfigured = "Asaas está conectado a través del servidor. La confirmación llega por webhook."
    override val gatewayMissingKey = "Los cobros online están desactivados hasta publicar Cloud Functions y configurar los secretos."
    override val paymentRecordedLocally = "Cobro registrado solo en el CRM; no se envió a ninguna pasarela."
    override val asaasChargeCreated = "Cobro creado en Asaas. La confirmación del pago se sincronizará por webhook."
    override val openPaymentInvoice = "Abrir cobro en Asaas"
    override val aiBotTitle = "Chatbot 24h"
    override val aiBotSubtitle = "Soporte automatizado para dudas fiscales, documentos y ayuda técnica"
    override val aiPromptHint = "Pregunte sobre impuestos, Drive, cobros o soporte..."
    override val aiWelcomeMsg = "¡Hola! Soy el asistente contable y soporte técnico 24h de GConta CRM. Puedo revisar sus plazos y explicar servicios, documentos y pagos."
    override val aiQuickPrompts = listOf(
        "¿Qué plazos fiscales son urgentes ahora?",
        "¿Qué documentos se requieren para el cierre mensual?",
        "¿Cómo compartir archivos desde Google Drive?",
        "¿Cómo activar el 2FA y revisar auditoría?"
    )
    override val clearChatLabel = "Limpiar chat"
    override val faqTitle = "Preguntas Frecuentes (FAQ)"
    override val faqSearchHint = "Buscar en FAQ (ej: DAS, Drive, PIX, 2FA, LGPD)..."
    override val askAiAboutFaq = "Preguntar al Bot"
    override val adminAnalyticsTitle = "Dashboard Administrativo y Desempeño"
    override val adminPerformanceMetrics = "Métricas Globales de Desempeño"
    override val adminActivityReportTitle = "Informe General de Actividad"
    override val exportAdminPdf = "Actividad (PDF)"
    override val exportAdminCsv = "Actividad (CSV)"
    override val rbacTitle = "Gestión de Usuarios y RBAC"
    override val rbacSearchHint = "Filtrar usuarios por nombre, correo o rol..."
    override val userActiveLabel = "Activo"
    override val userSuspendedLabel = "Suspendido"
    override val rbacMatrixSummary = "ADMIN: Control total y RBAC  |  ACCOUNTANT: Flujos y Docs  |  AUDITOR: Lectura y Auditoría  |  CLIENT: Portal y Pagos"
    override val reportsModuleTitle = "Módulo de Informes e Insights"
    override val periodAll = "Todo el Período"
    override val period30Days = "30 Días"
    override val period7Days = "7 Días"
    override val reportPreviewTitle = "Vista Previa del Informe"
    override val tapChartHint = "Toque las secciones o barras del gráfico para inspeccionar detalles"
    override val security2faTitle = "Autenticación de Dos Factores (2FA TOTP)"
    override val firebaseMfaSetupInfo = "Firebase Authentication solicitará el código al iniciar sesión. Confirme su cuenta Google para registrar el autenticador."
    override val firebaseMfaEnrollmentInfo = "Agregue esta clave a su autenticador e ingrese el código actual para terminar el registro en Firebase."
    override val enable2fa = "Activar 2FA"
    override val disable2fa = "Desactivar 2FA"
    override val verify2faCode = "Verificar Código 2FA"
    override val enter6DigitCode = "Código de 6 dígitos (Google Authenticator / Authy)"
    override val totpCurrentPreview = "Código TOTP Actual (vista previa)"
    override val totpSecretLabel = "Clave Secreta Base32"
    override val twoFactorChallengeTitle = "Verificación en Dos Pasos Requerida"
    override val twoFactorInvalidCode = "Código TOTP inválido. Verifique su aplicación autenticadora."
    override val copyOtpAuthUriLabel = "Copiar Enlace otpauth://"
    override val otpCountdownLabel = "Se renueva en"
    override val rbacRestrictedTitle = "Acceso Administrativo Restringido (RBAC)"
    override val rbacRestrictedBody = "Las métricas globales y la gestión de usuarios RBAC están restringidas a los roles ADMIN y AUDITOR."
    override val currentRoleLabel = "Su Rol Actual"
    override val accountSuspendedTitle = "Cuenta Suspendida"
    override val accountSuspendedBody = "Su acceso a GConta CRM ha sido suspendido por el administrador RBAC. Contacte a diretoria@gcontadf.com."
    override val lgpdTitle = "Cumplimiento LGPD y GDPR"
    override val lgpdConsentLabel = "Consentimiento de tratamiento de datos corporativos activo"
    override val auditTrailTitle = "Registro de Auditoría Inmutable"
    override val preferencesTitle = "Idioma, Apariencia y Sesión"
    override val languageLabel = "Idioma de la Plataforma"
    override val themeLabel = "Tema Visual (Modo Oscuro)"
    override val themeSystem = "Sistema"
    override val themeLight = "Claro"
    override val themeDark = "Oscuro"
    override val signOutLabel = "Cerrar Sesión"
    override val loadStarterTemplates = "Cargar Plantilla Contable Inicial"
    override val emptyWorkspaceHint = "No hay registros aún. Cree un elemento o cargue la plantilla inicial para explorar el panel."
    override val saveLabel = "Guardar"
    override val cancelLabel = "Cancelar"
    override val clientNameLabel = "Cliente / Razón Social"
    override val cnpjLabel = "CNPJ / ID Fiscal"
    override val titleLabel = "Título"
    override val descriptionLabel = "Descripción"
    override val amountLabel = "Monto (BRL)"
    override val categoryLabel = "Categoría"
    override val priorityLabel = "Prioridad"
    override val regimeLabel = "Régimen Fiscal"
    override val channelLabel = "Canal"
    override val driveUrlLabel = "URL o ID de Google Drive"
    override val obligationCodeLabel = "Código Fiscal (ej: DAS, DCTF, SPED)"
    override val newClient = "Nuevo Cliente"
    override val editClient = "Editar Cliente"
    override val deleteClient = "Eliminar Cliente"
    override val confirmDeleteClient = "¿Desea eliminar permanentemente el registro de este cliente?"
    override val companyNameLabel = "Razón Social"
    override val tradeNameLabel = "Nombre Comercial"
    override val emailLabel = "Correo Corporativo"
    override val phoneLabel = "Teléfono / WhatsApp"
    override val accountantOwnerLabel = "Contador Responsable"
    override val monthlyFeeLabel = "Honorario Mensual (BRL)"
    override val notesLabel = "Notas Fiscales"
    override val clientInactiveLabel = "Inactivo"
    override val pendingRequestsSummary = "Solicitudes Pendientes"
    override val upcomingDeadlinesSummary = "Próximos Plazos Fiscales"
    override val activeClientsSummary = "Clientes Activos"
    override val quickShortcutsTitle = "Accesos Rápidos de Gestión"
    override val viewAllLabel = "Ver todos"
    override val editLabel = "Editar"
    override val deleteLabel = "Eliminar"
    override val validationCompanyRequired = "Ingrese la Razón Social (mín. 2 caracteres)."
    override val validationCnpjInvalid = "CNPJ/ID fiscal inválido (14 dígitos válidos)."
    override val validationEmailInvalid = "Correo corporativo inválido."
    override val validationPhoneInvalid = "Teléfono inválido (10 u 11 dígitos)."
    override val validationFeeInvalid = "Ingrese un honorario mensual válido."
    override val clientSectionCompany = "Identificación Empresarial"
    override val clientSectionContact = "Contacto y Responsable"
    override val clientSectionTax = "Régimen Fiscal y Honorarios"
    override val mrrLabel = "MRR Mensual"
    override val statusActiveOnly = "Activos"
    override val statusInactiveOnly = "Inactivos"
    override val optionalLabel = "Opcional"
    override val navClients = "Clientes"
    override val clientsExclusiveSubtitle = "RFB • SPED • eSocial • e-CAC"
    override val clientsSearchHint = "Buscar razón social, CNPJ, CNAE, IBGE, UF..."
    override val clientSectionAddress = "Dirección Fiscal (SPED 0005)"
    override val clientSectionSped = "SPED / EFD / DCTFWeb"
    override val clientSectionEsocial = "eSocial y Certificado"
    override val naturezaJuridicaLabel = "Naturaleza Jurídica (RFB)"
    override val cnaePrincipalLabel = "CNAE Principal"
    override val inscricaoEstadualLabel = "Inscripción Estatal (IE)"
    override val inscricaoMunicipalLabel = "Inscripción Municipal (IM)"
    override val suframaLabel = "Inscripción SUFRAMA"
    override val cepLabel = "CEP / Código Postal"
    override val logradouroLabel = "Dirección / Calle"
    override val numeroLabel = "Número"
    override val complementoLabel = "Complemento"
    override val bairroLabel = "Barrio"
    override val codigoMunicipioIbgeLabel = "Cód. Municipio IBGE (7 dígitos)"
    override val ufLabel = "UF"
    override val indAtivSpedLabel = "IND_ATIV SPED (0=Industrial / 1=Otros)"
    override val codIncTribLabel = "COD_INC_TRIB EFD"
    override val perfilSpedLabel = "Perfil SPED"
    override val spedEcdLabel = "SPED ECD (Libro Diario)"
    override val spedEcfLabel = "SPED ECF (Impuesto Corporativo)"
    override val efdReinfLabel = "EFD-Reinf (Retenciones)"
    override val dctfWebLabel = "DCTFWeb"
    override val classTribEsocialLabel = "Clasif. Tributaria eSocial (Tab. 08)"
    override val fpasCodeLabel = "Código FPAS (Tab. 04)"
    override val codigoTerceirosLabel = "Cód. Terceros"
    override val ratAliquotaLabel = "Tasa RAT (%)"
    override val fapFatorLabel = "Factor FAP (0.5000 a 2.0000)"
    override val desoneracaoFolhaLabel = "Exoneración de Nómina (CPRB)"
    override val certificadoTipoLabel = "Certificado Digital / e-CAC"
    override val certificadoValidadeLabel = "Vencimiento del Certificado"
    override val fiscalDossierTitle = "Ficha Fiscal RFB / SPED / eSocial"
    override val spedObligationsSummary = "SPED ECD / Reinf / DCTFWeb"
    override val viewFiscalDossierLabel = "Ficha RFB/SPED"
    override val filterSpedEcdOnly = "SPED ECD"
    override val filterEfdReinfOnly = "EFD-Reinf"
    override val filterDesoneracaoOnly = "CPRB"
    override val validationCnaeInvalid = "CNAE inválido (7 dígitos: 0000-0/00)."
    override val validationCepInvalid = "CEP inválido (8 dígitos: 00000-000)."
    override val validationIbgeInvalid = "Código IBGE inválido (7 dígitos)."
    override val validationUfInvalid = "UF inválida (ej: DF, SP)."
    override val validationFpasInvalid = "FPAS inválido (3 dígitos, ej: 515)."
    override val validationTerceirosInvalid = "Código Terceros inválido (4 dígitos)."
    override val validationFapInvalid = "FAP debe estar entre 0.5 y 2.0."
    override val validationCertDateInvalid = "Fecha inválida (use dd/mm/aaaa)."
    override val navStaffDepartments = "Equipo y Deptos"
    override val staffDepartmentsSubtitle = "Personal • Departamentos • SLA"
    override val tabStaff = "Personal"
    override val tabDepartments = "Departamentos"
    override val newStaff = "Nuevo Empleado"
    override val editStaff = "Editar Empleado"
    override val deleteStaff = "Eliminar Empleado"
    override val confirmDeleteStaff = "¿Desea eliminar permanentemente a este empleado del estudio?"
    override val newDepartment = "Nuevo Departamento"
    override val editDepartment = "Editar Departamento"
    override val deleteDepartment = "Eliminar Departamento"
    override val confirmDeleteDepartment = "¿Desea eliminar permanentemente este departamento?"
    override val staffNameLabel = "Empleado Responsable"
    override val fullNameLabel = "Nombre Completo"
    override val departmentLabel = "Departamento"
    override val departmentCodeLabel = "Código Depto (ej: FIS, LAB)"
    override val crcNumberLabel = "Registro CRC"
    override val roleTitleLabel = "Cargo en el Estudio"
    override val specialtyLabel = "Especialidad"
    override val slaHoursLabel = "SLA Estándar (horas)"
    override val managerLabel = "Responsable del Depto"
    override val resolutionNotesLabel = "Notas de Resolución"
    override val directionLabel = "Dirección"
    override val linkedRequestLabel = "Solicitud Vinculada"
    override val selectClientLabel = "Vincular Cliente"
    override val selectStaffLabel = "Asignar Empleado"
    override val selectDeptLabel = "Departamento"
    override val editRequest = "Editar Solicitud"
    override val confirmDeleteRequest = "¿Desea eliminar esta solicitud operativa?"
    override val editCommunication = "Editar Comunicación"
    override val confirmDeleteCommunication = "¿Desea eliminar este registro de comunicación?"
    override val statusLabel = "Estado de Solicitud"
    override val dueDaysLabel = "Plazo (días)"
    override val manageTeamShortcut = "Equipo y Deptos"
    override val avgSlaHoursLabel = "SLA Promedio"
    override val validationNameRequired = "Ingrese el nombre completo (mín. 2 caracteres)."
    override val validationDeptCodeInvalid = "Ingrese el código del departamento (2–12 caracteres)."
    override val validationSlaInvalid = "Ingrese un SLA válido entre 1 y 720 horas."
    override val dirOutbound = "Estudio -> Cliente"
    override val dirInbound = "Cliente -> Estudio"
    override val dirInternal = "Interna Estudio"
    override val dashboardViewOverview = "Resumen"
    override val dashboardViewMetrics = "Métricas Visuales"
    override val metricsScreenTitle = "Central de Métricas Visuales"
    override val resolvedByDeptTitle = "Solicitudes Resueltas por Departamento"
    override val resolvedByDeptSubtitle = "Volumen completado vs. abierto por área contable"
    override val taxDeadlinesStatusTitle = "Estado Actual de Plazos Fiscales"
    override val taxDeadlinesStatusSubtitle = "Presentados, próximos, urgentes (48h) y vencidos"
    override val resolvedLabel = "Resueltas"
    override val openLabel = "Abiertas"
    override val resolutionRateLabel = "Tasa de Resolución"
    override val deadlineFiled = "Presentados"
    override val deadlineUpcoming = "Próximos"
    override val deadlineUrgent = "Urgentes"
    override val deadlineOverdue = "Vencidos"
    override val complianceIndexLabel = "Cumplimiento"
    override val unassignedDeptLabel = "General / Sin Depto"
    override val noMetricsDataHint = "No se encontraron registros operativos para el filtro seleccionado."
    override val totalObligationsLabel = "Obligaciones"
    override val faqEntries = listOf(
        FaqEntry("f1", "Fiscal", "¿Cómo funcionan las alertas automáticas?", "GConta CRM supervisa plazos y envía notificaciones push ante vencimientos en 48h o retrasos."),
        FaqEntry("f2", "Fiscal", "¿Qué documentos enviar para el cierre mensual?", "Facturas XML/PDF, extractos bancarios OFX/PDF, comprobantes de gastos y novedades de nómina."),
        FaqEntry("f3", "Fiscal", "¿Cuándo vencen DAS y DCTF?", "El DAS vence generalmente el día 20 del mes siguiente y la DCTF el 15º día hábil del segundo mes posterior."),
        FaqEntry("f4", "Documentos", "¿Cómo compartir archivos desde Google Drive?", "En Operaciones -> Documentos, toque 'Elegir de Drive / Archivos' o pegue la URL de Google Drive."),
        FaqEntry("f5", "Pagos", "¿Qué pasarelas de pago están disponibles?", "PIX EMVCo BR Code, Boleto y Tarjeta vía APIs REST (Asaas, Stripe, Mercado Pago) con clave en Secrets."),
        FaqEntry("f6", "Seguridad", "¿Cómo activar el 2FA?", "Vaya a Admin y Seg. -> 2FA TOTP, actívelo y copie la clave Base32 en Google Authenticator."),
        FaqEntry("f7", "Seguridad", "¿Cómo funciona el control RBAC?", "Los administradores asignan roles ADMIN, ACCOUNTANT, AUDITOR o CLIENT en Admin y Seg."),
        FaqEntry("f8", "Cumplimiento", "¿Cómo se audita LGPD y GDPR?", "Todas las acciones críticas quedan en el Registro de Auditoría inmutable y se exportan en PDF, CSV y Excel.")
    )
}
