$java='C:\Users\BRANDON\.jdks\openjdk-17.0.2\bin\java.exe'
$jar='C:\javaclase\JuegaYa\target\juegaya-0.0.1-SNAPSHOT.jar'
if (-not (Test-Path $jar)) { 'ERROR: no existe el jar'; exit 1 }
Start-Process -FilePath $java -ArgumentList '-jar',$jar -WorkingDirectory 'C:\javaclase\JuegaYa' -RedirectStandardOutput 'C:\javaclase\JuegaYa\app.log' -RedirectStandardError 'C:\javaclase\JuegaYa\app.err.log'
Start-Sleep -Seconds 20
try { "Health local: HTTP $(Invoke-WebRequest 'http://localhost:8081/api/canchas' -UseBasicParsing -TimeoutSec 10).StatusCode" } catch { "Health ERROR: $($_.Exception.Message)" }
$pid8081 = (Get-NetTCPConnection -LocalPort 8081 -State Listen -ErrorAction SilentlyContinue).OwningProcess
"PID 8081: $pid8081"
try { "Tunel -> HTTP $(Invoke-WebRequest 'https://widely-performs-winds-settled.trycloudflare.com/' -UseBasicParsing -TimeoutSec 30).StatusCode" } catch { "Tunel ERROR" }