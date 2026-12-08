# Sistema de Gestión y Control de Préstamos de Equipos de Red de Laboratorio

Proyecto académico de Ingeniería de Software (CIB02) — UNI, FIEE, Grupo 5, 2026-II.

> **Estado de esta rama:** preparación de la entrega (M1 validado localmente). No es todavía la versión candidata integrada ni la publicación final P70. La rama `main` no contiene aún todos los módulos. No usar datos ni cuentas reales.

## Alcance y responsables

| Módulo | Funcionalidad | Responsable | Rama / revisión |
|---|---|---|---|
| M1 | Autenticación, autorización, registro y búsqueda de estudiantes; menú e integración | Randall Marin | [feature/usuarios](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/feature/usuarios) · [PR #8](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/8) |
| M2 | Registro, actualización, baja lógica, consulta de equipos y disponibilidad | José Velarde | [feature/equipos](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/feature/equipos) · [PR #3](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/3) |
| M3 | Registro y consulta de préstamos | Diego Escobar | [feature/prestamos](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/feature/prestamos) · [PR #4](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/4) |
| M4 | Consulta y cierre de préstamos, condición de retorno | José Eduardo Apaza | [feature/devoluciones](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/feature/devoluciones) · [PR #5](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/5) |
| M5 | Consultas, historial, reportes y filtros | Luis Fernando Avellaneda | [feature/reportes](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/feature/reportes) · [PR #6](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/6) |

La versión integrada simulada de navegación se conserva en [PR #7](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/7). El avance real de inventario P35 se encuentra en [b701c54](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/b701c54f7909b920182fb4e0936585f30cd8baab), pendiente de revisión. La integración definitiva requiere P44–P47.

### Roles de la aplicación

Administrador y encargado pueden iniciar sesión, registrar y consultar estudiantes, consultar inventario y disponibilidad, registrar y consultar préstamos y devoluciones, y consultar reportes. Solo el administrador puede registrar, actualizar y dar de baja equipos directamente en M2. La condición física registrada durante una devolución autorizada corresponde a M4. No se implementa administración de cuentas fuera del alcance acordado. Consultar [contratos](docs/contratos.md) y [matriz de autorización](docs/permisos-roles.md). Los roles funcionales no equivalen a los logins de SQL Server.

## Requisitos y versiones

| Componente | Versión / evidencia |
|---|---|
| Sistema de desarrollo y prueba de M1 | Windows |
| JDK | Microsoft OpenJDK 21.0.12.1 LTS (build 21.0.12.1+1-LTS), verificado localmente; requisito JDK 21 |
| IntelliJ IDEA | 2025.3.6.1, build IU-253.33813.55 (About, entorno local). No requerido para ejecutar el JAR. |
| JavaFX | 21.0.6 (pom.xml) |
| Maven | Apache Maven 3.8.5 verificado con Maven Wrapper; wrapper 3.3.2 |
| SQL Server JDBC | 13.6.2.jre11 |
| SQL Server | Entorno local M1: 2025, 17.0.1155.3, RTM, Standard Developer Edition (64-bit), verificado por SERVERPROPERTY. M2 declaró 2022 Developer; origen y destino del backup final pendientes de P68/P69. |
| Visual Paradigm | Community Edition 18.1, build 20261201, comprobado localmente en [P25](docs/evidencias/2026-12-07/P25/RESULTADOS.md); consolidación P65 pendiente. |
| Sistema operativo de prueba | Windows 10 amd64 (salida Maven) |

## Estructura actual de feature/usuarios

```text
src/main/java/       Código Java, controladores, servicios y DAO de M1
src/main/resources/  Vistas FXML del menú, login y estudiantes
db/                 Plantilla JDBC sin secretos
db-backup/          Reservado para backup definitivo (aún no disponible)
docs/               Contratos, roles, diagramas, fichas, pruebas y guías
docs/evidencias/    Capturas y registros de validación
pom.xml             Dependencias, compilación y perfil p66
mvnw.cmd / mvnw     Maven Wrapper
```

En M2 se mantienen los scripts `db/esquema.sql`, `db/datos-prueba.sql` y `db/pruebas-p33.sql`, y su documentación. Se incorporarán al candidato cuando se integren las ramas; no están en este checkout de M1.

## Instalación y configuración de desarrollo (Windows)

1. Instalar JDK 21, SQL Server y, para administración local, SSMS o sqlcmd. Configurar `JAVA_HOME` y PATH de acuerdo con la ubicación real del JDK.
2. Clonar el repositorio. Para reproducir el avance M1:

```powershell
git clone --branch feature/usuarios https://github.com/randallmarin/prestamos-equipos-red-grupo5.git
cd prestamos-equipos-red-grupo5
java -version
.\mvnw.cmd -version
git rev-parse HEAD
```

3. Preparar una base **de prueba** `PrestamosEquiposRed`. Antes de contar con la rama integrada, consultar los [scripts P33 del commit de M2](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/b701c54f7909b920182fb4e0936585f30cd8baab/db). Descargar los archivos del mismo commit o usar un checkout independiente de M2. En SSMS conectado a una instancia de prueba, ejecutar en orden `esquema.sql` y `datos-prueba.sql`; el segundo exige tablas vacías. Ejecutar `pruebas-p33.sql` según [guía del esquema](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/b701c54f7909b920182fb4e0936585f30cd8baab/db/README.md). No ejecutar sobre una base de producción ni repetir la carga sobre una base existente sin revisar su estado.
4. Habilitar TCP/IP en la instancia de prueba si procede, comprobar puerto y conectividad. Crear una cuenta de aplicación de privilegios mínimos (lectura y escrituras autorizadas; no sysadmin). Copiar la plantilla:

```powershell
Copy-Item db/conexion.properties.example db/conexion.properties
```

Editar el archivo **local** con la URL, usuario y contraseña JDBC propios. Mantener `encrypt=true` y validar el certificado (`trustServerCertificate=false`); resolver confianza TLS según el entorno. No subir la configuración real al repositorio ni incluirla en el paquete. El programa busca `db/conexion.properties` relativo al directorio desde el que se ejecuta. La cuenta JDBC es distinta de los usuarios de la interfaz.

```powershell
git check-ignore db/conexion.properties
git status --short
.\mvnw.cmd clean compile
.\mvnw.cmd javafx:run
```

Usar las cuentas de demostración del esquema de prueba suministradas por el responsable; no reutilizarlas en un entorno real. Se requiere conexión SQL funcional para iniciar sesión y consultar estudiantes.

## Ejecutar el JAR preliminar M1 (P66)

```powershell
.\mvnw.cmd -Pp66 -DskipTests clean package
java -jar target/prestamos-equipos-red-grupo5-1.0-SNAPSHOT.jar
```

El perfil genera el JAR y `target/lib/`, con JavaFX y JDBC. El empaquetado no sustituye las pruebas automatizadas. Mantener JAR y bibliotecas juntos. En Windows se comprobó arranque por `java -jar`, login, consulta SQL y doble clic desde una carpeta independiente mediante BAT. El JAR no incluye JDK ni servidor SQL.

Para distribuir, seguir [P66: empaquetado](docs/P66_Empaquetado_Preliminar.md) y [prueba portable](docs/evidencias/2026-12-06/P66/README_prueba_portable.md). Cada equipo configura su propio JDK 21 y archivo JDBC local. No distribuir una carpeta de prueba que contenga credenciales. La advertencia de JavaFX por classpath no bloqueó las pruebas locales; revisar el arranque final. Falta la validación de los cinco módulos en otro equipo.

## Pruebas y documentación

- [P25: diagrama de negocio PNG](docs/P25_ING35_Casos_Uso_Negocio_Grupo5.png) y [VPP editable](docs/P25_ING35_Casos_Uso_Negocio_Grupo5.vpp).
- [P48: fichas M1 CU-01 a CU-03](docs/P48_Documentacion_M1.docx).
- [P53: matriz de pruebas M1](docs/P53_Matriz_Pruebas_M1.md): 20 comprobaciones históricas y 46 pruebas de autorización (29 lógicas, 17 SQL), con seis verificaciones de cierre pendientes; no equivalen a una validación completa integrada.
- [P33/P34/P39: 24 capturas y registro local](docs/evidencias/2026-12-05/README.md).
- [P66: evidencias del JAR y portable](docs/evidencias/2026-12-06/P66/): 13 capturas y documentación de la incidencia de PATH y su corrección.
- [P70: checklist de publicación y revisión preliminar](docs/P70_Checklist_Publicacion.md).

## Backup de la base de datos

**Pendiente P68 (Velarde) y P69 (Apaza).** En esta revisión no existe un .bak definitivo en las ramas consultadas. Ubicación prevista: `db-backup/` o enlace autorizado y accesible cuando exceda el límite de Git. Se registrará la ruta exacta, nombre, fecha, tamaño, SHA-256, versión de SQL Server y commit candidato cuando se entregue el archivo.

Restauración prevista (no realizada todavía): verificar el archivo y su origen, usar una instancia independiente compatible con la versión que creó el backup (no restaurar un backup de versión superior en un motor anterior), inspeccionar los archivos y rutas, restaurar con SSMS bajo un nombre de prueba distinto, comprobar tablas, relaciones, registros ficticios y permisos de conexión. Configurar JDBC para esa BD restaurada y comprobar el flujo integrado. No sobrescribir una base existente ni incluir datos personales reales. P69 documentará pasos, capturas y resultados reales.

## Estado de entrega

P70 es un borrador de publicación. El repositorio ya figura público; no se ha cambiado su visibilidad ni fusionado ramas en esta actividad. No hay tag definitivo ni binario final aprobado. El commit base de las evidencias de M1 es [de2c1c8](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/de2c1c8f20e17e20a30a9987658a95ceefb32683). La publicación de la versión candidata y la entrega al docente se harán tras verificar P65–P69, integración y correcciones, revisión de secretos e historial, acceso independiente y checklist P77.

Seguimiento interno: [P70 / ING-80](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-80).
