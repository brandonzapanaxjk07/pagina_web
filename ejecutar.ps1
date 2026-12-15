# Ejecuta la aplicacion JuegaYa con una version de Java compatible (17 o superior).
# Uso:  .\ejecutar.ps1

$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $MyInvocation.MyCommand.Path

function Get-JavaMajor {
    param([string]$RutaJdk)

    if ([string]::IsNullOrWhiteSpace($RutaJdk)) {
        return 0
    }

    $java = Join-Path $RutaJdk 'bin\java.exe'

    if (-not (Test-Path $java)) {
        return 0
    }

    # java -version escribe en stderr; sin esto PowerShell lo trata como error fatal.
    $preferenciaAnterior = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    $salida = (& $java -version 2>&1 | Out-String)
    $ErrorActionPreference = $preferenciaAnterior

    if ($salida -match 'version "(\d+)') {
        return [int]$Matches[1]
    }

    return 0
}

$candidatos = @()

# 1) JAVA_HOME explicito (util para forzar una version concreta).
if ($env:JAVA_HOME) {
    $candidatos += $env:JAVA_HOME
}

# 2) JDK portatil dentro del proyecto (por ejemplo .\jdk21 o .\jdk-17).
#    Asi el trabajo no depende de las carpetas del sistema.
$candidatos += Get-ChildItem $raiz -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match '^(jdk|java-|temurin|openjdk)' } |
    Sort-Object Name -Descending |
    Select-Object -ExpandProperty FullName

# 3) JDKs descargados por IntelliJ u otros IDE en el perfil del usuario.
$candidatos += Get-ChildItem (Join-Path $env:USERPROFILE '.jdks') -Directory -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending |
    Select-Object -ExpandProperty FullName

# 4) Instalaciones clasicas del sistema.
$candidatos += Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending |
    Select-Object -ExpandProperty FullName

$candidatos += Get-ChildItem 'C:\Program Files\Java' -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match 'jdk' } |
    Sort-Object Name -Descending |
    Select-Object -ExpandProperty FullName

$candidatos += Get-ChildItem 'C:\Program Files\Microsoft' -Directory -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -match 'jdk' } |
    Sort-Object Name -Descending |
    Select-Object -ExpandProperty FullName

$jdk = $null

foreach ($candidato in $candidatos) {
    if ((Get-JavaMajor $candidato) -ge 17) {
        $jdk = $candidato
        break
    }
}

if (-not $jdk) {
    Write-Host 'No se encontro un JDK 17 o superior instalado.' -ForegroundColor Red
    Write-Host 'Instala un JDK (por ejemplo Eclipse Temurin 21) y vuelve a intentarlo.'
    exit 1
}

$env:JAVA_HOME = $jdk
$env:PATH = "$jdk\bin;$env:PATH"

Write-Host "Java:   $jdk"
Write-Host 'Iniciando JuegaYa en http://localhost:8081 ...'
Write-Host ''

& (Join-Path $raiz 'mvnw.cmd') spring-boot:run
