#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [ValidateRange(1,65535)][int]$Port=5432,[string]$Network='bridge',[switch]$Native,[switch]$Managed)
. "$PSScriptRoot/postgres.ps1"
$work=$Directory
$m=Get-Content -LiteralPath "$work/manifest.json" -Raw | ConvertFrom-Json
$file=Get-Item -LiteralPath "$work/database.dump"
if ($m.format -ne 1 -or !$m.build -or !$m.environment -or !$m.server -or !$m.database -or !$m.port -or
    !$m.snapshotUtc -or !$m.finishedUtc -or $m.version -notmatch '^17\d{4}$' -or $m.client -notmatch 'PostgreSQL\) 17\.' -or
    $m.bytes -ne $file.Length -or $m.sha256 -cne (Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash) {
    throw 'Manifesto ou SHA-256 inválido.'
}
if ($m.environment -eq $EnvironmentName -or ($m.server -eq $Server -and $m.port -eq $Port -and $m.database -eq $Database)) { throw 'Origem e destino ambíguos.' }
Test-Server | Out-Null
if ((Invoke-Query "select count(*) from pg_class where relnamespace not in (select oid from pg_namespace where nspname like 'pg_%' or nspname='information_schema')") -ne '0' -or
    (Invoke-Query "select count(*) from pg_extension where extname <> 'plpgsql'") -ne '0') { throw 'Destino ocupado.' }
$options=$connection+@('--single-transaction','--exit-on-error')
if ($Managed) { $options+=@('--no-owner','--no-privileges') }
Invoke-PgClient pg_restore ($options+@('database.dump')) | Out-Null
Invoke-Query 'analyze' | Out-Null
