# P30 / ING-40 — Verificación complementaria NAV-12 a NAV-16

Fecha: 07/12/2026, aproximadamente 19:22 (Perú).
Entorno: prototipo JavaFX de P30 en carpeta de trabajo independiente Grupo5-P30. Commit local confirmado por la salida de git rev-parse HEAD en Grupo5-P30: ce2276c3f7d27da713758f9a245d37d65d4f6e03 (PR #7).

## Resultado observado por el responsable

| ID | Acción | Esperado | Observado (confirmación de Randall) | Estado |
|---|---|---|---|---|
| NAV-12 | Abrir M1 y pulsar Inicio | Pantalla inicial sin error | Regresa sin problemas | Aprobada manual reportada |
| NAV-13 | Abrir M2 y pulsar Inicio | Pantalla inicial sin error | Regresa sin problemas | Aprobada manual reportada |
| NAV-14 | Abrir M3 y pulsar Inicio | Pantalla inicial sin error | Regresa sin problemas | Aprobada manual reportada |
| NAV-15 | Abrir M4 y pulsar Inicio | Pantalla inicial sin error | Regresa sin problemas | Aprobada manual reportada |
| NAV-16 | Abrir M5 y pulsar Inicio | Pantalla inicial sin error | Regresa sin problemas | Aprobada manual reportada |

Resultado comunicado: 5/5 retornos correctos. Se revisaron seis capturas originales de Inicio y cada módulo, remitidas por Randall. No son una grabación ni cinco capturas posteriores a cada retorno; la confirmación de los retornos se basa en la ejecución manual comunicada por el responsable. No se requiere repetir las pruebas ni modificar datos.

## Evidencias

Las seis capturas originales están publicadas en GitHub, verificadas en el commit 80555b5c1702c82cc2d63836639310d1ea79372b, y adjuntas directamente en [Linear P30](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-40), comentario 6cbc061c-bf40-427b-80cd-00a0bb9c4954.

- [00_inicio.png](./00_inicio.png)
- [01_M1_estudiantes.png](./01_M1_estudiantes.png)
- [02_M2_inventario.png](./02_M2_inventario.png)
- [03_M3_prestamos.png](./03_M3_prestamos.png)
- [04_M4_devoluciones.png](./04_M4_devoluciones.png)
- [05_M5_reportes.png](./05_M5_reportes.png)

Las 14 capturas históricas están en la carpeta superior. Apaza revisará la conformidad final; P31 conserva su registro histórico. Alcance: navegación del prototipo, no integración SQL M3–M5. Los retornos individuales fueron confirmados por Randall en ejecución manual, no por una grabación de cada transición.
