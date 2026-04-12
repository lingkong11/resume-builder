$env:JAVA_HOME = "D:\Install\jdk-17.0.2"
$env:PATH = "D:\Install\jdk-17.0.2\bin;$env:PATH"
$ErrorActionPreference = "Continue"

Write-Host "=== Clean ===" -ForegroundColor Cyan
Remove-Item -Path "D:\QClaw_workspace\code\resume-builder\backend\target" -Recurse -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 2

Write-Host "=== Run Tests + Jacoco Report ===" -ForegroundColor Cyan
cd "D:\QClaw_workspace\code\resume-builder\backend"
& mvn test jacoco:report 2>&1

Write-Host "=== Coverage Report ===" -ForegroundColor Cyan
$jacocoIndex = "D:\QClaw_workspace\code\resume-builder\backend\target\site\jacoco\index.html"
if (Test-Path $jacocoIndex) {
    Write-Host "Coverage report: $jacocoIndex" -ForegroundColor Green
    # Extract summary from text report
    & mvn jacoco:report 2>&1 | Out-Null
    $reportDir = "D:\QClaw_workspace\code\resume-builder\backend\target\site\jacoco"
    Get-ChildItem $reportDir -Filter "*.csv" | ForEach-Object {
        Write-Host $_.Name -ForegroundColor Yellow
        Get-Content $_.FullName | Select-Object -First 3
    }
} else {
    Write-Host "No coverage report found" -ForegroundColor Red
}
