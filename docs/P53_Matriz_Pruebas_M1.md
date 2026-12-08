# P53 / ING-63 — Matriz de pruebas de M1: acceso y estudiantes

**Proyecto:** Sistema de Gestión y Control de Préstamos de Equipos de Red de Laboratorio — UNI FIEE, Grupo 5, 2026-II  
**Responsable:** Randall Marin — M1  
**Fecha de consolidación:** 06/12/2026  
**Estado:** avance documentado; validación final sobre P44 pendiente.

## 1. Alcance, versión y criterios

Verifico CU-01 (Iniciar sesión), CU-02 (Registrar estudiante), CU-03 (Buscar estudiante), navegación y autorización común P08. No acredito operaciones reales de inventario, préstamos, devoluciones ni reportes mediante pruebas de permisos; corresponden a P54–P58.

Entorno registrado: Windows, JDK 21, Maven, JavaFX y SQL Server 2025, JDBC TCP 1433. Datos ficticios. Versiones de referencia:

- [P34/P39: 20 capturas históricas](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/379c526/docs/evidencias/2026-12-05), [registro de validación](evidencias/2026-12-05/README.md).
- [Código de autorización M1](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/a08cdbf8626dbe4309e924261c6445f210db9ca0), [resultados del 06/12](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/cdb293b8d0508b3c9d23a2f3b5a22bea1752cbb7).
- [Matriz de roles P08](permisos-roles.md), [fichas P48](P48_Documentacion_M1.docx), [P27](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/feature/prestamos/docs/P27%20-%20Diagrama%20de%20casos%20de%20uso%20del%20sistema.jpg).
- [P05 — ING-20](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-20): escenarios iniciales; el archivo indicado docs/casos-prueba-iniciales.md no pudo localizarse en la rama de devoluciones durante esta revisión. Se usa el alcance registrado de la tarea y [P04 — RN-02 / OP-01](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/feature/prestamos/docs/reglas-negocio.md) para la búsqueda de estudiante existente/inexistente. El rechazo de un préstamo con estudiante inexistente queda para P55/P58.
- [P53 en Linear](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-63).

Criterio: aprobado si el observado coincide con el esperado; una negativa correctamente rechazada es aprobada. Las pruebas históricas no se presentan como reejecución en la versión integrada. Los datos observados se transcriben del registro publicado y sus capturas; se revisaron visualmente las capturas F02, F12, F14 y F17 y los dos registros completos de autorización. No se inventan defectos o capturas.

| Bloque | Casos documentados | Resultado |
|---|---:|---|
| Histórico P34/P39 (funcional y técnico) | 20 | 20 reportados satisfactorios en su versión |
| Autorización lógica | 29 | 29/29 aprobados |
| Autorización SQL | 17 | 17/17 aprobados |
| Total de comprobaciones históricas y de autorización | 66 | 66 resultados satisfactorios registrados; no equivalen a 66 pruebas de integración distintas |

## 2. Matriz funcional histórica — 05/12/2026

Cada entrada describe la acción y datos del caso. Para repetir, iniciar desde una base demo conocida; no insertar duplicados intencionales fuera del entorno de prueba. F01 y F10 son verificaciones técnicas, no casos de uso de interfaz.

