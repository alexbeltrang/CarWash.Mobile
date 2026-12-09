#requires -Version 5.1
$ErrorActionPreference = 'Stop'
$taskName = 'CarWashPrintAgent'

$task = Get-ScheduledTask -TaskName $taskName -ErrorAction SilentlyContinue
if ($null -ne $task) {
    Stop-ScheduledTask -TaskName $taskName -ErrorAction SilentlyContinue
    Unregister-ScheduledTask -TaskName $taskName -Confirm:$false
}

$settingsDirectory = Join-Path $env:LOCALAPPDATA 'CarWash\PrintAgent'
foreach ($fileName in @('appsettings.json', 'credential.bin')) {
    $filePath = Join-Path $settingsDirectory $fileName
    if (Test-Path -LiteralPath $filePath) {
        Remove-Item -LiteralPath $filePath -Force
    }
}
if ((Test-Path -LiteralPath $settingsDirectory) -and
    (Get-ChildItem -LiteralPath $settingsDirectory -Force | Measure-Object).Count -eq 0) {
    Remove-Item -LiteralPath $settingsDirectory
}
