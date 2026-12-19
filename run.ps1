param(
    [switch]$FrontendOnly
)

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$project = Join-Path $root "pawmart-jsp"
$tomcat = "C:\Users\Khang\AppData\Local\Temp\opencode\tomcat9\apache-tomcat-9.0.125"
$webapp = Join-Path $tomcat "webapps\pawmart"

$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:CATALINA_HOME = $tomcat

if ($FrontendOnly) {
    if (Test-Path (Join-Path $project "target\pawmart")) {
        Copy-Item (Join-Path $project "frontend\*") (Join-Path $project "target\pawmart") -Recurse -Force
    }
    if (Test-Path $webapp) {
        Copy-Item (Join-Path $project "frontend\*") $webapp -Recurse -Force
    }
    Write-Host "Da dong bo frontend. Nhan F5 tren trinh duyet de xem thay doi." -ForegroundColor Green
    exit 0
}

# Dung Tomcat dang chay (neu co)
& (Join-Path $tomcat "bin\shutdown.bat") | Out-Null
Start-Sleep -Seconds 2
$conn = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($conn) {
    Stop-Process -Id $conn.OwningProcess -Force -ErrorAction SilentlyContinue
    Start-Sleep -Seconds 1
}

# Build lai WAR / ban exploded
Push-Location $project
& .\mvnw.cmd -q -DskipTests package
$exit = $LASTEXITCODE
Pop-Location
if ($exit -ne 0) {
    Write-Host "Build that bai." -ForegroundColor Red
    exit $exit
}

# Copy ban moi vao Tomcat
if (Test-Path $webapp) {
    Remove-Item $webapp -Recurse -Force
}
Copy-Item (Join-Path $project "target\pawmart") $webapp -Recurse -Force

# Khoi dong lai Tomcat
Start-Process -FilePath (Join-Path $tomcat "bin\catalina.bat") -ArgumentList "run" `
    -WorkingDirectory (Join-Path $tomcat "bin") -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $env:TEMP "pawmart-tomcat.out.log") `
    -RedirectStandardError (Join-Path $env:TEMP "pawmart-tomcat.err.log")
Start-Sleep -Seconds 6

try {
    $r = Invoke-WebRequest -Uri "http://localhost:8080/pawmart/" -UseBasicParsing -TimeoutSec 15
    Write-Host "PawMart dang chay: http://localhost:8080/pawmart/ (HTTP $($r.StatusCode))" -ForegroundColor Green
} catch {
    Write-Host "Tomcat da khoi dong nhung chua phan hoi: $($_.Exception.Message)" -ForegroundColor Yellow
}