| ID | Trazabilidad | Entrada / pasos | Esperado | Observado | Estado | Evidencia |
|---|---|---|---|---|---|---|
| M1-F01 | P34 | Compilar M1 con Java 21 y Maven | BUILD SUCCESS | Compilación exitosa | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/14_compilacion_M1_exitosa.png) |
| M1-F02 | P34 / CU-01 | Ingresar como admin_demo con credenciales válidas | Abrir menú principal | Menú principal visible tras acceso | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/23_acceso_admin_demo_P34.png) |
| M1-F03 | P34 / CU-01 | Pulsar Cerrar sesión | Regresar al login | Cierre de sesión reportado satisfactorio | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/24_cierre_sesion_P34.png) |
| M1-F04 | P34 / CU-01 | Usuario demo y contraseña incorrecta | Rechazar acceso | Rechazo registrado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/25_rechazo_contrasena_incorrecta_P34.png) |
| M1-F05 | P34 / CU-01 | Ingresar como encargado_demo con credenciales válidas | Abrir menú principal | Acceso satisfactorio reportado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/26_acceso_encargado_demo_P34.png) |
| M1-F06 | P34 / CU-01 | Ingresar con inactivo_demo | Rechazar acceso | Usuario inactivo rechazado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/27_rechazo_usuario_inactivo_P34.png) |
| M1-F07 | P34 / CU-01 | Conexión JDBC no disponible; intentar login | Informar fallo sin conceder acceso | Fallo de conexión registrado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/37_fallo_conexion_login_P34.png) |
| M1-F08 | P34 / CU-01 | Restaurar conexión e ingresar | Recuperar acceso | Acceso recuperado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/38_recuperacion_login_P34.png) |
| M1-F09 | P34 / CU-03 | Abrir estudiantes como encargado | Mostrar módulo | Acceso al módulo registrado | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/40_acceso_encargado_estudiantes_P34.png) |
| M1-F10 | P34 / seguridad | Verificar configuración JDBC privada con Git | No rastrear archivo privado | Configuración no rastreada según evidencia | Aprobada histórica | [PNG](evidencias/2026-12-05/P34/42_git_configuracion_privada_no_rastreada.png) |
| M1-F11 | P39 / CU-03 | Abrir gestión de estudiantes con datos iniciales | Listar DEMO001–DEMO003 | Carga de tres estudiantes reportada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/28_carga_estudiantes_SQL_P39.png) |
| M1-F12 | P39 / CU-02 | Registrar DEMO004, Carlos, Prueba Cuatro (ficticios) | Insertar y mostrar nuevo estudiante | Mensaje de registro correcto; cuatro filas visibles | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/29_registro_estudiante_DEMO004_P39.png) |
| M1-F13 | P39 / CU-03 | Buscar DEMO004 | Mostrar datos registrados | Búsqueda satisfactoria registrada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/30_busqueda_estudiante_DEMO004_P39.png) |
| M1-F14 | P39 / CU-02 | Intentar registrar nuevamente DEMO004 | Rechazar duplicado | Mensaje de código existente; cuatro filas visibles | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/31_rechazo_codigo_duplicado_P39.png) |
| M1-F15 | P39 / CU-02 | Registrar con campos obligatorios vacíos | Rechazar y solicitar campos | Validación de campos vacíos registrada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/32_validacion_campos_vacios_P39.png) |
| M1-F16 | P39 / CU-03 / OP-01 | Buscar código de estudiante inexistente | Informar no encontrado | Búsqueda sin coincidencias registrada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/33_busqueda_estudiante_inexistente_P39.png) |
| M1-F17 | P39 / CU-02 | Consultar dbo.Estudiante tras registrar DEMO004 | Conservar fila persistida | SQL devuelve cuatro filas; DEMO004 con id_estudiante=5 | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/34_persistencia_DEMO004_SQL_P39.png) |
| M1-F18 | P39 / CU-03 | Cerrar y reabrir JavaFX; consultar estudiantes | Conservar datos | Persistencia tras reapertura reportada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/35_reapertura_persistencia_P39.png) |
| M1-F19 | P39 / CU-03 | Buscar durante fallo JDBC | Informar fallo de consulta | Fallo de conexión registrado | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/36_fallo_conexion_busqueda_P39.png) |
| M1-F20 | P39 / CU-03 | Buscar estudiante como encargado | Permitir consulta | Búsqueda como encargado reportada | Aprobada histórica | [PNG](evidencias/2026-12-05/P39/41_busqueda_estudiante_encargado_P39.png) |

## 3. Matriz de autorización lógica — 06/12/2026

Fuente: `PruebaPermisosUsuario.java`, registro 01. Los IDs 1 y 2 son ficticios de esta prueba sin conexión. Las filas de permisos compartidos no ejecutan los módulos. En particular «OK: Encargado MODIFICAR_INVENTARIO» confirma que el permiso es false.

