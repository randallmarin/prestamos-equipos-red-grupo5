# P31 / ING-41 — Matriz de primera prueba de navegación

Grupo 5 · Semana 13 · Responsable M4. **Estado: ejecución parcial del responsable el 04/12/2026; revisión de evidencias y casos restantes.**

## Versión y fuentes
- Versión ejecutada por Randall: [6da52d1](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/6da52d17f6a3ec4d608c5cd0343f73f037f9591d), rama integration/p30-menu-principal; [PR 7](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/7).
- [Índice de evidencias P30](https://github.com/randallmarin/prestamos-equipos-red-grupo5/blob/ce2276c3f7d27da713758f9a245d37d65d4f6e03/docs/evidencias/P30/README.md) y [14 capturas originales](https://github.com/randallmarin/prestamos-equipos-red-grupo5/tree/22feede28728261982475db92b85ecf4f1c7ed7e/docs/evidencias/P30). Fecha reportada: 29/11/2026.
- Los resultados reportados por Randall no constituyen ejecución independiente de P31. No se inventan capturas, resultados ni incidencias.

## Reproducción (Windows, JDK 21)
Desde el repositorio, con cambios locales guardados:
```powershell
git status
git fetch origin
git switch --detach 6da52d17f6a3ec4d608c5cd0343f73f037f9591d
git rev-parse HEAD
.\mvnw.cmd clean javafx:run
``
Usar credenciales ficticias comunicadas por el equipo. Ejecutar en una misma sesión; los datos se reinician al cerrar la aplicación. No modificar la rama de integración ni main. Al finalizar, cerrar JavaFX y regresar con git switch feature/devoluciones. Guardar capturas NAV-XX con fecha y commit, ocultando datos personales. Registrar resultado real (Aprobado/Fallido/Bloqueado), observado y enlace a evidencia o incidencia.

## Matriz
| ID | Módulo | Pasos | Esperado | Observado documental (P30) | Evidencia P30 | Responsable propuesto | Resultado P31 |
|---|---|---|---|---|---|---|---|
| NAV-01 | Login válido | Ingresar credenciales demo y pulsar ingresar | Menú visible | Randall reporta login y menú | 01, 02 | Randall | Aprobado acceso al menú (captura 01) |
| NAV-02 | Login inválido | Ingresar contraseña incorrecta | Mensaje de error; permanece login | No reproducido | — | Randall | Pendiente |
| NAV-03 | M1 | Abrir Usuarios y estudiantes; registrar y buscar estudiante ficticio | Formulario y tabla funcionan; rechazo duplicado | 03 y 04 son de versión anterior; repetir | 03, 04 | Randall | Parcial: apertura (02) y registro exitoso de estudiante 20249999A, visible en tabla (11); búsqueda y duplicado no acreditados |
| NAV-04 | M2 | Abrir inventario; buscar RT-001; seleccionar fila | Tabla y búsqueda visibles | Consulta y selección reportadas; CRUD deshabilitado | 05, 06 | Velarde | Parcial: apertura (03) y búsqueda RT-001 con una fila encontrada (12); selección no acreditada; CRUD deshabilitado |
| NAV-05 | M3 | Abrir préstamos; buscar 20231234A y RT-001; registrar con fechas válidas | Préstamo abierto visible | Registro 002 reportado | 07 | Diego | Aprobado: mensaje de registro exitoso y equipo ocupado (07); ID 002 visible en M4 (09) |
| NAV-06 | M3 | Repetir préstamo del mismo RT-001 | Rechazo; sin segundo préstamo | Rechazo reportado | 08 | Diego | Aprobado rechazo: Equipo con préstamo abierto (08); recuento no comprobado |
| NAV-07 | M4 | Abrir devoluciones; buscar PRE-002 | Mismo ID de M3 visible | Préstamo compartido reportado | 09 | Apaza | Aprobado visualización PRE-002 en M4 (09); búsqueda explícita no acreditada |
| NAV-08 | M4 | Seleccionar PRE-002, fecha actual y condición Dañado; registrar | Confirmación y salida de lista abierta | Devolución reportada | 10, 11 | Apaza | Parcial: confirmación de devolución (09) con PRE-002 aún visible; cierre posterior respaldado por lista vacía (10) |
| NAV-09 | M3 | Regresar a préstamos y consultar RT-001 | No operativo; préstamo cerrado | Estado DANADO reportado | 12 | Diego / Apaza | Aprobado: RT-001 DANADO y lista abierta vacía (10) |
| NAV-10 | M5 | Abrir consultas y reportes | Tabla y controles visibles | Apertura reportada; historial independiente | 13 | Luis | Aprobado apertura, filtros y cinco filas visibles (06) |
| NAV-11 | M5 | Aplicar filtros, limpiar y probar rango inválido | Filtrado correcto y mensaje de error | No reproducido | — | Luis | Parcial: filtro ACTIVO muestra dos registros activos (13); limpiar/rango inválido no comprobados |
| NAV-12 | M1 | Abrir módulo y pulsar Inicio | Regreso a pantalla inicial sin excepción | No reproducido | — | Randall | Inicio funciona según confirmación general del responsable; retorno individual no acreditado |
| NAV-13 | M2 | Abrir módulo y pulsar Inicio | Regreso a pantalla inicial sin excepción | No reproducido | — | Randall | Inicio funciona según confirmación general del responsable; retorno individual no acreditado |
| NAV-14 | M3 | Abrir módulo y pulsar Inicio | Regreso a pantalla inicial sin excepción | No reproducido | — | Randall | Inicio funciona según confirmación general del responsable; retorno individual no acreditado |
| NAV-15 | M4 | Abrir módulo y pulsar Inicio | Regreso a pantalla inicial sin excepción | No reproducido | — | Randall | Inicio funciona según confirmación general del responsable; retorno individual no acreditado |
| NAV-16 | M5 | Abrir módulo y pulsar Inicio | Regreso a pantalla inicial sin excepción | No reproducido | — | Randall | Inicio funciona según confirmación general del responsable; retorno individual no acreditado |
| NAV-17 | Sesión | Pulsar Cerrar sesión y volver a ingresar | Login y menú accesibles | No reproducido en versión integrada | — | Randall | Parcial: cierre de sesión y retorno al login acreditados (14); nuevo ingreso no acreditado |
| NAV-18 | M4 | Registrar sin selección; cancelar y limpiar búsqueda | Aviso sin modificar datos; controles responden | No reproducido | — | Apaza | Pendiente |
| NAV-19 | M4 | Buscar PRE-002 después de devolverlo | No aparece entre abiertos | No reproducido independientemente | 11 | Apaza | Parcial: lista abierta vacía en M3 (10); búsqueda posterior en M4 no acreditada |
| NAV-20 | M4 | Devolver otro préstamo abierto con condición Operativo y fecha válida | Cierre; equipo disponible si activo y sin préstamo abierto | No reproducido | — | Apaza | Pendiente |
| NAV-21 | M1/M2/M3/M5 | Comparar catálogos e historial entre módulos | Identificar alcance simulado y discrepancias | Fuentes independientes documentadas | README P30 | Randall / Velarde / Diego / Luis | Parcial: M3/M4 comparten préstamo; M5 muestra historial distinto (04,05,06,09,10); M1/M2 independencia documentada P30 |

## Limitaciones conocidas, no confundir con fallos de navegación
| ID | Hallazgo comunicado | Seguimiento | Responsable propuesto |
|---|---|---|---|
| LIM-01 | CRUD M2 deshabilitado | [P16](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-27), [P35](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-45) | Velarde |
| LIM-02 | Catálogos M1/M2 independientes de M3/M4 | [P45](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-55) | Randall / Velarde / Diego |
| LIM-03 | Historial M5 independiente | [P47](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-57) | Luis |
| LIM-04 | Sin persistencia SQL real en este prototipo | [P37](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-47) y tareas de semana 14 | Equipo |

Los enlaces son tareas de seguimiento existentes, no nuevas incidencias verificadas. Si una prueba falla, registrar incidencia específica con ID NAV, pasos, esperado/observado, versión, captura y responsable; enlazarla aquí. Los responsables son propuestas por módulo.

## Evidencias de ejecución P31 — 04/12/2026
Versión indicada para ejecución: 6da52d1; hash de ejecución no capturado. Diez capturas recibidas del responsable: 01 menú, 02 estudiantes, 03 inventario, 04 préstamos, 05 devoluciones, 06 reportes, 07 registro, 08 rechazo duplicado, 09 confirmación de devolución, 10 equipo dañado y lista abierta vacía. Las 14 imágenes están adjuntas y verificadas por nombre en [ING-41](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-41). Evidencias adicionales: 11 registro de estudiante, 12 búsqueda de inventario RT-001, 13 filtro ACTIVO con dos resultados, 14 retorno al login. Se confirma manualmente funcionamiento de Inicio, Cerrar sesión y filtros sin capturas adicionales. No se acredita ejecución de otros casos no observados.

## Cierre
- [ ] Ejecutar los 21 casos en la versión identificada y registrar resultado observado propio.
- [x] Adjuntar 14 capturas en Linear (cinco módulos, flujo M3/M4, registro, búsqueda, filtro y cierre de sesión). Retornos individuales no acreditados; copia en GitHub no realizada.
- [ ] Registrar incidencias reproducidas y comunicar resultados a responsables y P32.
- [ ] Verificar acceso de integrantes y solicitar revisión. Cerrar tras aceptación del alcance y registro explícito de pruebas pendientes.
