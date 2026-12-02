$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$functionsDir = Join-Path $projectRoot "functions"
$gradleWrapper = Join-Path $projectRoot "gradlew.bat"

$jdkCandidates = @("C:\Program Files\Android\Android Studio\jbr", $env:JAVA_HOME)
$jdk = $jdkCandidates | Where-Object { $_ -and (Test-Path (Join-Path $_ "bin\java.exe")) } | Select-Object -First 1
if (-not $jdk) { throw "JDK 21 não encontrado. Instale o Android Studio ou configure JAVA_HOME." }
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$env:Path"

if (-not (Test-Path (Join-Path $functionsDir "node_modules\.bin\firebase.cmd"))) {
    Push-Location $functionsDir
    try { npm install --no-save firebase-tools } finally { Pop-Location }
}

$env:GCLOUD_PROJECT = "demo-gconta-local"
$env:GOOGLE_CLOUD_PROJECT = "demo-gconta-local"
if (-not (Test-Path (Join-Path $projectRoot "firebase.local.json"))) { throw "firebase.local.json ausente." }
Start-Process -FilePath "powershell.exe" -ArgumentList @("-NoExit", "-Command", "Set-Location -LiteralPath '$projectRoot'; & '$functionsDir\node_modules\.bin\firebase.cmd' emulators:start --project demo-gconta-local --only auth,firestore,functions --config firebase.local.json") -WindowStyle Hidden

Start-Process -FilePath "powershell.exe" -ArgumentList @("-NoExit", "-Command", "Set-Location -LiteralPath '$functionsDir'; `$env:JAVA_HOME='$jdk'; `$env:Path='$jdk\bin;' + `$env:Path; `$env:GCLOUD_PROJECT='demo-gconta-local'; `$env:GOOGLE_CLOUD_PROJECT='demo-gconta-local'; `$env:FIRESTORE_EMULATOR_HOST='127.0.0.1:8085'; `$env:FIREBASE_AUTH_EMULATOR_HOST='127.0.0.1:9099'; npm run local") -WindowStyle Hidden

for ($attempt = 0; $attempt -lt 60; $attempt++) {
    if (Test-NetConnection -ComputerName 127.0.0.1 -Port 9099 -InformationLevel Quiet) { break }
    Start-Sleep -Seconds 2
}
if (-not (Test-NetConnection -ComputerName 127.0.0.1 -Port 9099 -InformationLevel Quiet)) {
    throw "Emulador Auth não iniciou. Consulte a saída na janela dos emuladores."
}

$env:FIRESTORE_EMULATOR_HOST = "127.0.0.1:8085"
$env:FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099"
Push-Location $functionsDir
try { npm run seed } finally { Pop-Location }
if ($LASTEXITCODE -ne 0) { throw "Falha ao carregar os dados de demonstração." }

& $gradleWrapper :app:installDebug -PfirebaseEmulatorHost=10.0.2.2
if ($LASTEXITCODE -ne 0) { throw "Falha ao instalar o APK no dispositivo/emulador Android." }

Write-Host "App instalado. Emuladores: Auth 9099, Firestore 8085, Functions 5001."
Write-Host "Login local: admin@local.test / localdev123"
