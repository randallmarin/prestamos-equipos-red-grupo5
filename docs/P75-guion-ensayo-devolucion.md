# P75 — Guion de ensayo de devolución

Insumo P74 (Diego): mismo ID activo, código router y estudiante demo de P72/P73, SHA y BD común. No crear otro préstamo por M4. PRE-1007 es antecedente cerrado, no reutilizar.

1. Diego comparte ID activo y evidencia de rechazo de préstamo duplicado; Luis captura reporte ACTIVO antes del cierre cuando M5 esté disponible.
2. Apaza entra como encargado, abre Devoluciones, busca ID exacto y verifica equipo/estudiante.
3. Selecciona condición OPERATIVO si corresponde al ensayo, registra observación demo y confirma fecha efectiva del servidor.
4. Captura confirmación, lista de abiertos sin el ID y botón deshabilitado.
5. Contrasta SQL: SELECT id_prestamo,situacion,condicion_retorno,fecha_devolucion,id_usuario_devolucion FROM dbo.vw_SituacionPrestamos WHERE id_prestamo=<ID>; SELECT codigo_inventario,estado_fisico,disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario='<CODIGO>';
6. Comparte ID y resultado con Luis para P76 (DEVUELTO, historial y filtros). Velarde verifica disponibilidad.

Esperado: un cierre, historial preservado, disponibilidad 1 si equipo activo y operativo. No repetir registro ni resetear BD. Guion preparado, ejecución formal pendiente P74 y coordinación del mismo ID.
