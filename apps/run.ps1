Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

Write-Host "Building all modules..."
mvn clean install -DskipTests -q

if ($LASTEXITCODE -eq 0) {
    Write-Host "Starting backend..."
    mvn -f backend/pom.xml spring-boot:run -Dmaven.test.skip=true
    exit $LASTEXITCODE
}

Write-Error "Build failed!"
exit 1
