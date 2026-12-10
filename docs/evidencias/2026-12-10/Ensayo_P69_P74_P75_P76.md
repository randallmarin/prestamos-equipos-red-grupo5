# Acta de ensayo P69/P74/P75/P76 — 10/12/2026

Responsable de ejecución: Apaza. Base de pruebas separada PrestamosEquiposRed_P69, instancia local SQL Server 2025 17.0.1000.7, distinta del equipo de origen de Velarde; no se instaló una segunda instancia local.

## P69
Backup P68: PrestamosEquiposRed_P68_Definitivo_4c50794.bak. SHA256 3f92fd68795350f93dbb3dc7550956fc699e957b00d381e71888a8c9d61cb155, coincidente con README 6f54ee6. VERIFYONLY válido, advertencias por rutas MSSQL16 inexistentes resueltas mediante WITH MOVE hacia MSSQL17. RESTORE procesó 674 páginas correctamente; CHECKDB sin errores visibles. Estudiante ENSAYOG5P7201 ID 7 y RT-001 ID 1 OPERATIVO, activo y disponible confirmados. Login local prestamos_jdbc creado y usuario restaurado remapeado. Permisos comprobados: INSERT Prestamo, UPDATE fecha_devolucion, UPDATE estado_fisico Equipo y SELECT vista de situación, todos 1. No publicar credenciales.

## P74/P75/P76
| Paso | Resultado observado |
|---|---|
| Registro préstamo | ID 15, ENSAYOG5P7201, RT-001 |
| Duplicado | PRESTAMO_ABIERTO |
| Inventario durante préstamo | Disponible NO |
| M5 antes de devolver | ID 15 ACTIVO |
| Devolución | PRE-015 OPERATIVO, 10/12/2026 00:44:14 |
| Consulta de abiertos RT-001 | Sin resultados |
| Inventario final | OPERATIVO, disponible SI |
| M5 historial final | ID 15 DEVUELTO, mismo estudiante y equipo |
| SQL final | ID 15 DEVUELTO, fecha 2026-12-10 00:44:14, condición OPERATIVO; RT-001 OPERATIVO disponible 1 |

Incidencia de operación: antes de PRE-015 se devolvió accidentalmente PRE-001 (SW-002) a las 00:43:14 en la base restaurada. No se ocultó ni se revirtió artificialmente. PRE-015 se mantuvo como ID común de ensayo. No afirmar ensayo completo P72/P73 ni aceptación P77.

## Trazabilidad del binario
Paquete objetivo: 4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4, artefacto 16363424968, run 48467745801. Apaza tiene ambas versiones descargadas. La consola que realizó SQL estaba en la carpeta 5d47fb1, cuya VERSION.txt y hash de JAR no acreditan el ejecutable GUI usado. GitHub confirma que 5d47fb1 no contiene los archivos de M5 que sí están en 4c50794. Se observan simultáneamente proceso Java de clases Maven (7880) y proceso JAR (10496). Pendiente comprobar user.dir del proceso JAR, hash de JAR contra manifiesto y vinculación con la ventana usada. No declarar que el candidato congelado quedó certificado hasta verificar. La evidencia funcional y SQL de PRE-015 permanece válida.

## Entrega
Capturas originales aportadas por Apaza en conversación; pendiente publicación de binarios y adjuntos en Linear. No se ha realizado verificación de descarga por los cinco integrantes. No se modificó main. Revisión formal pendiente.

## Aclaración posterior de trazabilidad

Captura de jcmd 10496 VM.system_properties confirma java.class.path=prestamos-equipos-red-grupo5-1.0-SNAPSHOT.jar y user.dir en Downloads/P66-Windows-x64-4c50794a5e1d81a7b1a05f7bb064ff6a801e74c4. VERSION.txt de esa carpeta fue mostrado con el mismo commit. Se confirma el proceso JAR candidato en ejecución; la consola SQL estaba en otra carpeta. No se obtuvo hash del JAR correcto contra manifiesto ni identificación inequívoca de la ventana GUI entre ambos procesos, por lo que se conserva esa limitación. Captura pendiente de adjuntar.
