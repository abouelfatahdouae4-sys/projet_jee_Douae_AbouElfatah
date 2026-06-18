# Arrete l'ancienne instance Java sur le port 8085 puis demarre Spring Boot
$port = 8085

if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $javaHomes = @(
        'C:\Program Files\Android\Android Studio\jbr',
        'C:\Program Files\JetBrains\IntelliJ IDEA 2026.1\jbr'
    )

    foreach ($javaHome in $javaHomes) {
        if (Test-Path (Join-Path $javaHome 'bin\java.exe')) {
            $env:JAVA_HOME = $javaHome
            $env:Path = "$env:JAVA_HOME\bin;$env:Path"
            Write-Host "JAVA_HOME utilise: $env:JAVA_HOME"
            break
        }
    }
}

if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    Write-Error "Java est introuvable. Installe un JDK 17+ ou configure JAVA_HOME."
    exit 1
}

$connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue

if ($connections) {
    $pids = $connections | Select-Object -ExpandProperty OwningProcess -Unique
    foreach ($procId in $pids) {
        $proc = Get-Process -Id $procId -ErrorAction SilentlyContinue
        if ($proc -and $proc.ProcessName -eq 'java') {
            Write-Host "Arret de l'ancienne instance Java (PID $procId) sur le port $port..."
            Stop-Process -Id $procId -Force -ErrorAction SilentlyContinue
        }
    }
    Start-Sleep -Seconds 2
}

Write-Host "Demarrage du backend sur http://localhost:$port ..."
.\mvnw.cmd spring-boot:run -DskipTests
