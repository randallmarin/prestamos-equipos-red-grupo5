# P60 / ING-70 — Registro de defectos y regresión de M1

Fecha de corte: 07/12/2026 (Perú). Responsable: Randall Marin. Estado: regresión focalizada ejecutada y evidencias publicadas; pendiente P33, P58 y revisión.
Rama de trabajo: integration/p44-m1-m2, [PR #9](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/9). No se fusiona main.

## 1. Criterio de aceptación

Reproducir defectos de acceso, estudiantes y navegación detectados en P53/P58, corregirlos y repetir caso original y regresión. Si no hay defectos reproducibles, documentar verificación sin inventar correcciones. Conservar evidencia antes/después cuando exista. P53 está Done y P58 está Todo al corte; no se declara cierre final.

## 2. Registro de hallazgos y comprobaciones previas

| ID | Hallazgo / contexto | Acción ya realizada o acordada | Resultado y evidencia | Estado al corte |
|---|---|---|---|---|
| P60-01 | Login de prototipo usaba autenticación ficticia; requisito P34 de SQL real | UsuarioDAO con PreparedStatement, autenticación con PBKDF2, sesión y mensajes sin datos JDBC | [P34](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-44), [P53 C01–C06](P53_Matriz_Pruebas_M1.md) | Transición de implementación, no defecto nuevo; servicio verificado |
| P60-02 | Registro en memoria del prototipo; requisito P39 de persistencia y unicidad | ServicioEstudiantes valida campos, longitudes y normaliza código; DAO usa SQL y maneja duplicidad 2601/2627 | [Registro y duplicado histórico](evidencias/2026-12-05/P39/31_rechazo_codigo_duplicado_P39.png), P53 C07–C15 | Implementación previa verificada; no fallo abierto reproducido |
| P60-03 | Cobertura de autorización incompleta antes de integración | [Commit de autorización](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/a08cdbf8626dbe4309e924261c6445f210db9ca0): controles M1 en servicio/DAO y navegación; revalidación SQL de identidad, rol y estado | [29/29 lógica y 17/17 SQL](evidencias/2026-12-07/P44/21_regresion_M1_permisos_29_y_SQL_17.png), sin sesión y después del cierre rechazados | Corrección preventiva previa; no se afirma explotación anterior |
| P60-04 | Fallo JDBC provocado en pruebas de P34/P39 | Manejo de errores de conexión; recuperación al restaurar servicio | [Antes: fallo de login](evidencias/2026-12-05/P34/37_fallo_conexion_login_P34.png), [después: recuperación](evidencias/2026-12-05/P34/38_recuperacion_login_P34.png), [fallo de consulta](evidencias/2026-12-05/P39/36_fallo_conexion_busqueda_P39.png) | Escenario negativo histórico satisfactorio, no defecto de aplicación; nueva interrupción no realizada |
| P60-05 | P30: retorno individual no acreditado inicialmente | Verificación manual NAV-12–16 en prototipo, commit ce2276c3f7d27da713758f9a245d37d65d4f6e03 | [Registro y seis capturas](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/f99e1110b408771d468a91d1b8a32d890e604e43/docs/evidencias/P30/2026-12-07/RESULTADOS.md), 5/5 retornos confirmados por responsable; capturas de pantallas, no de transiciones individuales | Brecha de evidencia resuelta en prototipo; no equivale a navegación final SQL |
| P60-06 | Estudiante.activo existe en Java, no en tabla SQL; DAO reconstruye true | Propuesta pendiente: conservar cuatro campos SQL y atributo Java por compatibilidad; acordar con Velarde antes de alterar contrato | [P08, sección 4.2](contratos.md), [P33](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-43) | Observación de compatibilidad abierta; no se afirma defecto funcional ni acuerdo final |
| P60-07 | Advertencia de nombre de módulo terminado en dígito | Ningún cambio necesario para compilación satisfactoria observada | [P53 salida original](evidencias/2026-12-07/P53/P53_01_cierre_M1_15_de_15.png), BUILD SUCCESS | Advertencia no bloqueante; no defecto funcional |

Incidencia de entorno externa al alcance M1: error SQL 229 en P44 (inventario M2) corregido mediante permisos mínimos de SELECT sobre vista e INSERT/UPDATE sobre Equipo; ver [guía P44](P44_Integracion_M1_M2.md). No contabilizarla como defecto M1. Problemas de Java/PATH del empaquetado corresponden a P66. No publicar credenciales.

## 3. Inspección de código y regresión disponible

Se revisaron ServicioAutenticacion, LoginController, ServicioEstudiantes, EstudianteDAO, EstudiantesController y MenuPrincipalController de la rama P44. Se constató validación de credenciales/roles, borrado de contraseña visible al finalizar autenticación, sesión, validaciones de estudiantes, PreparedStatement y tratamiento de duplicado, manejo de errores y retorno Inicio. La inspección no sustituye ejecución local. No se modifica código sin defecto reproducible.

- [P53 matriz](P53_Matriz_Pruebas_M1.md): 20 comprobaciones históricas, 29 lógicas y 17 SQL, además de 15 de cierre (6 autenticación + 9 estudiantes), todas reportadas satisfactorias. No sumar como casos únicos por cobertura solapada.
- [P53 registro de cierre](evidencias/2026-12-07/P53/RESULTADOS.md): compilación 29 archivos Java, BUILD SUCCESS, 15/15; conserva dos estudiantes ficticios. No repetir inserciones.
- [P44 regresión](evidencias/2026-12-07/P44/RESULTADOS.md): código 46f4733; 46 casos M1 de autorización incluidos en 104 acumulados M1/M2; no sumar nuevamente.
- [P30 NAV-12–16](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/f99e1110b408771d468a91d1b8a32d890e604e43/docs/evidencias/P30/2026-12-07/RESULTADOS.md): 5/5 manual en versión prototipo separada.

## 4. Pendientes de aceptación y regresión focalizada

| ID | Caso | Esperado | Observado |
|---|---|---|---|
| P60-R01 | En rama P44, login admin_demo, abrir Usuarios y estudiantes, esperar carga y pulsar Inicio | Menú visible sin error | Aprobada en navegación: seis estudiantes, rechazo de DEMO001 duplicado y regreso a Inicio (capturas 02–03) |
| P60-R02 | Abrir Inventario, pulsar Inicio y cerrar sesión | Regresar al inicio y luego al login | Inventario de ocho equipos (dos disponibles) y regreso a Inicio acreditados (04–05); cierre intermedio inferido por cambio de cuenta en secuencia guiada, sin captura propia |
| P60-R03 | Login encargado_demo, abrir Estudiantes y volver a Inicio; cerrar sesión | Consulta autorizada y retorno correcto | Seis estudiantes, regreso a Inicio y retorno al login final acreditados (06–08); rol según secuencia guiada |
| P60-R04 | P58: navegación y sesión M1 en versión candidata completa; verificar uso de estudiante por préstamo | Flujo integrado sin error; registrar defectos si aparecen | Bloqueada por P58 (Apaza) |
| P60-R05 | Confirmar decisión Estudiante.activo con Velarde | Contrato Java/SQL consistente y acordado | Pendiente P08/P33 |

Para R01–R03 basta iniciar JavaFX en la versión P44 con base demo configurada; no registrar nuevos estudiantes, no detener SQL Server ni repetir P53. Anotar hash, resultados y una captura representativa; adjuntar en Linear. Si se reproduce un error, registrar versión, pasos, esperado/observado, evidencia original, commit correctivo y regresión posterior. Si no se reproduce, conservar registro sin inventar cambios.

## 5. Entrega parcial

P60 permanece In Progress. El código de M1 y resultados previos están disponibles en GitHub; el acceso de cada uno de los cinco integrantes no se ha comprobado individualmente. Regresión focalizada R01–R03 ejecutada por Randall el 07/12/2026, rama P44, commit 052a756cfa387210e1cfa4411cf631601983ae8f. Compilación de 29 archivos y arranque sin error visible; ninguna corrección nueva necesaria. P53 ya cuenta con conformidad y cierre. Las nueve capturas PNG y RESULTADOS.md se publicaron en el commit [41b21dc](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/41b21dc5299146c41135178780d39656253ccc94). Ver [carpeta de evidencias](evidencias/2026-12-07/P60/) y [resultados](evidencias/2026-12-07/P60/RESULTADOS.md). Queda adjuntar evidencia directa en Linear, confirmar P33 y ejecutar P58 para entregar a P67. No se afirma invalidación interna de sesión mediante una captura de login ni se repiten pruebas de autorización SQL. 
