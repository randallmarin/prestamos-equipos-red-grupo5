# P51 — Fichas M4 para sección 8.3

IDs comprobados en P27_Actores_Permisos.docx, blob 311bc57: CU-11, CU-12, CU-13; ADMINISTRADOR y ENCARGADO autorizados. CU-12 incluye CU-11. Referencia técnica: candidato 4c50794, DevolucionJdbcService, DevolucionDAO, P04/P08, P56, P63 y P58.

## CU-11 — Buscar préstamo
1. **ID y nombre:** CU-11 Buscar préstamo.
2. **Actor:** Encargado o Administrador.
3. **Precondición:** sesión vigente, permiso CONSULTAR_DEVOLUCIONES y conexión SQL.
4. **Flujo básico:** (1) Abrir Devoluciones. (2) Indicar ID, estudiante o equipo, o dejar vacío. (3) El controlador solicita buscarPrestamosActivos. (4) Servicio autoriza; DAO lista préstamos abiertos en SQL. (5) Filtra y muestra coincidencias, activos o vencidos.
5. **Alternativas:** sin coincidencias, lista vacía; sin permiso o error SQL, rechazo.
6. **Postcondición:** no modifica datos; permite seleccionar un préstamo abierto para CU-12.
7. **Aceptación:** RN-05/07/09, P56 M4-02/06; P58 PRE-1009 encontrado abierto y excluido tras devolución.

## CU-12 — Registrar devolución
1. **ID y nombre:** CU-12 Registrar devolución.
2. **Actor:** Encargado o Administrador.
3. **Precondición:** sesión vigente, REGISTRAR_DEVOLUCION, préstamo abierto identificado mediante CU-11, día actual SQL y condición válida.
4. **Flujo básico:** (1) Seleccionar préstamo. (2) Indicar fecha, condición, observaciones y confirmar. (3) Validar campos; abrir transacción READ_COMMITTED y revalidar usuario. (4) Identificar equipo, bloquear su fila y revalidar préstamo abierto. (5) Obtener SYSDATETIME y validar fecha/hora efectiva. (6) Cerrar una fila Prestamo y actualizar Equipo.estado_fisico. (7) Commit, confirmar y refrescar lista; disponibilidad derivada por vista.
5. **Alternativas:** ID inexistente/cerrado, fecha distinta del día SQL, hora anterior al inicio, condición inválida, observaciones >500 o ausentes si no operativo: rechazar. Fallo SQL: rollback. Concurrencia: un cierre, el otro rechazado. Dañado/mantenimiento: equipo no disponible.
6. **Postcondición:** DEVUELTO, fecha efectiva, usuario y condición persistidos; estado físico coherente e historial conservado.
7. **Aceptación:** RN-05/06/07/09, P56 M4-01/03–05/07–10; P63/P42 PRE-1008 7/7; P58 PRE-1009 20/20. La política de no retrodatación refleja el código actual; no se afirma acuerdo formal.

## CU-13 — Consultar devoluciones
1. **ID y nombre:** CU-13 Consultar devoluciones.
2. **Actor:** Encargado o Administrador.
3. **Precondición:** sesión vigente, CONSULTAR_DEVOLUCIONES y SQL.
4. **Flujo básico:** (1) Solicitar historial del servicio M4. (2) Revalidar autorización. (3) DAO consulta Prestamo con fecha_devolucion no nula. (4) Retorna ID, fecha, condición, observaciones y usuario.
5. **Alternativas:** sin registros, lista vacía; sin autorización/error SQL, rechazo.
6. **Postcondición:** historial consultable sin modificación. No hay pantalla M4 independiente para este historial; interfaz de reportes M5 validada para PRE-1009.
7. **Aceptación:** RN-07, P56 M4-06; P63/P42 historial único y P58 PRE-1009 conservado.

Fuentes: [P63](../P63-regresion-M4.md), [P58](../P58-matriz-integracion.md), [P27](../P27_Actores_Permisos.docx).