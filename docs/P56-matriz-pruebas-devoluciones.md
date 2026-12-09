# P56 — Matriz de pruebas M4: devoluciones
Responsable: Apaza | Base local ficticia PrestamosEquiposRed | Evidencias 08–09/12/2026.
Alcance: pruebas individuales M4 y flujo M3–M4–M2; no certifica integración completa P58.

| ID | Caso / datos | Procedimiento | Esperado | Observado | Estado | Evidencia |
|---|---|---|---|---|---|---|
| M4-01 | Retorno válido PRE-006 RT-001 | Registrar en M3, seleccionar en M4, devolver operativo | Cierre único con usuario y fecha | DEVUELTO, usuario 2, 08/12 20:23:00 | OK | P46_01 a 04 |
| M4-02 | Inexistente | Buscar ID ausente e intentar cierre mediante servicio | Rechazo sin cambios | ID 8 ausente y rechazado; SQL idéntico | OK | P56_01, PruebaP56 |
| M4-03 | Repetida | Intentar cerrar ID 1 ya cerrado | Rechazo | Rechazo secuencial acreditado en adaptador demo | OK anterior | P37/P42, 6c897ae |
| M4-04 | Dañada ID 2 RT-005 | Cerrar préstamo vencido como DANADO | Cerrado, no disponible | SQL confirma DANADO y disponible=false | OK anterior | P37/P42, 6c897ae |
| M4-05 | Fecha y condición | Cerrar PRE-006 con condición operativa | Fecha válida y condición persistida | SQL 08/12 20:23:00 OPERATIVO | OK | P46_03/04 |
| M4-06 | Historial PRE-007 | Consultar abiertos e historial después del cierre | Ausente de abiertos; un cierre en historial | Ambas comprobaciones OK | OK | P42_01 |
| M4-07 | Disponibilidad RT-001 | Consultar SQL e inventario después del retorno | OPERATIVO, disponible=1 | SQL 1, interfaz SI | OK | P46_04 y captura inventario 09/12 |
| M4-08 | Rollback PRE-007 | Inyectar fallo tras UPDATE Prestamo y antes de Equipo | SQL antes/después idéntico | Estado original conservado | OK | P42_01 |
| M4-09 | Concurrencia PRE-007 | Dos intentos con conexiones independientes | Un éxito, un rechazo | A EXITO, B RECHAZADO | OK | P42_01 |
| M4-10 | Duplicado integrado PRE-006 | Intento secuencial con sesión real; comparar SQL completo | Rechazo, sin cambios | PRE-006 rechazado; SQL idéntico | OK | P56_01, PruebaP56 |

## SQL antes y después
- PRE-006: antes ACTIVO visible en M4; después DEVUELTO, OPERATIVO, usuario 2, RT-001 disponible=1. No se capturó consulta SQL inicial independiente.
- PRE-007: antes ACTIVO, condición y fecha de retorno nulas, equipo OPERATIVO y disponibilidad 0. Tras fallo inducido, comparación de estado original idéntica. Tras concurrencia: DEVUELTO, OPERATIVO, equipo OPERATIVO, disponibilidad 1, usuario 2, fecha 08/12/2026 20:42:07. Comparación automatizada, captura P42_01.
- ID 2: antes VENCIDO; después DANADO, no disponible, según ejecución JDBC anterior.
- Consulta de contraste: SELECT p.id_prestamo,p.situacion,p.fecha_devolucion,p.condicion_retorno,p.id_usuario_devolucion,e.estado_fisico,e.disponible FROM dbo.vw_SituacionPrestamos p JOIN dbo.vw_DisponibilidadEquipos e ON e.id_equipo=p.id_equipo WHERE p.id_prestamo IN (1,2,6,7);

## Validaciones puras complementarias
9/9 reportadas en e23cd12: fecha actual, misma fecha de préstamo, día pasado intermedio, rechazo anterior y futuro, normalización de tres condiciones y rechazo inválido. No son pruebas SQL. Estas nueve comprobaciones corresponden a la versión anterior; la política propuesta del ajuste P08 rechaza fechas históricas y futuras y registra el reloj SQL. La regresión focalizada nueva está pendiente de ejecución.

## Trazabilidad y reproducción
- [P05](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-20): escenarios iniciales; se consultó descripción, no se localizó su archivo en main ni rama integración.
- [P37](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-47): 6 comprobaciones JDBC y 9 puras reportadas; no se localizaron PNG adjuntos en comentarios.
- [P42](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-52): PNG rollback/concurrencia verificado por nombre; código caee1cf y docs/P42-resultados.md.
- [P46](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-56): cuatro PNG nombrados y un adjunto image.png adicional; contenido de captura inventario visto en chat; PR #11 abierto.
- Prueba complementaria: git pull, compilar si cambia código, ejecutar java -cp "target/classes;$jdbc" pruebas/p56/PruebaP56.java --demo-local con driver JDBC local, usuario ficticio encargado_demo. No crea préstamos ni debe modificar filas. Requiere PRE-006 y PRE-007 cerrados en base demo; ejecutar sin otros usuarios concurrentes.
- Resultado final: 10/10 filas acreditadas (dos históricas), con 6/6 comprobaciones complementarias exitosas. No sumar comprobaciones de P37 y P42 como casos independientes de esta matriz.

## Ejecución complementaria 09/12/2026
Código de referencia 566548592d1c7cd49b154b39e80343731313822f; hash local exacto no visible en la captura. Comando: `java -cp "target/classes;$jdbc" pruebas/p56/PruebaP56.java --demo-local`. ID inexistente 8; búsqueda sin coincidencia, rechazo del inexistente y del PRE-006 cerrado. 14 filas combinadas de Prestamo y Equipo antes y después; comparación completa idéntica. PRE-006 y PRE-007 excluidos de abiertos y conservados en historial. 6/6 OK. Captura P56_01 aportada en conversación; verificar adjunto en ING-66. No repetir pruebas ni afirmar validación integral P58.

## Regresión focalizada P08
Ejecutar `java -cp target/classes pruebas/p63/PruebaFechaP08.java` después de compilar. Ocho casos de hora efectiva, límites, fechas históricas/futuras y nula. Pendiente resultado de ejecución; no modifica SQL. Política propuesta de cierre en día actual del servidor, sin retrodatación.

## Resultado de regresión focalizada P08 — 09/12/2026
Captura local: BUILD SUCCESS, 39 archivos Java, target 21, 17:10:15 UTC-05. `java -cp target/classes pruebas/p63/PruebaFechaP08.java`: 8/8 OK. Hora efectiva, límites y rechazos histórico, futuro y nulo acreditados mediante prueba pura. Referencia del ajuste d5a2fdcc31719f42dbcabff4a0c5a5b85ddec321; hash local no visible. No se reejecutaron SQL ni UI. Política de no retrodatación propuesta, pendiente conformidad del equipo. No implica merge del PR #11.
