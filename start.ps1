param(
    [switch]$Build,
    [switch]$NoBuild,
    [switch]$CheckOnly,
    [string]$ImageTag,
    [string]$BackendImageTag,
    [string]$WebImageTag
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

if ($Build -and $NoBuild) {
    Write-Error '不能同时使用 -Build 和 -NoBuild。'
}

$pythonLauncher = Get-Command py -ErrorAction SilentlyContinue
if (-not $pythonLauncher) {
    Write-Error '未找到 py 命令。请先确认 Python Launcher 可用，或直接执行 python .\manage.py。'
}

$manageScript = Join-Path $PSScriptRoot 'manage.py'
$manageArguments = @()

if ($CheckOnly) {
    $manageArguments += 'check'
} else {
    $manageArguments += 'up'
    if ($Build) {
        $manageArguments += '--build'
    }
    if ($NoBuild) {
        $manageArguments += '--no-build'
    }
}

if ($PSBoundParameters.ContainsKey('ImageTag')) {
    $manageArguments += @('--image-tag', $ImageTag)
}
if ($PSBoundParameters.ContainsKey('BackendImageTag')) {
    $manageArguments += @('--backend-image-tag', $BackendImageTag)
}
if ($PSBoundParameters.ContainsKey('WebImageTag')) {
    $manageArguments += @('--web-image-tag', $WebImageTag)
}

& $pythonLauncher.Source $manageScript @manageArguments
exit $LASTEXITCODE
