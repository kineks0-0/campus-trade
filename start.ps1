param(
    [switch]$Build,
    [switch]$NoBuild,
    [switch]$CheckOnly
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = $PSScriptRoot
$infraDir = Join-Path $repoRoot 'infra'
$envPath = Join-Path $infraDir '.env'
$envExamplePath = Join-Path $infraDir '.env.example'
$dockerCommand = Get-Command docker -ErrorAction SilentlyContinue

function Invoke-DockerCheck {
    param(
        [string[]]$Arguments,
        [int]$TimeoutSeconds,
        [string]$TimeoutMessage,
        [string]$FailureMessage
    )

    $processStartInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $processStartInfo.FileName = $dockerCommand.Source
    $processStartInfo.UseShellExecute = $false
    $processStartInfo.RedirectStandardOutput = $true
    $processStartInfo.RedirectStandardError = $true

    foreach ($argument in $Arguments) {
        [void]$processStartInfo.ArgumentList.Add($argument)
    }

    $process = $null
    try {
        $process = [System.Diagnostics.Process]::Start($processStartInfo)
        if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
            try {
                $process.Kill($true)
            } catch {
                if (-not $process.HasExited) {
                    $process.Kill()
                }
            }
            [void]$process.WaitForExit(2000)
            throw $TimeoutMessage
        }

        $stdout = $process.StandardOutput.ReadToEnd().Trim()
        $stderr = $process.StandardError.ReadToEnd().Trim()

        if ($process.ExitCode -ne 0) {
            if ($stderr.Length -gt 0) {
                throw "$FailureMessage`n$stderr"
            }
            throw $FailureMessage
        }

        return $stdout
    } finally {
        if ($null -ne $process) {
            $process.Dispose()
        }
    }
}

function Invoke-DockerCompose {
    param(
        [string[]]$Arguments,
        [string]$FailureMessage
    )

    & $dockerCommand.Source @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$FailureMessage 退出码：$LASTEXITCODE"
    }
}

if (-not $dockerCommand) {
    Write-Error '未找到 docker 命令。请先安装 Docker Desktop 并确认 docker compose 可用。'
}

if ($Build -and $NoBuild) {
    Write-Error '不能同时使用 -Build 和 -NoBuild。'
}

Invoke-DockerCheck `
    -Arguments @('compose', 'version') `
    -TimeoutSeconds 10 `
    -TimeoutMessage 'docker compose 检查超时。请确认 Docker Desktop 已正常启动。' `
    -FailureMessage 'docker compose 不可用。请确认 Docker Desktop 已启用 Compose v2。' | Out-Null

$dockerHost = Invoke-DockerCheck `
    -Arguments @('context', 'inspect', '--format', '{{.Endpoints.docker.Host}}') `
    -TimeoutSeconds 10 `
    -TimeoutMessage 'Docker context 检查超时。请确认 Docker Desktop 已正常启动。' `
    -FailureMessage 'Docker context 不可用。请确认 Docker Desktop 已完成初始化。'

if ($dockerHost.StartsWith('npipe:////./pipe/')) {
    $pipeName = $dockerHost.Substring('npipe:////./pipe/'.Length)
    $pipePath = "\\.\pipe\$pipeName"
    if (-not (Test-Path -LiteralPath $pipePath)) {
        Write-Error "Docker daemon 不可用。当前 Docker context 指向 $dockerHost，但找不到命名管道 $pipePath。请启动 Docker Desktop，等待 Docker Engine 运行后重试。"
    }
}

if (-not (Test-Path -LiteralPath $infraDir)) {
    Write-Error "未找到基础设施目录：$infraDir"
}

if (-not (Test-Path -LiteralPath $envPath)) {
    if (-not (Test-Path -LiteralPath $envExamplePath)) {
        Write-Error "未找到环境变量模板：$envExamplePath"
    }

    Copy-Item -LiteralPath $envExamplePath -Destination $envPath
    Write-Host "已创建环境变量文件：$envPath"
}

if ($CheckOnly) {
    Write-Host 'Docker 启动前检查通过。'
    return
}

$composeArguments = @('compose', 'up', '-d')
if ($Build) {
    $composeArguments += '--build'
}
if ($NoBuild) {
    $composeArguments += '--no-build'
}

Push-Location $infraDir
try {
    Invoke-DockerCompose -Arguments $composeArguments -FailureMessage 'docker compose up 启动失败。'
    Invoke-DockerCompose -Arguments @('compose', 'ps') -FailureMessage 'docker compose ps 查询失败。'
} finally {
    Pop-Location
}

Write-Host ''
Write-Host 'CampusTrade 启动完成。'
Write-Host 'Web 入口：http://localhost:8088'
Write-Host 'Swagger UI：http://localhost:8080/swagger-ui.html'
