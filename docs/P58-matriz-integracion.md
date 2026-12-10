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


## Ejecución integral SQL M1–M5 — 09/12/2026, 22:42:24 (hora local)

Evidencia: captura de PowerShell aportada por Apaza, comando PruebaP58.java --demo-local, salida 20/20 OK. Rama de trabajo indicada integration/p58-m5-jdbc; el SHA local no aparece en la captura. Referencia del guion: 6759f1a. CI previa del código 4a1772c: 41 archivos y 6/6 unitarias (run 48465854015). Préstamo 1009, DEMO001, RT-001. No se detectaron defectos en los casos ejecutados.

| N.º | Comprobación | Resultado |
|---|---|---|
| 1 | Estudiante DEMO001 | OK |
| 2 | RT-001 disponible inicialmente | OK |
| 3–7 | Historial, activos, vencidos, devueltos y abiertos coinciden con consulta SQL | 5/5 |
| 8–9 | Rango inválido rechazado y búsqueda sin coincidencias | 2/2 |
| 10–11 | Registro 1009, equipo no disponible y mismo ID ACTIVO en M5 | 2/2 |
| 12–13 | Rechazo duplicado y ausencia de inserción adicional | 2/2 |
| 14–15 | M4 encuentra ID abierto; M5 muestra mismo ID DEVUELTO, condición y hora efectiva | 2/2 |
| 16–17 | Equipo disponible y préstamo excluido de abiertos | 2/2 |
| 18–19 | Filtros combinados e historial único | 2/2 |
| 20 | SQL final coincide con M4/M5 | OK |

Total 20/20. El defecto INT-08 queda corregido a nivel de servicio; falta comprobar navegación y visualización FXML del candidato, cerrar sesión y adjuntar evidencia gráfica. No volver a crear ni devolver 1009. Para P74/P75 reservar un nuevo préstamo coordinado con Diego en la misma BD. No se certifica aún el paquete P67.

## Comprobación gráfica M5 posterior a PRE-1009

Captura aportada por Apaza: menú principal abre Consultas y reportes correctamente. Historial general, situación DEVUELTO, búsqueda 1009, un registro. DEMO001 – Ana Ejemplo Uno, RT-001 ROUTER Cisco ISR 1100; fecha préstamo 09/12/2026 00:00:00, prevista 10/12/2026 23:59:59, devolución 09/12/2026 22:42:24; estado de cierre y situación DEVUELTO. Coincide con ejecución SQL 20/20. INT-08 verificado en interfaz para el candidato. Falta captura de cierre de sesión en esta versión y adjuntar imágenes originales. No repetir préstamo ni devolución. SHA local aún no visible en capturas. La condición de retorno no se ve en la captura por desplazamiento horizontal, pero fue comprobada por el servicio.

## Cierre de verificaciones funcionales del candidato — 09/12/2026

Apaza aportó captura del retorno a la ventana Inicio de sesión - Grupo 5, campos vacíos, posterior a la verificación gráfica M5 del PRE-1009. Cierre de sesión conforme. Se completaron las comprobaciones funcionales previstas (20/20 SQL y navegación M5/cierre de sesión). No se detectaron defectos nuevos. Pendiente consolidar adjuntos, identificar SHA local y revisión formal; la validación del ejecutable distribuible P67 es independiente. No se afirma prueba de interfaz del estado ACTIVO de PRE-1009: esta transición quedó acreditada por el servicio SQL. No repetir el préstamo cerrado.
