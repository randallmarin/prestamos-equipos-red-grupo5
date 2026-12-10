# P63 — Regresión M4

SHA de código probado: 522542f0bdf66d4acf09982c07e792d310039ce5.

| Caso | Evidencia | Estado |
|---|---|---|
| Fecha P08 | 8/8, compilación 39 Java | OK |
| Cierre válido | PRE-1007, 09/12/2026 21:27:23 | OK |
| Duplicado M3 | PRESTAMO_ABIERTO | OK UI |
| Duplicado M4 | lista vacía y botón deshabilitado | OK UI |
| Condición y disponibilidad | SQL DEVUELTO OPERATIVO, usuario 2, RT-001 disponible=1 | OK |
| Rollback inducido, rechazo concurrente | PRE-1008, fallo inducido y 1 EXITO / 1 RECHAZADO, P42 7/7 | OK |
| Historial y rechazo directo | PRE-1008, un cierre histórico y exclusión de abiertos | OK |

La prueba P42 fue ejecutada una vez en la BD demo local sobre PRE-1008. No repetir ni modificar préstamos cerrados. Ver resultado posterior.

## Resultado de regresión transaccional — 09/12/2026

PruebaP42.java --demo-local ejecutada con clases compiladas previamente en 522542f; el SHA exacto posterior al pull no aparece en esta última captura. Nuevo préstamo ficticio 1008. Siete comprobaciones OK: activo/no disponible, fallo inducido después de actualizar Prestamo, rollback íntegro, concurrencia un EXITO/un RECHAZADO, SQL final cerrado/disponible, exclusión de abiertos, un cierre en historial. SQL final: DEVUELTO|OPERATIVO|OPERATIVO|1|2|2026-12-09 21:34:25|Concurrencia P42. La prueba concluye TODAS LAS COMPROBACIONES OK. No se observaron defectos en los casos ejecutados; se acreditan los casos antes pendientes de rollback, rechazo concurrente e historial. P08 8/8 y flujo PRE-1007 previamente acreditados. P58 integral y política P08 del equipo pendientes; no se certifica M5 ni se fusiona main. Captura aportada en conversación; adjunto Linear por verificar.

## Trazabilidad y regresión del candidato M1–M5

Clases de la ejecución P42 compiladas sobre 522542f según secuencia de trabajo y captura previa; captura del resultado 7/7 no muestra SHA. El pull posterior agregó documentación según registro de trabajo; no se afirma un SHA visible en esa captura. P58 posterior PRE-1009, 20/20 SQL, confirmó nuevamente devolución, disponibilidad, exclusión e historial y reporte M5. Matriz P63 actualizada para eliminar pendientes obsoletos. Falta adjuntar captura original P42 y su evidencia de compilación/SHA en ING-73; no repetir ejecución.
