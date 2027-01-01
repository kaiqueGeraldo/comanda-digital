$ErrorActionPreference='Stop'
if ($Server -notmatch '^[a-zA-Z0-9.-]+$' -or $Database -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or
    $User -notmatch '^[a-zA-Z_][a-zA-Z_0-9]*$' -or !$EnvironmentName.Trim()) { throw 'Identidade inválida.' }
$PassFile=(Resolve-Path -LiteralPath $PassFile).Path
$Directory=[IO.Path]::TrimEndingDirectorySeparator([IO.Path]::GetFullPath($Directory,$PWD.Path))
if (!(Test-Path -LiteralPath $PassFile -PathType Leaf)) { throw 'Arquivo de senha obrigatório.' }
if (!$IsWindows) {
    if (([int][IO.File]::GetUnixFileMode($PassFile) -band 63) -ne 0) { throw 'Restrinja o arquivo a 0600.' }
} else {
    $allowed=@([Security.Principal.WindowsIdentity]::GetCurrent().User.Value,'S-1-5-18','S-1-5-32-544')
    foreach($rule in (Get-Acl -LiteralPath $PassFile).Access) {
        if ($rule.AccessControlType -eq 'Allow' -and $rule.IdentityReference.Translate([Security.Principal.SecurityIdentifier]).Value -notin $allowed) { throw 'ACL de senha aberta.' }
    }
}
function Invoke-PgClient([string]$Program,[string[]]$Arguments) {
    $psi=[Diagnostics.ProcessStartInfo]::new()
    $psi.UseShellExecute=$false
    $psi.RedirectStandardOutput=$psi.RedirectStandardError=$true
    foreach($key in @($psi.Environment.Keys)) { if ($key -like 'PG*') { $psi.Environment.Remove($key) | Out-Null } }
    if ($Native) {
        $psi.FileName=$Program
        $psi.Environment['PGPASSFILE']=$PassFile
        if ($env:CD_BACKUP_CA) {
            $psi.Environment['PGSSLMODE']='verify-full'
            $psi.Environment['PGSSLROOTCERT']=$env:CD_BACKUP_CA
            $psi.Environment['PGCONNECT_TIMEOUT']='15'
            $psi.Environment['PGGSSENCMODE']='disable'
        }
        $psi.WorkingDirectory=$work
        $params=$Arguments
    } else {
        $psi.FileName='docker'
        $params=@('run','--rm','--network',$Network)
        if (!$IsWindows) {
            $uid = (& id -u).Trim()
            $gid = (& id -g).Trim()
            $params+=@('--user',"${uid}:${gid}",'-e','HOME=/tmp')
        }
        $params+=@('-v',"${PassFile}:/source:ro",'-v',"${work}:/work",'-w','/work',
            'postgres:17-alpine','sh','-ec','umask 077; cp /source /tmp/pass; chmod 600 /tmp/pass; export PGPASSFILE=/tmp/pass; exec "$@"','pg',$Program)+$Arguments
    }
    foreach ($arg in $params) { $psi.ArgumentList.Add($arg) }
    $proc=[Diagnostics.Process]::Start($psi)
    try {
        $out=$proc.StandardOutput.ReadToEndAsync()
        $err=$proc.StandardError.ReadToEndAsync()
        if (!$proc.WaitForExit(1800000)) { $proc.Kill($true); throw "Tempo excedido em $Program" }
        if ($proc.ExitCode) { throw "Falha em $Program. Verifique versão, acesso e espaço." }
        $out.Result.Trim()
    } finally { $proc.Dispose() }
}
$connection=@('-w','-h',$Server,'-p',"$Port",'-U',$User,'-d',$Database)
function Invoke-Query([string]$Statement) {
    Invoke-PgClient psql ($connection+@('-XAt','-v','ON_ERROR_STOP=1','-c',$Statement))
}
function Test-Server {
    foreach($program in 'pg_dump','pg_restore','psql') {
        if ((Invoke-PgClient $program @('--version')) -notmatch 'PostgreSQL\) 17\.') { throw 'Cliente incompatível.' }
    }
    $version=Invoke-Query 'show server_version_num'
    if ($version -notmatch '^17\d{4}$') { throw 'Servidor incompatível.' }
    $version
}
