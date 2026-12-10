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
