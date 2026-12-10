$ErrorActionPreference = "Stop"

$javacCmd = Get-Command javac -ErrorAction SilentlyContinue
$javaCmd = Get-Command java -ErrorAction SilentlyContinue

if (-not $javacCmd -or -not $javaCmd) {
    $fallbackJavac = Get-ChildItem "$env:USERPROFILE\.jdks" -Recurse -Filter "javac.exe" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
    if ($fallbackJavac) {
        $jdkBin = Split-Path $fallbackJavac -Parent
        $env:PATH = "$jdkBin;$env:PATH"
    } else {
        Write-Error "JDK not found on PATH or in $env:USERPROFILE\.jdks. Please install JDK 11+."
    }
}

New-Item -ItemType Directory -Force -Path "bin" | Out-Null
$sources = Get-ChildItem -Path "src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }

Write-Host "Compiling $($sources.Count) Java source files..."
& javac -encoding UTF-8 -d "bin" $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Running randomized puzzle verification (1,000 seeds)..."
& java -cp "bin" com.escaperoom.puzzles.PuzzleVerificationTest
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Launching 2D Mini Escape Room..."
& java -cp "bin" com.escaperoom.Main
