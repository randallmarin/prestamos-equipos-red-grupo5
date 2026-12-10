# P63 — Regresión M4

SHA de código probado: 522542f0bdf66d4acf09982c07e792d310039ce5.

| Caso | Evidencia | Estado |
|---|---|---|
| Fecha P08 | 8/8, compilación 39 Java | OK |
| Cierre válido | PRE-1007, 09/12/2026 21:27:23 | OK |
| Duplicado M3 | PRESTAMO_ABIERTO | OK UI |
| Duplicado M4 | lista vacía y botón deshabilitado | OK UI |
| Condición y disponibilidad | SQL DEVUELTO OPERATIVO, usuario 2, RT-001 disponible=1 | OK |
| Rollback inducido, rechazo concurrente | prueba P42 existente, pendiente ejecutar en SHA común | Pendiente |
| Historial y rechazo directo | prueba P42 verifica un cierre y rechazo concurrente | Pendiente |

Ejecutar prueba P42 ya publicada una sola vez en BD demo local, después de verificar equipo disponible. Crea un nuevo préstamo de prueba, induce fallo y lo cierra con dos intentos concurrentes. No modificar PRE-1007. No resembrar. No se detectaron errores en los casos ejecutados. No se declara conformidad total hasta regresión pendiente.

## Resultado de regresión transaccional — 09/12/2026

PruebaP42.java --demo-local ejecutada con clases compiladas previamente en 522542f; el SHA exacto posterior al pull no aparece en esta última captura. Nuevo préstamo ficticio 1008. Siete comprobaciones OK: activo/no disponible, fallo inducido después de actualizar Prestamo, rollback íntegro, concurrencia un EXITO/un RECHAZADO, SQL final cerrado/disponible, exclusión de abiertos, un cierre en historial. SQL final: DEVUELTO|OPERATIVO|OPERATIVO|1|2|2026-12-09 21:34:25|Concurrencia P42. La prueba concluye TODAS LAS COMPROBACIONES OK. No se observaron defectos en los casos ejecutados; se acreditan los casos antes pendientes de rollback, rechazo concurrente e historial. P08 8/8 y flujo PRE-1007 previamente acreditados. P58 integral y política P08 del equipo pendientes; no se certifica M5 ni se fusiona main. Captura aportada en conversación; adjunto Linear por verificar.
