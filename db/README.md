# Base de datos - Prestamos de Equipos de Red

## 1. Informacion general

- Universidad Nacional de Ingenieria (UNI).
- Facultad de Ingenieria Electrica y Electronica (FIEE).
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Validacion inicial: 05/12/2026.
- Actualizacion: 07/12/2026.

## 2. Requisitos del entorno

- Microsoft SQL Server 2022 Developer.
- Microsoft OpenJDK 21.
- IntelliJ IDEA 2025.3.6.1.
- JavaFX 21.0.6.
- Scene Builder.
- Maven Wrapper 3.8.5.
- Microsoft JDBC Driver 13.6.2.jre11.
- Git para Windows.

Tambien se registro una reproduccion independiente
con SQL Server 2025 por el responsable de M1.

## 3. Base de datos

Nombre: PrestamosEquiposRed.

Tablas principales:

- Usuario.
- Estudiante.
- Equipo.
- Prestamo.

El esquema incluye claves primarias, claves foraneas,
restricciones CHECK, restricciones UNIQUE e indices.

El indice UX_Prestamo_EquipoAbierto impide registrar
mas de un prestamo abierto para un mismo equipo.

Vistas compartidas:

- dbo.vw_DisponibilidadEquipos.
- dbo.vw_SituacionPrestamos.

La disponibilidad y la situacion del prestamo
se calculan sin almacenar estados redundantes.

## 4. Instalacion de la base de datos

Desde la carpeta raiz del repositorio, ejecutar en CMD:

    sqlcmd -S localhost -E -I -b -i db\esquema.sql

Posteriormente, cargar los datos de prueba:

    sqlcmd -S localhost -E -I -b -i db\datos-prueba.sql

Ejecutar sobre una instancia de prueba limpia,
con permisos para crear la base de datos.

No volver a ejecutar estos scripts sobre una base
de datos poblada sin revisar previamente su contenido.

## 5. Datos iniciales de prueba

| Entidad | Cantidad |
|---|---:|
| Usuarios | 3 |
| Estudiantes | 3 |
| Equipos | 7 |
| Prestamos | 5 |

- Equipos disponibles: 2.
- Equipos no disponibles: 5.
- Prestamos activos: 1.
- Prestamos vencidos: 1.
- Prestamos devueltos: 3.

Estos valores corresponden a la carga inicial.
Los registros pueden aumentar durante las pruebas CRUD.

## 6. Configuracion JDBC

Servidor local: 127.0.0.1.
Puerto TCP: 1433.
Base de datos: PrestamosEquiposRed.

Copiar la plantilla de configuracion:

    copy db\conexion.properties.example db\conexion.properties

Completar las propiedades con las credenciales
SQL correspondientes al entorno de cada integrante.

Propiedades principales:

- db.url
- db.user
- db.password

La clase ConexionBD.java centraliza la apertura
de conexiones mediante JDBC y utiliza el archivo
privado db/conexion.properties.

Este archivo esta excluido del control de versiones.

No publicar usuarios ni contrasenas reales.

La opcion trustServerCertificate=true se utiliza
exclusivamente para pruebas locales con certificados
autofirmados. En produccion se requiere un certificado
confiable y su validacion.

La autenticacion integrada de Windows mediante TCP
presento un problema SSPI en el entorno local.
Se utilizo autenticacion SQL para las pruebas JDBC.

## 7. Permisos de SQL Server

Para las pruebas de inventario se utilizo una cuenta
SQL dedicada con los permisos necesarios de consulta,
insercion y actualizacion de equipos.

Operaciones requeridas por M2:

- SELECT sobre dbo.Equipo.
- INSERT sobre dbo.Equipo.
- UPDATE sobre dbo.Equipo.
- SELECT sobre dbo.Prestamo.
- SELECT sobre dbo.vw_DisponibilidadEquipos.

La cuenta de pruebas tambien dispone de permisos
de lectura para las consultas correspondientes.

No se requiere DELETE para la baja logica de equipos.

Los permisos SQL no equivalen a los roles de
autorizacion de la aplicacion Java.

Los permisos definitivos de la cuenta compartida
deberan coordinarse durante la integracion.

