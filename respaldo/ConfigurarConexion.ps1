[CmdletBinding()]
param([switch]$Reconfigurar, [switch]$ConfigurarApi)

$ErrorActionPreference = 'Stop'
$programa = Join-Path ${env:ProgramFiles} 'HotelSanAntonio'
$launcher = Join-Path $programa 'HotelSanAntonio.exe'
if (-not (Test-Path -LiteralPath $launcher)) { throw "No se encontró el launcher instalado: $launcher" }
if ($Reconfigurar -and $ConfigurarApi) { throw 'Use -Reconfigurar por separado para JDBC o API.' }
if ($Reconfigurar) {
    $identidad = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = [Security.Principal.WindowsPrincipal]::new($identidad)
    if (-not $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) { throw 'La reconfiguración requiere PowerShell como administrador.' }
    $autorizacion = Join-Path ${env:ProgramData} 'HotelSanAntonio\reconfigurar.allow'
    if (-not (Test-Path -LiteralPath $autorizacion)) { throw 'No existe la autorización administrativa para reconfigurar.' }
}
$argumentos = @('--configurar-cli')
if ($ConfigurarApi) {
    $reniec = Read-Host 'Token RENIEC' -AsSecureString
    $reniecBstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($reniec)
    try { $reniecTexto = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($reniecBstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($reniecBstr) }
    $sunat = Read-Host 'Token SUNAT RUC (Enter para reutilizar RENIEC)' -AsSecureString
    $sunatBstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($sunat)
    try { $sunatTexto = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($sunatBstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($sunatBstr) }
    $decolecta = Read-Host 'Token Decolecta' -AsSecureString
    $decolectaBstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($decolecta)
    try { $decolectaTexto = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($decolectaBstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($decolectaBstr) }
    $argumentos += '--configurar-api'
    $entradas = @($reniecTexto, $sunatTexto, $decolectaTexto)
} else {
$servidor = Read-Host 'Servidor o IP [127.0.0.1]'; if ([string]::IsNullOrWhiteSpace($servidor)) { $servidor = '127.0.0.1' }
$puerto = Read-Host 'Puerto [15327]'; if ([string]::IsNullOrWhiteSpace($puerto)) { $puerto = '15327' }
$base = Read-Host 'Base de datos [hotel_san_antonio]'; if ([string]::IsNullOrWhiteSpace($base)) { $base = 'hotel_san_antonio' }
$usuario = Read-Host 'Usuario JDBC [Rolando]'; if ([string]::IsNullOrWhiteSpace($usuario)) { $usuario = 'Rolando' }
$segura = Read-Host 'Contraseña JDBC' -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura)
try { $contrasena = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
$entradas = @($servidor, $puerto, $base, $usuario, $contrasena)
}
if ($Reconfigurar) { $argumentos += '--reconfigurar' }
$psi = [Diagnostics.ProcessStartInfo]::new(); $psi.FileName = $launcher
$psi.Arguments = ($argumentos | ForEach-Object { '"' + $_.Replace('"', '\"') + '"' }) -join ' '
$psi.WorkingDirectory = $programa; $psi.UseShellExecute = $false; $psi.RedirectStandardInput = $true; $psi.RedirectStandardOutput = $true; $psi.RedirectStandardError = $true
$proceso = [Diagnostics.Process]::new(); $proceso.StartInfo = $psi; [void]$proceso.Start()
try {
    foreach ($valor in $entradas) { $proceso.StandardInput.WriteLine($valor) }
    $proceso.StandardInput.Close()
    $salidaTarea = $proceso.StandardOutput.ReadToEndAsync()
    $errorTarea = $proceso.StandardError.ReadToEndAsync()
    $proceso.WaitForExit()
    $salida = $salidaTarea.GetAwaiter().GetResult(); if ($salida) { Write-Host $salida }
    $error = $errorTarea.GetAwaiter().GetResult(); if ($proceso.ExitCode -ne 0) { throw $error }
    Write-Host 'Aprovisionamiento completado.' -ForegroundColor Green
} finally {
    $contrasena = $null; $reniecTexto = $null; $sunatTexto = $null; $decolectaTexto = $null
    if (-not $proceso.HasExited) { $proceso.Kill() }; $proceso.Dispose()
}
