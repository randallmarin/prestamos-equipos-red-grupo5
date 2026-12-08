# P44 / ING-54 - Integracion M1 y M2

Rama: `integration/p44-m1-m2`. Base de integracion: `fe58278`.
Fecha de pruebas locales: 07/12/2026.

## Configuracion reproducible

JDK 21, Maven Wrapper, JavaFX 21.0.6 y Microsoft JDBC 13.6.2.jre11.
Usar el esquema P33 y los datos ficticios en una base de pruebas. No volver a ejecutar los scripts de carga sobre una base con datos existentes. Configurar `db/conexion.properties` a partir del ejemplo; este archivo privado no debe publicarse.

La cuenta JDBC local `grupo5_m1` ya contaba con SELECT en Usuario, Estudiante, Equipo y Prestamo e INSERT en Estudiante. El error 229 de inventario se corrigio con estos permisos adicionales, ejecutados por el administrador SQL de la base local:

```sql
USE PrestamosEquiposRed;
GRANT SELECT ON dbo.vw_DisponibilidadEquipos TO grupo5_m1;
GRANT INSERT, UPDATE ON dbo.Equipo TO grupo5_m1;
```

No se otorga DELETE ni db_owner. En otras instalaciones debe sustituirse grupo5_m1 por el usuario de base de datos dedicado. La cuenta JDBC es compartida por la aplicacion local; los permisos ADMINISTRADOR/ENCARGADO son controles de Java y no identidades SQL independientes. El acceso directo con las credenciales JDBC no queda restringido por la sesion Java.

## Autorizacion

Ambos roles consultan estudiantes e inventario. Solo ADMINISTRADOR registra, actualiza o da de baja equipos. EquipoService revalida identidad, rol y estado activo en SQL antes de las operaciones reales. P21 usa una sesion simulada para validar entradas sin acceder a JDBC. No se cambian las reglas de disponibilidad ni las firmas del contrato P08.

## Resultados locales anteriores a los ajustes finales

- M1: 29 pruebas logicas y 17 de autorizacion SQL.
- M2: 18 pruebas nuevas de autorizacion y regresion P40: 8 pruebas.
- JavaFX: registro, actualizacion, baja logica y permisos de ambos roles verificados.
- Persistencia: P44-DEMO-01 / Lab B / MANTENIMIENTO / activo=0 / disponible=0; siete equipos originales conservados.

## Reproduccion (PowerShell, desde la raiz)

```powershell
.\mvnw.cmd clean compile
$cp = "target\classes;$env:USERPROFILE\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar"
java -cp $cp pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PruebaPermisosUsuario
java -cp $cp pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PruebaPermisosSQL
java -cp $cp db/PruebaInventario.java
java -cp $cp db/PruebaPermisosInventario.java
java -cp target\classes pruebas/p21/PruebaValidacionesInventario.java
```

PruebaPermisosInventario requiere la fila ficticia P44-DEMO-01 creada, actualizada y dada de baja mediante la interfaz (ROUTER, Cisco, ISR 4331, Lab B, MANTENIMIENTO). No ejecutar contra produccion. Los casos de rechazo no deben modificar registros.

Pendiente: registrar resultados de la nueva regresion y CI; integrar M3-M5 en sus actividades. No implica fusion a main ni aprobacion del sistema completo.