## 8. Compilacion del proyecto

    mvnw.cmd -version

    mvnw.cmd clean compile

Resultado obtenido: BUILD SUCCESS.

Verificacion del controlador JDBC:

    mvnw.cmd dependency:tree -Dincludes=com.microsoft.sqlserver:mssql-jdbc

## 9. Pruebas negativas de SQL Server - P33

| Prueba | Resultado |
|---|---|
| Estudiante duplicado | Aprobado |
| Codigo de equipo duplicado | Aprobado |
| Tipo de equipo invalido | Aprobado |
| Estado fisico invalido | Aprobado |
| Clave foranea inexistente | Aprobado |
| Prestamo abierto duplicado | Aprobado |
| Fecha prevista invalida | Aprobado |

Resultado: 7 de 7 pruebas aprobadas.

Las pruebas utilizan transacciones con rollback
para conservar los registros originales.

Comando de reproduccion:

    sqlcmd -S lpc:localhost -E -I -b -i db\pruebas-p33.sql

Resultado esperado: 7 pruebas aprobadas y 0 fallidas.

## 10. Prueba de conexion JDBC

Resultado inicial del 05/12/2026:

    CONEXION JDBC EXITOSA
    Base de datos: PrestamosEquiposRed
    Total de equipos: 7

### 10.1. Adaptacion a la conexion compartida

El 08/12/2026 se actualizo PruebaConexion.java para reutilizar la clase ConexionBD, eliminando la URL y el usuario definidos directamente en el codigo.

La configuracion JDBC se obtiene del archivo privado db/conexion.properties, excluido de Git.

### 10.2. Comandos de reproduccion

Ejecutar desde la raiz del repositorio:

    mvnw.cmd clean compile

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaConexion.java

### 10.3. Resultado del 08/12/2026

    BUILD SUCCESS
    CONEXION JDBC EXITOSA
    Base de datos: PrestamosEquiposRed
    Total de equipos: 8
    Configuracion JDBC compartida: OK
    VALIDACION P33 EXITOSA

### 10.4. Manejo de errores

Durante la primera ejecucion se detecto el error SQLState 08S01 debido a que el servicio MSSQLSERVER estaba detenido.

Se inicio el servicio con permisos de administrador y se repitio la prueba satisfactoriamente.

El programa informa errores de conexion sin exponer credenciales.

La prueba es de solo lectura y no modifica el esquema SQL ni los registros existentes.

Con esta actualizacion se atiende la observacion tecnica de P33 sobre la reutilizacion de ConexionBD.

## 11. Inventario real - P35 / ING-45

Se implemento la persistencia real del inventario
mediante EquipoService y EquipoController.

Operaciones verificadas:

- Carga de equipos desde SQL Server.
- Registro de equipos.
- Busqueda y filtrado.
- Actualizacion de datos.
- Baja logica.
- Rechazo de codigos duplicados.
- Validacion de campos obligatorios.
- Rechazo de baja con prestamo abierto.
- Rechazo de cambio de condicion con prestamo abierto.
- Persistencia de datos al reiniciar la aplicacion.
- Manejo de errores y recuperacion de la conexion.

Las operaciones sensibles utilizan transacciones
y bloqueo de la fila correspondiente de Equipo.

Commit de implementacion: b701c54.

## 12. Disponibilidad real - P40 / ING-50

Metodos compartidos de EquipoService:

- buscarEquipo(String codigoInventario).
- verificarDisponibilidad(int idEquipo).
- consultarMotivoDisponibilidad(int idEquipo).

| Equipo | Motivo | Disponible |
|---|---|---|
| RT-001 | DISPONIBLE | true |
| SW-002 | PRESTAMO_ABIERTO | false |
| AP-003 | DISPONIBLE | true |
| SW-004 | EN_MANTENIMIENTO | false |
| RT-005 | PRESTAMO_ABIERTO | false |
| RT-006 | EQUIPO_DANADO | false |
| SW-007 | BAJA_LOGICA | false |
| ID inexistente | EQUIPO_NO_ENCONTRADO | false |

Resultado: 8 de 8 pruebas aprobadas y 0 fallidas.

Ejecutar primero:

    mvnw.cmd clean compile

Posteriormente:

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java

