param(
    [switch]$AppImageOnly
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$appName = "Cool Planet Billing System"
$appVersion = "1.0.0"
$upgradeUuid = "9F87B43A-2E76-4BB2-8E0C-8E3B2E5D8011"
$buildRoot = Join-Path $projectRoot "build\windows"
$classesDirectory = Join-Path $buildRoot "classes"
$inputDirectory = Join-Path $buildRoot "input"
$appImageDirectory = Join-Path $buildRoot $appName
$installerDirectory = Join-Path $buildRoot "installer"
$iconPath = Join-Path $buildRoot "coolplanet.ico"

$javaHome = $env:JAVA_HOME
if (-not $javaHome) {
    $javaCommand = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCommand) {
        $processInfo = New-Object System.Diagnostics.ProcessStartInfo
        $processInfo.FileName = $javaCommand.Source
        $processInfo.Arguments = "-XshowSettings:properties -version"
        $processInfo.RedirectStandardOutput = $true
        $processInfo.RedirectStandardError = $true
        $processInfo.UseShellExecute = $false
        $javaProcess = [System.Diagnostics.Process]::Start($processInfo)
        $javaOutput = $javaProcess.StandardOutput.ReadToEnd() + "`n" + $javaProcess.StandardError.ReadToEnd()
        $javaProcess.WaitForExit()
        $javaHomeMatch = [regex]::Match($javaOutput, "(?m)^\s*java\.home\s*=\s*(.+?)\s*$")
        if ($javaHomeMatch.Success) {
            $javaHome = $javaHomeMatch.Groups[1].Value.Trim()
        }
    }
}
if (-not $javaHome) {
    throw "Could not determine the JDK location. Install a full JDK 17 and set it on PATH."
}
$javac = Join-Path $javaHome "bin\javac.exe"
$jar = Join-Path $javaHome "bin\jar.exe"
$jdeps = Join-Path $javaHome "bin\jdeps.exe"
$jpackage = Join-Path $javaHome "bin\jpackage.exe"

foreach ($tool in @($javac, $jar, $jdeps, $jpackage)) {
    if (-not (Test-Path $tool)) {
        throw "Required JDK tool was not found: $tool"
    }
}

$jdbcDriver = Join-Path $projectRoot "lib\ojdbc17.jar"
$imagesDirectory = Join-Path $projectRoot "images"
if (-not (Test-Path $jdbcDriver)) {
    throw "Oracle JDBC driver was not found: $jdbcDriver"
}
if (-not (Test-Path (Join-Path $imagesDirectory "logo.jpg"))) {
    throw "Application logo was not found in the images directory."
}

foreach ($outputPath in @($classesDirectory, $inputDirectory, $appImageDirectory, $installerDirectory)) {
    if (Test-Path $outputPath) {
        Remove-Item -LiteralPath $outputPath -Recurse -Force
    }
}
New-Item -ItemType Directory -Force -Path $classesDirectory, $inputDirectory, $installerDirectory | Out-Null

$sourceDirectories = @("bill", "customer", "home", "item", "main")
$sourceFiles = @()
foreach ($directory in $sourceDirectories) {
    $sourceFiles += Get-ChildItem -LiteralPath (Join-Path $projectRoot $directory) -Recurse -Filter "*.java" |
        ForEach-Object { $_.FullName }
}
if ($sourceFiles.Count -eq 0) {
    throw "No Java source files were found."
}

& $javac -encoding UTF-8 --release 17 -cp $jdbcDriver -d $classesDirectory $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "Java compilation failed with exit code $LASTEXITCODE."
}

$mainJarName = "CoolPlanetBillingSystem.jar"
$mainJar = Join-Path $inputDirectory $mainJarName
$manifestPath = Join-Path $buildRoot "manifest.mf"
$manifest = "Manifest-Version: 1.0`r`nMain-Class: main.coolplanet`r`nClass-Path: ojdbc17.jar`r`n`r`n"
[System.IO.File]::WriteAllText($manifestPath, $manifest, [System.Text.Encoding]::ASCII)
& $jar --create --file $mainJar --manifest $manifestPath -C $classesDirectory .
if ($LASTEXITCODE -ne 0) {
    throw "Application JAR creation failed with exit code $LASTEXITCODE."
}

Copy-Item -LiteralPath $jdbcDriver -Destination (Join-Path $inputDirectory "ojdbc17.jar")
Copy-Item -LiteralPath $imagesDirectory -Destination $inputDirectory -Recurse

