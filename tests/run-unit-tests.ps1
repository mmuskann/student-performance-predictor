param(
    [Parameter(Mandatory = $true)]
    [string]$JUnitJar,
    [string]$JdkBin
)

$JUnitJar = (Resolve-Path -LiteralPath $JUnitJar -ErrorAction Stop).Path
$compiler = 'javac'
$java = 'java'
if ($JdkBin) {
    $compiler = Join-Path $JdkBin 'javac.exe'
    $java = Join-Path $JdkBin 'java.exe'
}

Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    $classes = (New-Item -ItemType Directory -Force 'build/unit-tests').FullName
    $source = (Get-ChildItem 'code/backend/src' -Recurse -Filter '*.java').FullName
    $tests = (Get-ChildItem 'tests/unit' -Filter '*.java').FullName
    & $compiler -cp $JUnitJar -d $classes $source $tests
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    & $java -jar $JUnitJar execute --class-path $classes --scan-class-path --details summary
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
