# Base de datos - Prestamos de Equipos de Red

## 1. Informacion general

- Universidad Nacional de Ingenieria (UNI).
- Facultad de Ingenieria Electrica y Electronica (FIEE).
- Curso: CIB02 - Ingenieria de Software.
- Grupo: 5.
- Modulo: M2 - Inventario y Base de Datos.
- Responsable: Jose Alejandro Velarde Espinal.
- Fecha de validacion: 05/12/2026.

## 2. Requisitos del entorno

- Microsoft SQL Server 2022 Developer.
- Microsoft OpenJDK 21.
- IntelliJ IDEA 2025.3.6.1.
- JavaFX 21.0.6.
- Scene Builder.
- Maven Wrapper 3.8.5.
- Microsoft JDBC Driver 13.6.2.jre11.
- Git para Windows.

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

## 4. Instalacion de la base de datos

Desde la carpeta raiz del repositorio, ejecutar:

    sqlcmd -S localhost -E -b -i db\esquema.sql

Posteriormente, cargar los datos de prueba:

    sqlcmd -S localhost -E -b -i db\datos-prueba.sql

Ejecutar sobre una instancia de prueba limpia,
con los permisos necesarios para crear la base de datos.

## 5. Datos de prueba

| Entidad | Cantidad |
|---|---:|
| Usuarios | 3 |
| Estudiantes | 3 |
| Equipos | 7 |
| Prestamos | 5 |

Equipos disponibles: 2.
Equipos no disponibles: 5.

## 6. Configuracion JDBC

Servidor local: 127.0.0.1.
Puerto TCP: 1433.
Base de datos: PrestamosEquiposRed.

URL utilizada en el laboratorio:

    jdbc:sqlserver://127.0.0.1:1433;databaseName=PrestamosEquiposRed;encrypt=true;trustServerCertificate=true;

Se utilizo autenticacion SQL mediante una cuenta
dedicada con permisos de lectura para las pruebas.

La autenticacion integrada de Windows mediante TCP
presento un problema SSPI en el entorno local.

No almacenar contrasenas reales en el repositorio.

La opcion trustServerCertificate=true se utiliza
exclusivamente en el laboratorio local. Para produccion
se requiere un certificado confiable y su validacion.

## 7. Compilacion del proyecto

Desde la carpeta raiz, ejecutar:

    mvnw.cmd -version

    mvnw.cmd clean compile

Resultado obtenido: BUILD SUCCESS.

Verificacion del controlador JDBC:

    mvnw.cmd dependency:tree -Dincludes=com.microsoft.sqlserver:mssql-jdbc

## 8. Pruebas negativas de SQL Server

| Prueba | Resultado |
|---|---|
| Estudiante duplicado | Correcto |
| Codigo de equipo duplicado | Correcto |
| Tipo de equipo invalido | Correcto |
| Estado fisico invalido | Correcto |
| Clave foranea inexistente | Correcto |
| Prestamo abierto duplicado | Correcto |
| Fecha prevista invalida | Correcto |

Resultado: 7 de 7 restricciones verificadas.

Las pruebas fueron ejecutadas mediante transacciones
con rollback para conservar los datos originales.

## 9. Prueba de conexion JDBC

Resultado obtenido:

    CONEXION JDBC EXITOSA
    Base de datos: PrestamosEquiposRed
    Total de equipos: 7

## 10. Pruebas del servicio de inventario

Metodos verificados de EquipoService:

- buscarEquipo().
- verificarDisponibilidad().
- consultarMotivoDisponibilidad().

| Equipo | Motivo | Disponible |
|---|---|---|
| RT-001 | DISPONIBLE | true |
| SW-002 | PRESTAMO_ABIERTO | false |
| AP-003 | DISPONIBLE | true |
| SW-004 | EN_MANTENIMIENTO | false |
| RT-005 | PRESTAMO_ABIERTO | false |
| RT-006 | EQUIPO_DANADO | false |
| SW-007 | BAJA_LOGICA | false |

Resultado: 7 de 7 casos satisfactorios.

## 11. Reglas de negocio

Un equipo esta disponible cuando:

- Se encuentra activo.
- Su estado fisico es OPERATIVO.
- No tiene un prestamo abierto.

Un prestamo vencido sin devolucion mantiene
el equipo como no disponible.

La baja del equipo es logica mediante el campo activo.

## 12. Control de versiones

Repositorio:
https://github.com/randallmarin/prestamos-equipos-red-grupo5

Rama: feature/equipos.

Pull Request: #3.

Tarea principal de seguimiento: ING-43 (P33).

## 13. Estado de validacion

- [x] Instalacion de SQL Server.
- [x] Ejecucion del esquema.
- [x] Carga de datos de prueba.
- [x] Pruebas negativas SQL.
- [x] Compilacion del proyecto.
- [x] Conexion JDBC.
- [x] Busqueda y disponibilidad de equipos.
- [x] Registro de avances en Linear.
- [x] Registro de avances en GitHub.
- [ ] Incorporacion de scripts reproducibles.
- [ ] Configuracion de ejemplo JDBC.
- [ ] Confirmacion del contrato entre modulos.
- [ ] Reproduccion por otro integrante.
- [ ] Incorporacion de evidencias.
- [ ] Revision y aprobacion final.

## 14. Conclusion

Las pruebas locales confirman el funcionamiento
del esquema SQL Server, la conexion mediante JDBC
y los metodos evaluados del servicio de inventario.

La integracion compartida queda pendiente de
reproduccion por otro integrante y aprobacion
del equipo de desarrollo.

## 15. Reproduccion de las pruebas

Ejecutar los siguientes comandos desde la carpeta
raiz del repositorio, utilizando CMD de Windows.

### Pruebas automatizadas de SQL Server

    sqlcmd -S lpc:localhost -E -I -b -i db\pruebas-p33.sql

Resultado esperado: 7 pruebas aprobadas y 0 fallidas.

### Compilacion del proyecto

    mvnw.cmd clean compile

### Prueba de conexion JDBC

    java -cp "%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaConexion.java

### Prueba del servicio de inventario

    java -cp "target\classes;%USERPROFILE%\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar" db\PruebaInventario.java

Las pruebas Java solicitan la contrasena por consola.

Actualmente utilizan el usuario local prestamos_jdbc.
Cada integrante debe configurar su propio usuario SQL
y adaptar la conexion a su entorno.

El archivo conexion.properties.example documenta
las propiedades de conexion. Las pruebas Java actuales
todavia no leen automaticamente dicho archivo.

No publicar contrasenas reales.

## 16. Resultados de las pruebas automatizadas

Fecha: 05/12/2026.

- Pruebas SQL aprobadas: 7 de 7.
- Pruebas SQL fallidas: 0.
- Conexion JDBC: satisfactoria.
- Pruebas de inventario: 7 de 7.
- Equipos disponibles: 2.
- Equipos no disponibles: 5.

Pendiente de validacion independiente por otro integrante.