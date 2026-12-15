$r = Invoke-WebRequest 'http://localhost:8081/api/auth/login' -Method Post -Body @{'correo'='luis.mamani@mail.com'; 'clave'='123456'} -UseBasicParsing
Write-Output($r.StatusCode)
Write-Output($r.Content)