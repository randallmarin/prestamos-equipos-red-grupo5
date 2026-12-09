# P77 / ING-87 — Plan de entrega final y sustentación del Grupo 5

**Responsable de coordinación:** Randall Marin  
**Preparado:** 09/12/2026 — CIB02, UNI FIEE, 2026-II  
**Estado:** checklist preliminar; no constituye entrega ni aceptación final.

Base de requisitos: [P77 en Linear](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-87), [P65](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-75), [P66](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-76), [P67](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-77), [P69](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-79), [P70](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-80), [P71](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-81), [P76](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-86). Los cuatro entregables se toman del ajuste acordado registrado en P77; no se ha cotejado una guía original del docente en esta preparación. Confirmar fecha, medio, nomenclatura y formato oficial antes de enviar. Objetivo interno registrado: 10/12/2026; vencimiento registrado: 13/12/2026, por confirmar con docente.

## 1. Cuatro entregables exigidos según P77 y ejecutable complementario

| Entregable | Responsable | Formato / ubicación | Condición y estado |
|---|---|---|---|
| Repositorio de código y documentación | Randall, P70 | GitHub público, README, commit/tag definitivo | Parcial: [PR #13](https://github.com/randallmarin/prestamos-equipos-red-grupo5/pull/13) con README, checklist y auditoría; falta versión M1–M5 validada, seguridad y acceso independiente. |
| Backup SQL Server | Velarde P68; Apaza P69 | .bak en db-backup/ o enlace autorizado; nombre, tamaño, SHA-256 y versión de motor | Parcial: backup preliminar documentado, archivo local; definitivo y restauración pendientes. No publicar sin comprobar datos ficticios y seguridad. |
| Proyecto Visual Paradigm | Diego P65, insumos de todos | docs/Diagramas_Grupo5.vpp y exportaciones PNG/PDF | Pendiente: siete diagramas editables consolidados, reapertura y revisión. |
| Informe final | Luis P59/P71, insumos M1–M5 | DOCX y PDF según formato oficial; nombre final por confirmar | Pendiente: consolidación, coherencia con código/diagramas, capturas reales y apertura de ambos formatos. |
| Distribución ejecutable | Randall P66, Apaza P67 | JAR + lib + BAT + plantilla JDBC, ZIP Windows si aplica, SHA de candidato y hashes | Parcial: [CI preliminar](https://github.com/randallmarin/prestamos-equipos-red-grupo5/actions/runs/48371257615) exitosa, arranque independiente M1–M4 reportado; M5 no abre y falta hash local y paquete final. |

El artefacto de CI anterior tiene caducidad registrada al 23/12/2026; no usarlo como enlace definitivo permanente. No inventar enlaces, nombres de archivos, hashes o resultados.

## 2. Control de integración y dependencias de liberación

| Paso | Responsable / insumo | Criterio para continuar |
|---|---|---|
| A | Diego P36/P41/P45; Apaza P46; Luis P38/P43/P47 | Revisar cambios M3/M4/M5 y conciliar ramas, preservar historial. P38 Done no acredita JDBC si ReporteService aún usa datos ficticios. PR #11 tiene solicitud sobre hora efectiva histórica según P08. |
| B | Apaza P58 y responsables P60–P64 | Flujo completo en una misma versión y base; documentar/corregir defectos y repetir casos afectados. |
| C | Randall P66 y Apaza P67 | Distribución final M1–M5 y acta de candidato congelado, SHA y prueba independiente, sin errores críticos. |
| D | Velarde P61/P68; Apaza P69 | Regresión M2 según P58; backup compatible y restauración independiente. Registrar motor origen/destino y SHA-256. |
| E | Diego P65; Luis P71 | VPP editable con siete diagramas y Word/PDF concordantes con versión entregada. |
| F | Randall P70 y todos | Revisar secretos/historial/binarios/datos, clon limpio, permisos y README con ubicación real del backup; publicar/tag definitivo solo tras conformidad. |
| G | Todos P72–P76 | Ensayo encadenado en la misma base restaurada; no reinicializar entre pasos. |
| H | Randall P77 | Verificar entrega y sustentación; confirmar medio/plazo, enviar por el canal docente y conservar constancia real. |

P65 y P71 se pueden preparar en paralelo; P67 depende de P58, P60–P64 y P66; P68 depende de P67; P69 depende de P68 y P67. No usar el plan para declarar cierres automáticos.

## 3. Guion grupal propuesto (10–12 min; ajustar a tiempo docente)

| Segmento | Responsable | Tiempo orientativo | Demostración / traspaso |
|---|---|---:|---|
| Introducción y M1 — P72 | Randall | 2–3 min | Presentar problema y objetivo, login rechazado/válido, registrar y buscar estudiante ficticio; entregar código e ID confirmados a Diego. |
| M2 — P73 | Velarde | 2 min | Mostrar router operativo, activo y disponible. RT-001 / ID 1 es preliminar; confirmar en base restaurada. Entregar código/ID a Diego sin prestarlo. |
| M3 — P74 | Diego | 2 min | Registrar préstamo al estudiante y router anteriores, demostrar cambio de disponibilidad y rechazo de préstamo duplicado. Comunicar ID activo a Apaza y Luis, sin cerrarlo. |
| M4 — P75 | Apaza | 2 min | Devolver exactamente el mismo préstamo, mostrar fecha/condición, disponibilidad recuperada si operativo e historial conservado. Compartir ID/estado final. |
| M5 — P76 | Luis | 2 min | Consultar exactamente ese ID devuelto en reportes e historial con SQL real, mostrar filtros y contraste de estados. |
| Cierre | Randall | 1 min | Resumir cumplimiento, limitaciones reales y explicar ubicación de los entregables y evidencia de pruebas. |

La duración es una propuesta de coordinación, no un requisito confirmado. Usar guiones y resultados reales de cada integrante. No presentar PRE-1006 ni capturas preliminares como ensayo definitivo. No repetir datos históricos ni revelar claves. Si un paso falla, documentar el defecto y detener la secuencia afectada; no simular éxito.

### Registro compartido del ensayo

| Dato | Valor confirmado | Responsable |
|---|---|---|
| SHA candidato / SHA paquete | Pendiente | Randall / Apaza |
| Base restaurada / motor y SHA .bak | Pendiente | Velarde / Apaza |
| Código e ID estudiante | Pendiente (propuesta P72: ENSAYOG5P7201) | Randall |
| Código e ID router | Pendiente (preliminar RT-001 / 1) | Velarde |
| ID préstamo y fecha | Pendiente | Diego |
| Estado activo / rechazo duplicado | Pendiente | Diego |
| Fecha efectiva, condición, usuario, disponibilidad final | Pendiente | Apaza |
| Reporte e historial del mismo ID / contraste SQL | Pendiente | Luis |

## 4. Checklist operativo de aceptación (marcar con evidencia real)

### Repositorio y ejecutable
- [ ] P58/P60–P64/P67 conformes, M1–M5 reales, hash candidato y tag final identificados.
- [ ] README con versiones, estructura, instalación, compilación, ejecución, JDBC local, ruta/enlace exacto de backup y restauración.
- [ ] Revisar commits/refs e historial, secretos, credenciales, binarios, capturas, archivos privados y paquete; conservar informe redactado. Incorporar .gitignore ampliado P70. Rotar cualquier secreto real confirmado.
- [ ] Verificar enlace público, clon limpio, compilación, lectura y descarga independiente; permisos de los cinco integrantes.
- [ ] Descargar distribución definitiva, verificar hashes, probar fuera del IDE en equipo distinto, sin credenciales incluidas.

### Backup
- [ ] .bak final accesible, con datos ficticios, nombre, fecha, tamaño, checksum y versión SQL de origen.
- [ ] Restauración P69 en BD separada compatible, comprobaciones de tablas, relaciones, datos ficticios y JDBC; no sobrescribir BD existente.
- [ ] Validar acceso independiente al backup y coherencia con candidato.

### Visual Paradigm e informe
- [ ] Abrir el .vpp consolidado y verificar elementos editables y exportaciones: negocio, paquetes, componentes, casos de uso, secuencia, actividades y estados.
- [ ] Revisar relaciones, códigos CU/fichas y consistencia con implementación M1–M5.
- [ ] Abrir DOCX y PDF finales, comparar contenido, formato oficial, tablas, diagramas, evidencias, referencias y conclusiones.

### Sustentación y entrega
- [ ] Ejecutar P72–P76 sin reiniciar la BD; IDs encadenados y evidencias de éxito/rechazo.
- [ ] Confirmar fecha/hora, canal y formato/nombre de entrega con el profesor.
- [ ] Verificar enlaces/archivos desde otra cuenta o equipo; registrar conformidad de los cinco integrantes.
- [ ] Entregar únicamente después de la revisión; conservar captura o acuse real del aula virtual.
- [ ] Adjuntar evidencias y enlaces exactos en Linear; comunicar resultado al grupo. Marcar Done solo con constancia de entrega verificada.

## 5. Acta de entrega (pendiente, completar al final)

| Campo | Valor real |
|---|---|
| URL repositorio, commit/tag definitivo | Pendiente |
| URL distribución final, SHA-256 | Pendiente |
| Nombre/ruta/enlace .bak, tamaño, hash y versiones SQL | Pendiente |
| Evidencia P69 restauración | Pendiente |
| Nombre/enlace .vpp y siete exportaciones | Pendiente |
| Nombre/enlace DOCX y PDF | Pendiente |
| Evidencia P72–P76 / defectos resueltos | Pendiente |
| Comprobación acceso independiente y seguridad P70 | Pendiente |
| Fecha y medio confirmados por docente | Pendiente |
| Conformidad Randall, Velarde, Diego, Apaza y Luis | Pendiente |
| Fecha/hora de envío real y constancia | Pendiente |

**Estado final de este documento:** preparación. No se ha realizado el ensayo definitivo, generado tag, restaurado el backup final ni enviado nada al docente. No se cierran actividades por crear este checklist. [Seguimiento P77](https://linear.app/cib02-prestamos-equipos-g5/issue/ING-87).
