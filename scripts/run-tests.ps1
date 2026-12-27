$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

function Resolve-JdkTool([string]$name) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $candidates = @(
        "C:\Program Files\Java\jdk1.8.0_202\bin\$name.exe",
        "C:\Program Files\Java\jdk-13.0.1\bin\$name.exe"
    )
    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) { return $candidate }
    }
    throw "Cannot find $name. Please install JDK 8+ and configure PATH."
}

$javac = Resolve-JdkTool 'javac'
$java = Resolve-JdkTool 'java'

$buildDir = Join-Path $root 'build'
$mainClasses = Join-Path $buildDir 'classes'
$testClasses = Join-Path $buildDir 'test-classes'
Remove-Item -Recurse -Force $mainClasses, $testClasses -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $mainClasses, $testClasses | Out-Null

$mainSources = Get-ChildItem 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -d $mainClasses $mainSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$junit = 'lib\junit-4.13.2.jar'
$hamcrest = 'lib\hamcrest-core-1.3.jar'
$testSources = Get-ChildItem 'test' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -cp "$mainClasses;$junit;$hamcrest" -d $testClasses $testSources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$testNames = Get-ChildItem 'test' -Recurse -Filter '*Test.java' | ForEach-Object {
    $relative = $_.FullName.Substring((Join-Path $root 'test').Length + 1)
    ($relative -replace '\\', '.' -replace '\.java$', '')
}

& $java -cp "$mainClasses;$testClasses;$junit;$hamcrest" org.junit.runner.JUnitCore @testNames
exit $LASTEXITCODE
