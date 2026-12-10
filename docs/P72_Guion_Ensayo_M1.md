# P72 / ING-82 — Guion de ensayo M1 y entrega de estudiante a M3

**Responsable:** Randall Marin — Grupo 5, UNI FIEE, CIB02, 2026-II  
**Preparado:** 09/12/2026  
**Estado:** preparación documental; ensayo definitivo pendiente de P67/P69. No es evidencia de ejecución.

## 1. Alcance y requisitos previos

Demostrar CU-01 (inicio de sesión), CU-02 (registro) y CU-03 (búsqueda), con acceso correcto e incorrecto, persistencia SQL y entrega del estudiante a Diego (P74). Usar una sola versión candidata y una misma base de ensayo restaurada para P72–P76. No reinicializar datos entre integrantes.

- [P67](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-77): acta y SHA candidato aprobados; hoy solo existe [acta preliminar M1–M4](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/63b1821053d7d237a6df2bb9d0fe1ae0a0aed9be/docs/P67-acta-validacion-preliminar.md), M5 bloqueado.
- [P69](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-79): restauración independiente del backup P68; registrar nombre real de la BD de ensayo y SHA-256 del archivo.
- [P66](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-76): distribución definitiva sin credenciales, Windows/JDK 21, BAT y configuración JDBC local.
- [P53](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/dc6c5c08c87a4f84524b3893663ffbf627373e2a/docs/P53_Matriz_Pruebas_M1.md): casos históricos M1-F04, F05, F12–F14, F17; no se cuentan como ensayo de la versión final.
- Confirmar con el equipo que JDBC apunta a la misma base restaurada y que los usuarios demo están autorizados. No escribir contraseñas ni publicar rutas locales privadas.

## 2. Datos propuestos (no registrados)

| Campo | Propuesta |
|---|---|
| Código universitario | ENSAYOG5P7201 |
| Nombres | Estudiante |
| Apellidos | Ensayo Grupo Cinco |
| Cuenta de aplicación | encargado_demo (clave local, no incluida) |
| ID de estudiante | Pendiente: lo asigna SQL Server IDENTITY |
| Router de P73 | RT-001, ID 1 preliminar informado por Velarde; confirmar en P69 |

El código tiene 13 caracteres y respeta el límite de 20 de dbo.Estudiante y ServicioEstudiantes. No es código real de un alumno. La tabla tiene cuatro campos (ID, código, nombres y apellidos), sin columna activo. Antes del ensayo buscar ENSAYOG5P7201 desde la interfaz y comprobar ausencia mediante SELECT. Si ya existe por un ensayo anterior, acordar con Diego un código ficticio libre (por ejemplo ENSAYOG5P7202), registrarlo en el acta y no borrar datos ni forzar el ID. El código definitivo solo se entrega tras verificar registro y persistencia.

## 3. Guion en primera persona (aprox. 2–3 minutos, ajustable)

| Paso | Acción en pantalla | Explicación oral |
|---|---|---|
| 1 | Abrir el ejecutable definitivo por BAT, fuera del IDE. | «Soy Randall, responsable de M1. Inicio la aplicación con la distribución que preparamos. Utilizamos una base de SQL Server restaurada con datos ficticios para que los cinco módulos compartan la misma información.» |
| 2 | Introducir el usuario demo con contraseña incorrecta; intentar ingresar. | «Primero pruebo una contraseña incorrecta. El acceso debe rechazarse y no debe abrirse el menú principal. Esto demuestra que no se puede entrar sin autenticación válida.» |
| 3 | Autenticar encargado_demo con la clave local; mostrar menú. | «Ahora ingreso con el usuario encargado autorizado. El sistema valida la sesión y sus permisos. Ambos roles pueden gestionar estudiantes y préstamos; solo el administrador puede modificar directamente inventario.» |
| 4 | Abrir Gestión de estudiantes; buscar el código propuesto. | «Antes de registrar verifico que el código no exista, para evitar duplicados. El código identifica al estudiante a lo largo del flujo.» |
| 5 | Completar Código universitario, Nombres y Apellidos; pulsar Registrar y esperar actualización de tabla. | «Registro un estudiante de demostración. La aplicación valida los campos y guarda el registro en SQL Server mediante el servicio y el DAO. No se trata de datos simulados en memoria.» |
| 6 | Buscar el mismo código y mostrar la fila. | «Busco el código recién registrado. El resultado debe recuperar los datos persistidos. Si intento registrar ese mismo código otra vez, debe rechazarse sin crear una segunda fila.» |
| 7 | Contrastar en SQL la fila y el ID generado; compartir código/ID con Diego. | «En la consulta SQL compruebo el ID asignado y que existe exactamente una fila. Con este estudiante ficticio, Diego podrá registrar el préstamo del router que Velarde confirme disponible.» |

