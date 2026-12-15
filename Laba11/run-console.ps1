$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$driverRoot = Join-Path $env:APPDATA 'DBeaverData\drivers\maven'
$driver = Get-ChildItem $driverRoot -Filter 'postgresql-*.jar' -Recurse -ErrorAction SilentlyContinue | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (-not $driver) { throw 'PostgreSQL JDBC driver was not found in DBeaver cache. Run the Maven project with mvn exec:java instead.' }
$classes = Join-Path $root 'target\classes'
New-Item -ItemType Directory -Force $classes | Out-Null
$source = Get-ChildItem (Join-Path $root 'src\main\java') -Filter '*.java' -Recurse | Select-Object -ExpandProperty FullName
& javac -encoding UTF-8 -cp $driver.FullName -d $classes $source
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
& java -cp "$classes;$($driver.FullName)" ua.laba11.Main