# P68 - Backup de SQL Server

## 1. Informacion general

- Universidad Nacional de Ingenieria.
- Facultad de Ingenieria Electrica y Electronica.
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Actividad: P68 / ING-78.
- Fecha: 08/12/2026.
- Rama: feature/equipos.
- Estado: Backup preliminar.

## 2. Objetivo

Generar y verificar una copia de seguridad de la base de datos PrestamosEquiposRed, conservando su estructura, restricciones, vistas y datos de demostracion para la posterior restauracion y validacion del sistema.

## 3. Entorno de ejecucion

- Sistema operativo: Windows 10 Pro.
- Motor: Microsoft SQL Server 2022 Developer.
- Version: 16.0.1220.3.
- Instancia: MSSQLSERVER.
- Base de datos: PrestamosEquiposRed.
- Estado: ONLINE.
- Modelo de recuperacion: FULL.
- Herramienta: sqlcmd.

## 4. Informacion del backup

- Archivo: PrestamosEquiposRed_P68_Preliminar.bak.
- Tipo: Backup completo COPY_ONLY.
- Fecha de generacion: 08/12/2026.
- Hora aproximada: 08:09.
- Tamano: 5,623,808 bytes.
- Paginas procesadas: 674.
- Tiempo de ejecucion: 0.309 segundos.
- Verificacion CHECKSUM: satisfactoria.
- Ubicacion local: db-backup/.

El archivo corresponde a una version preliminar y no al respaldo definitivo de la version candidata P67.

## 5. Contenido de la base de datos

| Elemento | Cantidad |
|---|---:|
| Usuarios de demostracion | 3 |
| Estudiantes ficticios | 3 |
| Equipos | 8 |
| Equipos disponibles | 2 |
| Equipos no disponibles | 6 |
| Prestamos | 5 |

La base contiene las tablas Usuario, Estudiante, Equipo y Prestamo.

Tambien incluye las vistas de disponibilidad de equipos y situacion de prestamos, junto con las restricciones e indices del esquema.

## 6. Generacion del backup

Ejecutar desde CMD con acceso a SQL Server.

    sqlcmd -S lpc:localhost -E -b -Q "BACKUP DATABASE [PrestamosEquiposRed] TO DISK = N'C:\Program Files\Microsoft SQL Server\MSSQL16.MSSQLSERVER\MSSQL\Backup\PrestamosEquiposRed_P68_Preliminar.bak' WITH COPY_ONLY, CHECKSUM, STATS = 10;"

La operacion finalizo correctamente y no modifico los registros existentes.

## 7. Verificacion del backup

    sqlcmd -S lpc:localhost -E -b -Q "RESTORE VERIFYONLY FROM DISK = N'C:\Program Files\Microsoft SQL Server\MSSQL16.MSSQLSERVER\MSSQL\Backup\PrestamosEquiposRed_P68_Preliminar.bak' WITH CHECKSUM;"

Resultado confirmado:

    The backup set on file 1 is valid.

Esta comprobacion no sustituye una prueba de restauracion efectiva.

## 8. Verificacion de integridad de la base

    sqlcmd -S lpc:localhost -E -d PrestamosEquiposRed -Q "DBCC CHECKDB WITH NO_INFOMSGS, ALL_ERRORMSGS;"

Resultado: no se reportaron errores.

## 9. Huella digital SHA256

Comando utilizado:

    certutil -hashfile "db-backup\PrestamosEquiposRed_P68_Preliminar.bak" SHA256

Resultado:

    45466ec6aa096349e6ffbd08154b9e81716d5b5876c3deab07fecaf732f3a3b6

La huella permite comprobar que el archivo recibido coincide con el respaldo original.

## 10. Procedimiento de restauracion

La restauracion debera realizarse en una instancia SQL Server compatible.

1. Obtener el archivo de respaldo autorizado.
2. Verificar su huella SHA256.
3. Copiar el archivo a una carpeta accesible por el servicio SQL Server.
4. Ejecutar RESTORE VERIFYONLY WITH CHECKSUM.
5. Consultar los nombres logicos mediante RESTORE FILELISTONLY.
6. Restaurar utilizando un nombre de base de datos de prueba y rutas fisicas independientes mediante WITH MOVE.
7. Ejecutar DBCC CHECKDB sobre la base restaurada.
8. Verificar tablas, vistas, restricciones y registros.
9. Configurar el acceso JDBC local sin publicar credenciales.
10. Ejecutar las pruebas de conexion y disponibilidad.

No sobrescribir una base de datos existente durante el ensayo.

La restauracion efectiva corresponde a la actividad P69, asignada a Apaza.

## 11. Seguridad

Se verificaron tres usuarios de demostracion y tres estudiantes ficticios.

La base contiene el usuario interno prestamos_jdbc, asociado a un inicio de sesion de la instancia SQL Server.

El inicio de sesion de la instancia debe configurarse en el servidor de destino y vincularse al usuario restaurado.

No publicar contrasenas, archivos privados de configuracion JDBC ni datos personales reales.

Antes de distribuir el archivo .bak, se debe confirmar que los datos y credenciales de demostracion son adecuados para compartir.

## 12. Incidencias y soluciones

| Incidencia | Solucion | Estado |
|---|---|---|
| Acceso denegado al copiar el backup | Copia mediante CMD como administrador | Resuelto |

No fue necesario modificar los permisos de la carpeta de SQL Server.

## 13. Dependencias y pendientes

- P33 / ING-43: esquema SQL compartido.
- P67 / ING-77: validacion de la version candidata.
- P69 / ING-79: restauracion del backup.
- Confirmar la seguridad del contenido antes de distribuirlo.
- Generar el respaldo definitivo despues de validar P67.
- Verificar la restauracion efectiva.
- Adjuntar evidencias en Linear.
- Confirmar el acceso al respaldo para los integrantes.

## 14. Conclusion

Se genero satisfactoriamente un backup preliminar de PrestamosEquiposRed mediante SQL Server 2022.

El respaldo supero la verificacion VERIFYONLY y se obtuvo su huella SHA256. La base de datos original no reporto errores durante la comprobacion de integridad.

El respaldo preliminar queda preparado localmente para continuar las actividades de validacion, sujeto a la revision de seguridad, la confirmacion de P67 y la prueba de restauracion P69.