# GConta CRM

CRM Android construído com Kotlin e Jetpack Compose. O modo local usa os emuladores Firebase para testar autenticação, dados e cobranças fictícias sem credenciais externas.

## Iniciar o MVP local no Windows

Requisitos: Android Studio com JDK 21 e SDK Android 36, Node.js 22, npm e PowerShell.

1. Inicie um Android Emulator pelo Android Studio.
2. Na raiz do projeto, execute:

   ```powershell
   .\start-local.ps1
   ```

O script instala as dependências de backend, inicia os emuladores Auth/Firestore/Functions em uma janela separada, carrega dados de demonstração e instala o app. Ele usa o projeto fictício `demo-gconta-local` e não exige login Firebase. Na primeira execução, o Firebase CLI baixa os emuladores Java.

Na tela de acesso, use:

- E-mail: `admin@local.test`
- Senha: `localdev123`

O primeiro login cria o usuário nos emuladores. Os dados de exemplo incluem um cliente, departamento e vencimento fiscal. Cobranças criadas no modo local são simuladas e não enviam solicitações ao Asaas. Dados dos emuladores ficam em memória e podem ser apagados ao reiniciar o serviço.

O app conecta a `10.0.2.2` (endereço do host visto pelo Android Emulator). Para dispositivo físico, altere `-PfirebaseEmulatorHost` no `start-local.ps1` para o IP local do computador. Sem essa propriedade Gradle, o build debug usa serviços Firebase configurados no `google-services.json`.

Build e testes Android:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

## Fora do escopo do modo local

Google Sign-In, MFA TOTP, Gemini AI, FCM, Drive e cobrança real Asaas dependem de serviços/credenciais externas. O MVP local usa login de demonstração, ignora App Check e simula apenas a criação de cobrança. Esse modo é restrito ao build debug apontado ao emulador e não deve ser usado em release.

Para executar os testes das regras do Firestore (o comando sobe e desliga os emuladores automaticamente):

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
npm install --no-save firebase @firebase/rules-unit-testing firebase-tools --prefix functions
$env:FIRESTORE_EMULATOR_HOST = "127.0.0.1:8085"
.\functions\node_modules\.bin\firebase.cmd emulators:exec --project demo-gconta-local --config firebase.local.json --only auth,firestore "node --test .\firestore.test.js"
```

## Backend de produção

As cobranças reais são criadas por Firebase Cloud Functions, com chaves no Secret Manager. Para publicar, autentique o Firebase CLI, configure `ASAAS_API_KEY` e um `ASAAS_WEBHOOK_TOKEN` separado, implante `functions` e as regras e configure o webhook Asaas. MFA TOTP requer Firebase Authentication com Identity Platform.
