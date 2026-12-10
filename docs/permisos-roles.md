# P08 / P44 — Matriz común de autorización (06/12/2026)

Criterio de implementación definido para continuar con la entrega. Se comunica al equipo; no equivale a firmas individuales ni a pruebas de integración concluidas.

| Operación | ADMINISTRADOR | ENCARGADO |
|---|---|---|
| Iniciar/cerrar sesión | Sí | Sí |
| Registrar, buscar y listar estudiantes | Sí | Sí |
| Consultar equipos y disponibilidad | Sí | Sí |
| Registrar, actualizar y dar de baja equipos | Sí | No |
| Consultar y registrar préstamos | Sí | Sí |
| Consultar y registrar devoluciones, incluida condición de retorno | Sí | Sí |
| Consultar historial y reportes; aplicar filtros | Sí | Sí |

No se añade un módulo de gestión de cuentas. Los usuarios inactivos, sin sesión o con rol desconocido no tienen autorización. Los roles de la aplicación no son los logins de SQL Server. La baja lógica no elimina el historial. La actualización de condición durante una devolución autorizada es parte de M4, no una modificación directa desde M2.

## API común
- `usuarios/SesionUsuario.java`: sesión compartida dentro de la JVM; devuelve una copia de Usuario sin hash. Se ajusta visibilidad entre hilos para los Task JavaFX.
- `usuarios/PermisosUsuario.java`: enum Permiso y métodos puedeX() para la interfaz; exigir(Permiso) rechaza sin sesión/autorización.
- `exigirUsuarioVigente(Connection, Permiso)`: comprueba ID, rol y activo de dbo.Usuario mediante consulta preparada. Devuelve el usuario autenticado para guardar su ID. Llamar en el servicio real, con la misma conexión de la operación (y dentro de la transacción cuando corresponda). No inicia ni confirma transacciones. Si el rol cambió, iniciar sesión nuevamente.
- `conexion/ConexionBD.java`: configuración local db/conexion.properties, nunca subir credenciales.

Ejemplo (M4, dentro de la transacción JDBC del servicio):

```java
Usuario usuario = PermisosUsuario.exigirUsuarioVigente(
    conexion, PermisosUsuario.Permiso.REGISTRAR_DEVOLUCION);
int idUsuario = usuario.getId();
// Usar idUsuario en id_usuario_devolucion.
// Bloquear primero Equipo para el flujo de préstamo/devolución y respetar P04.
```

M2: usar MODIFICAR_INVENTARIO para escritura; CONSULTAR_INVENTARIO para lectura. M3: REGISTRAR_PRESTAMO guarda id_usuario_prestamo. M5: CONSULTAR_REPORTES, solo lectura. M1: CONSULTAR_ESTUDIANTES y REGISTRAR_ESTUDIANTE. No confiar solo en botones deshabilitados. Capturar SecurityException y mostrar mensaje; no continuar la operación rechazada. No usar usuarios demo en producción. Coordinar una sola versión de estas clases en la integración; no reemplazar modelos ajenos ni copiar secretos.

## Pruebas de la primera fase
Ejecutar `PruebaPermisosUsuario.main()` en IntelliJ o en la terminal PowerShell desde la raíz:
```powershell
.\mvnw.cmd clean compile
java -cp target/classes pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PruebaPermisosUsuario
```
Esperado: TOTAL: 29 PRUEBAS SUPERADAS. Prueba de lógica sin base de datos. La consulta de vigencia SQL, los controles de los servicios y botones, las pruebas con ambos roles reales y la integración de las ramas quedan pendientes. Registrar capturas y resultados reales en las tareas P44/P53–P57. Aplicar esta matriz a P27 y fichas P48–P52.

Responsables: Randall (clase compartida y M1), Velarde (M2), Diego (M3), Apaza (M4), Luis (M5).
