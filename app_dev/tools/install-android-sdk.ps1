#Requires -Version 5.1
<#
.SYNOPSIS
    Installs a project-local Android toolchain into <repo>/.tooling.

.DESCRIPTION
    Everything lands inside the repo so no machine-wide setting is touched:
        .tooling/jdk-21                        Temurin JDK 21 (Gradle 8.14 rejects JDK 26)
        .tooling/android-sdk/cmdline-tools/latest
        .tooling/android-sdk/platforms/android-36
        .tooling/android-sdk/build-tools/36.0.0
        .tooling/android-sdk/platform-tools
        .tooling/gradle-8.14.9                 used once to generate the wrapper

    Every archive is hash-verified before extraction; re-running the script is
    cheap because finished downloads and extracted folders are skipped.

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1

.EXAMPLE
    # just refresh the SDK packages
    powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1 -SkipJdk -SkipGradle
#>
[CmdletBinding()]
param(
    [string]$Root,
    [switch]$SkipJdk,
    [switch]$SkipSdk,
    [switch]$SkipGradle
)

$ErrorActionPreference = 'Stop'

# $PSScriptRoot is empty while parameters are being bound, so resolve it here.
if (-not $Root) {
    $here = $PSScriptRoot
    if (-not $here) { $here = Split-Path -Parent $MyInvocation.MyCommand.Definition }
    if (-not $here) { $here = (Get-Location).Path }
    $Root = Split-Path -Parent $here
}
$Root = (Resolve-Path -LiteralPath $Root).Path
Write-Host "repo root: $Root" -ForegroundColor DarkGray
$ProgressPreference = 'SilentlyContinue'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$tooling = Join-Path $Root '.tooling'
$cache = Join-Path $tooling 'downloads'
New-Item -ItemType Directory -Force -Path $tooling, $cache | Out-Null

function Write-Step { param([string]$Message) Write-Host "==> $Message" -ForegroundColor Cyan }
function Write-Ok { param([string]$Message) Write-Host "    $Message" -ForegroundColor DarkGray }

function Get-VerifiedFile {
    <#
        Downloads $Url to $OutFile unless a file with the expected hash is
        already there. $HashUri lets the hash be fetched at run time (Gradle
        publishes .sha256 sidecars).
    #>
    param(
        [Parameter(Mandatory)][string]$Url,
        [Parameter(Mandatory)][string]$OutFile,
        [string]$Hash,
        [string]$HashUri,
        [ValidateSet('SHA1', 'SHA256', 'SHA512')][string]$Algorithm = 'SHA256'
    )
    $name = Split-Path -Leaf $OutFile

    if (-not $Hash -and $HashUri) {
        Write-Ok "resolving hash <- $HashUri"
        $resp = Invoke-WebRequest -Uri $HashUri -UseBasicParsing
        $raw = if ($resp.Content -is [byte[]]) {
            [System.Text.Encoding]::UTF8.GetString($resp.Content)
        } else { [string]$resp.Content }
        # .sha256 sidecars look like "<hex>  gradle-8.14.9-bin.zip"
        $Hash = ($raw.Trim() -split '\s+')[0]
    }
    if (-not $Hash) { throw "no hash supplied for $name" }

    if (Test-Path $OutFile) {
        $have = (Get-FileHash -Path $OutFile -Algorithm $Algorithm).Hash
        if ($have -eq $Hash) { Write-Ok "$name already present (hash ok)"; return $OutFile }
        Write-Ok "$name present but hash differs - re-downloading"
        Remove-Item $OutFile -Force
    }

    Write-Ok "downloading $name"
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    Invoke-WebRequest -Uri $Url -OutFile $OutFile -UseBasicParsing
    $sw.Stop()
    $have = (Get-FileHash -Path $OutFile -Algorithm $Algorithm).Hash
    if ($have -ne $Hash) {
        Remove-Item $OutFile -Force
        throw "hash mismatch for $name`n  expected $Hash`n  actual   $have"
    }
    $mb = [math]::Round((Get-Item $OutFile).Length / 1MB, 1)
    Write-Ok "ok $name ($mb MB, $([math]::Round($sw.Elapsed.TotalSeconds,1))s, $Algorithm verified)"
    return $OutFile
}

function Expand-SingleRoot {
    <#
        Extracts $Zip and moves its single top-level folder to $Dest. SDK
        archives name their root folder inconsistently (android-14 for
        build-tools, cmdline-tools, ...), so the name is discarded and the
        caller decides the layout.
    #>
    param([Parameter(Mandatory)][string]$Zip, [Parameter(Mandatory)][string]$Dest)

    if (Test-Path $Dest) { Write-Ok "$(Split-Path -Leaf $Dest) already extracted"; return }

    $tmp = Join-Path $cache ('x-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Force -Path $tmp | Out-Null
    Write-Ok "extracting $(Split-Path -Leaf $Zip)"
    [System.IO.Compression.ZipFile]::ExtractToDirectory($Zip, $tmp)

    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $Dest) | Out-Null
    $entries = @(Get-ChildItem -Path $tmp -Force)
    if ($entries.Count -eq 1 -and $entries[0].PSIsContainer) {
        Move-Item -Path $entries[0].FullName -Destination $Dest
        Remove-Item -Recurse -Force $tmp
    } else {
        Move-Item -Path $tmp -Destination $Dest
    }
    Write-Ok "-> $Dest"
}

