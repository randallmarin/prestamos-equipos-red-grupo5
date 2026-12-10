# P67 — Acta de validación preliminar

Fecha: 09/12/2026. Responsable: Apaza. Estado: en ejecución; no constituye aceptación final.

## Identificación de versión
- Candidato preliminar Windows x64: `5d47fb1de9e55351efee4850f62f3d33045f0dbd`, rama `integration/p66-empaquetado`.
- Base M1–M4: `a1cc80e7b4d16dd2855ab9976f5605469ff8e298`.
- [CI y distribución P66](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48371257615).
- Entorno previsto: Windows x64, JDK 21 x64, JavaFX 21.0.6, JDBC 13.6.2.jre11, SQL Server local con datos ficticios. Configuración JDBC privada, fuera del repositorio.

## Matriz de regresión sobre el ejecutable

| ID | Prueba | Esperado | Estado |
|---|---|---|---|
| RC-01 | Descargar, extraer y cotejar SHA del paquete | Distribución coincide con candidato | Pendiente |
| RC-02 | Ejecutar BAT fuera de IntelliJ | Login visible sin error crítico | Pendiente |
| RC-03 | M1: autenticar y consultar DEMO001 | Sesión válida y estudiante visible | Pendiente |
| RC-04 | M2: consultar RT-001 | Estado y disponibilidad coherentes con SQL | Pendiente |
| RC-05 | M3: registrar préstamo demo; intentar segundo préstamo | Un registro válido, duplicado rechazado | Pendiente |
| RC-06 | M4: devolver mismo ID | Cierre, usuario y fecha persistidos; equipo disponible si operativo | Pendiente |
| RC-07 | M4: consultar abiertos/historial y SQL | ID cerrado fuera de abiertos; historial conservado | Pendiente |
| RC-08 | M5: consultar mismo ID en reportes y filtrar DEVUELTO | Datos reales coinciden con SQL | Bloqueado: P47/P57 |
| RC-09 | Navegación y cierre de sesión | Regreso al menú y login sin fallos | Pendiente |

## Evidencias previas reutilizables, no equivalentes a regresión del paquete
P37/P42/P46/P56: pruebas SQL y UI M4, 10 casos acreditados en [matriz P56](P56-matriz-pruebas-devoluciones.md). No se trasladan automáticamente como resultados del ejecutable. CI P66 exitosa según registro en Linear, sin acreditar GUI ni SQL en este equipo.

## Bloqueos y criterio final
P66 en progreso; P58 pendiente; P60/P61/P62/P63/P64 no están todos cerrados. M5 no certificado. Repetir regresión en el candidato definitivo congelado tras integración y correcciones. Registrar SHA final, evidencia, defectos y resultado real. No declarar ausencia de errores críticos, ni liberar P68 definitivo con este resultado preliminar.

## Procedimiento inmediato
Descargar artefacto de CI, extraer en carpeta independiente, copiar únicamente configuración JDBC local privada, ejecutar Ejecutar.bat. Registrar versión y captura de arranque; no exponer secretos. No recrear ni resembrar la BD existente.

## Ejecución independiente — 09/12/2026
Apaza descargó y extrajo el paquete P66 identificado por el nombre del artefacto 5d47fb1. Ejecutó el BAT con configuración JDBC local privada. Capturas aportadas: menú tras login, tres estudiantes DEMO001–003 cargados, inventario RT-001 OPERATIVO/activo SI/disponible SI y botones de modificación deshabilitados para encargado. Al abrir Consultas y reportes se mostró: «No se pudo abrir la interfaz. El módulo todavía no está integrado: reportes.fxml».

RC-02 aprobado por evidencia de arranque; RC-03 parcial (login y carga de DEMO001 visible, búsqueda individual no acreditada); RC-04 parcial (inventario coherente con evidencia previa; no consulta SQL simultánea); RC-08 fallido por módulo no integrado. RC-01: descarga y extracción observadas; SHA no cotejado independientemente. RC-05/06/07/09 pendientes en paquete. Defecto RC-M5-01 bloqueante para aceptación integral; no se atribuye causa específica más allá del mensaje observado. P67 sigue In Progress. Capturas pendientes de adjuntar a Linear.

## Resultados independientes 09/12/2026
- Distribución descargada y extraída por Apaza; arranque fuera de IDE y login encargado_demo exitosos. SHA de referencia del artefacto 5d47fb1, no se cotejó hash local.
- M1: carga DEMO001–003; M2: RT-001 operativo, activo, disponible; botones de modificación deshabilitados para encargado.
- M3: préstamo 1006, DEMO001, RT-001, ACTIVO; M4: mismo ID visible, retorno OPERATIVO, observaciones Prueba de validación P67, confirmación 09/12/2026 14:19:02.
- SQLCMD independiente: ID 1006 DEVUELTO, OPERATIVO, usuario 2, fecha 2026-12-09 14:19:02; RT-001 OPERATIVO disponible=1.
- M5: error de apertura «El módulo todavía no está integrado: reportes.fxml»; defecto bloqueante para aceptación integral.
- RC-01 parcial (extracción sin cotejo hash); RC-02 OK; RC-03 carga OK, búsqueda específica no acreditada; RC-04 OK; RC-05 registro OK, segundo préstamo no probado en paquete; RC-06 OK; RC-07 persistencia SQL OK, exclusión posterior e historial UI no probados; RC-08 bloqueado; RC-09 navegación M1–M4 OK, cierre de sesión no acreditado. Pendiente candidato final con M5, P58 y correcciones. No repetir préstamo 1006.