La prueba actualizada utiliza ConexionBD y el
archivo privado db/conexion.properties.

Documentacion complementaria:

    docs/P40-disponibilidad.md

Commit: c2425f9.

## 13. Reglas de negocio compartidas

Un equipo esta disponible cuando:

- Existe en el inventario.
- Se encuentra activo.
- Su condicion fisica es OPERATIVO.
- No tiene un prestamo abierto.

Un prestamo vencido sin devolucion mantiene
el equipo como no disponible.

La baja del equipo es logica mediante activo = 0.

No se permite la baja ni el cambio directo de
condicion de equipos con prestamos abiertos.

M3 debe volver a comprobar la disponibilidad
dentro de la transaccion de registro del prestamo.

M4 debe cerrar el prestamo y actualizar la condicion
fisica del equipo dentro de una misma transaccion.

Las operaciones concurrentes deben respetar el
orden comun de bloqueo de la fila Equipo.

M5 realiza consultas sin modificar el historial.

## 14. Conciliacion del contrato P08

### 14.1. Estudiante.activo

La tabla dbo.Estudiante contiene:

- id_estudiante.
- codigo_universitario.
- nombres.
- apellidos.

El modelo Java Estudiante conserva el atributo activo por compatibilidad con los demas modulos.

EstudianteDAO.java utiliza los cuatro campos existentes en SQL Server y asigna true al atributo activo de los estudiantes recuperados.

**Acuerdo definitivo M1 y M2 - 08/12/2026:**

Se mantiene el esquema SQL actual, considerando activos a todos los estudiantes recuperados de la base de datos.

El alcance contempla el registro y la consulta de estudiantes, pero no su desactivacion.

No se requiere agregar el campo activo a dbo.Estudiante ni modificar los scripts SQL.

El acuerdo fue incorporado por Randall al contrato comun P08 el 08/12/2026 mediante el commit f9f82fc.

Contrato actualizado:

https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/f9f82fc/docs/contratos.md
### 14.2. Roles y permisos de la aplicacion

Segun la matriz de permisos acordada:

| Operacion M2 | ADMINISTRADOR | ENCARGADO |
|---|---|---|
| Consultar equipos | Si | Si |
| Consultar disponibilidad | Si | Si |
| Registrar equipos | Si | No |
| Actualizar equipos | Si | No |
| Dar de baja equipos | Si | No |

Las clases compartidas de autorizacion son:

- SesionUsuario.java.
- PermisosUsuario.java.

Permisos correspondientes a M2:

- CONSULTAR_INVENTARIO.
- MODIFICAR_INVENTARIO.

La autorizacion se verifica en el servicio mediante exigirUsuarioVigente, utilizando la misma conexion de la operacion.

No es suficiente deshabilitar los botones de la interfaz.

La integracion M1 y M2 realizada en P44 acredito la autorizacion mediante ambos roles, incluyendo las consultas y restricciones de escritura del inventario.

Esta validacion corresponde a la rama de integracion integration/p44-m1-m2.

Evidencia de P44:

https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/integration/p44-m1-m2/docs/P44_Integracion_M1_M2.md

Quedan pendientes las pruebas de integracion completa con M3, M4 y M5 sobre la version candidata definitiva.
### 14.3. Convencion de fechas

**Acuerdo confirmado el 08/12/2026.**

Los responsables de M1, M2, M3 y M4 confirmaron la siguiente convencion:

- SQL Server: DATETIME2(0).
- Java: LocalDateTime.
- Referencia horaria: hora local del servidor.
- Inicio del dia seleccionado: 00:00:00.
- Limite de la fecha prevista de devolucion: 23:59:59.
- Fecha de devolucion: fecha y hora efectiva de la operacion.

La fecha prevista no puede ser anterior a la fecha del prestamo.

La fecha y hora efectiva de devolucion no puede ser anterior al prestamo ni posterior al momento actual.

El esquema SQL utiliza SYSDATETIME() para determinar vencimientos y mantiene las restricciones de coherencia cronologica existentes.

Diego, responsable de M3, y Apaza, responsable de M4, confirmaron su conformidad con esta convencion.

Randall incorporo el acuerdo al contrato P08 mediante el commit f9f82fc.

Referencia:

