param([string]$Key = $env:LOCO_EXPORT_KEY)
    # powershell -ExecutionPolicy Bypass -File .\scripts\loco-pull.ps1

$ErrorActionPreference = "Stop"
if (-not $Key) { $Key = Read-Host "Loco export key" }

$root = Join-Path $PSScriptRoot "..\shared\src\commonMain\composeResources"
$targets = [ordered]@{ "es" = "values"; "en" = "values-en" }
$strings = @{}

foreach ($locale in $targets.Keys) {
    $dir = Join-Path $root $targets[$locale]
    New-Item -ItemType Directory -Force -Path $dir | Out-Null

    $tmp = New-TemporaryFile
    $url = "https://localise.biz/api/export/locale/$locale.xml?format=android&fallback=es&key=$Key"
    Invoke-WebRequest -Uri $url -OutFile $tmp -UseBasicParsing
    $raw = Get-Content -Raw -Encoding UTF8 $tmp
    if ($raw -notmatch '<xliff:') { $raw = $raw -replace '\sxmlns:xliff="[^"]*"', '' }
    $xml = [xml]$raw
    if (-not $xml.resources) { throw "Invalid response for '$locale'. Check the export key." }
    [System.IO.File]::WriteAllText($tmp, $raw, (New-Object System.Text.UTF8Encoding($false)))
    Move-Item -Force $tmp (Join-Path $dir "strings.xml")

    $strings[$locale] = @($xml.resources.string)
    Write-Host "$locale -> $($targets[$locale])\strings.xml ($($strings[$locale].Count) strings)"
}

$spanish = @{}
foreach ($s in $strings["es"]) { $spanish[$s.name] = $s.'#text' }
$same = @($strings["en"] | Where-Object { $spanish[$_.name] -ceq $_.'#text' } | ForEach-Object { $_.name })
if ($same.Count -gt 0) { Write-Warning "Same text in es and en: $($same -join ', ')" }
