# P30 / ING-40 — Verificación complementaria NAV-12 a NAV-16

Fecha: 07/12/2026, aproximadamente 19:22 (Perú).
Entorno: prototipo JavaFX de P30 en carpeta de trabajo independiente Grupo5-P30. Referencia remota consultada: ce2276c3f7d27da713758f9a245d37d65d4f6e03 (PR #7). Falta confirmar hash local de ejecución mediante git rev-parse HEAD; no se infiere como probado solo por conocer el remoto.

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

Se prepararon seis PNG en un ZIP con estructura docs/evidencias/P30/2026-12-07/: 00_inicio.png, 01_M1_estudiantes.png, 02_M2_inventario.png, 03_M3_prestamos.png, 04_M4_devoluciones.png y 05_M5_reportes.png. Binarios pendientes de publicación; se mantiene este registro textual. Las 14 capturas históricas ya están en la carpeta superior. Apaza revisará la conformidad final en Linear P30; P31 conserva su registro histórico. Alcance: navegación de prototipo, no integración SQL M3–M5.
