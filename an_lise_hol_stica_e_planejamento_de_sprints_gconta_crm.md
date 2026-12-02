# Análise Holística & Planejamento Estratégico de Sprints — GConta CRM

## 1. Diagnóstico Arquitetural e Técnico

O **GConta CRM** apresenta uma base funcional robusta e bem alinhada ao domínio contábil, estruturada em uma arquitetura **MVVM com Jetpack Compose** no cliente Android e **Firebase (Firestore, Auth, Cloud Functions, App Check, FCM)** no backend. Contudo, a análise estática da base de código revela pontos críticos de dívida técnica, gargalos de escalabilidade e riscos de segurança que precisam ser endereçados antes de escalar a base de usuários.

---

### 1.1. Camada de UI e Apresentação (`app/src/main/java/com/example/ui`)
* **Pontos Fortes:**
  * Design system coeso baseado em *Bento Grid* (`BentoComponents.kt`), tipografia customizada (`Plus Jakarta Sans` + `JetBrains Mono`) e paleta dedicada (`Color.kt`, `Theme.kt`).
  * Modularização funcional clara por telas (`DashboardScreen`, `ClientsScreen`, `WorkspaceScreen`, `PaymentsScreen`, `AdminComplianceScreen`, `StaffDepartmentsScreen`, `SupportScreen`).
* **Gargalos e Dívida Técnica:**
  * **Monolitos de UI (*God Composables*):** Arquivos como `WorkspaceScreen.kt` (~68 KB), `DashboardScreen.kt` (~60 KB), `ClientFiscalSheets.kt` (~55 KB) e `StaffDepartmentsScreen.kt` (~51 KB) concentram excesso de responsabilidade, estados locais complexos e regras de negócio visuais, dificultando manutenção, recomposição eficiente e testes de UI.
  * **Centralização Excessiva de Strings:** `AppStrings.kt` (~65 KB) funciona como um dicionário monolítico em memória em vez de utilizar recursos nativos (`strings.xml`), inviabilizando internacionalização padrão e aumentando o footprint inicial.

---

### 1.2. Camada de Dados, Estado e Domínio (`data/` e `ui/viewmodel/`)
* **Pontos Fortes:**
  * Separação entre `CrmModels.kt`, `CrmRepository.kt`, `AiSupportRepository.kt` e integrações externas (`AsaasFunctionsClient.kt`, `GoogleDriveService.kt`).
  * Tratamento centralizado de erros do Firestore (`FirestoreErrorHandler.kt`) e suporte offline/local.
* **Gargalos e Dívida Técnica:**
  * **Acoplamento em `CrmRepository.kt` (~65 KB) e `CrmViewModel.kt` (~26 KB):** O repositório atua como um *God Object* que mistura operações de clientes, obrigações fiscais, tarefas, departamentos, cobranças e compliance. O `CrmViewModel` mantém fluxos pesados que tendem a gerar estado inconsistente ou sobrecarga de listeners ativos simultâneos no Firestore.
  * **Integração Google Drive (`GoogleDriveService.kt`):** Necessita revisão quanto à gestão de tokens OAuth, tratamento de expiração de sessão e sincronização assíncrona em segundo plano (WorkManager) para evitar falhas silenciosas no upload de documentos fiscais.

---

### 1.3. Backend, Segurança e Cloud Functions (`firestore.rules`, `functions/`)
* **Pontos Fortes:**
  * Documentação de modelo de dados (`firebase-blueprint.json`), regras de segurança abrangentes (`firestore.rules` ~34 KB) e suíte de testes de regras (`firestore.test.js` ~19 KB).
  * Presença de `AppCheckInitializer.kt` e ambiente de emulação configurado (`firebase.local.json`, `seed-emulator.js`, `start-local.ps1`).
* **Riscos Críticos Identificados:**
  * **Sensibilidade de Dados Financeiros e Fiscais (LGPD):** Como o sistema lida com dados contábeis, chaves PIX (`PixPayloadGenerator.kt`), cobranças Asaas (`AsaasFunctionsClient.kt`) e documentos fiscais, é mandatório garantir que nenhum segredo ou lógica de faturamento sensível resida no cliente, delegando validações críticas e webhooks estritamente para `functions/index.js`.
  * **Complexidade de `firestore.rules`:** Arquivos de regras acima de 30 KB costumam esconder permissões excessivamente permissivas em subcoleções ou exceder limites de avaliação de expressões (`get()`/`exists()`), gerando custos extras de leitura e falhas intermitentes em produção.
  * **Configuração de Build:** A estrutura de pacotes ainda utiliza o namespace padrão `com.example`, o que exige migração planejada antes de publicação em produção (Google Play / distribuição corporativa) para evitar conflitos de `applicationId`.

---

