try {
    $r = Invoke-WebRequest 'http://localhost:8081/api/jugadores/perfiles' -UseBasicParsing -TimeoutSec 10
    Write-Output ('HTTP ' + $r.StatusCode)
    $length = [Math]::Min(500, $r.Content.Length)
    Write-Output $r.Content.Substring(0, $length)
} catch {
    Write-Output $_.Exception.Message
}