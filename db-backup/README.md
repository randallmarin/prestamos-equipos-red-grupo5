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

## 15. Verificaciones complementarias - 09/12/2026

### 15.1. Estado actual del entorno SQL Server

- Motor: Microsoft SQL Server 2022 Developer (64 bits).
- Version actual: 16.0.1230.4.
- Instancia: MSSQLSERVER.
- Servicio: RUNNING.
- Base de datos: PrestamosEquiposRed.
- Estado: ONLINE.
- Modelo de recuperacion: FULL.
- DBCC CHECKDB: sin errores reportados.

Se conserva el backup preliminar generado el 08/12/2026, sin modificaciones ni sobrescrituras.

### 15.2. Revision de datos de demostracion

| Elemento | Cantidad |
|---|---:|
| Usuarios de demostracion | 3 |
| Estudiantes ficticios | 3 |
| Equipos | 8 |
| Prestamos activos | 1 |
| Prestamos vencidos | 1 |
| Prestamos devueltos | 3 |
| Total de prestamos | 5 |

Se verificaron los usuarios de demostracion y los estudiantes DEMO001, DEMO002 y DEMO003.

El router RT-001, ID 1, se encuentra OPERATIVO, activo y disponible.

Queda pendiente incorporar, en coordinacion con Randall, al estudiante ficticio ENSAYOG5P7201 en la base destinada al respaldo definitivo.

### 15.3. Verificacion de permisos JDBC para M5

Durante la validacion del candidato M1-M5, Randall identifico la necesidad de garantizar el permiso SELECT sobre dbo.vw_SituacionPrestamos para la cuenta JDBC.

Se verifico dicho permiso en la base local mediante el siguiente comando:

    sqlcmd -S lpc:localhost -E -b -d PrestamosEquiposRed -Q "EXECUTE AS USER = 'prestamos_jdbc'; SELECT HAS_PERMS_BY_NAME('dbo.vw_SituacionPrestamos', 'OBJECT', 'SELECT') AS Permiso_SELECT; REVERT;"

Resultado: Permiso_SELECT = 1.

Posteriormente se comprobo la lectura efectiva de los prestamos:

    sqlcmd -S lpc:localhost -E -b -d PrestamosEquiposRed -Q "EXECUTE AS USER = 'prestamos_jdbc'; SELECT id_prestamo, situacion FROM dbo.vw_SituacionPrestamos ORDER BY id_prestamo; REVERT;"

| ID del prestamo | Situacion |
|---|---|
| 1 | ACTIVO |
| 2 | VENCIDO |
| 3 | DEVUELTO |
| 4 | DEVUELTO |
| 5 | DEVUELTO |

Resultado: cinco registros consultados satisfactoriamente.

No fue necesario modificar los permisos existentes ni conceder privilegios adicionales.

### 15.4. Consideraciones para la restauracion P69

Despues de restaurar el backup definitivo, se debera verificar la vinculacion del usuario de base de datos prestamos_jdbc con el inicio de sesion JDBC correspondiente en la instancia de destino.

Si el usuario existe, pero requiere vinculacion con el inicio de sesion local correspondiente, ejecutar sobre la base restaurada:

    ALTER USER [prestamos_jdbc] WITH LOGIN = [prestamos_jdbc];

Si se comprueba que falta el permiso SELECT sobre la vista, un usuario autorizado podra ejecutar:

    GRANT SELECT ON OBJECT::dbo.vw_SituacionPrestamos TO [prestamos_jdbc];

Repetir las comprobaciones de permisos y lectura efectiva de la seccion 15.3, utilizando el nombre de la base restaurada.

Validar posteriormente la conexion JDBC real y el funcionamiento del modulo M5.

No conceder privilegios de administrador ni publicar credenciales.

### 15.5. Estado y dependencias

- P61: aprobada por conformidad funcional.
- P67: pendiente de conformidad definitiva.
- P68: en progreso, con entorno y procedimiento preparados.
- P69: pendiente de recibir el backup definitivo.

Las verificaciones complementarias no constituyen una certificacion del candidato definitivo ni una prueba de restauracion.

La generacion del backup definitivo queda condicionada a la aprobacion de P67, la compatibilidad del esquema y la confirmacion de los datos del ensayo grupal.


### 15.6. Verificacion del mapeo y roles JDBC

