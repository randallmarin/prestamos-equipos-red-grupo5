# P46 — candidato M4
Base M3 f991ca7 (incluye P44); DAO y servicio M4 de 6c897ae. Controlador M4 usa ConexionBD y PermisosUsuario reales, sin usuarioDemo. Rama separada para probar, no fusionar sin revision. P37/P42 conservan evidencia de consola anterior. P46 pendiente compilacion, login y flujo M3/M4 con el mismo ID; M5 no incluido. No cargar de nuevo datos existentes. Configuracion privada local excluida de Git. Fecha de devolucion validada contra servidor; DatePicker hoy se inicializa con reloj cliente y se valida en servicio.

## Resultados observados 08/12/2026
- M3 registró ID 6, DEMO001, RT-001; M4 mostró PRE-006 activo.
- M4 confirmó devolución OPERATIVO el 08/12/2026 20:23:00.
- Consulta independiente SQLCMD confirmó DEVUELTO, usuario 2, equipo OPERATIVO y disponible=1.
- Cuatro PNG adjuntos en [P46](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-56), verificados por nombre. El hash local exacto de esta ejecución no se capturó.
- Incidencia de laboratorio: la cuenta JDBC inicialmente no tenía INSERT en Prestamo; tras conceder ese permiso se registró el ID 6. No se requiere db_owner.
- P37/P42: 9 validaciones puras y seis comprobaciones JDBC satisfactorias en ejecución anterior (código 6c897ae). Rechazo duplicado probado por consola, no en interfaz integrada. Pendientes rollback provocado, concurrencia, comprobación inventario UI y revisión PR; no se afirma integración M5.
