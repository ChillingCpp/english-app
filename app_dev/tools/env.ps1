# Dot-source this file to use the project-local toolchain:
#     . .\tools\env.ps1
# It only affects the current shell session.

$repoRoot = Split-Path -Parent $PSScriptRoot
$tooling = Join-Path $repoRoot '.tooling'

$jdkHome = Join-Path $tooling 'jdk-21'
if (-not (Test-Path (Join-Path $jdkHome 'bin\java.exe'))) {
    throw "JDK 21 missing. Run: powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1"
}

$sdkHome = Join-Path $tooling 'android-sdk'
if (-not (Test-Path (Join-Path $sdkHome 'platforms\android-36\android.jar'))) {
    throw "Android SDK missing. Run: powershell -ExecutionPolicy Bypass -File tools\install-android-sdk.ps1"
}

$env:JAVA_HOME = $jdkHome
$env:ANDROID_HOME = $sdkHome
$env:ANDROID_SDK_ROOT = $sdkHome
$env:PATH = @(
    (Join-Path $jdkHome 'bin')
    (Join-Path $sdkHome 'platform-tools')
    (Join-Path $sdkHome 'cmdline-tools\latest\bin')
    (Join-Path $sdkHome 'build-tools\36.0.0')
    $env:PATH
) -join [IO.Path]::PathSeparator

$gradleHome = Join-Path $tooling 'gradle-8.14.9'
if (Test-Path (Join-Path $gradleHome 'bin\gradle.bat')) {
    $env:GRADLE_HOME = $gradleHome
    $env:PATH = (Join-Path $gradleHome 'bin') + [IO.Path]::PathSeparator + $env:PATH
}

Write-Host "JAVA_HOME    = $env:JAVA_HOME" -ForegroundColor DarkGray
Write-Host "ANDROID_HOME = $env:ANDROID_HOME" -ForegroundColor DarkGray
if ($env:GRADLE_HOME) { Write-Host "GRADLE_HOME  = $env:GRADLE_HOME" -ForegroundColor DarkGray }
