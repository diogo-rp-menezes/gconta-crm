param(
    [switch]$Install
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$functionsDir = Join-Path $projectRoot "functions"
$gradleWrapper = Join-Path $projectRoot "gradlew.bat"

$jdkCandidates = @(
    "C:\Program Files\Android\Android Studio\jbr",
    $env:JAVA_HOME
)
$jdk = $jdkCandidates | Where-Object { $_ -and (Test-Path (Join-Path $_ "bin\java.exe")) } | Select-Object -First 1
if (-not $jdk) {
    throw "JDK 21 não encontrado. Instale o Android Studio ou configure JAVA_HOME."
}
$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$env:Path"

if (-not (Test-Path (Join-Path $functionsDir "node_modules\.bin\firebase.cmd"))) {
    Push-Location $functionsDir
    try { npm install --no-save firebase-tools } finally { Pop-Location }
}

Push-Location $functionsDir
try {
    $env:GCLOUD_PROJECT = "demo-gconta-local"
    $env:GOOGLE_CLOUD_PROJECT = "demo-gconta-local"
    $env:FIRESTORE_EMULATOR_HOST = "127.0.0.1:8085"
    $env:FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099"
    $env:JAVA_HOME = $jdk
    $env:Path = "$jdk\bin;$env:Path"
    & .\node_modules\.bin\firebase.cmd emulators:exec --project demo-gconta-local --config ..\firebase.local.json --only auth,firestore,functions "npm run seed"
    if ($LASTEXITCODE -ne 0) { throw "Falha ao executar o seed nos emuladores." }
} finally {
    Pop-Location
}

if ($Install) {
    & $gradleWrapper :app:installDebug -PfirebaseEmulatorHost=10.0.2.2
    if ($LASTEXITCODE -ne 0) { throw "Falha ao instalar o APK no dispositivo/emulador Android." }
}