### 1.4. Qualidade, Testes e DevOps
* **Estado Atual:**
  * Existem testes unitários básicos (`ExampleUnitTest.kt`, `ExampleRobolectricTest.kt`, `FcmNotificationTest.kt`) e testes de regras do Firestore (`firestore.test.js` com log em `rules-test.log`).
* **Lacunas:**
  * Ausência de cobertura automatizada para regras críticas de validação (`InputMasksAndValidation.kt` — CPF/CNPJ, cálculos fiscais), gerador de payload PIX (`PixPayloadGenerator.kt`), exportador de relatórios (`ReportExporter.kt`) e fluxos dos ViewModels (`CrmViewModel`, `AiSupportViewModel`).
  * Falta de pipeline CI/CD (GitHub Actions) para rodar `./gradlew test`, lint e `firebase emulators:exec` automaticamente a cada Pull Request.

---

## 2. Roadmap Estratégico — Planejamento das Próximas 4 Sprints

O planejamento abaixo considera ciclos de **2 semanas por sprint**, priorizando **Estabilidade & Segurança** antes de **Escalabilidade & Novas Funcionalidades**.

---

### Sprint 1: Refatoração Estrutural, Higiene de Código e Pipeline CI
**Objetivo:** Reduzir o acoplamento dos arquivos monolíticos, corrigir o namespace do projeto e automatizar a verificação de qualidade.

* **Épico 1.1 — Modularização da Camada de Dados e Domínio**
  * [ ] Quebrar `CrmRepository.kt` (65 KB) em repositórios especializados por domínio: `ClientRepository`, `FiscalObligationRepository`, `FinancialBillingRepository` e `StaffDepartmentRepository`.
  * [ ] Decompor `CrmViewModel.kt` em ViewModels específicos por escopo de tela (`DashboardViewModel`, `ClientDetailViewModel`, `WorkspaceViewModel`, `FinancialViewModel`), otimizando o ciclo de vida dos *snapshot listeners* do Firestore.
* **Épico 1.2 — Padronização de Projeto & CI/CD**
  * [ ] Migrar o namespace `com.example` para o domínio oficial (ex.: `br.com.gconta.crm`) atualizando `build.gradle.kts`, `AndroidManifest.xml`, `google-services.json` e imports.
  * [ ] Configurar workflow do **GitHub Actions** para executar build Debug, testes unitários (`./gradlew testDebugUnitTest`), Android Lint e testes de regras do Firestore no emulador.
* **Critérios de Aceite da Sprint 1:**
  * Nenhum repositório ou ViewModel acima de 400 linhas.
  * Pipeline CI verde bloqueando merges com falhas de compilação ou testes.

---

### Sprint 2: Blindagem de Segurança, LGPD e Confiabilidade Financeira
**Objetivo:** Auditar e endurecer `firestore.rules`, proteger fluxos financeiros (Asaas/PIX) e garantir resiliência nas Cloud Functions.

* **Épico 2.1 — Auditoria e Otimização de `firestore.rules`**
  * [ ] Revisar todas as regras em `firestore.rules` aplicando o princípio do menor privilégio baseado em papéis (`ADMIN`, `CONTADOR`, `ASSISTENTE`, `CLIENTE`).
  * [ ] Reduzir chamadas encadeadas de `get()` nas regras utilizando Custom Claims do Firebase Auth para verificação de *roles* e `tenantId`/`escritorioId`.
  * [ ] Expandir `firestore.test.js` para cobrir cenários negativos (tentativa de leitura cruzada entre escritórios/clientes, escalonamento de privilégio e alteração indevida de status de pagamento).
* **Épico 2.2 — Resiliência Backend (`functions/index.js`) e Integração Asaas**
  * [ ] Implementar idempotência nos webhooks e chamadas de criação de cobrança em `functions/index.js` para evitar duplicidade de faturas no Asaas.
  * [ ] Validar rigorosamente tokens do **Firebase App Check** em todas as *Callable Functions* (`AsaasFunctionsClient.kt`).
  * [ ] Criar trilha de auditoria (*Audit Logs* imutáveis no Firestore) para alterações em obrigações fiscais, baixas financeiras e permissões de compliance (`AdminComplianceScreen`).
* **Critérios de Aceite da Sprint 2:**
  * 100% dos caminhos do `firebase-blueprint.json` cobertos por testes positivos e negativos em `firestore.test.js`.
  * App Check habilitado e validado em todas as Cloud Functions críticas.

---

### Sprint 3: Decomposição de UI, Performance Compose e Suíte de Testes
**Objetivo:** Eliminar gargalos de recomposição nas telas pesadas e elevar a cobertura de testes das regras de negócio no cliente.