Add-Type -AssemblyName System.Drawing
$logo = [System.Drawing.Image]::FromFile((Join-Path $imagesDirectory "logo.jpg"))
$bitmap = [System.Drawing.Bitmap]::new(256, 256, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.Clear([System.Drawing.Color]::Transparent)
$graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
$scale = [Math]::Min(256.0 / $logo.Width, 256.0 / $logo.Height)
$iconWidth = [int][Math]::Round($logo.Width * $scale)
$iconHeight = [int][Math]::Round($logo.Height * $scale)
$graphics.DrawImage($logo, [int]((256 - $iconWidth) / 2), [int]((256 - $iconHeight) / 2),
    $iconWidth, $iconHeight)
$iconHandle = $bitmap.GetHicon()
$icon = [System.Drawing.Icon]::FromHandle($iconHandle)
$iconStream = [System.IO.File]::Create($iconPath)
try {
    $icon.Save($iconStream)
} finally {
    $iconStream.Dispose()
    $icon.Dispose()
    $graphics.Dispose()
    $bitmap.Dispose()
    $logo.Dispose()
}

$moduleOutput = @()
foreach ($dependencyJar in @($mainJar, (Join-Path $inputDirectory "ojdbc17.jar"))) {
    $dependencyClassPath = if ($dependencyJar -eq $mainJar) {
        (Join-Path $inputDirectory "ojdbc17.jar")
    } else {
        $null
    }
    if ($dependencyClassPath) {
        $dependencyModules = & $jdeps --multi-release 17 --print-module-deps --ignore-missing-deps `
            --class-path $dependencyClassPath $dependencyJar
    } else {
        $dependencyModules = & $jdeps --multi-release 17 --print-module-deps --ignore-missing-deps $dependencyJar
    }
    if ($LASTEXITCODE -ne 0) {
        throw "Could not determine runtime modules for $dependencyJar."
    }
    $moduleOutput += $dependencyModules
}
$modules = @($moduleOutput -join "," -split "," | Where-Object { $_ } | Sort-Object -Unique)

$jpackageArguments = @(
    "--type", "app-image",
    "--name", $appName,
    "--app-version", $appVersion,
    "--vendor", "Cool Planet",
    "--description", "Cool Planet Billing System",
    "--input", $inputDirectory,
    "--main-jar", $mainJarName,
    "--main-class", "main.coolplanet",
    "--icon", $iconPath,
    "--add-modules", ($modules -join ","),
    "--dest", $buildRoot
)
& $jpackage @jpackageArguments
if ($LASTEXITCODE -ne 0) {
    throw "jpackage application-image creation failed with exit code $LASTEXITCODE."
}

if ($AppImageOnly) {
    Write-Output "Application image created: $appImageDirectory"
    return
}

$candle = Get-Command candle.exe -ErrorAction SilentlyContinue
$light = Get-Command light.exe -ErrorAction SilentlyContinue
if (-not $candle -or -not $light) {
    $wixDirectories = @(
        (Join-Path ${env:ProgramFiles(x86)} "WiX Toolset v3.14\bin"),
        (Join-Path $env:ProgramFiles "WiX Toolset v3.14\bin"),
        (Join-Path ${env:ProgramFiles(x86)} "WiX Toolset v3.11\bin"),
        (Join-Path $env:ProgramFiles "WiX Toolset v3.11\bin")
    )
    foreach ($wixDirectory in $wixDirectories) {
        if ((Test-Path (Join-Path $wixDirectory "candle.exe")) -and (Test-Path (Join-Path $wixDirectory "light.exe"))) {
            $env:PATH = "$wixDirectory;$env:PATH"
            break
        }
    }
    $candle = Get-Command candle.exe -ErrorAction SilentlyContinue
    $light = Get-Command light.exe -ErrorAction SilentlyContinue
}
if (-not $candle -or -not $light) {
    throw "The application image is ready at '$appImageDirectory'. Install WiX Toolset 3.x and add its bin directory (candle.exe and light.exe) to PATH, then rerun this script to create the EXE installer."
}

$installerArguments = @(
    "--type", "exe",
    "--name", $appName,
    "--app-version", $appVersion,
    "--vendor", "Cool Planet",
    "--description", "Cool Planet Billing System",
    "--app-image", $appImageDirectory,
    "--icon", $iconPath,
    "--win-per-user-install",
    "--win-menu",
    "--win-menu-group", $appName,
    "--win-shortcut",
    "--win-upgrade-uuid", $upgradeUuid,
    "--dest", $installerDirectory
)
& $jpackage @installerArguments
if ($LASTEXITCODE -ne 0) {
    throw "jpackage EXE installer creation failed with exit code $LASTEXITCODE."
}

Write-Output "Windows installer created in: $installerDirectory"
