# P67 — Acta de candidato Windows M1–M5

## Identificación congelada
- Commit del paquete: 4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4
- Rama: integration/p58-m5-jdbc
- [Ejecución Windows exitosa](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48467745801)
- [Artefacto Windows x64](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48467745801/artifacts/16363424968)
- SHA256 del ZIP reportado por Actions: bf84276c086546a7699fae2e2a3d8e6e04e7a1e6715668a7c5604c35faacfa91
- CI del mismo commit exitosa (run 48467745841).
- P58: 20/20 SQL, PRE-1009, reporte gráfico y cierre de sesión en código fuente; no son ejecución del paquete.
- Estado: pendiente validación local del artefacto. El defecto histórico RC-M5-01 se comprobó resuelto en fuente, pendiente en ejecutable.

## Matriz de aceptación del paquete

| ID | Comprobación | Esperado | Estado |
|---|---|---|---|
| RC01 | VERSION.txt y SHA256SUMS.txt | Commit exacto e integridad de todos los archivos | Pendiente |
| RC02 | Arranque Ejecutar.bat y login | Menú sin error | Pendiente |
| RC03 | M1 consulta DEMO001 | Estudiante real ficticio existente | Pendiente |
| RC04 | M2 consulta RT-001 | Estado y disponibilidad coherentes con SQL | Pendiente |
| RC05 | M3 registro de nuevo préstamo demo y rechazo duplicado | ID único y equipo no disponible | Pendiente |
| RC06 | M5 reporte del mismo ID ACTIVO | Registro único y estado ACTIVO | Pendiente |
| RC07 | M4 devolución del mismo ID, OPERATIVO | Cierre y hora efectiva | Pendiente |
| RC08 | M5 reporte DEVUELTO y exclusión de abiertos; SQL | Estado y hora coincidentes; equipo disponible | Pendiente |
| RC09 | Cierre de sesión | Login sin datos | Pendiente |

Preferir aprovechar el ensayo P74/P75/P76 con Diego y Luis para RC05–08, si se utiliza este mismo paquete, la misma base demo y se registran todas las evidencias. No volver a prestar o devolver PRE-1009. No incluir credenciales ni sobrescribir la BD. No certificar instalación en equipo distinto si solo se prueba en el entorno de desarrollo.

## Procedimiento
Descargar ZIP, verificar SHA256, extraer en carpeta nueva, comprobar VERSION.txt y SHA256SUMS.txt antes de añadir configuración JDBC local. Copiar únicamente la configuración privada local por fuera de GitHub/Linear. Ejecutar BAT con JDK21. Registrar capturas de RC01–09, ID nuevo del ensayo, entorno y resultados. 
