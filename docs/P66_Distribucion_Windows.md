# P66 — Distribución Windows reproducible (preliminar)
Base inicial: a1cc80e7b4d16dd2855ab9976f5605469ff8e298 (integración M1–M4; M5 no certificado).
Se reutiliza el perfil Maven p66 validado el 06/12. No es una versión final.
## Generación
GitHub Actions: flujo P66 - Distribucion Windows; descargar artefacto de ejecución exitosa y descomprimir. Alternativa local: JDK 21, Maven y `mvn -B -Pp66 clean package`. Mantener el JAR y lib juntos. El flujo conserva el nombre original del JAR para respetar su manifiesto.
## Instalación
Windows x64, JDK 21 x64, SQL Server accesible con esquema P33; JavaFX 21.0.6 y JDBC 13.6.2.jre11 incluidos en lib. No requiere IntelliJ ni Maven para ejecutar el paquete.
Copiar db/conexion.properties.example a db/conexion.properties y completar URL, usuario y contraseña propios con permisos mínimos. Validar TLS. No compartir ese archivo. Abrir Ejecutar.bat desde la carpeta extraída; si falla, comprobar JAVA_HOME y java -version.
## Criterios
- CI: ejecutar pruebas Maven, verificar JAR, dependencias, manifiesto, ausencia de configuración JDBC privada en paquete y JAR; registrar SHA y hashes.
- Prueba independiente: otro equipo Windows, anotar versión de Windows y JDK, SHA del paquete, arranque, login, navegación y consulta SQL con datos ficticios. Adjuntar capturas reales a ING-76.
- Repetir con candidato tras P60–P64 e integración M5; coordinar P67/P70. No afirmar arranque GUI ni SQL por el solo éxito de CI.
Evidencias previas: docs/evidencias/2026-12-06/P66. Estado: pendiente de ejecución CI y validación independiente.


## Candidato M1–M5
Incluye reportes JDBC. La versión exacta se identifica con VERSION.txt. La ejecución sobre el paquete debe comprobarse por separado de las pruebas del código fuente P58. No distribuir la configuración local ni sus credenciales.
