[CmdletBinding()]
param([switch]$Reconfigurar)

$ErrorActionPreference = 'Stop'
$programa = Join-Path ${env:ProgramFiles} 'HotelSanAntonio'
$launcher = Join-Path $programa 'HotelSanAntonio.exe'
if (-not (Test-Path -LiteralPath $launcher)) { throw "No se encontró el launcher instalado: $launcher" }
if ($Reconfigurar) {
    $identidad = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = [Security.Principal.WindowsPrincipal]::new($identidad)
    if (-not $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) { throw 'La reconfiguración requiere PowerShell como administrador.' }
    $autorizacion = Join-Path ${env:ProgramData} 'HotelSanAntonio\reconfigurar.allow'
    if (-not (Test-Path -LiteralPath $autorizacion)) { throw 'No existe la autorización administrativa para reconfigurar.' }
}
$servidor = Read-Host 'Servidor o IP [127.0.0.1'; if ([string]::IsNullOrWhiteSpace($servidor)) { $servidor = '127.0.0.1' }
$puerto = Read-Host 'Puerto [15327]'; if ([string]::IsNullOrWhiteSpace($puerto)) { $puerto = '15327' }
$base = Read-Host 'Base de datos [hotel_san_antonio]'; if ([string]::IsNullOrWhiteSpace($base)) { $base = 'hotel_san_antonio' }
$usuario = Read-Host 'Usuario JDBC [Rolando]'; if ([string]::IsNullOrWhiteSpace($usuario)) { $usuario = 'Rolando' }
$segura = Read-Host 'Contraseña JDBC' -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura)
try { $contrasena = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr) } finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
$argumentos = @('--configurar-cli'); if ($Reconfigurar) { $argumentos += '--reconfigurar' }
$psi = [Diagnostics.ProcessStartInfo]::new(); $psi.FileName = $launcher
$psi.Arguments = ($argumentos | ForEach-Object { '"' + $_.Replace('"', '\"') + '"' }) -join ' '
$psi.WorkingDirectory = $programa; $psi.UseShellExecute = $false; $psi.RedirectStandardInput = $true; $psi.RedirectStandardOutput = $true; $psi.RedirectStandardError = $true
$proceso = [Diagnostics.Process]::new(); $proceso.StartInfo = $psi; [void]$proceso.Start()
try {
    foreach ($valor in @($servidor, $puerto, $base, $usuario, $contrasena)) { $proceso.StandardInput.WriteLine($valor) }
    $proceso.StandardInput.Close(); $proceso.WaitForExit()
    $salida = $proceso.StandardOutput.ReadToEnd(); if ($salida) { Write-Host $salida }
    $error = $proceso.StandardError.ReadToEnd(); if ($proceso.ExitCode -ne 0) { throw $error }
    Write-Host 'Aprovisionamiento completado.' -ForegroundColor Green
} finally { $contrasena = $null; if (-not $proceso.HasExited) { $proceso.Kill() }; $proceso.Dispose() }
