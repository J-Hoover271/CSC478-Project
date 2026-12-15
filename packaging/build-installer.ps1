<#
.SYNOPSIS
    Builds the UNO game into a Windows app image or installer with jpackage.

.DESCRIPTION
    1. Compiles src/ into build/classes (JavaFX on the module path).
    2. Copies every non-.java file in src/ (styles.css, card images, ...) next to the classes.
    3. Packs build/classes into build/jar/uno.jar.
    4. Works out which JDK modules the jar needs (jdeps).
    5. Runs jpackage, which bundles a private Java + JavaFX runtime, so players need
       nothing installed.

    Output goes to dist/. Both build/ and dist/ are ignored by git.

.PARAMETER Type
    app-image : a folder with UNO.exe; no WiX needed. Use this to test the build.
    msi       : a Windows Installer package; needs WiX.
    exe       : a setup .exe (WiX wraps the msi); needs WiX.

.PARAMETER Version
    MAJOR.MINOR.BUILD, numbers only (Windows Installer rule). Raise it for each
    release, or Windows will refuse to upgrade an installed copy.

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1
    powershell -ExecutionPolicy Bypass -File packaging\build-installer.ps1 -Type msi -Version 1.0.0
#>
param(
    [ValidateSet("app-image", "msi", "exe")]
    [string]$Type = "app-image",

    [ValidatePattern('^\d+\.\d+\.\d+$')]
    [string]$Version = "1.0.0",

    # JavaFX SDK (jars, for compiling) and jmods (for the bundled runtime). Teammates with
    # other install folders can set the JAVAFX_SDK / JAVAFX_JMODS environment variables.
    [string]$JavaFxSdk = $(if ($env:JAVAFX_SDK) { $env:JAVAFX_SDK } else { "$env:USERPROFILE\javafx\javafx-sdk-25.0.2" }),
    [string]$JavaFxJmods = $(if ($env:JAVAFX_JMODS) { $env:JAVAFX_JMODS } else { "$env:USERPROFILE\javafx\javafx-jmods-25.0.2" })
)

$ErrorActionPreference = "Stop"

# ---- Settings that rarely change -----------------------------------------------------
$AppName     = "UNO"
$MainClass   = "uno.app.App"
$JarName     = "uno.jar"
$Vendor      = "CSC478 Group 3"
$Description = "A desktop UNO card game: 1 player against 1-3 AI opponents."
# Identifies this app to Windows across versions, so installing a newer version replaces the
# old one instead of installing beside it. Never change it.
$UpgradeUuid = "f74b49e0-05b7-4cf4-a033-516176ddb413"

$Root    = Split-Path -Parent $PSScriptRoot
$Src     = Join-Path $Root "src"
$Build   = Join-Path $Root "build"
$Classes = Join-Path $Build "classes"
$JarDir  = Join-Path $Build "jar"
$Dist    = Join-Path $Root "dist"
$Icon    = Join-Path $PSScriptRoot "uno.ico"   # optional: used if present

function Invoke-Tool {
    param([string]$Name, [string[]]$Arguments)
    & $Name @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Name failed with exit code $LASTEXITCODE" }
}

# ---- Checks --------------------------------------------------------------------------
foreach ($tool in "javac", "jar", "jdeps", "jpackage") {
    if (-not (Get-Command $tool -ErrorAction SilentlyContinue)) {
        throw "$tool not found. Put the bin folder of a JDK 25 on your PATH."
    }
}
if (-not (Test-Path (Join-Path $JavaFxSdk "lib\javafx.controls.jar"))) {
    throw "JavaFX SDK not found at $JavaFxSdk (set JAVAFX_SDK or pass -JavaFxSdk)."
}
if (-not (Test-Path (Join-Path $JavaFxJmods "javafx.controls.jmod"))) {
    throw "JavaFX jmods not found at $JavaFxJmods (set JAVAFX_JMODS or pass -JavaFxJmods). " +
          "Download 'jmods' for Windows from https://gluonhq.com/products/javafx/"
}
if ($Type -ne "app-image" -and -not ((Get-Command wix -ErrorAction SilentlyContinue) -or
                                     (Get-Command candle -ErrorAction SilentlyContinue))) {
    throw "WiX not found. -Type $Type needs WiX on the PATH (see packaging\README.md). " +
          "-Type app-image works without it."
}

