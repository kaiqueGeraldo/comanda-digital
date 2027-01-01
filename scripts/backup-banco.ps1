#Requires -Version 7.0
param([Parameter(Mandatory)][string]$Server,[Parameter(Mandatory)][string]$Database,
    [Parameter(Mandatory)][string]$User,[Parameter(Mandatory)][string]$EnvironmentName,
    [Parameter(Mandatory)][string]$PassFile,[Parameter(Mandatory)][string]$Directory,
    [Parameter(Mandatory)][string]$Build,[ValidateRange(1,65535)][int]$Port=5432,
    [string]$Network='bridge',[switch]$Native,[ValidatePattern('^[0-9A-Fa-f-]+$')][string]$Snapshot,
    [datetimeoffset]$SnapshotUtc)
. "$PSScriptRoot/postgres.ps1"
if (Test-Path -LiteralPath $Directory) { throw 'Destino existente.' }
$work=$Directory+'.'+[guid]::NewGuid().ToString('N')
New-Item -ItemType Directory -Path $work | Out-Null
try {
    $version=Test-Server
    if ((Invoke-Query "select count(*) from pg_extension where extname='pg_stat_statements'") -ne '0') { throw 'Remova a extensão de diagnóstico da origem de produção.' }
    $options=$connection+@('-Fc','--lock-wait-timeout=30s','-f','database.dump')
    $utc=[datetimeoffset]::UtcNow
    if ($Snapshot) {
        if (!$SnapshotUtc -or $SnapshotUtc -gt $utc) { throw 'Informe o instante da captura.' }
        $utc=$SnapshotUtc
        $options+="--snapshot=$Snapshot"
    }
    Invoke-PgClient pg_dump $options | Out-Null
    $file=Get-Item -LiteralPath "$work/database.dump"
    if (!$file.Length -or (Invoke-PgClient pg_restore @('--list','database.dump')) -notmatch 'TABLE DATA') { throw 'Inventário vazio.' }
    [ordered]@{format=1;environment=$EnvironmentName;server=$Server;port=$Port;database=$Database;build=$Build
        snapshotUtc=$utc.UtcDateTime.ToString('o');finishedUtc=[datetime]::UtcNow.ToString('o')
        client=Invoke-PgClient pg_dump @('--version');version=$version;bytes=$file.Length
        sha256=(Get-FileHash -LiteralPath $file.FullName -Algorithm SHA256).Hash
    } | ConvertTo-Json | Set-Content -LiteralPath "$work/manifest.json"
    [IO.Directory]::Move($work,$Directory)
} finally {
    if (Test-Path -LiteralPath $work) {
        foreach($name in 'database.dump','manifest.json') { Remove-Item -LiteralPath "$work/$name" -ErrorAction SilentlyContinue }
        [IO.Directory]::Delete($work)
    }
}