https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/f9f82fc/docs/contratos.md

No se requieren modificaciones del esquema SQL para adoptar este acuerdo.

La implementacion y verificacion integral de estas reglas se comprobara en los modulos correspondientes.
### 14.4. Documentos de referencia

- docs/contratos.md en feature/usuarios.
- docs/permisos-roles.md en feature/usuarios.
- docs/reglas-negocio.md en integration/p30-menu-principal.

## 15. Validacion independiente y automatizada

### 15.1. Reproduccion por otro integrante

Randall, responsable de M1, comunico la
reproduccion del esquema y las siete pruebas
SQL aprobadas utilizando SQL Server 2025.

La confirmacion se encuentra registrada
en Linear, actividad ING-43.

### 15.2. GitHub Actions

Se incorporo un entorno temporal de SQL Server
2022 mediante Docker para validar el inventario.

El flujo automatizado:

1. Inicia SQL Server temporal.
2. Ejecuta db/esquema.sql.
3. Ejecuta db/datos-prueba.sql.
4. Configura una cuenta SQL temporal.
5. Compila el proyecto.
6. Ejecuta las pruebas funcionales de equipos.fxml.

Las credenciales temporales no se publican
en el repositorio.

Resultados registrados el 07/12/2026:

- Compilacion #11: exitosa.
- Validacion visual de equipos.fxml #9: exitosa.
- Pruebas funcionales FXML: 8 de 8 aprobadas.
- Creacion del esquema y carga de datos: exitosa.

Las pruebas FXML son independientes de las siete
pruebas negativas SQL y de los ocho casos P40.

Correccion del flujo CI: commit 1a10aa2.

## 16. Control de versiones y evidencias

Repositorio:
https://github.com/randallmarin/prestamos-equipos-red-grupo5

Rama: feature/equipos.

Pull Request: #3.

Actividades de seguimiento:

- ING-43: P33 - Esquema SQL compartido.
- ING-45: P35 - Inventario real.
- ING-50: P40 - Disponibilidad real.

Las evidencias locales y complementarias
de GitHub Actions fueron adjuntadas en Linear.

Los cambios se mantienen en feature/equipos,
sin fusionar con main hasta la coordinacion
del responsable de integracion.

## 17. Estado de validacion

- [x] Instalacion de SQL Server.
- [x] Ejecucion del esquema.
- [x] Carga de datos de prueba.
- [x] Siete pruebas negativas SQL.
- [x] Compilacion del proyecto.
- [x] Conexion JDBC.
- [x] Scripts reproducibles.
- [x] Configuracion JDBC de ejemplo.
- [x] Configuracion privada de conexion.
- [x] Pruebas de escritura de inventario.
- [x] Ocho pruebas de disponibilidad.
- [x] Reproduccion por otro integrante.
- [x] Validacion en GitHub Actions.
- [x] Incorporacion de evidencias en Linear.
- [x] Revision documental del contrato P08.
- [x] Conformidad de Estudiante.activo entre M1 y M2.
- [x] Actualizacion del contrato P08 mediante f9f82fc.
- [x] Confirmacion de la convencion de fechas con M3 y M4.
- [x] Integracion y autorizacion M1/M2 validada en P44.
- [x] Adaptacion de PruebaConexion.java a ConexionBD.
- [x] Validacion de la conexion JDBC compartida.
- [ ] Pruebas de integracion completa M3-M5.
- [ ] Revision y aprobacion documental final de P33.

Los acuerdos tecnicos de P08 se encuentran documentados y confirmados.

Las pruebas pendientes de integracion completa corresponden a las actividades posteriores del proyecto.

No se realizaron modificaciones del esquema SQL para incorporar estos acuerdos.

## 18. Conclusion

El esquema SQL Server fue validado localmente,
reproducido por otro integrante y ejecutado
correctamente en GitHub Actions.

El modulo M2 dispone de persistencia real,
operaciones de inventario y consultas de
disponibilidad compatibles con el contrato P08.

Se documentaron las diferencias y los acuerdos
tecnicos identificados durante la conciliacion.

No se modifica unilateralmente el esquema
ni las clases pertenecientes a otros modulos.

La aprobacion definitiva y los ajustes
compartidos se coordinan con el equipo.