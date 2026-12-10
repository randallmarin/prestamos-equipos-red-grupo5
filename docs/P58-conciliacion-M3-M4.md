# Conciliación M3/M4 — 09/12/2026

Base M3: 2201c0e406fa63fd5225959c82e73777d7c07264

Base M4: f79a6edcc801348e220a8dd17052f75446b7f4e8

Ancestro común: f991ca7186d04174717c0d18c65c7f72534bdc19

Comparación bilateral: seis commits propios de M3 y trece propios de M4; 12 archivos añadidos por M4, sin intersección con los 12 archivos modificados o añadidos por M3. Se conservan los blobs originales de ambas ramas mediante commit de dos padres. No se modifica main ni las ramas de origen.

Pendiente: compilación del SHA común y prueba focalizada P63: hora efectiva (8 casos), registro M3, rechazo de duplicado, devolución válida y duplicada, disponibilidad SQL antes/durante/después, rollback focalizado según corresponda. P55: Diego comunica tres pruebas adicionales completadas; evidencias individuales por verificar. M5 sigue fuera del alcance de esta conciliación. P58 y P67 no se cierran.

## Resultados de validación conjunta — 09/12/2026

SHA probado: `522542f0bdf66d4acf09982c07e792d310039ce5`. Rama integration/m3-m4-final; git status --short vacío. Compilación local 39 archivos Java, BUILD SUCCESS a las 21:21:26 UTC-05; ocho pruebas puras P08 aprobadas. Aplicación JavaFX con SQL Server local y sesión encargado_demo.

| Caso | Resultado observado | Estado |
|---|---|---|
| Compilación y fechas | BUILD SUCCESS, P08 8/8 | OK |
| M3 registro válido | PRE-1007, DEMO001, RT-001, ACTIVO, prevista 10/12/2026 | OK |
| M3 rechazo duplicado | PRESTAMO_ABIERTO; solo 1007 visible en abiertos | OK UI |
| M4 devolución | PRE-1007 OPERATIVO, 09/12/2026 21:27:23 | OK |
| M4 repetición | Lista de abiertos vacía y botón deshabilitado tras devolución | OK UI; no se invocó directamente servicio duplicado |
| SQL posterior | 1007 DEVUELTO OPERATIVO 2026-12-09 21:27:23 usuario 2; RT-001 OPERATIVO disponible=1 | OK |

Consulta de contraste: SELECT id_prestamo,situacion,condicion_retorno,fecha_devolucion,id_usuario_devolucion FROM dbo.vw_SituacionPrestamos WHERE id_prestamo=1007; SELECT codigo_inventario,estado_fisico,disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario='RT-001';

Capturas recibidas en conversación: compilación, SHA/rama limpia, M3, rechazo, M4, lista vacía, SQL. No se han adjuntado a Linear en esta actualización. No se ejecutó rollback inducido ni concurrencia sobre este SHA, ni consulta SQL de disponibilidad durante el préstamo; se conservan antecedentes P42/P56. Pendiente conformidad conjunta, política P08 y M5. P58/P63/P67 continúan abiertos. No merge a main.
