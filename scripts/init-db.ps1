<#
  Initialize the database by running sql/01..13 in order.
  Usage: .\scripts\init-db.ps1 -User root -Password your_password
#>
param(
    [string]$User = "root",
    [Parameter(Mandatory = $true)][string]$Password,
    [string]$HostName = "127.0.0.1",
    [string]$Mysql = "mysql"
)

$ErrorActionPreference = "Stop"
$client = Get-Command $Mysql -ErrorAction SilentlyContinue
if (-not $client) {
    throw "mysql client not found: $Mysql. Add the MySQL bin directory to PATH, or pass -Mysql <full path>."
}

$root = Split-Path -Parent $PSScriptRoot
$files = Get-ChildItem (Join-Path $root "sql") -Filter "*.sql" | Sort-Object Name
Write-Host ("Running {0} SQL scripts" -f $files.Count) -ForegroundColor Yellow

foreach ($f in $files) {
    Write-Host ("  -> {0}" -f $f.Name) -ForegroundColor Cyan
    # PowerShell does not support "<" redirection, so delegate to cmd.
    $line = '"{0}" -h {1} -u {2} -p{3} --default-character-set=utf8mb4 < "{4}"' -f `
        $client.Source, $HostName, $User, $Password, $f.FullName
    cmd /c $line
    if ($LASTEXITCODE -ne 0) { throw ("Failed, aborted at {0}" -f $f.Name) }
}

Write-Host "All scripts finished. Verifying:" -ForegroundColor Green
& $client.Source -h $HostName -u $User "-p$Password" --default-character-set=utf8mb4 `
    -e "SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema='campus_eat';"
