# P60 — regresión focalizada M1/M2 (07/12/2026)

Rama integration/p44-m1-m2, commit 052a756cfa387210e1cfa4411cf631601983ae8f. Ejecución local por Randall, Windows, Maven/JDK 21; 29 archivos Java compilados y ventana de login abierta. Capturas del chat convertidas de WebP a PNG sin alterar dimensiones ni contenido visible.

| Caso | Resultado observado | Evidencia |
|---|---|---|
| R01 | Seis estudiantes visibles, rechazo de DEMO001 duplicado, retorno al inicio | 02, 03 |
| R02 | Ocho equipos visibles, dos disponibles, retorno al inicio; cambio posterior de sesión reportado | 04, 05 |
| R03 | Seis estudiantes visibles, retorno al inicio y pantalla de login final | 06, 07, 08 |

Las capturas de menú no muestran el rol activo: la atribución del rol se basa en la secuencia guiada de ejecución. El cierre intermedio de administrador no tiene captura independiente. La captura final muestra retorno al login, no una prueba interna de invalidación de sesión. No se detectaron defectos nuevos visibles; no se inventan correcciones. Pendientes R04 (P58) y R05 (acuerdo Estudiante.activo en P33). Mantener P60 In Progress.