| ID | Entrada / pasos | Esperado | Observado (salida real) | Estado | Evidencia |
|---|---|---|---|---|---|
| M1-L01 | Sesión cerrada; consultar reportes | false | OK: Sin sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L02 | Sesión cerrada; exigir registro de préstamo | SecurityException | OK: Rechazo sin sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L03 | Administrador activo, ID 1; CONSULTAR_ESTUDIANTES | true | OK: Administrador CONSULTAR_ESTUDIANTES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L04 | Administrador activo, ID 1; REGISTRAR_ESTUDIANTE | true | OK: Administrador REGISTRAR_ESTUDIANTE | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L05 | Administrador activo, ID 1; CONSULTAR_INVENTARIO | true | OK: Administrador CONSULTAR_INVENTARIO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L06 | Administrador activo, ID 1; MODIFICAR_INVENTARIO | true | OK: Administrador MODIFICAR_INVENTARIO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L07 | Administrador activo, ID 1; CONSULTAR_PRESTAMOS | true | OK: Administrador CONSULTAR_PRESTAMOS | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L08 | Administrador activo, ID 1; REGISTRAR_PRESTAMO | true | OK: Administrador REGISTRAR_PRESTAMO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L09 | Administrador activo, ID 1; CONSULTAR_DEVOLUCIONES | true | OK: Administrador CONSULTAR_DEVOLUCIONES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L10 | Administrador activo, ID 1; REGISTRAR_DEVOLUCION | true | OK: Administrador REGISTRAR_DEVOLUCION | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L11 | Administrador activo, ID 1; CONSULTAR_REPORTES | true | OK: Administrador CONSULTAR_REPORTES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L12 | Exigir modificación de inventario como administrador | ID 1 | OK: ID administrador | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L13 | Solicitar permiso null | false | OK: Permiso desconocido | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L14 | Encargado activo, ID 2; CONSULTAR_ESTUDIANTES | true | OK: Encargado CONSULTAR_ESTUDIANTES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L15 | Encargado activo, ID 2; REGISTRAR_ESTUDIANTE | true | OK: Encargado REGISTRAR_ESTUDIANTE | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L16 | Encargado activo, ID 2; CONSULTAR_INVENTARIO | true | OK: Encargado CONSULTAR_INVENTARIO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L17 | Encargado activo, ID 2; MODIFICAR_INVENTARIO | false | OK: Encargado MODIFICAR_INVENTARIO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L18 | Encargado activo, ID 2; CONSULTAR_PRESTAMOS | true | OK: Encargado CONSULTAR_PRESTAMOS | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L19 | Encargado activo, ID 2; REGISTRAR_PRESTAMO | true | OK: Encargado REGISTRAR_PRESTAMO | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L20 | Encargado activo, ID 2; CONSULTAR_DEVOLUCIONES | true | OK: Encargado CONSULTAR_DEVOLUCIONES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L21 | Encargado activo, ID 2; REGISTRAR_DEVOLUCION | true | OK: Encargado REGISTRAR_DEVOLUCION | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L22 | Encargado activo, ID 2; CONSULTAR_REPORTES | true | OK: Encargado CONSULTAR_REPORTES | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L23 | Exigir modificación de inventario como encargado | SecurityException | OK: Encargado no modifica inventario | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L24 | Exigir registro de devolución como encargado | ID 2 | OK: ID devolucion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L25 | Cambiar rol de copia devuelta por sesión | No elevar privilegios; false | OK: Copia de sesion no eleva privilegios | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L26 | Sesión con rol INVITADO | false | OK: Rol desconocido rechazado | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L27 | Iniciar sesión con usuario inactivo | IllegalArgumentException | OK: Usuario inactivo rechazado | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L28 | Administrador con ID 0 | false | OK: ID invalido rechazado | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |
| M1-L29 | Cerrar sesión y consultar permiso de devolución | false | OK: Cierre de sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/01-pruebas-permisos.txt) |

## 4. Matriz de autorización SQL — 06/12/2026

Fuente: `PruebaPermisosSQL.java`, registro 02. Lee cuentas ficticias reales en dbo.Usuario y simula sesiones para aislar autorización de autenticación. Revalida ID, rol y activo; comprueba consultas y rechazos en M1. No ejecuta INSERT de estudiantes autorizados ni escrituras de M2–M4; no modifica cuentas ni datos de prueba.

| ID | Entrada / pasos | Esperado | Observado (salida real) | Estado | Evidencia |
|---|---|---|---|---|---|
| M1-S01 | Cargar admin_demo de dbo.Usuario | Activo y ADMINISTRADOR | OK: Administrador real | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S02 | Cargar encargado_demo de dbo.Usuario | Activo y ENCARGADO | OK: Encargado real | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S03 | Cargar inactivo_demo de dbo.Usuario | Activo=false | OK: Usuario inactivo real | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S04 | Sin sesión; exigir CONSULTAR_REPORTES | SecurityException | OK: SQL sin sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S05 | Sin sesión; listar estudiantes por servicio | SecurityException | OK: M1 consulta sin sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S06 | Sin sesión; solicitar registro SINSESION | SecurityException antes de insertar | OK: M1 registro sin sesion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S07 | Sesión administrador real; exigir MODIFICAR_INVENTARIO | ID real del administrador | OK: Administrador autorizado en SQL | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S08 | Sesión administrador real; exigir REGISTRAR_ESTUDIANTE | ID real del administrador | OK: Administrador puede registrar estudiante | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S09 | Sesión administrador real; listar estudiantes | Lista no vacía | OK: M1 consulta administrador | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S10 | Sesión encargado real; exigir MODIFICAR_INVENTARIO | SecurityException | OK: Encargado no modifica inventario | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S11 | Sesión encargado real; exigir REGISTRAR_PRESTAMO | ID real del encargado | OK: ID real para prestamo | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S12 | Sesión encargado real; exigir REGISTRAR_DEVOLUCION | ID real del encargado | OK: ID real para devolucion | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S13 | Sesión encargado real; exigir REGISTRAR_ESTUDIANTE | ID real del encargado | OK: Encargado puede registrar estudiante | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S14 | Sesión encargado real; listar estudiantes | Lista no vacía | OK: M1 consulta encargado | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S15 | Simular sesión activa para cuenta inactiva en SQL; listar | SecurityException | OK: M1 rechaza cuenta inactiva en SQL | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S16 | Simular rol administrador para ID real de encargado; exigir MODIFICAR_INVENTARIO | SecurityException por rol discrepante | OK: SQL rechaza rol discrepante | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |
| M1-S17 | Cerrar sesión; buscar DEMO001 | SecurityException | OK: M1 rechaza consulta despues del cierre | Aprobada | [Registro](evidencias/2026-12-06/Permisos/02-pruebas-permisos-sql.txt) |

