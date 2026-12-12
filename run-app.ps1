param([string]$JdkBin)

$ErrorActionPreference = 'Stop'
$compiler = 'javac'
$java = 'java'
if (-not $JdkBin -and $env:JAVA_HOME) {
    $JdkBin = Join-Path $env:JAVA_HOME 'bin'
}
if ($JdkBin) {
    $bin = (Resolve-Path -LiteralPath $JdkBin).Path
    $compiler = Join-Path $bin 'javac.exe'
    $java = Join-Path $bin 'java.exe'
}
if (-not (Get-Command $compiler -ErrorAction SilentlyContinue)) {
    throw 'A Java JDK is required. Set JAVA_HOME or run this script with -JdkBin pointing to the JDK bin folder.'
}

Push-Location $PSScriptRoot
try {
    $classes = (New-Item -ItemType Directory -Force 'build/app').FullName
    $sources = (Get-ChildItem 'code/backend/src' -Recurse -Filter '*.java').FullName
    & $compiler -encoding UTF-8 -d $classes $sources
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    & $java -cp $classes server.StudentBandPredictionServer
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
