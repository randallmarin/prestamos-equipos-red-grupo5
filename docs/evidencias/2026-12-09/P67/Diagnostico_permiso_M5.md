# P67 — Diagnóstico y corrección local del permiso M5 (09/12/2026)

Paquete Windows M1–M5 del commit 4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4, Actions run 48467745801. SHA-256 del ZIP cotejado con GitHub; comparación True. 14 archivos del manifiesto SHA256SUMS.txt verificados True. Arranque por Ejecutar.bat y login exitoso; advertencia JavaFX unnamed module no impidió el arranque.

## Incidencia
M5 abre pero muestra "No se pudo consultar SQL Server". Consulta directa con autenticación Windows devolvió cinco registros. Diagnóstico Java con ConexionBD del paquete confirmó conexión OK y SQLServerException: SELECT permission denied on dbo.vw_SituacionPrestamos. Cuenta JDBC local grupo5_m1, usuario de base de datos existente y mapeado.

## Corrección local
Ejecutada por el responsable autorizado en PrestamosEquiposRed local:
```sql
GRANT SELECT ON OBJECT::dbo.vw_SituacionPrestamos TO [grupo5_m1];
```
No se concedieron roles amplios ni se cambiaron datos, código Java o binario. Adaptar al usuario de base correspondiente en cada instancia; no ejecutar con un nombre supuesto. Tras restauración verificar mapeo login/usuario y permisos efectivos; no usar cuenta administrativa como JDBC.

## Resultado observado
Diagnóstico JDBC: CONEXION JDBC: OK; REGISTROS JDBC: 5. Interfaz M5 con historial general, todos los estados: IDs 1,4,3,2,5; un ACTIVO, un VENCIDO y tres DEVUELTO. Sin mensaje rojo. Capturas originales en conversación, pendientes de adjuntar a GitHub y Linear.

## Pendientes
Filtros y contraste SQL del paquete; búsqueda M1, inventario M2, préstamo/rechazo duplicado M3, reporte activo M5, devolución M4, reporte devuelto y exclusión de abiertos M5, cierre de sesión. Coordinar una única base y el ensayo P74/P75/P76. Velarde debe documentar permiso mínimo y confirmar estudiante ENSAYOG5P7201 en la base del backup; Apaza debe verificarlo tras restauración P69. P67 no se declara aprobado definitivamente. No publicar configuraciones privadas ni contraseñas.
