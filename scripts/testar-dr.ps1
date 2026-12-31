#Requires -Version 7.0
$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    node scripts/dr.mjs
    if ($LASTEXITCODE) { throw 'Prova DR reprovada.' }
} finally { Pop-Location }