# ---- 1. Compile ------------------------------------------------------------------------
Write-Host "==> Compiling"
if (Test-Path $Build) { Remove-Item -Recurse -Force $Build }
New-Item -ItemType Directory -Force $Classes, $JarDir | Out-Null
$sources = Get-ChildItem $Src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$argFile = Join-Path $Build "sources.txt"
# One quoted path per line, forward slashes: javac's @file format.
$sources | ForEach-Object { '"' + ($_ -replace '\\', '/') + '"' } | Set-Content -Encoding ascii $argFile
Invoke-Tool javac @("--release", "25", "--module-path", "$JavaFxSdk\lib", "--add-modules", "javafx.controls",
                    "-encoding", "UTF-8", "-d", $Classes, "@$argFile")

# ---- 2. Resources ----------------------------------------------------------------------
Write-Host "==> Copying resources"
$srcPrefix = (Resolve-Path $Src).Path.TrimEnd('\') + '\'
Get-ChildItem $Src -Recurse -File | Where-Object { $_.Extension -ne ".java" } | ForEach-Object {
    $target = Join-Path $Classes $_.FullName.Substring($srcPrefix.Length)
    New-Item -ItemType Directory -Force (Split-Path -Parent $target) | Out-Null
    Copy-Item $_.FullName $target
}

# ---- 3. Jar ----------------------------------------------------------------------------
Write-Host "==> Building $JarName"
Invoke-Tool jar @("--create", "--file", (Join-Path $JarDir $JarName), "--main-class", $MainClass, "-C", $Classes, ".")

# ---- 4. Modules the app needs ----------------------------------------------------------
Write-Host "==> Finding required modules"
$deps = & jdeps --print-module-deps --ignore-missing-deps --multi-release 25 `
                --module-path "$JavaFxSdk\lib" --add-modules javafx.controls (Join-Path $JarDir $JarName)
if ($LASTEXITCODE -ne 0) { throw "jdeps failed with exit code $LASTEXITCODE" }
$modules = (@("javafx.controls") + ($deps -split ",")) | Where-Object { $_ } | Sort-Object -Unique
Write-Host "    $($modules -join ',')"

# Requirements 8.1.0, 8.2.0: a Windows installer that bundles every dependency (Java and JavaFX).
# ---- 5. Package ------------------------------------------------------------------------
Write-Host "==> Running jpackage (--type $Type)"
New-Item -ItemType Directory -Force $Dist | Out-Null
$appImage = Join-Path $Dist $AppName
if ($Type -eq "app-image" -and (Test-Path $appImage)) { Remove-Item -Recurse -Force $appImage }

$jpackageArgs = @(
    "--type", $Type,
    "--name", $AppName,
    "--app-version", $Version,
    "--vendor", $Vendor,
    "--description", $Description,
    "--input", $JarDir,
    "--main-jar", $JarName,
    "--main-class", $MainClass,
    "--module-path", $JavaFxJmods,
    "--add-modules", ($modules -join ","),
    "--java-options", "--enable-native-access=javafx.graphics",
    "--dest", $Dist
)
if (Test-Path $Icon) { $jpackageArgs += @("--icon", $Icon) }
if ($Type -ne "app-image") {
    $jpackageArgs += @(
        "--win-menu", "--win-menu-group", $AppName,
        "--win-shortcut",
        "--win-dir-chooser",
        "--win-per-user-install",   # installs for the current user only: no admin prompt
        "--win-upgrade-uuid", $UpgradeUuid
    )
}
Invoke-Tool jpackage $jpackageArgs

Write-Host ""
if ($Type -eq "app-image") {
    Write-Host "Done: $appImage\$AppName.exe"
} else {
    Write-Host "Done: installer in $Dist"
}
