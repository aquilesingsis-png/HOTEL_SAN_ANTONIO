$ErrorActionPreference = 'Stop'
$Project = Split-Path -Parent $PSScriptRoot
$Jdk21 = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
if (-not (Test-Path "$Jdk21\bin\jpackage.exe")) { throw "No se encontró jpackage de JDK 21 en $Jdk21" }
$env:JAVA_HOME = $Jdk21
$env:Path = "$Jdk21\bin;$env:Path"
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$ImageRoot = Join-Path $Project "target\image-$stamp"
$InputRoot = Join-Path $Project "target\package-input-$stamp"
$OutputRoot = Join-Path $Project "instaladores-$stamp"
# jpackage crea el destino de la imagen; si ya existe puede rechazarlo como
# no escribible aunque la ACL permita escritura. Solo preparamos las carpetas
# que usan Maven y la salida del instalador.
New-Item -ItemType Directory -Force $InputRoot,$OutputRoot | Out-Null
$probe = Join-Path $OutputRoot 'write-test.tmp'
New-Item -ItemType File -Path $probe -Force | Out-Null
Remove-Item -LiteralPath $probe -Force
Push-Location $Project
try {
    & mvn.cmd -Pdespliegue verify "-Dapp.image=$ImageRoot" "-Dapp.input=$InputRoot" "-Dapp.output=$OutputRoot"
    if ($LASTEXITCODE -ne 0) { throw "Falló la creación de la imagen jpackage." }
    & mvn.cmd -Pdespliegue exec:exec@instalador "-Dapp.image=$ImageRoot" "-Dapp.output=$OutputRoot"
    if ($LASTEXITCODE -ne 0) { throw "Falló la creación del instalador EXE." }
    Write-Host "Instalador generado en: $OutputRoot" -ForegroundColor Green
} finally { Pop-Location }
