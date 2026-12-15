try {
    $r = Invoke-WebRequest 'http://localhost:8081/api/canchas' -UseBasicParsing -TimeoutSec 5
    Write-Output ('HTTP ' + $r.StatusCode)
} catch {
    Write-Output ('ERROR: ' + $_.Exception.Message)
}