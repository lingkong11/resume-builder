$env:JAVA_HOME = "D:\Install\jdk-17.0.2"
$env:PATH = "D:\Install\jdk-17.0.2\bin;$env:PATH"
$env:MAVEN_OPTS = "-Xmx512m"
Write-Host "JAVA_HOME: $env:JAVA_HOME"
Write-Host "Compiling..."
cd "D:\QClaw_workspace\code\resume-builder\backend"
& mvn compile 2>&1 | Select-Object -Last 20
Write-Host "Exit: $LASTEXITCODE"
