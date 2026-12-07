# P44 / ING-54 — Registro consolidado de pruebas

Fecha de ejecución local: 07/12/2026. Código probado: rama integration/p44-m1-m2, commit 46f473317bb7d0461610ac8b28b4155930574873. PR #9. Este registro resume resultados observados en las capturas y salidas de terminal del equipo; no es un log bruto ni una nueva ejecución.

| Conjunto | Aprobadas | Fallidas | Evidencia |
|---|---:|---:|---|
| Permisos M1 | 29 | 0 | [Ver captura 21](./21_regresion_M1_permisos_29_y_SQL_17.png) |
| Autorización SQL M1 | 17 | 0 | [Ver captura 21](./21_regresion_M1_permisos_29_y_SQL_17.png) |
| Autorización M2 | 18 | 0 | [Ver captura 20](./20_pruebas_autorizacion_inventario_18_de_18.png) |
| Disponibilidad P40 | 8 | 0 | [Ver captura 22](./22_regresion_P40_disponibilidad_8_de_8.png) |
| Validaciones P21 | 32 | 0 | [Ver captura 24](./24_regresion_P21_32_de_32.png) |
| Total acumulado de casos | 104 | 0 | |

La captura de regresión final posterior a los ajustes muestra 17, 18, 8 y 32 casos superados; las 29 pruebas lógicas están acreditadas en la ejecución previa. No sumar ejecuciones repetidas. P21 utiliza conexión simulada; las pruebas SQL de autorización y P40 usan la BD local.

## Pruebas funcionales manuales

| Operación | Resultado observado | Evidencia |
|---|---|---|
| Encargado consulta y selecciona RT-001; escritura deshabilitada | Correcto | [Ver captura 13](./13_encargado_consulta_sin_escritura.png) |
| Administrador registra P44-DEMO-01 | Activo SI, disponible SI | [Ver captura 15](./15_admin_registro_equipo_exitoso.png) |
| Administrador actualiza equipo | Lab B, MANTENIMIENTO, activo SI, disponible NO | [Ver captura 16](./16_admin_actualizacion_equipo_mantenimiento.png) |
| Administrador da baja lógica | Registro conservado, activo NO, disponible NO | [Ver captura 18](./18_admin_baja_logica_exitosa.png) |
| Persistencia consultada en SQL Server | P44-DEMO-01 / Lab B / MANTENIMIENTO / 0 / 0; 8 filas, 2 disponibles | [Ver captura 19](./19_verificacion_SQL_persistencia.png) |

## Disponibilidad P40 (8/8)

RT-001: DISPONIBLE; SW-002: PRESTAMO_ABIERTO; AP-003: DISPONIBLE; SW-004: EN_MANTENIMIENTO; RT-005: PRESTAMO_ABIERTO; RT-006: EQUIPO_DANADO; SW-007: BAJA_LOGICA; ID inexistente: EQUIPO_NO_ENCONTRADO. Solo RT-001 y AP-003 disponibles.

## CI verificada para el commit 46f4733

- [Compilación Java - Inventario #17](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/47943799069): success.
- [Validación funcional de equipos.fxml #15](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/47943799022): success. Consultar los artefactos de esa ejecución.

## Reproducción

Ver [guía P44](../../../P44_Integracion_M1_M2.md) y los programas versionados db/PruebaPermisosInventario.java, db/PruebaInventario.java, pruebas/p21/PruebaValidacionesInventario.java y las pruebas M1 en src/main/java. La cuenta JDBC compartida no separa identidades SQL por rol; el control por rol se aplica en Java. Las pruebas no acreditan escrituras reales de M3-M5. No publicar credenciales JDBC privadas.

## Evidencias gráficas

Las nueve capturas originales seleccionadas están publicadas en esta carpeta desde el commit `50c049d`. Cada enlace de las tablas abre su evidencia. El ZIP de las nueve evidencias también está adjunto en un comentario de [P44 en Linear](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-54).