* **Épico 3.1 — Componentização dos *God Composables***
  * [ ] Extrair subcomponentes stateless e previews isolados de `WorkspaceScreen.kt`, `DashboardScreen.kt`, `ClientFiscalSheets.kt` e `StaffDepartmentsScreen.kt`.
  * [ ] Otimizar listas e gráficos (`DashboardChartsModule.kt`) com chaves estáveis (`key`) em `LazyColumn`/`LazyRow` e estados derivados (`derivedStateOf`) para evitar recomposições desnecessárias.
  * [ ] Migrar textos estáticos de `AppStrings.kt` para `res/values/strings.xml` (mantendo apenas formatadores dinâmicos em Kotlin).
* **Épico 3.2 — Cobertura de Testes Unitários e de UI**
  * [ ] Criar testes unitários completos para `InputMasksAndValidation.kt` (validação de dígitos verificadores de CPF/CNPJ, máscaras monetárias, datas fiscais).
  * [ ] Testar geração de payload EMV/BRCode em `PixPayloadGenerator.kt` e geração de arquivos PDF/CSV em `ReportExporter.kt`.
  * [ ] Adicionar testes de UI com Compose Test Rule para os fluxos críticos: Login (`AuthScreen`), Cadastro de Cliente e Baixa de Obrigação Fiscal.
* **Critérios de Aceite da Sprint 3:**
  * Cobertura de testes unitários $\ge 80\%$ no pacote `core/` e nos ViewModels.
  * Queda mensurável de recomposições redundantes via Layout Inspector no Dashboard e Workspace.

---

### Sprint 4: Evolução de Produto — Automação Fiscal, IA e Experiência Offline
**Objetivo:** Entregar funcionalidades de alto valor agregado para escritórios contábeis, aprimorando o assistente de IA e a gestão documental.

* **Épico 4.1 — Sincronização Documental Resiliente (Google Drive + WorkManager)**
  * [ ] Refatorar `GoogleDriveService.kt` para operar via `WorkManager` com política de *retry* exponencial, permitindo envio de guias e comprovantes mesmo com oscilação de rede.
  * [ ] Adicionar status visual de sincronização (Pendente, Enviando, Sincronizado, Erro) diretamente nos cards do cliente e workspace.
* **Épico 4.2 — Evolução do Assistente de Suporte IA (`AiSupportViewModel`)**
  * [ ] Enriquecer o contexto enviado ao `AiSupportRepository.kt` com metadados resumidos do cliente/obrigação selecionada (sem expor dados sensíveis desnecessários), permitindo respostas contextualizadas sobre prazos fiscais e pendências.
  * [ ] Implementar histórico persistente de sessões de suporte e sugestões rápidas (*quick prompts*) baseadas nos alertas do `AdminComplianceScreen`.
* **Épico 4.3 — Alertas Proativos via FCM e Notificações Locais**
  * [ ] Integrar agendamentos automáticos em `functions/index.js` (Cloud Scheduler) para disparar notificações via `GContaFirebaseMessagingService` 5 dias e 1 dia antes do vencimento de obrigações fiscais e faturas.
* **Critérios de Aceite da Sprint 4:**
  * Upload de documentos funcionando em modo offline-first com sincronização automática ao recuperar conexão.
  * Alertas push de vencimento entregues com deep-link direto para a ficha do cliente.

---

## 3. Matriz de Priorização (Impacto vs. Esforço)

| Iniciativa | Impacto | Esforço | Prioridade | Sprint Alvo |
| :--- | :---: | :---: | :---: | :---: |
| Auditoria de `firestore.rules` + Custom Claims | Crítico | Médio | **P0** | Sprint 2 |
| Quebra de `CrmRepository` e `CrmViewModel` | Alto | Alto | **P0** | Sprint 1 |
| Migração de namespace (`com.example`) + CI/CD | Alto | Baixo | **P0** | Sprint 1 |
| Idempotência Asaas & App Check nas Functions | Crítico | Médio | **P1** | Sprint 2 |
| Testes unitários em `core/` (PIX, Validações, Reports) | Alto | Baixo | **P1** | Sprint 3 |
| Decomposição de `WorkspaceScreen` e `DashboardScreen` | Médio | Alto | **P2** | Sprint 3 |
| Upload resiliente via WorkManager (`GoogleDriveService`) | Alto | Médio | **P2** | Sprint 4 |
| Contexto inteligente no `AiSupportRepository` + Push FCM | Médio | Médio | **P3** | Sprint 4 |
```

O documento contém o diagnóstico técnico completo por camada (UI/Compose, Repositórios/ViewModels, Segurança Firestore/Functions e Qualidade) e o roadmap detalhado para as **4 próximas sprints** com épicos, tarefas técnicas e critérios de aceite.

Deseja que eu comece executando alguma tarefa da **Sprint 1** — como estruturar a quebra do `CrmRepository.kt` ou configurar o pipeline CI do GitHub Actions?