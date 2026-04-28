@echo off
REM =========================================================================
REM SCRIPT PROXY PARA ENRUTAR MAVEN 3.9.6 A JAVA 21 (Ignorando globales)
REM =========================================================================

REM 1. Configura aqui la ruta exacta en donde instalaste Java 21. 
SET "JAVA_HOME=C:\Program Files\Java\jdk-21"

REM 2. Modificamos el PATH inyectando tu carpeta instalada de Maven exacta al inicio
SET "PATH=C:\juan.tolentino\apache-maven-3.9.6\bin;%JAVA_HOME%\bin;%PATH%"

echo ========================================================
echo JAVA_HOME Local : %JAVA_HOME%
echo MAVEN Local     : C:\juan.tolentino\apache-maven-3.9.6
echo ========================================================

REM 3. Llama al comando de maven usando las rutas nuevas provistas.
mvn.cmd %*
