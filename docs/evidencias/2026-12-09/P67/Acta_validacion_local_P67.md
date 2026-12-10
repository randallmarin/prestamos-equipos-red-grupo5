# P67 — Acta de validación funcional local del candidato M1–M5

Fecha: 09/12/2026, Lima (UTC−05). Responsable de ejecución: Randall Marin. Entorno Windows, paquete extraído fuera del repositorio, JDK mediante JAVA_HOME, SQL Server local PrestamosEquiposRed. Artefacto de Actions [48467745801](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48467745801), commit congelado 4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4, SHA-256 del ZIP bf84276c086546a7699fae2e2a3d8e6e04e7a1e6715668a7c5604c35faacfa91. No se alteró el binario.

## Matriz de ejecución observada
| Caso | Resultado | Evidencias previstas (sufijo _P67.png) |
|---|---|---|
| RC01 | SHA del ZIP True; 14/14 archivos internos True. VERSION.txt incluido en manifiesto, no se ve su contenido en captura. | 01_SHA256_candidato, 03_integridad_archivos |
| RC02 | Arranque BAT y autenticación encargado correctos; advertencia JavaFX unnamed module no bloqueante. | 04_arranque_BAT, 08_reportes_M5_correcto |
| RC03 | Consulta M1 ENSAYOG5P7201 correcta (sustituye DEMO001 como caso de búsqueda). | 12_busqueda_M1 |
| RC04 | RT-001 operativo, activo y disponible; edición deshabilitada para encargado. | 13_inventario_M2 |
| RC05 | M3 alta ID 9 y rechazo PRESTAMO_ABIERTO tras conceder INSERT. | 16_prestamo_registrado, 17_rechazo_prestamo_duplicado |
| RC06 | M5 búsqueda del estudiante devuelve un registro ID 9 ABIERTO/ACTIVO. Filtros iniciales 1 activo, 1 vencido, 3 devueltos. | 09_filtro_activo, 10_filtro_vencido, 11_filtro_devuelto, 18_reporte_prestamo_activo |
| RC07 | M4 devuelve PRE-009 OPERATIVO a las 23:37:05 tras conceder UPDATE de columnas de devolución. | 21_devolucion_exitosa |
| RC08 | M5 ID 9 DEVUELTO, 0 abiertos para estudiante; SQL confirma hora, condición y RT-001 disponible=1. | 22_reporte_devuelto, 23_exclusion_prestamos_abiertos, 24_verificacion_SQL_final |
| RC09 | Cierre de sesión vuelve al login vacío. | 25_cierre_sesion |

## Incidencias y permisos mínimos faltantes en esta instancia
- M5: JDBC conecta pero SELECT denegado en vista; consulta JDBC y UI correctas después de GRANT.
- M3: permiso INSERT efectivo 0; ningún préstamo del estudiante antes de la corrección; INSERT efectivo 1 después; alta ID 9 correcta.
- M4: permiso UPDATE de Prestamo ausente (Equipo UPDATE ya disponible). Fallo inicial no dejó devolución: ID 9 ACTIVO, fecha NULL y RT-001 disponible=0. Tras concesión limitada a cuatro columnas, devolución y contraste final correctos.
- No usar db_owner ni credenciales administrativas como cuenta JDBC. No confundir permisos SQL de la cuenta técnica con autorización de roles de aplicación.

Correcciones ejecutadas en la BD local de Randall (adaptar al usuario de BD real en otras instancias; DBA autorizado, comprobar permisos y mapeo login/usuario):
```sql
GRANT SELECT ON OBJECT::dbo.vw_SituacionPrestamos TO [grupo5_m1];
GRANT INSERT ON OBJECT::dbo.Prestamo TO [grupo5_m1];
GRANT UPDATE ON OBJECT::dbo.Prestamo
    (fecha_devolucion, condicion_retorno, observaciones_retorno, id_usuario_devolucion)
    TO [grupo5_m1];
```
Estos son permisos adicionales comprobados, no un script completo de aprovisionamiento. Validar también permisos existentes requeridos por M1–M5, incluido UPDATE de estado_fisico de Equipo y lectura de objetos necesarios. Tras restaurar, verificar SID/mapeo login y usuario, permisos efectivos incluso por columna, conexión JDBC y flujo con datos ficticios.

## Resultado y traspaso
Conformidad funcional local con configuración corregida para el candidato congelado. No equivale a certificación de instalación limpia en otro equipo ni de la BD restaurada. 33 capturas originales organizadas en ZIP para adjuntar; no cargadas al repositorio ni a Linear aún. P67 pasa a revisión; P66 conserva pendiente prueba independiente del mismo paquete. Se da conformidad local para que Velarde prepare P68 con esquema y permisos compatibles, estudiante ENSAYOG5P7201 presente y RT-001 libre, sin secretos; verificar backup y entregar a Apaza para P69. Apaza debe restaurar en instancia independiente y verificar paquete y permisos; Diego y Luis ejecutar P74/P75/P76 según coordinación sobre misma base restaurada. ID 9 es un préstamo local ya devuelto, no reutilizar para el ensayo grupal; los IDs de otra instancia pueden diferir. No cerrar P68/P69 ni ensayo grupal por esta acta.
