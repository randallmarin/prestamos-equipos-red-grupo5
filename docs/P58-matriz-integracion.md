# P58 — Matriz de integración del sistema

Responsable: Apaza. Fecha de consolidación: 09/12/2026.
Estado: validación parcial M1–M4; pendiente integración M5 y regresión de versión común.

## Entorno y trazabilidad

Distribución preliminar Windows P66, SHA de referencia 5d47fb1de9e55351efee4850f62f3d33045f0dbd; base a1cc80e. Hash local del paquete no cotejado. SQL Server local, PrestamosEquiposRed, datos ficticios, JDK 21. Sesión encargado_demo (usuario 2 en devolución). Préstamo 1006, DEMO001, RT-001. El ajuste temporal posterior d5a2fdc no está incluido en esta distribución. No mezclar resultados de versiones distintas como si fueran una sola regresión.

## Matriz de ejecución preliminar

| ID | Módulo | Acción | Resultado esperado | Resultado observado | Estado |
|---|---|---|---|---|---|
| INT-01 | M1 | Arrancar BAT y autenticar encargado | Menú principal | Menú visible | OK |
| INT-02 | M1 | Consultar estudiantes | DEMO001 disponible | DEMO001–003 cargados; DEMO001 seleccionado | OK carga; búsqueda específica no acreditada |
| INT-03 | M2 | Consultar RT-001 antes del préstamo | Activo, operativo, disponible | SI, OPERATIVO, SI | OK |
| INT-04 | M3 | Registrar DEMO001 / RT-001 | Nuevo préstamo abierto | ID 1006 ACTIVO, prevista 10/12/2026 | OK |
| INT-05 | M3/M2 | Intentar segundo préstamo del mismo equipo abierto | Rechazo sin insertar; equipo no disponible | No ejecutado en esta versión | Pendiente |
| INT-06 | M4 | Buscar mismo ID y registrar retorno operativo | PRE-1006 visible y cierre único | Confirmación SQL Server PRE-1006 OPERATIVO 09/12/2026 14:19:02 | OK |
| INT-07 | M2/M4 | Contrastar SQL después del retorno | DEVUELTO, usuario y hora persistidos; disponible=1 | DEVUELTO, OPERATIVO, usuario 2, RT-001 OPERATIVO disponible=1 | OK |
| INT-08 | M5 | Abrir reportes y consultar PRE-1006 devuelto | Mismo registro real, filtro DEVUELTO | No abre: módulo todavía no integrado, reportes.fxml | Fallo bloqueante |
| INT-09 | M4/M5 | Consultar historial y exclusión de activos | Un registro histórico; ausente de abiertos | No comprobado en esta versión tras cierre | Pendiente |
| INT-10 | M1 | Cerrar sesión | Retorno a login | No acreditado | Pendiente |

## SQL de contraste

```sql
SELECT id_prestamo,situacion,condicion_retorno,fecha_devolucion,id_usuario_devolucion
FROM dbo.vw_SituacionPrestamos WHERE id_prestamo=1006;
SELECT codigo_inventario,estado_fisico,disponible
FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario='RT-001';
```

Resultado observado: 1006 DEVUELTO OPERATIVO 2026-12-09 14:19:02 2; RT-001 OPERATIVO 1.
No se capturó SQL de disponibilidad durante el préstamo ni intento duplicado M3 en esta ejecución.

## Defectos y pendientes por módulo

- M1/M2: no se observaron defectos en el flujo probado; no equivale a certificar todos los casos.
- M3: falta acreditar rechazo duplicado en versión común y P55 (ING-65).
- M4: pruebas individuales P56 Done. Ajuste de hora efectiva P08 compilado y 8/8 pruebas puras en versión posterior, no incluido en paquete preliminar. Seguimiento P63 (ING-73); política sin retrodatación pendiente de acuerdo. No se detectó fallo en devolución 1006.
- M5: defecto INT-08, no abre reportes.fxml. Seguimiento P47 (ING-57), P57 (ING-67), P64 (ING-74). P43 (ING-53) consultas reales. No se declara corrección ni prueba SQL M5.

## Evidencias y dependencias

Capturas aportadas por Apaza durante P67: menú, estudiantes, inventario antes, error M5, préstamo activo, selección devolución, confirmación, SQL posterior. Reutilizar originales sin alterar; no se acredita que estén todas adjuntas en ING-68. [Acta P67](P67-acta-validacion-preliminar.md), [matriz P56](P56-matriz-pruebas-devoluciones.md), [P66 distribución](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48371257615).
[P53](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-63) y [P54](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-64) Done; [P55](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-65) Todo; [P56](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-66) Done; [P47](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-57) y [P57](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-67) Todo al consultar.

## Criterio para cierre

Integrar M5 y ajustes en una versión identificada; compilar, ejecutar flujo integral con nuevo ID demo, comprobar rechazo duplicado, disponibilidad durante préstamo y retorno, reporte del mismo ID y cierre de sesión. Registrar commit exacto y evidencias. No repetir casos individuales ya acreditados salvo regresión del flujo común. No reabrir ni volver a devolver PRE-1006. No resembrar la BD. P58 no está aceptada integralmente.

## Actualización de integración — SHA 522542f

Se preserva la matriz histórica del paquete P66 anterior. En la rama común se acreditó compilación 39 Java, P08 8/8, login, consulta DEMO001, préstamo 1007 RT-001, rechazo PRESTAMO_ABIERTO, devolución 09/12/2026 21:27:23, exclusión de abiertos y SQL DEVUELTO OPERATIVO usuario 2 disponible=1. Regresión P63 posterior PRE-1008: precondición SQL activo/no disponible, rollback, concurrencia, cierre, disponibilidad e historial único, 7/7. No atribuir la precondición SQL de 1008 al préstamo 1007. P55 ya Done según revisión de Randall (8/8); P53/P54/P56 Done. P43/P47/P57 pendientes. Faltan comprobar inventario UI final, cierre de sesión, adjuntos y flujo integral en versión M1–M5. No repetir préstamos cerrados. Referencias: [conciliación](P58-conciliacion-M3-M4.md), [regresión](P63-regresion-M4.md).

## Cierre de verificaciones independientes de M5 — 09/12/2026

Capturas adicionales de la sesión local posterior a PRE-1008: búsqueda RT-001 en M2 muestra ROUTER Cisco ISR 1100, DEMO-RT1, Lab A, OPERATIVO, activo SI, disponible SI. Cierre de sesión retorna a ventana de login con campos vacíos. Ambos casos satisfactorios. No se creó un nuevo préstamo para estas verificaciones. SHA de estas dos capturas no visible; se reportan como continuación de la sesión de trabajo de integration/m3-m4-final, no como prueba del binario P66. Las verificaciones focalizadas M1–M4 planificadas están acreditadas; resta adjuntar capturas y ejecutar el flujo integral sobre versión común M1–M5, incluyendo reporte del mismo ID antes y después del cierre. P47/P57 pendientes. P58 permanece In Progress; no se certifica candidato final ni se fusiona main.
