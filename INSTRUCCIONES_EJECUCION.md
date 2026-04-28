# Chakray User API - Guía Rápida

Este proyecto requiere **Java 21**.

### Ejecución
Si tienes instaladas múltiples versiones de Java en tu sistema, ajusta la ruta de tu JDK en los scripts incluidos:

**Ejemplo en `mvn21.bat`:**
`SET "JAVA_HOME=C:\Ruta\A\Tu\JDK-21"`

**Ejemplo en `mvn21.ps1`:**
`$env:JAVA_HOME = "C:\Ruta\A\Tu\JDK-21"`

Luego ejecuta: `./mvn21.ps1 quarkus:dev`

---
Si ya tienes Java 21 como versión predeterminada:
1. Ve a la carpeta `user-api`.
2. Ejecuta: `mvn quarkus:dev`

### Pruebas
Se incluye la colección `postman_colleccion_2.json` en la raíz para validar todos los endpoints (Swagger disponible en port 8080).
