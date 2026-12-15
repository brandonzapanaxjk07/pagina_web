$r = Invoke-WebRequest 'http://localhost:8081/api/canchas' -UseBasicParsing -TimeoutSec 10
Write-Output('HTTP ' + $r.StatusCode)
$len = [Math]::Min(1000, $r.Content.Length)
Write-Output($r.Content.Substring(0, $len))