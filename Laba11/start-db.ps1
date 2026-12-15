$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$pgCtl = 'C:\Program Files\PostgreSQL\16\bin\pg_ctl.exe'
if (-not (Test-Path (Join-Path $root '.pgdata\PG_VERSION'))) { throw 'Local PostgreSQL data cluster was not initialized.' }
& $pgCtl status -D (Join-Path $root '.pgdata') 2>$null
if ($LASTEXITCODE -eq 0) { Write-Host 'PostgreSQL is already running on port 5434.'; exit 0 }
& $pgCtl start -D (Join-Path $root '.pgdata') -l (Join-Path $root 'postgres-start.log') -o '-p 5434 -h 127.0.0.1' -w
if ($LASTEXITCODE -ne 0) { throw 'Could not start the local PostgreSQL server.' }