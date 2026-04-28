# mvn21.ps1
# Script envoltorio de PowerShell equivalente para forzar Java 21 y Maven 3.9.6
# Uso: .\mvn21.ps1 clean install

# 1. Guardamos tu configuracion original del sistema para no romper nada
$oldJavaHome = $env:JAVA_HOME
$oldPath = $env:Path

try {
    # 2. Seteamos las variables SOLO temporalmente en la memoria de esta ejecución
    $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
    
    # 3. La MAGIA: Inyectamos tu Maven 3.9.6 y el bin de Java 21 al inicio absoluto del Path
    # de este modo la terminal obedece primero a estas rutas antes que cualquier otra cosa instalada.
    $env:Path = "C:\juan.tolentino\apache-maven-3.9.6\bin;$env:JAVA_HOME\bin;$oldPath"
    
    Write-Host "========================================================" -ForegroundColor Magenta
    Write-Host "[KAFKA PROJECT] Compilando con entorno inyectado:" -ForegroundColor Magenta
    Write-Host "JAVA_HOME Local : $env:JAVA_HOME" -ForegroundColor Cyan
    Write-Host "MAVEN Local     : C:\juan.tolentino\apache-maven-3.9.6" -ForegroundColor Cyan
    Write-Host "========================================================" -ForegroundColor Magenta

    # 4. Ejecuta el comando mvn pasándole todos los argumentos que escribiste en la terminal
    & mvn.cmd @args
} finally {
    # 5. Restauramos tus variables originales al instante de terminar para limpiar y regresar al Java 8 habitual.
    $env:JAVA_HOME = $oldJavaHome
    $env:Path = $oldPath
}
