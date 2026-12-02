$ErrorActionPreference = 'Stop'
$TaskName = 'HotelSanAntonio-n8n-Rewards'
$N8nCommand = (Get-Command n8n.cmd -ErrorAction Stop).Source
$UserFolder = 'C:\Users\HP'
$Action = New-ScheduledTaskAction -Execute $N8nCommand -Argument 'start' -WorkingDirectory (Split-Path $N8nCommand)
$Trigger = New-ScheduledTaskTrigger -AtLogOn
$Principal = New-ScheduledTaskPrincipal -UserId $env:USERNAME -LogonType Interactive -RunLevel Limited
$Settings = New-ScheduledTaskSettingsSet -StartWhenAvailable -ExecutionTimeLimit ([TimeSpan]::Zero) -MultipleInstances IgnoreNew
if (Get-ScheduledTask -TaskName $TaskName -ErrorAction SilentlyContinue) { Unregister-ScheduledTask -TaskName $TaskName -Confirm:$false }
Register-ScheduledTask -TaskName $TaskName -Action $Action -Trigger $Trigger -Principal $Principal -Settings $Settings -Description 'Inicia la instancia existente de n8n para Hotel San Antonio Rewards.' | Out-Null
Write-Host "Tarea registrada: $TaskName" -ForegroundColor Green
Write-Host "Directorio de datos n8n: $UserFolder\.n8n" -ForegroundColor DarkGray