# ---------------------------------------------------------------- JDK 21 ----
# Gradle 8.14 supports up to JDK 24; this machine only has JDK 26 on PATH.
if (-not $SkipJdk) {
    Write-Step 'Temurin JDK 21'
    $jdkZip = Join-Path $cache 'OpenJDK21U-jdk_x64_windows_hotspot.zip'
    Get-VerifiedFile `
        -Url 'https://github.com/adoptium/temurin21-binaries/releases/download/jdk-21.0.13.1%2B2/OpenJDK21U-jdk_x64_windows_hotspot_21.0.13.1_2.zip' `
        -OutFile $jdkZip `
        -Hash 'bbebea1469996b276683c9299c227b294f85c847039c82633218186a4ad4fbf2' `
        -Algorithm SHA256 | Out-Null
    Expand-SingleRoot -Zip $jdkZip -Dest (Join-Path $tooling 'jdk-21')
}

# ------------------------------------------------------------------ SDK ----
# URLs and hashes come from https://dl.google.com/android/repository/repository2-3.xml
if (-not $SkipSdk) {
    Write-Step 'Android SDK packages'
    $sdk = Join-Path $tooling 'android-sdk'

    # Order matters only for readability; cmdline-tools is not needed by the
    # build, but it provides sdkmanager/avdmanager for later use.
    $packages = @(
        @{
            Url  = 'https://dl.google.com/android/repository/commandlinetools-win-17093898_latest.zip'
            Hash = '967ec3b35648fec8bb5720e2745b04073767a1ce'
            Zip  = 'commandlinetools-win.zip'
            Dest = Join-Path $sdk 'cmdline-tools\latest'
        },
        @{
            Url  = 'https://dl.google.com/android/repository/platform-36_r02.zip'
            Hash = '2c1a80dd4d9f7d0e6dd336ec603d9b5c55a6f576'
            Zip  = 'platform-36_r02.zip'
            Dest = Join-Path $sdk 'platforms\android-36'
        },
        @{
            Url  = 'https://dl.google.com/android/repository/build-tools_r36_windows.zip'
            Hash = 'f16ccffd34de8790dede813a6c7d8e2c11a27b50'
            Zip  = 'build-tools_r36_windows.zip'
            Dest = Join-Path $sdk 'build-tools\36.0.0'
        },
        @{
            Url  = 'https://dl.google.com/android/repository/platform-tools_r37.0.4-win.zip'
            Hash = '1f41bf0a29e264e62226a9800c7e5b7c0f2b39e8'
            Zip  = 'platform-tools_r37.0.4-win.zip'
            Dest = Join-Path $sdk 'platform-tools'
        }
    )

    foreach ($pkg in $packages) {
        $zip = Join-Path $cache $pkg.Zip
        Get-VerifiedFile -Url $pkg.Url -OutFile $zip -Hash $pkg.Hash -Algorithm SHA1 | Out-Null
        Expand-SingleRoot -Zip $zip -Dest $pkg.Dest
    }
}

# --------------------------------------------------------------- Gradle ----
if (-not $SkipGradle) {
    Write-Step 'Gradle 8.14.9 (to generate the wrapper)'
    $gradleVersion = '8.14.9'
    $gradleZip = Join-Path $cache "gradle-$gradleVersion-bin.zip"
    Get-VerifiedFile `
        -Url "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip" `
        -OutFile $gradleZip `
        -HashUri "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip.sha256" `
        -Algorithm SHA256 | Out-Null
    Expand-SingleRoot -Zip $gradleZip -Dest (Join-Path $tooling "gradle-$gradleVersion")
}

# ------------------------------------------------------- local.properties ----
Write-Step 'Writing local.properties'
$sdkDir = (Join-Path $tooling 'android-sdk').Replace('\', '/')
$localProps = Join-Path $Root 'local.properties'
Set-Content -Path $localProps -Value "sdk.dir=$sdkDir" -Encoding ASCII
Write-Ok "sdk.dir=$sdkDir"

# ------------------------------------------------------------ verification ----
Write-Step 'Verification'
$jdkHome = Join-Path $tooling 'jdk-21'
$javaExe = Join-Path $jdkHome 'bin\java.exe'
if (Test-Path $javaExe) {
    # java -version writes to stderr; with $ErrorActionPreference='Stop' that
    # would abort the script, so capture it instead of letting it flow.
    $prev = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $v = (& $javaExe -version 2>&1 | Out-String).Trim() -split "`r?`n" | Select-Object -First 1
    $ErrorActionPreference = $prev
    Write-Ok "java: $v"
} else {
    Write-Ok "java: MISSING ($javaExe)"
}

foreach ($probe in @(
        'platforms\android-36\android.jar',
        'build-tools\36.0.0\aapt2.exe',
        'platform-tools\adb.exe',
        'cmdline-tools\latest\bin\sdkmanager.bat'
    )) {
    $full = Join-Path (Join-Path $tooling 'android-sdk') $probe
    $state = if (Test-Path $full) { 'ok' } else { 'MISSING' }
    Write-Ok "$state  $probe"
}

$gradleBat = Join-Path $tooling 'gradle-8.14.9\bin\gradle.bat'
if (Test-Path $gradleBat) { Write-Ok "ok  .tooling\gradle-8.14.9\bin\gradle.bat" }
else { Write-Ok 'MISSING  .tooling\gradle-8.14.9' }

Write-Host ''
Write-Host 'Done. Use tools\env.ps1 to activate this toolchain in a shell:' -ForegroundColor Green
Write-Host '    . .\tools\env.ps1' -ForegroundColor Green