Para la exposición breve, el paso de duplicado se puede demostrar si el tiempo asignado lo permite; la verificación SQL y entrega del ID sí deben quedar documentadas. Si ocurre un error de conexión o registro incierto, consultar primero el código y registrar el defecto en P60; no reintentar a ciegas. Si el login no funciona, detener la secuencia y resolver el bloqueo.

## 4. Contraste SQL de solo lectura (SSMS/sqlcmd en base de ensayo)

Confirmar la conexión a la base restaurada antes de ejecutar. Sustituir el código si se acordó otro. No se incluyen INSERT, UPDATE ni DELETE: el alta debe hacerse desde JavaFX.

```sql
SELECT DB_NAME() AS base_actual;
SELECT id_estudiante, codigo_universitario, nombres, apellidos
FROM dbo.Estudiante
WHERE codigo_universitario = N'ENSAYOG5P7201';
SELECT COUNT(*) AS coincidencias
FROM dbo.Estudiante
WHERE codigo_universitario = N'ENSAYOG5P7201';
```

Antes del registro: 0 coincidencias. Después: 1 coincidencia, ID real generado y datos propuestos. Después del intento duplicado: sigue 1 coincidencia. Los valores son esperados, no observados.

## 5. Matriz y capturas por obtener

| ID | Resultado esperado | Evidencia sugerida | Estado / resultado real |
|---|---|---|---|
| E72-01 | Inicio del BAT fuera del IDE, versión identificada | 01_arranque_version.png | Pendiente |
| E72-02 | Rechazo de acceso inválido sin menú | 02_login_incorrecto.png | Pendiente |
| E72-03 | Acceso válido como encargado | 03_login_valido.png | Pendiente |
| E72-04 | Código libre antes de alta | 04_codigo_libre.png | Pendiente |
| E72-05 | Estudiante registrado correctamente | 05_registro_estudiante.png | Pendiente |
| E72-06 | Estudiante encontrado correctamente | 06_busqueda_estudiante.png | Pendiente |
| E72-07 | SQL: ID generado y exactamente una fila | 07_persistencia_SQL.png | Pendiente |
| E72-08 | Duplicado rechazado; conteo permanece 1 | 08_duplicado_rechazado.png | Pendiente |
| E72-09 | Entrega del código e ID confirmados a Diego | Registro en P72/P74 | Pendiente |

Guardar capturas reales en docs/evidencias/<fecha>/P72/; recortar datos identificativos y credenciales. Adjuntar capturas legibles a Linear y enlazar commit exacto. No reutilizar capturas históricas como si fueran del ensayo final.

## 6. Acta de ejecución y traspaso (completar después)

| Campo | Valor real |
|---|---|
| Fecha/hora local, responsable | Pendiente |
| Commit/tag P67 y SHA del paquete P66 | Pendiente |
| Motor/versión SQL, base restaurada y referencia P69 | Pendiente |
| Código estudiante confirmado | Pendiente |
| ID estudiante generado | Pendiente |
| Resultado login inválido/válido | Pendiente |
| Resultado registro/búsqueda/SQL | Pendiente |
| Defectos, enlaces y corrección P60 | Pendiente |
| Evidencias y conformidad | Pendiente |

Mensaje de traspaso a Diego, **solo después de verificar**: «P72 listo en candidato [SHA], base restaurada [nombre acordado]. Estudiante ficticio [código], ID [ID real], registro y búsqueda comprobados en UI/SQL. Usa el mismo estudiante y el router que Velarde confirme en P73. Comparte ID del préstamo activo para P75/P76; no reinicies la base.»

**Cierre:** P72 solo se cierra con guion, evidencia real del éxito y fallo de acceso, alta/búsqueda/persistencia en candidato y entrega de ID a Diego. Mientras tanto In Progress. [Seguimiento](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-82).
