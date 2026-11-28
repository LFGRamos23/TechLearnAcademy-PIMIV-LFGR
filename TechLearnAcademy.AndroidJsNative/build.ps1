param(
    [string]$Sdk = $env:ANDROID_HOME,
    [string]$Java = $env:JAVA_HOME,
    [string]$Node = 'node'
)
$ErrorActionPreference = 'Stop'

# O mesmo projeto e as mesmas tarefas são usados no terminal e no Android Studio.
if ($Java) { $env:JAVA_HOME = $Java }
if ($Sdk) {
    if (!(Test-Path -LiteralPath (Join-Path $Sdk 'platforms\android-36\android.jar'))) {
        throw 'Instale a plataforma Android 36 no SDK informado.'
    }
    $env:ANDROID_HOME = $Sdk
}
# Confere o Node antes de iniciar a conversão do JavaScript.
if (!(Get-Command $Node -ErrorAction SilentlyContinue)) {
    throw 'Node.js não encontrado. Informe -Node com o caminho do executável.'
}
# Usa um cache do projeto quando o ambiente ainda não definiu um cache Gradle.
if (!$env:GRADLE_USER_HOME) {
    $env:GRADLE_USER_HOME = Join-Path $PSScriptRoot '.gradle-user-home'
}
Push-Location $PSScriptRoot
try {
    & '.\gradlew.bat' "-PnodeExecutable=$Node" ':app:assembleDebug' ':app:testarMotorJs' ':app:lintDebug'
    if ($LASTEXITCODE -ne 0) { throw "A compilação ou validação falhou (código $LASTEXITCODE)." }
    Write-Output (Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk')
} finally {
    Pop-Location
}
