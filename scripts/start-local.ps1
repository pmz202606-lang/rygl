$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$docker = 'C:\Program Files\Docker\Docker\resources\bin\docker.exe'
$java = 'C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot\bin\java.exe'
$jar = Join-Path $root 'server\target\research-team-server-0.1.0.jar'
$secretFile = Join-Path $root '.server-secrets.env'

function New-Base64Secret([int]$bytes) {
    $buffer = New-Object byte[] $bytes
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($buffer) } finally { $rng.Dispose() }
    [Convert]::ToBase64String($buffer)
}

if (-not (Test-Path -LiteralPath $secretFile)) {
    @("JWT_SECRET=$(New-Base64Secret 64)", "SENSITIVE_DATA_KEY=$(New-Base64Secret 32)") |
        Set-Content -LiteralPath $secretFile -Encoding utf8
}
Get-Content -LiteralPath $secretFile | ForEach-Object {
    if ($_ -match '^([^#=]+)=(.+)$') { Set-Item -Path "Env:$($matches[1])" -Value $matches[2] }
}

function ContainerValue([string]$name, [string]$key) {
    $items = & $docker inspect $name --format '{{json .Config.Env}}' | ConvertFrom-Json
    (($items | Where-Object { $_ -like "$key=*" }) -split '=', 2)[1]
}

$env:MYSQL_USER = ContainerValue 'research-mysql' 'MYSQL_USER'
$env:MYSQL_PASSWORD = ContainerValue 'research-mysql' 'MYSQL_PASSWORD'
$env:REDIS_PASSWORD = ContainerValue 'research-redis' 'REDIS_PASSWORD'
$env:DB_URL = 'jdbc:mysql://localhost:3306/research_team?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false'
$env:CORS_ALLOWED_ORIGINS = 'http://localhost:5173'

Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue |
    ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
Start-Sleep -Seconds 1
$logDir = Join-Path $root 'data\logs'
New-Item -ItemType Directory -Path $logDir -Force | Out-Null
$process = Start-Process -FilePath $java -ArgumentList '-jar', $jar -WorkingDirectory (Join-Path $root 'server') -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logDir 'server.out.log') -RedirectStandardError (Join-Path $logDir 'server.err.log')
Write-Output "Backend started. PID=$($process.Id)"
