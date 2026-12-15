$appPid = (Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue).OwningProcess
if ($appPid) { Stop-Process -Id $appPid -Force }
& 'C:\javaclase\JuegaYa\mvnw.cmd' package -DskipTests > 'C:\javaclase\JuegaYa\rebuild_mapa.txt' 2>&1
exit $LASTEXITCODE