Se realizaron comprobaciones complementarias para garantizar la correcta vinculacion del usuario JDBC y verificar su pertenencia a los roles de SQL Server.

| Comprobacion | Resultado |
|---|---|
| Usuario de base de datos | prestamos_jdbc |
| Login de servidor | prestamos_jdbc |
| Mapeo usuario/login | Correcto |
| sysadmin | 0 |
| db_owner | 0 |
| db_datareader | 1 |
| db_datawriter | 0 |

Los resultados confirman que el usuario JDBC esta correctamente vinculado y no pertenece a los roles administrativos comprobados ni al rol de escritura general.

No fue necesario modificar permisos, usuarios ni registros.

Estas comprobaciones deberan repetirse sobre la base restaurada durante P69, junto con la verificacion de permisos especificos y la conexion JDBC real.

Evidencia: P68_08_Mapeo_y_Roles_JDBC.png.


## 16. Generacion del backup definitivo P68

### 16.1. Version candidata autorizada

- Commit candidato: 4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4.
- Modulos: M1, M2, M3, M4 y M5.
- Autorizacion: Randall Marin.
- Fecha de generacion: 09/12/2026, 23:58, hora local de Lima.
- SQL Server 2022 Developer, version 16.0.1230.4.

### 16.2. Preparacion de permisos JDBC

Se verificaron los permisos requeridos por el candidato.

Se concedieron los permisos faltantes:

    GRANT INSERT ON OBJECT::dbo.Prestamo TO [prestamos_jdbc];

    GRANT UPDATE ON OBJECT::dbo.Prestamo (fecha_devolucion, condicion_retorno, observaciones_retorno, id_usuario_devolucion) TO [prestamos_jdbc];

Las verificaciones posteriores confirmaron los permisos concedidos, junto con SELECT sobre dbo.vw_SituacionPrestamos y UPDATE de estado_fisico de Equipo.

No se concedieron privilegios administrativos.

### 16.3. Datos preparados para el ensayo grupal

| Elemento | Cantidad |
|---|---:|
| Usuarios | 3 |
| Estudiantes ficticios | 4 |
| Equipos | 8 |
| Prestamos | 5 |

Estudiante del ensayo:

- ID: 7.
- Codigo: ENSAYOG5P7201.
- Nombres: Estudiante.
- Apellidos: Ensayo Grupo Cinco.
- Prestamos previos: 0.

Router del ensayo:

- ID: 1.
- Codigo: RT-001.
- Estado: OPERATIVO.
- Activo: 1.
- Disponible: 1.

DBCC CHECKDB no reporto errores. La comparacion de la carpeta db con el candidato no mostro modificaciones de scripts SQL.

### 16.4. Informacion del backup definitivo

- Archivo: PrestamosEquiposRed_P68_Definitivo_4c50794.bak.
- Ubicacion local: db-backup/.
- Tipo: backup completo COPY_ONLY con CHECKSUM.
- Tamano: 5,623,808 bytes.
- Paginas procesadas: 674.
- Tiempo de ejecucion: 0.485 segundos.
- Resultado de RESTORE VERIFYONLY WITH CHECKSUM sobre el original: satisfactorio.

### 16.5. Verificacion SHA256

    3f92fd68795350f93dbb3dc7550956fc699e957b00d381e71888a8c9d61cb155

Se calculo la huella SHA256 del archivo original y de la copia ubicada en db-backup/. Ambas coincidieron exactamente.

La verificacion directa mediante SQL Server sobre la copia local no pudo ejecutarse debido a restricciones de acceso del servicio a la carpeta del proyecto. No se modificaron permisos de carpetas. La coincidencia SHA256 confirma que la copia es identica al original verificado.

### 16.6. Entrega y validacion independiente

El respaldo definitivo queda preparado para su entrega autorizada a Apaza, responsable de P69.

Durante la restauracion se debera verificar:

- Huella SHA256 del archivo recibido.
- RESTORE VERIFYONLY WITH CHECKSUM.
- Restauracion en una base independiente.
- Integridad mediante DBCC CHECKDB.
- Mapeo de usuario y login JDBC.
- Permisos efectivos de M1-M5.
- Existencia del estudiante ENSAYOG5P7201.
- Disponibilidad inicial del router RT-001.
- Conexion JDBC y funcionamiento del candidato.

La restauracion efectiva y el ensayo grupal permanecen pendientes.

No se declara completada P69 ni la certificacion independiente del candidato.
