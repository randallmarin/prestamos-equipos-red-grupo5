# P72 — Acta de ensayo preliminar M1 (09/12/2026)

Responsable: Randall Marin. Rama de ejecución: integration/m3-m4-final. SHA observado: d8a8d4aaa7f9ef37afeea112f7eb5f75e832c9cb. Estado de trabajo limpio al finalizar. Windows, JavaFX desde Maven, SQL Server local PrestamosEquiposRed vía TCP 127.0.0.1:1433. No corresponde aún al candidato definitivo P67 ni a la restauración P69.

## Resultados observados en capturas aportadas por Randall
| Caso | Resultado | Evidencia (archivo previsto) |
|---|---|---|
| Compilación | BUILD SUCCESS, 39 fuentes Java | 01_compilacion_P72.png |
| Arranque | Ventana de login abierta con javafx:run | 02_arranque_aplicacion_P72.png |
| Acceso inválido | Usuario o contraseña incorrectos; sin menú | 03_login_incorrecto_P72.png |
| Acceso válido | Menú principal abierto | 04_login_correcto_P72.png |
| Alta | Estudiante registrado correctamente | 05_registro_estudiante_P72.png |
| Búsqueda | Estudiante encontrado correctamente | 06_busqueda_estudiante_P72.png |
| Persistencia | ID local 8, código ENSAYOG5P7201, Estudiante Ensayo Grupo Cinco | 07_persistencia_SQL_P72.png |
| Duplicado | Ya existe un estudiante con ese código | 08_duplicado_rechazado_P72.png |
| Versión | SHA d8a8d4a y git status --short vacío | 09_version_verificada_P72.png |
| Contraste final | Una coincidencia; RT-001 OPERATIVO, activo=1, disponible=1 | 10_verificacion_final_SQL_P72.png |

## Consultas de reproducción (solo lectura)
```sql
SELECT id_estudiante,codigo_universitario,nombres,apellidos FROM dbo.Estudiante WHERE codigo_universitario='ENSAYOG5P7201';
SELECT COUNT(*) AS coincidencias FROM dbo.Estudiante WHERE codigo_universitario='ENSAYOG5P7201';
SELECT codigo_inventario,estado_fisico,activo,disponible FROM dbo.vw_DisponibilidadEquipos WHERE codigo_inventario='RT-001';
```
La primera conexión sqlcmd a localhost falló; por TCP explícito funcionó. No se detectó fallo de la aplicación en los escenarios ejecutados. No se acredita captura de ausencia previa del código, arranque desde BAT ni restauración final. Capturas originales revisadas en conversación; pendientes de adjuntar al repositorio/Linear.

## Traspaso P74
Código ENSAYOG5P7201, ID 8 exclusivamente en la BD local de Randall; nombre Estudiante Ensayo Grupo Cinco. RT-001 disponible en esa BD al finalizar. Diego debe verificar existencia y disponibilidad en su propia base de pruebas; si registra el código en otra instancia el ID puede diferir. Compartir el ID del nuevo préstamo activo con Apaza y Luis, sin reinicializar la base. No se ha comprobado recepción por WhatsApp.

P72 continúa In Progress hasta P67/P69, ensayo en distribución definitiva y base común. No modificar main ni publicar credenciales.
