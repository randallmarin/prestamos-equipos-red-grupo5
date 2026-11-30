# Evidencias P30 / ING-40 — Grupo 5

Fecha de pruebas: 29/11/2026 (Perú).

Versión probada: [6da52d1](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/6da52d17f6a3ec4d608c5cd0343f73f037f9591d). [PR #7](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/7) en borrador.

Las 14 capturas originales de las pruebas están publicadas y disponibles en esta carpeta desde el [commit 22feede](https://github.com/randallmarin/prestamos-equipos-red-grupo5/commit/22feede28728261982475db92b85ecf4f1c7ed7e). Las imágenes 03 y 04 corresponden a la versión inicial de M1; no acreditan por sí solas el funcionamiento de M1 en la versión integrada final.

| Archivo | Evidencia |
|---|---|
| [01_login_compilacion_integrada.png](01_login_compilacion_integrada.png) | Compilación de 26 archivos Java y apertura del login integrado. |
| [02_menu_principal.png](02_menu_principal.png) | Acceso al menú integrado. |
| [03_M1_registro_estudiante.png](03_M1_registro_estudiante.png) | Registro de Carlos Pérez en M1, versión inicial anterior a la integración M2–M5. |
| [04_M1_busqueda_estudiante.png](04_M1_busqueda_estudiante.png) | Búsqueda en versión inicial. |
| [05_M2_busqueda_inventario.png](05_M2_busqueda_inventario.png) | Consulta RT-001; CRUD deshabilitado. |
| [06_M2_inventario_listado.png](06_M2_inventario_listado.png) | Listado y selección de equipos. |
| [07_M3_registro_prestamo.png](07_M3_registro_prestamo.png) | Préstamo 002 de Carlos Pérez con RT-001, activo. |
| [08_M3_rechazo_prestamo_duplicado.png](08_M3_rechazo_prestamo_duplicado.png) | Rechazo de un segundo préstamo del mismo equipo. |
| [09_M4_prestamo_compartido.png](09_M4_prestamo_compartido.png) | PRE-002 aparece en devoluciones. |
| [10_M4_condicion_danado.png](10_M4_condicion_danado.png) | Selección de PRE-002 y condición Dañado. |
| [11_M4_devolucion_registrada.png](11_M4_devolucion_registrada.png) | Devolución confirmada; PRE-002 sale de la lista. |
| [12_M3_estado_equipo_danado.png](12_M3_estado_equipo_danado.png) | RT-001 no operativo: DANADO; PRE-002 ya no está abierto. |
| [13_M5_reportes.png](13_M5_reportes.png) | Reportes cargan con historial ficticio independiente. |
| [14_publicacion_rama_integracion.png](14_publicacion_rama_integracion.png) | Push exitoso de la rama de integración. |

## Pendientes

- Capturar M1 en la versión integrada, rechazo de estudiante duplicado (confirmado verbalmente), retorno desde cada módulo, cierre de sesión integrado, filtros M5 y resultado de pruebas Maven.
- M2 CRUD pendiente; M1/M2/M5 usan datos independientes. M3–M4 comparten datos ficticios en memoria; no hay integración SQL demostrada.
- P31: reproducción de pruebas, matriz y registro de defectos.