## 5. Pruebas complementarias previas y pendientes de cierre

El [registro P34](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-44) del 30/11 reporta 5/5 de PBKDF2, 9/9 de autenticación simulada y comprobación UI de campos de login vacíos. P39 reporta 12/12 de servicio simulado y validaciones UI. No sumo estas pruebas a las 66 de las tablas porque no he recuperado aquí sus salidas originales completas y algunas se solapan. La versión actual del test de estudiantes tiene controles de sesión adicionales.

| ID | Caso y procedimiento para cierre | Resultado esperado | Observado en versión integrada | Estado |
|---|---|---|---|---|
| M1-I01 | Abrir versión integrada; login con credenciales válidas de ambos roles; contraseña incorrecta, usuario inactivo y campos vacíos | Accesos autorizados solamente, error controlado | No ejecutado en versión P44; campos vacíos reportados en prototipo del 30/11 | Pendiente P44 |
| M1-I02 | Administrador y encargado: abrir M1, registrar código ficticio nuevo, buscar y verificar persistencia; probar duplicado y campos vacíos | Ambos pueden registrar y consultar; duplicados y vacíos rechazados | No ejecutado sobre P44; autorización SQL de ambos ya probada sin insertar | Pendiente P44 |
| M1-I03 | Buscar código inexistente y código vacío; usar estudiante encontrado en préstamo integrado | M1 informa ausencia o entrada inválida; M3 rechaza estudiante inexistente | No ejecutado sobre P44/M3 | Pendiente P44/P55/P58 |
| M1-I04 | Interrumpir y restaurar JDBC en entorno de prueba; intentar login y consulta | Mensaje controlado, recuperación posterior | No ejecutado sobre P44 | Pendiente P44 |
| M1-I05 | Cerrar sesión, intentar operaciones sin sesión y abrir módulos con ambos roles | Rechazo sin sesión, navegación autorizada | L/S aprobadas, UI integrada no verificada | Pendiente P44 |
| M1-I06 | Encargado intenta escritura de inventario; administrador realiza operación demo | Encargado rechazado en UI/servicio; administrador permitido | Solo API común probada; M2 aún pendiente | Pendiente P35/P54/P58 |

**Defectos y seguimiento:** no hay fallos abiertos reproducidos en los registros de estas 46 pruebas de autorización. La advertencia de nombre de módulo al compilar no impidió BUILD SUCCESS (26 archivos, salida comunicada el 06/12). No se declara ausencia de defectos en la versión integrada. La compatibilidad final de Estudiante.activo y configuración JDBC se coordina en [P33](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-43); cualquier defecto reproducible se registra en [P60](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-70) con pasos, versión, esperado, observado y evidencia. No se crean correcciones ficticias.

## 6. Reproducción

Desde la raíz del repositorio en PowerShell, con JDK 21 configurado y una base demo P33 existente, usar `db/conexion.properties` local (no rastreado). No compartir credenciales ni ejecutar contra datos reales.

```powershell
.\mvnw.cmd clean compile
java -cp target/classes pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PruebaPermisosUsuario
$jdbc = "$env:USERPROFILE\.m2\repository\com\microsoft\sqlserver\mssql-jdbc\13.6.2.jre11\mssql-jdbc-13.6.2.jre11.jar"
java -cp "target/classes;$jdbc" pe.edu.uni.fiee.prestamosequiposredgrupo5.usuarios.PruebaPermisosSQL
.\mvnw.cmd javafx:run
```

Esperado de las dos clases de permisos: TOTAL: 29 PRUEBAS SUPERADAS y TOTAL: 17 PRUEBAS SQL DE AUTORIZACION SUPERADAS. Los registros originales quedan intactos. Para los casos de cierre, anotar commit de P44, fecha, entorno, resultado individual y adjuntar capturas legibles en Linear; no es necesario repetir todas las comprobaciones históricas ahora.

## 7. Conclusión y estado de entrega

La evidencia local permite acreditar el funcionamiento histórico de acceso y estudiantes y las 46 comprobaciones de autorización común. La matriz está lista para revisión documental y para incorporar al informe; P53 no se cierra hasta ejecutar las verificaciones pendientes sobre P44, adjuntar captura en Linear y verificar acceso de los responsables. Se entrega como insumo a P58, P60 y P72.
