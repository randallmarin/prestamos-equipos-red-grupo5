# P37 / P42 — avance JDBC M4
DAO y servicio JDBC independientes del prototipo. No se modifica main, esquema, clases compartidas ni controlador demo en este commit.
## Integracion pendiente
Sobre la base comun P44/P45 coordinada, construir el servicio con:
```java
new DevolucionJdbcService(ConexionBD::conectar,
    (c, escritura) -> PermisosUsuario.exigirUsuarioVigente(c,
        escritura ? PermisosUsuario.Permiso.REGISTRAR_DEVOLUCION
                  : PermisosUsuario.Permiso.CONSULTAR_DEVOLUCIONES).getId());
```
El controlador real debe usar los registros Abierto/Retorno, no usuarioDemo; mostrar errores SQL y permisos, limpiar filas obsoletas. Mantener FXML y conectar al menu compartido. La fuente real no debe usar PrestamoDemoService. No instalar otra configuracion de conexion.
## Reglas
Bloqueo Equipo UPDLOCK,HOLDLOCK como M3; relectura del prestamo abierto; UPDATE condicionado por fecha_devolucion IS NULL; actualizacion del estado fisico en misma transaccion; rollback. Disponibilidad derivada. Hora servidor SYSDATETIME truncada a segundos; fechas pasadas con DatePicker mantienen convencion del prototipo, pendiente confirmar el detalle con el equipo. No se inventa hora efectiva de una devolucion pasada. No crear tabla Devolucion.
## Pruebas pendientes
Compilar y ejecutar smoke de fechas/condiciones. En base demo probar lectura, devolucion operativa/danada, duplicada, concurrencia de dos conexiones y rollback provocado (entorno aislado); contrastar Prestamo y vw_DisponibilidadEquipos. Verificar usuario y observaciones; sin sesion y cuenta inactiva deben rechazarse. No declarar Done antes de evidencia real. Este commit no integra UI ni ejecuta SQL.
